package com.spring.recruit.vo;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * RECRUIT 테이블
 */
@Getter
@Setter
public class RecruitVo {

	private String seq; // PK
	private String name;
	private String birth;
	private String gender;
	private String phone;
	private String email;
	private String addr;
	private String location;
	private String workType;
	private String submit;
	
	private List<EducationVo> eduList;
	private List<CareerVo> careerList;
	private List<CertificateVo> certificateList;
	
	// 화면에서 삭제한 항목들
	private List<String> deleteEduSeqList;
	private List<String> deleteCareerSeqList;
	private List<String> deleteCertSeqList;
}
