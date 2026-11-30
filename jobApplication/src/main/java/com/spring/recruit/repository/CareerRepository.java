package com.spring.recruit.repository;

import java.util.List;

import com.spring.recruit.vo.CareerVo;

public interface CareerRepository {
	public int insertCareer(CareerVo careerVo);
	public List<CareerVo> selectCareerListBySEQ(String seq);
	public int updateCareer(CareerVo careerVo);
	public int deleteCareer(CareerVo careerVo);
}
