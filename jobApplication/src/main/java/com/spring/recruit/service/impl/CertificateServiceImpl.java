package com.spring.recruit.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spring.recruit.repository.CertificateRepository;
import com.spring.recruit.service.CertificateService;
import com.spring.recruit.vo.CertificateVo;
import com.spring.recruit.vo.RecruitVo;

@Service
public class CertificateServiceImpl implements CertificateService{

	@Autowired
	private CertificateRepository certificateRepository;
	
	@Override
	public int saveCertificate(RecruitVo recruitVo) {
		int count = 0; // 저장한 건수
		if (recruitVo.getCertificateList() == null) {
			return count;
		}
		
		for (CertificateVo certificate : recruitVo.getCertificateList()) {
			if (isEmptyCertificate(certificate)) {
				continue;
			}
			certificate.setSeq(recruitVo.getSeq());

			if (certificate.getCertSeq() == null || certificate.getCertSeq().isEmpty()) {
				count += certificateRepository.insertCertificate(certificate);
			} else {
				count += certificateRepository.updateCertificate(certificate);
			}
		}
		return count;
	}

	@Override
	public List<CertificateVo> selectCertificateListBySEQ(String seq) {
		return certificateRepository.selecCertificateListBySEQ(seq);
	}

	@Override
	public int deleteCertificate(CertificateVo certificateVo) {
		return certificateRepository.deleteCertificate(certificateVo);
	}
	
    private boolean isEmptyCertificate(CertificateVo certificate) {
        return isBlank(certificate.getQualifiName())
                && isBlank(certificate.getAcquDate())
                && isBlank(certificate.getOrganizeName());
	}
	
	private boolean isBlank(String str) {
	        return str == null || str.trim().isEmpty();
	}

}
