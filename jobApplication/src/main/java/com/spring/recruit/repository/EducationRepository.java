package com.spring.recruit.repository;

import java.util.List;

import com.spring.recruit.vo.EducationVo;

public interface EducationRepository {
	public int insertEducation(EducationVo educationVo);
	public List<EducationVo> selectEducationListBySEQ(String seq);
	public EducationVo selectLatestEducationBySeq(String seq);
	public int updateEducation(EducationVo educationVo);
	public int deleteEducation(EducationVo educationVo);
}
