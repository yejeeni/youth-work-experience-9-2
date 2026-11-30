package com.spring.recruit.repository.impl;

import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.recruit.repository.CareerRepository;
import com.spring.recruit.vo.CareerVo;

@Repository
public class CareerRepositoryImpl implements CareerRepository{

	@Autowired
	private SqlSession sqlSession;

	@Override
	public int insertCareer(CareerVo careerVo) {
		return sqlSession.insert("career.insertCareer", careerVo);
	}

	@Override
	public List<CareerVo> selectCareerListBySEQ(String seq) {
		return sqlSession.selectList("career.selectCareerList", seq);
	}

	@Override
	public int updateCareer(CareerVo careerVo) {
		return sqlSession.update("career.updateCareer", careerVo);
	}

	@Override
	public int deleteCareer(CareerVo careerVo) {
		return sqlSession.delete("career.deleteCareer", careerVo);
	}

}
