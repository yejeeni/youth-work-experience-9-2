package com.spring.recruit.util;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class CommonUtil {
	// 날짜/시간을 문자열로 포맷팅하거나 문자열을 날짜/시간으로 파싱할 때 사용
	private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy.MM");

	/**
	 * 개월 수 계산
	 */
	public static long getMonths(String start, String end) {
		if (isBlank(start) || isBlank(end)) {
			return 0;
		}
		YearMonth startYearMonth = YearMonth.parse(start, FORMAT);
		YearMonth endYearMonth = YearMonth.parse(end, FORMAT);
		long months = (endYearMonth.getYear() - startYearMonth.getYear()) * 12
				+ (endYearMonth.getMonthValue() - startYearMonth.getMonthValue());
		return months;
	}

	/**
	 * 개월 수를 "n년 n개월" 형식 문자열로 변환
	 */
	public static String formatPeriod(long totalMonths) {
		long year = totalMonths / 12;
		long month = totalMonths % 12;

		if (year == 0) {
			return month + "개월";
		} else if (month == 0) {
			return year + "년";
		} else {
			return year + "년 " + month + "개월";
		}
	}

	/**
	 * 시작~종료 기간 + 1년이 몇년인지 계산
	 */
	public static long formatYear(String start, String end) {
		long months = getMonths(start, end);
		long years = (months + 1 + 11) / 12;
		return years;
	}

	/**
	 * null 이거나 공백만 있으면 true
	 */
	public static boolean isBlank(String str) {
		return str == null || str.trim().isEmpty();
	}
}
