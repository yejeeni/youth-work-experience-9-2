package com.spring.recruit.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.recruit.code.Codes;
import com.spring.recruit.repository.RecruitRepository;
import com.spring.recruit.service.CareerService;
import com.spring.recruit.service.CertificateService;
import com.spring.recruit.service.EducationService;
import com.spring.recruit.service.RecruitService;
import com.spring.recruit.vo.EducationVo;
import com.spring.recruit.vo.RecruitVo;

@Service
public class RecruitServiceImpl implements RecruitService {

	@Autowired
	private RecruitRepository recruitRepository;
	
	@Autowired
	private EducationService educationService;
	@Autowired
	private CareerService careerService;
	@Autowired
	private CertificateService certificateService;

	@Override
	public RecruitVo selectRecruitByNameAndPhone(RecruitVo recruitVo) {
		return recruitRepository.selectRecruitByNameAndPhone(recruitVo);
	}

	@Override
	public int saveRecruit(RecruitVo recruitVo) {
		if (isDuplicatePhoneForNewRecruit(recruitVo)) {
		      return 0; // 이미 등록된 전화번호
		}
		
		// seq가 비어 있음: 처음 저장하는 지원자 -> INSERT
		if (recruitVo.getSeq() == null || recruitVo.getSeq().isEmpty()) {
			return recruitRepository.insertRecruit(recruitVo);
		}

		// seq가 있음: 이미 저장된 지원자 -> UPDATE
		return recruitRepository.updateRecruit(recruitVo);
	}

	/**
	 * 저장하기
	 */
	@Override
	@Transactional
	public int saveResume(RecruitVo recruitVo) {
		if (isSubmitted(recruitVo)) {
			return 0; // 제출된 지원서는 수정 불가
		}

		if (!isValidCode(recruitVo)) {
			return 0; // 코드 목록에 없는 값
		}

		if (isDuplicatePhoneForNewRecruit(recruitVo)) {
		      return 0; // 이미 등록된 전화번호
		}
		
		int resultCnt = saveRecruit(recruitVo);
		educationService.saveEducation(recruitVo);
		careerService.saveCareer(recruitVo);
		certificateService.saveCertificate(recruitVo);
		
		return resultCnt;
	}

	/**
	 * 제출하기
	 */
	@Override
	@Transactional
	public int submitResume(RecruitVo recruitVo) {
		if (isSubmitted(recruitVo)) {
			return 0; // 이미 제출됨
		}

		if (!isValidCode(recruitVo)) {
			return 0; // 코드 목록에 없는 값
		}

		// 저장
		saveRecruit(recruitVo);
		educationService.saveEducation(recruitVo);
		careerService.saveCareer(recruitVo);
		certificateService.saveCertificate(recruitVo);
		
		// SUBMIT = 'Y'
		return recruitRepository.submitResume(recruitVo);
	}

	/**
	 * 셀렉트박스 값이 코드 목록(Codes)에 있는 값인지 검사
	 * 화면을 거치지 않고 임의의 값을 보내는 경우를 막음
	 */
	private boolean isValidCode(RecruitVo recruitVo) {
		if (!Codes.GENDERS.containsKey(recruitVo.getGender())
				|| !Codes.REGIONS.contains(recruitVo.getLocation())
				|| !Codes.WORK_TYPES.contains(recruitVo.getWorkType())) {
			return false;
		}

		if (recruitVo.getEduList() != null) {
			for (EducationVo edu : recruitVo.getEduList()) {
				if (!Codes.EDU_DIVISIONS.contains(edu.getDivision())
						|| !Codes.REGIONS.contains(edu.getLocation())) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * 제출여부 확인
	 * 신규(seq 없음)면 false, 아니면 DB의 SUBMIT 값 확인
	 */
	private boolean isSubmitted(RecruitVo recruitVo) {
		String seq = recruitVo.getSeq();
		if (seq == null || seq.isEmpty()) {
			return false;
		}
		
		return recruitRepository.selectSubmitBySeq(seq).equals("Y");
	}

	@Override
	public int deleteRecruit(String seq) {
		// TODO Auto-generated method stub
		return 0;
	}

	/**
	 * 전화번호 중복 여부 검사
	 */
	@Override
	public boolean isDuplicatePhone(String phone) {
		return recruitRepository.selectCountByPhone(phone) > 0;
	}
	
	/**
	 * 신규 지원서인데 전화번호가 중복인지
	 */
	private boolean isDuplicatePhoneForNewRecruit(RecruitVo recruitVo) {
		String seq = recruitVo.getSeq();
		
		boolean isNew = false;
		if (seq == null || seq.isEmpty()) {
		    isNew = true; // 신규
		}
		
	    return isNew && isDuplicatePhone(recruitVo.getPhone());
	}
}
