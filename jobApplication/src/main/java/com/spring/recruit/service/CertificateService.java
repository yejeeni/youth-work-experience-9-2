package com.spring.recruit.service;

import java.util.List;

import com.spring.recruit.vo.CertificateVo;
import com.spring.recruit.vo.RecruitVo;

public interface CertificateService {
	public int saveCertificate(RecruitVo recruitVo);
	public List<CertificateVo> selectCertificateListBySEQ(String seq);
	public int deleteCertificate(CertificateVo certificateVo);
}
