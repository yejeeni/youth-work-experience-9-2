package com.spring.recruit.service;

import com.spring.recruit.vo.RecruitVo;

public interface RecruitService {
	public RecruitVo selectRecruitByNameAndPhone(RecruitVo recruitVo);
	public int saveRecruit(RecruitVo recruitVo);
	public int saveResume(RecruitVo recruitVo);
	public int deleteRecruit(String seq);
	
	public int submitResume(RecruitVo recruitVo);
	
	public boolean isDuplicatePhone(String phone);
}
