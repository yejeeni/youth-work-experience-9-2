package com.spring.recruit.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spring.recruit.repository.EducationRepository;
import com.spring.recruit.service.EducationService;
import com.spring.recruit.util.CommonUtil;
import com.spring.recruit.vo.EducationVo;
import com.spring.recruit.vo.RecruitVo;

@Service
public class EducationServiceImpl implements EducationService {
	
	private static final Logger logger = LoggerFactory.getLogger(EducationServiceImpl.class);

	@Autowired
	private EducationRepository educationRepository;

	@Override
	public int saveEducation(RecruitVo recruitVo) {
		int count = 0; // 처리 건수

		// 화면에서 삭제한 학력 먼저 DELETE
		if (recruitVo.getDeleteEduSeqList() != null) {
			logger.info("Education 삭제 요청 {}건", recruitVo.getDeleteEduSeqList().size());
			for (String eduSeq : recruitVo.getDeleteEduSeqList()) {
				EducationVo deleteVo = new EducationVo();
				deleteVo.setSeq(recruitVo.getSeq());
				deleteVo.setEduSeq(eduSeq);
				
				count += educationRepository.deleteEducation(deleteVo);
			}
		}

		if (recruitVo.getEduList() == null) {
			return count;
		}

		// INSERT / UPDATE
		for (EducationVo education : recruitVo.getEduList()) {
			if (isEmptyEducation(education)) {
				continue; // 빈 행은 건너뜀
			}
			education.setSeq(recruitVo.getSeq()); // FK : 어느 지원자의 학력인지

			// eduSeq가 비어 있으면 새로 추가한 학력 -> INSERT (eduSeq는 selectKey로 채워짐)
			if (education.getEduSeq() == null || education.getEduSeq().isEmpty()) {
				count += educationRepository.insertEducation(education);
			} else {
				count += educationRepository.updateEducation(education);
			}
		}
		
		return count;
	}

	@Override
	public List<EducationVo> selectEducationListBySEQ(String seq) {
		return educationRepository.selectEducationListBySEQ(seq);
	}
	
	@Override
	public EducationVo selectLatestEducationBySeq(String seq) {
		return educationRepository.selectLatestEducationBySeq(seq);
	}

	@Override
	public int deleteEducation(EducationVo educationVo) {
		return educationRepository.deleteEducation(educationVo);
	}

	private boolean isEmptyEducation(EducationVo edu) {
		return CommonUtil.isBlank(edu.getSchoolName()) 
				&& CommonUtil.isBlank(edu.getStartPeriod()) 
				&& CommonUtil.isBlank(edu.getEndPeriod())
				&& CommonUtil.isBlank(edu.getMajor()) 
				&& CommonUtil.isBlank(edu.getGrade());
	}

	@Override
	public String getTotalPeriod(EducationVo educationVo) {
		return "대학교(" + CommonUtil.formatYear(educationVo.getStartPeriod(),  educationVo.getEndPeriod())+ "년) " + educationVo.getDivision();
	}

}
