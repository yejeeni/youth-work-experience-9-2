package com.spring.recruit.controller;

import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.spring.recruit.code.Codes;
import com.spring.recruit.service.CareerService;
import com.spring.recruit.service.CertificateService;
import com.spring.recruit.service.EducationService;
import com.spring.recruit.service.RecruitService;
import com.spring.recruit.vo.CareerVo;
import com.spring.recruit.vo.EducationVo;
import com.spring.recruit.vo.RecruitVo;

@Controller
public class RecruitController {

	private static final Logger logger = LoggerFactory.getLogger(RecruitController.class);

	@Autowired
	RecruitService recruitService;
	@Autowired
	EducationService educationService;
	@Autowired
	CareerService careerService;
	@Autowired
	CertificateService certificateService;

	/**
	 * 로그인 페이지 열기
	 */
	@RequestMapping(value = "/login", method = RequestMethod.GET)
	public String login(Locale locale, Model model) {
		return "recruit/login";
	}

	/**
	 * 로그인 시도 및 지원서 생성/불러오기
	 */
	@RequestMapping(value = "/login", method = RequestMethod.POST)
	public String loginAction(RecruitVo recruitVo, Model model) throws Exception {
		logger.info("로그인 시도 : name={}, phone={}", recruitVo.getName(), recruitVo.getPhone());

		RecruitVo resume = recruitService.selectRecruitByNameAndPhone(recruitVo);
		if (resume != null) {
			String seq = resume.getSeq();
			logger.info("로그인 성공 : seq={}", seq);
			model.addAttribute("msg", "기존 입사 지원서를 불러옵니다.");
			
			List<CareerVo> careerList = careerService.selectCareerListBySEQ(seq);
			
			model.addAttribute("resume", resume);
			model.addAttribute("eduList", educationService.selectEducationListBySEQ(seq));
			model.addAttribute("careerList", careerList);
			model.addAttribute("certificateList", certificateService.selectCertificateListBySEQ(seq));
			
			// 제출된 폼은 요약 테이블 값 추가
			if (resume.getSubmit().equals("Y")) {
				EducationVo latestEducation = educationService.selectLatestEducationBySeq(seq);
				model.addAttribute("educationPeriod", educationService.getTotalPeriod(latestEducation));
				model.addAttribute("careerPeriod", careerService.getTotalPeriod(careerList));
			}
		} else {
			// 이미 등록된 전화번호 + 다른 이름으로 로그인 시도
			if (recruitService.isDuplicatePhone(recruitVo.getPhone())) {
				logger.info("로그인 실패 - 중복 전화번호 : phone={}", recruitVo.getPhone());
				model.addAttribute("msg", "이미 등록된 전화번호입니다. 이름을 확인해주세요.");
				model.addAttribute("login", recruitVo); // 입력했던 이름, 번호를 화면에 다시 채우기
				return "recruit/login";
			}
			
			logger.info("신규 입사 지원서 생성");
			model.addAttribute("msg", "입사 지원서를 새로 생성합니다.");
			model.addAttribute("resume", recruitVo);
		}

		addCodeList(model);
		return "recruit/main";
	}

	/**
	 * main.jsp 셀렉트박스용 코드 목록
	 * @ModelAttribute로 만들면 /save, /submit의 JSON 응답에도 섞여 나가므로 화면을 띄울 때만 넣음
	 */
	private void addCodeList(Model model) {
		model.addAttribute("regions", Codes.REGIONS);
		model.addAttribute("genders", Codes.GENDERS);
		model.addAttribute("workTypes", Codes.WORK_TYPES);
		model.addAttribute("eduDivisions", Codes.EDU_DIVISIONS);
	}

	/**
	 * 지원서 저장
	 */
	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String saveAction(RecruitVo recruitVo, Model model) throws Exception {
		logger.info("지원서 저장 : seq={}, name={}", recruitVo.getSeq(), recruitVo.getName());

		int resultCnt = recruitService.saveResume(recruitVo);

		model.addAttribute("success", (resultCnt > 0) ? "Y" : "N");
		// INSERT 시 새로 발급된 seq를 화면에 돌려주기
		model.addAttribute("seq", recruitVo.getSeq());
		model.addAttribute("eduList", recruitVo.getEduList());
		model.addAttribute("careerList", recruitVo.getCareerList());
		model.addAttribute("certificateList", recruitVo.getCertificateList());

		return "jsonView";
	}

	/**
	 * 지원서 제출
	 */
	@RequestMapping(value = "/submit", method = RequestMethod.POST)
	public String submitAction(RecruitVo recruitVo, Model model) throws Exception {
		logger.info("지원서 제출 : seq={}, name={}", recruitVo.getSeq(), recruitVo.getName());

		int resultCnt = recruitService.submitResume(recruitVo);

		model.addAttribute("success", (resultCnt > 0) ? "Y" : "N");
		model.addAttribute("seq", recruitVo.getSeq());

		return "jsonView";
	}

}
