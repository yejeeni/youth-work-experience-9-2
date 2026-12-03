package com.spring.recruit.repository;

import com.spring.recruit.vo.RecruitVo;

public interface RecruitRepository {
	public RecruitVo selectRecruitByNameAndPhone(RecruitVo recruitVo);
	public int insertRecruit(RecruitVo recruitVo);
	public int updateRecruit(RecruitVo recruitVo);
	public int submitResume(RecruitVo recruitVo);
	public String selectSubmitBySeq(String seq);
	public int selectCountByPhone(String phone);
}
