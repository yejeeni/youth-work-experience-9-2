package com.spring.recruit.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * CERTIFICATE 테이블
 */
@Getter
@Setter
public class CertificateVo {

	private String certSeq; // PK
	private String seq; // FK (RECRUIT.SEQ), PK
	private String qualifiName;
	private String acquDate;
	private String organizeName;

}
