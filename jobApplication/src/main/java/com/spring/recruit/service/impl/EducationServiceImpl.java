package com.spring.recruit.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spring.recruit.repository.EducationRepository;
import com.spring.recruit.service.EducationService;
import com.spring.recruit.vo.EducationVo;
import com.spring.recruit.vo.RecruitVo;

@Service
public class EducationServiceImpl implements EducationService{
	
	@Autowired
	private EducationRepository educationRepository;

	@Override
	public int saveEducation(RecruitVo recruitVo) {
		int count = 0; // 저장한 건수
		if (recruitVo.getEduList() == null) {
			return count;
		}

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
		return count; // 반복문이 다 끝난 뒤에 return
	}
	
	@Override
	public List<EducationVo> selectEducationListBySEQ(String seq) {
		return educationRepository.selectEducationListBySEQ(seq);
	}

	@Override
	public int deleteEducation(EducationVo educationVo) {
		return educationRepository.deleteEducation(educationVo);
	}
	
	private boolean isEmptyEducation(EducationVo edu) {
        return isBlank(edu.getSchoolName())
                && isBlank(edu.getStartPeriod())
                && isBlank(edu.getEndPeriod())
                && isBlank(edu.getMajor())
                && isBlank(edu.getGrade());
	}
	
	private boolean isBlank(String str) {
	        return str == null || str.trim().isEmpty();
	}

}
