package com.spring.recruit.service;

import java.util.List;

import com.spring.recruit.vo.EducationVo;
import com.spring.recruit.vo.RecruitVo;

public interface EducationService {
	public int saveEducation(RecruitVo recruitVo);
	public List<EducationVo> selectEducationListBySEQ(String seq);
	public EducationVo selectLatestEducationBySeq(String seq);
	public int deleteEducation(EducationVo educationVo);
	public String getTotalPeriod(EducationVo educationList);
}
