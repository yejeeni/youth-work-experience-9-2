package com.spring.recruit.repository.impl;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.recruit.repository.RecruitRepository;
import com.spring.recruit.vo.RecruitVo;

@Repository
public class RecruitRepositoryImpl implements RecruitRepository{
	
	@Autowired
	private SqlSession sqlSession;

	@Override
	public RecruitVo selectRecruitByNameAndPhone(RecruitVo recruitVo) {
		return sqlSession.selectOne("recruit.selectRecruitByNameAndPhone", recruitVo);
	}

	@Override
	public int insertRecruit(RecruitVo recruitVo) {
		return sqlSession.insert("recruit.insertRecruit", recruitVo);
	}

	@Override
	public int updateRecruit(RecruitVo recruitVo) {
		return sqlSession.update("recruit.updateRecruit", recruitVo);
	}

	@Override
	public int submitResume(RecruitVo recruitVo) {
		return sqlSession.update("recruit.submitResume", recruitVo);
	}

	@Override
	public String selectSubmitBySeq(String seq) {
		return sqlSession.selectOne("recruit.selectSubmitBySeq", seq);
	}

	@Override
	public int selectCountByPhone(String phone) {
		return sqlSession.selectOne("recruit.selectCountByPhone", phone);
	}

}
