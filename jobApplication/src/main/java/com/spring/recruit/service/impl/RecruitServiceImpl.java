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
public class RecruitServiceImpl implements RecruitService{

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

	@Override
	@Transactional
	public int saveResume(RecruitVo recruitVo) {
		// 1. 기본정보 저장 (신규면 여기서 seq가 생김 -> 아래 학력/경력/자격증의 FK로 사용)
		int resultCnt = saveRecruit(recruitVo);

		// 2. 학력 저장 (INSERT된 학력은 eduSeq가 recruitVo.eduList 안에 채워짐)
		educationService.saveEducation(recruitVo);

		// 3. 경력 저장
		careerService.saveCareer(recruitVo);

		// 4. 자격증 저장
		certificateService.saveCertificate(recruitVo);

		return resultCnt;
	}

	@Override
	public int deleteRecruit(String seq) {
		// TODO Auto-generated method stub
		return 0;
	}

}
