package com.spring.recruit.repository.impl;

import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.recruit.repository.EducationRepository;
import com.spring.recruit.vo.EducationVo;

@Repository
public class EducationRepositoryImpl implements EducationRepository{

	@Autowired
	private SqlSession sqlSession;
	

	@Override
	public int insertEducation(EducationVo educationVo) {
		return sqlSession.insert("education.insertEducation", educationVo);
	}

	@Override
	public List<EducationVo> selectEducationListBySEQ(String seq) {
		return sqlSession.selectList("education.selectEducationList", seq);
	}

	@Override
	public int updateEducation(EducationVo educationVo) {
		return sqlSession.update("education.updateEducation", educationVo);
	}

	@Override
	public int deleteEducation(EducationVo educationVo) {
		return sqlSession.delete("education.deleteEducation", educationVo);
	}

	@Override
	public EducationVo selectLatestEducationBySeq(String seq) {
		return sqlSession.selectOne("education.selectLatestEducationBySeq", seq);
	}


}
