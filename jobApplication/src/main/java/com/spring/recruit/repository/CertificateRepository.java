package com.spring.recruit.repository;

import java.util.List;

import com.spring.recruit.vo.CertificateVo;

public interface CertificateRepository {
	public int insertCertificate(CertificateVo certificateVo);
	public List<CertificateVo> selecCertificateListBySEQ(String seq);
	public int updateCertificate(CertificateVo certificateVo);
	public int deleteCertificate(CertificateVo certificateVo);
}
