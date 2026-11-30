package com.spring.recruit.controller;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.spring.recruit.service.CareerService;
import com.spring.recruit.service.CertificateService;
import com.spring.recruit.service.EducationService;
import com.spring.recruit.service.RecruitService;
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
	
	// ======== 로그인 ========

	@RequestMapping(value = "/login", method = RequestMethod.GET)
	public String login(Locale locale, Model model) {
		return "recruit/login";
	}

	@RequestMapping(value = "/login", method = RequestMethod.POST)
	public String loginAction(RecruitVo recruitVo, Model model) throws Exception {
		logger.info("로그인 시도 : name={}, phone={}", recruitVo.getName(), recruitVo.getPhone());

		RecruitVo resume = recruitService.selectRecruitByNameAndPhone(recruitVo);
		if (resume != null) {
			logger.info("로그인 성공 : seq={}", resume.getSeq());
			
			model.addAttribute("msg", "기존 입사 지원서를 불러옵니다.");
			model.addAttribute("resume", resume);
			model.addAttribute("eduList", educationService.selectEducationListBySEQ(resume.getSeq()));
			model.addAttribute("careerList", careerService.selectCareerListBySEQ(resume.getSeq()));
			model.addAttribute("certificateList", certificateService.selectCertificateListBySEQ(resume.getSeq()));
		} else {
			logger.info("로그인 실패");
			model.addAttribute("msg", "입사 지원서를 새로 생성합니다.");
			model.addAttribute("resume", recruitVo);
		}
		return "recruit/main";
	}
	
	// ======== 저장 ========
	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String saveAction(RecruitVo recruitVo, Model model) throws Exception {
		logger.info("지원서 저장 : seq={}, name={}", recruitVo.getSeq(), recruitVo.getName());

		int resultCnt = recruitService.saveResume(recruitVo);

		model.addAttribute("success", (resultCnt > 0) ? "Y" : "N");
		// INSERT 시 새로 발급된 seq를 화면에 돌려줌
		model.addAttribute("seq", recruitVo.getSeq());
		model.addAttribute("eduList", recruitVo.getEduList());
		model.addAttribute("careerList", recruitVo.getCareerList());
		model.addAttribute("certificateList", recruitVo.getCertificateList());
		
		return "jsonView";
	}

}

