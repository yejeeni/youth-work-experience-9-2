package com.spring.recruit.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.recruit.repository.RecruitRepository;
import com.spring.recruit.service.CareerService;
import com.spring.recruit.service.CertificateService;
import com.spring.recruit.service.EducationService;
import com.spring.recruit.service.RecruitService;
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
		// 처음 저장하는 지원자 : seq가 비어 있음 -> INSERT (seq는 selectKey로 채워짐)
		if (recruitVo.getSeq() == null || recruitVo.getSeq().isEmpty()) {
			return recruitRepository.insertRecruit(recruitVo);
		}

		// 이미 저장된 지원자는 UPDATE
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
		
		// 저장
		saveRecruit(recruitVo);
		educationService.saveEducation(recruitVo);
		careerService.saveCareer(recruitVo);
		certificateService.saveCertificate(recruitVo);
		
		// SUBMIT = 'Y'
		return recruitRepository.submitResume(recruitVo);
	}

	/**
	 * 신규(seq 없음)면 false, 아니면 DB의 SUBMIT 값 확인
	 */
	private boolean isSubmitted(RecruitVo recruitVo) {
		String seq = recruitVo.getSeq();
		if (seq == null || seq.isEmpty()) {
			return false;
		}
		
		return "Y".equals(recruitRepository.selectSubmitBySeq(seq));
	}

	@Override
	public int deleteRecruit(String seq) {
		// TODO Auto-generated method stub
		return 0;
	}
}
