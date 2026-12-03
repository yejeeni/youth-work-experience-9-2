package com.spring.recruit.code;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 셀렉트박스 코드 목록
 */
public class Codes {

	public static final List<String> REGIONS = Arrays.asList(
			"서울", "부산", "대구", "인천", "광주", "대전", "울산", "세종", "경기",
			"강원", "충북", "충남", "전북", "전남", "경북", "경남", "제주");

	public static final List<String> WORK_TYPES = Arrays.asList("정규직", "계약직");

	public static final List<String> EDU_DIVISIONS = Arrays.asList("재학", "중퇴", "졸업");

	// 성별은 저장값(M/F)과 표시명(남자/여자)이 달라서 Map으로
	public static final Map<String, String> GENDERS = new LinkedHashMap<String, String>();
	static {
		GENDERS.put("M", "남자");
		GENDERS.put("F", "여자");
	}
}
