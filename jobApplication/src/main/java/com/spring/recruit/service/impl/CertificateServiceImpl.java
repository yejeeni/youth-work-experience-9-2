package com.spring.recruit.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spring.recruit.repository.CertificateRepository;
import com.spring.recruit.service.CertificateService;
import com.spring.recruit.util.CommonUtil;
import com.spring.recruit.vo.CertificateVo;
import com.spring.recruit.vo.RecruitVo;

@Service
public class CertificateServiceImpl implements CertificateService{
	
	private static final Logger logger = LoggerFactory.getLogger(CertificateServiceImpl.class);

	@Autowired
	private CertificateRepository certificateRepository;
	
	@Override
	public int saveCertificate(RecruitVo recruitVo) {
		int count = 0; // 저장한 건수
		
		// 화면에서 삭제한 항목 먼저 DELETE
		if (recruitVo.getDeleteCertSeqList() != null) {
			logger.info("Certificate 삭제 요청 {}건", recruitVo.getDeleteCertSeqList().size());
			
			for (String certSeq : recruitVo.getDeleteCertSeqList()) {
				CertificateVo deleteVo = new CertificateVo();
				deleteVo.setSeq(recruitVo.getSeq());
				deleteVo.setCertSeq(certSeq);
				
				count += certificateRepository.deleteCertificate(deleteVo);
			}
		}
		
		// 추가/수정할 목록이 없음. 삭제 건수만 return
		if (recruitVo.getCertificateList() == null) {
			return count;
		}
		
		// INSERT / UPDATE
		for (CertificateVo certificate : recruitVo.getCertificateList()) {
			if (isEmptyCertificate(certificate)) {
				continue; // 빈 행은 건너뜀
			}
			certificate.setSeq(recruitVo.getSeq()); // FK : 어느 지원자의 자격증인지

			// certSeq가 비어 있으면 새로 추가한 자격증 -> INSERT 수행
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
        return CommonUtil.isBlank(certificate.getQualifiName())
                && CommonUtil.isBlank(certificate.getAcquDate())
                && CommonUtil.isBlank(certificate.getOrganizeName());
	}
	
}
