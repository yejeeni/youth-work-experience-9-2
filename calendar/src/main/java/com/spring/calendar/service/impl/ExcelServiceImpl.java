package com.spring.calendar.service.impl;

import java.io.FileInputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;

import com.spring.calendar.service.ExcelService;

@Service
public class ExcelServiceImpl implements ExcelService {

	/**
	 * 로컬 엑셀 파일의 첫 번째 시트를 모두 읽음
	 * 행 목록 -> 각 행은 셀 값(문자열) 목록
	 */
	@Override
	public List<List<String>> readExcel(String filePath) throws Exception {

		List<List<String>> rows = new ArrayList<List<String>>();

		try (FileInputStream fis = new FileInputStream(filePath);
			 Workbook workbook = WorkbookFactory.create(fis)) {

			Sheet sheet = workbook.getSheetAt(0);
			DataFormatter formatter = new DataFormatter();
			FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

			for (int r = 0; r <= sheet.getLastRowNum(); r++) {
				Row row = sheet.getRow(r);
				List<String> cells = new ArrayList<String>();
				
				if (row != null) {
					// getLastCellNum() 은 마지막 셀 번호 + 1, 셀이 없으면 -1
					for (int c = 0; c < row.getLastCellNum(); c++) {
						Cell cell = row.getCell(c);
						cells.add(cell == null ? "" : formatter.formatCellValue(cell, evaluator));
					}
				}
				rows.add(cells);
			}
		}
		return rows;
	}
	
	/**
	 * 디자인 템플릿의 셀 스타일 12개를 새 워크북으로 복사해서 이차원 배열로 생성
	 * CellStryle은 워크북마다 저장됨
	 */
	@Override
	public CellStyle[][] loadTemplateStyles(String templatePath, Workbook targetWorkbook) throws Exception {
		// 스타일 박스 B2:D5 (4행 x 3열)
		// 복사한 스타일을 담을 배열
		CellStyle[][] styles = new CellStyle[4][3];

		try (FileInputStream fis = new FileInputStream(templatePath);
				Workbook template = WorkbookFactory.create(fis)) {

			Sheet sheet = template.getSheetAt(0); // sheet1

			for (int r = 0; r < 4; r++) {
				// 템플릿의 실제 행 = 1 (엑셀 2행) + r  -> 엑셀 2, 3, 4, 5행
				Row row = sheet.getRow(1 + r);

				for (int c = 0; c < 3; c++) {
					// 템플릿의 실제 열 = 1 (엑셀 B열) + c  -> 엑셀 B, C, D열
					// 아무것도 없는 행, 셀은 null
					Cell cell = (row == null) ? null : row.getCell(1 + c);

					// 새 워크북에 빈 스타일 생성 (스타일은 워크북에 묶여있어서 새 워크북에서 만들어야 함)
					CellStyle style = targetWorkbook.createCellStyle();
					if (cell != null) {
						// 템플릿 셀 스타일을 통째로 복사
						style.cloneStyleFrom(cell.getCellStyle());
					}
					// 셀이 없으면 기본 스타일로 저장
					styles[r][c] = style;
				}
			}
		}

		printStyles(styles);

		return styles;
	}

	private void printStyles(CellStyle[][] styles) {
		for (int r = 0; r < styles.length; r++) {
			for (int c = 0; c < styles[r].length; c++) {
				CellStyle s = styles[r][c];
				System.out.println("[" + r + "][" + c + "]"
						+ " 위 = " + s.getBorderTop()
						+ " 아래 = " + s.getBorderBottom()
						+ " 왼쪽 = " + s.getBorderLeft()
						+ " 오른쪽 = " + s.getBorderRight()
						+ " 배경 = " + s.getFillPattern());
			}
		}
	}

	/**
	 * 엑셀 파일에 달력 생성
	 */
	@Override
	public void makeCalendar(Workbook workbook, int year, int month) throws Exception {
		// 디자인 가져오기
		CellStyle[][] templateStyles = loadTemplateStyles("C:/workspace/calendar/docs/template2.xlsx", workbook);

		Sheet sheet = workbook.createSheet("sheet1");

		// 입력받은 달의 정보 구하기
		LocalDate firstDay = LocalDate.of(year, month, 1); // 해당 연, 월, 1일의 LocalDate 인스턴스
		int lastDay = firstDay.lengthOfMonth(); // 해당 달 마지막 날

		// 월=1, 화=2, ... , 일=7
		int startDayOfWeek = firstDay.getDayOfWeek().getValue() - 1; // 1일로 둘 요일 (월요일)

		// 몇 주짜리 달인지
		int weekCount = (startDayOfWeek + lastDay + 6) / 7; // 1일 앞의 빈칸 수 + 날짜 수를 7로 나눠 올림

		System.out.println(year + "년 " + month + "월: 1일 =" + firstDay.getDayOfWeek() + "(" + startDayOfWeek + "번째 열), 마지막 날 =" + lastDay + "일, " + weekCount + "주");

		writeYearMonth(workbook, sheet, year, month); // 0행: 년월
		
		writeDayNames(sheet); // 1행: 요일
		
		drawBoxes(sheet, templateStyles, weekCount); // 박스 그리기

		writeDays(workbook, sheet, templateStyles, startDayOfWeek, lastDay); // 날짜 숫자 + 토/일 색
	}

	/**
	 * 선택한 년월 출력 (0행)
	 */
	private void writeYearMonth(Workbook workbook, Sheet sheet, int year, int month) {
		Row row = sheet.createRow(0);
		row.createCell(1).setCellValue(year + "년");
		row.createCell(2).setCellValue(month + "월");
	}

	/**
	 * 요일 출력 (1행)
	 */
	private void writeDayNames(Sheet sheet) {
		String[] dayNames = {"월", "화", "수", "목", "금", "토", "일"};

		Row dayRow = sheet.createRow(1);
		for (int i = 0; i < 7; i++) {
			dayRow.createCell(i * 3 + 2).setCellValue(dayNames[i]);
		}
	}

	/**
	 * 모든 주의 요일 박스에 템플릿 디자인 적용
	 */
	private void drawBoxes(Sheet sheet, CellStyle[][] templateStyles, int weekCount) {
		for (int week = 0; week < weekCount; week++) {
			for (int dow = 0; dow < 7; dow++) {

			    // 박스의 시작 셀 위치
			    int startRow = week * 4 + 2;
			    int startCol = dow * 3;

			    // 4x3 칸을 만들고 스타일 적용
			    for (int r = 0; r < 4; r++) {
			    	for (int c = 0; c < 3; c++) {
			    		// 시트 실제 위치 = 박스 시작 위치 + 박스 안 위치
			    		Cell cell = getOrCreateCell(sheet, startRow + r, startCol + c);
			    		cell.setCellStyle(templateStyles[r][c]);
			    	}
			    }
			}
		}
	}

	/**
	 * 날짜 숫자 넣기 + 토/일 글자색
	 */
	private void writeDays(Workbook workbook, Sheet sheet, CellStyle[][] templateStyles, int startDayOfWeek, int lastDay) {
		// 폰트 색상 스타일
		Font blueFont = workbook.createFont();
		blueFont.setColor(IndexedColors.BLUE.getIndex());

		Font redFont = workbook.createFont();
		redFont.setColor(IndexedColors.RED.getIndex());

		CellStyle satStyle = workbook.createCellStyle();
		satStyle.cloneStyleFrom(templateStyles[0][2]);
		satStyle.setFont(blueFont);

		CellStyle sunStyle = workbook.createCellStyle();
		sunStyle.cloneStyleFrom(templateStyles[0][2]);
		sunStyle.setFont(redFont);

		for (int day = 1; day <= lastDay; day++) {
			// 이 날짜가 달력에서 몇 번째 칸인지
			int index = startDayOfWeek + (day - 1); // 1일 앞 빈칸 수 + (날짜 - 1)
		    int week = index / 7; // 몇 주차 (0부터) -> 세로 위치
		    int dow = index % 7; // 몇 요일 (0~6) -> 가로 위치

		    // 박스의 시작 셀 위치
		    int startRow = week * 4 + 2;
		    int startCol = dow * 3 + 2;

		    // 날짜 숫자
		    Cell cell = getOrCreateCell(sheet, startRow, startCol);
		    cell.setCellValue(day);

		    if (dow == 5) { // 토요일
		    	cell.setCellStyle(satStyle);
		    } else if (dow == 6) { // 일요일
		    	cell.setCellStyle(sunStyle);
		    }
		}
	}

	/**
	 * 행이 없으면 만들고, 셀이 없으면 만들어서 셀을 돌려줌
	 */
	private Cell getOrCreateCell(Sheet sheet, int rowIdx, int colIdx) {
		Row row = sheet.getRow(rowIdx);
		if (row == null) {
			row = sheet.createRow(rowIdx);
		}

		Cell cell = row.getCell(colIdx);
		if (cell == null) {
			cell = row.createCell(colIdx);
		}
		return cell;
	}
}
