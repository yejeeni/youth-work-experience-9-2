package com.spring.calendar.service;

import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Workbook;

public interface ExcelService {

	/**
	 * 로컬에 저장된 엑셀 파일(.xls, .xlsx)의 첫 번째 시트를 읽음
	 */
	public List<List<String>> readExcel(String filePath) throws Exception;

	/**
	 * 템플릿의 셀 스타일을 targetWorkbook 으로 복사해서 이차원배열로 만듦
	 */
	public CellStyle[][] loadTemplateStyles(String templatePath, Workbook targetWorkbook) throws Exception;
	
	/**
	 * 원하는 연월, 디자인으로 엑셀에 달력 생성
	 */
	public void makeCalendar(Workbook workbook, int year, int month) throws Exception;
}
