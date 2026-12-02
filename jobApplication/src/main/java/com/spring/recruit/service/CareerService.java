package com.spring.recruit.service;

import java.util.List;

import com.spring.recruit.vo.CareerVo;
import com.spring.recruit.vo.RecruitVo;

public interface CareerService {
	public int saveCareer(RecruitVo recruitVo);
	public List<CareerVo> selectCareerListBySEQ(String seq);
	public int deleteCareer(CareerVo careerVo);
	public String getTotalPeriod(List<CareerVo> careerList);
}
