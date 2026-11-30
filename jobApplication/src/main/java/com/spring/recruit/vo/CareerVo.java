package com.spring.recruit.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * CAREER 테이블
 */
@Getter
@Setter
public class CareerVo {

	private String carSeq; // PK
	private String seq; // FK (RECRUIT.SEQ), PK
	private String compName;
	private String location;
	private String startPeriod;
	private String endPeriod;
	private String task;
	private String salary;

}
