package com.spring.recruit.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * EDUCATION 테이블
 */
@Getter
@Setter
public class EducationVo {

	private String eduSeq; // PK
	private String seq; // FK (RECRUIT.SEQ), PK
	private String schoolName;
	private String division;
	private String startPeriod;
	private String endPeriod;
	private String major;
	private String grade;
	private String location;

}
