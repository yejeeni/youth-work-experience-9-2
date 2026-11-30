package com.spring.recruit.repository.impl;

import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.recruit.repository.CertificateRepository;
import com.spring.recruit.vo.CertificateVo;

@Repository
public class CertificateRepositoryImpl implements CertificateRepository{
	
	@Autowired
	private SqlSession sqlSession;

	@Override
	public int insertCertificate(CertificateVo certificateVo) {
		return sqlSession.insert("certificate.insertCertificate", certificateVo);
	}

	@Override
	public List<CertificateVo> selecCertificateListBySEQ(String seq) {
		return sqlSession.selectList("certificate.selectCertificateList", seq);
	}

	@Override
	public int updateCertificate(CertificateVo certificateVo) {
		return sqlSession.update("certificate.updateCertificate", certificateVo);
	}

	@Override
	public int deleteCertificate(CertificateVo certificateVo) {
		return sqlSession.delete("certificate.deleteCertificate", certificateVo);
	}

}
