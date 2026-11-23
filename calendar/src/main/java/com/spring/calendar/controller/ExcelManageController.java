package com.spring.calendar.controller;

import java.net.URLEncoder;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.spring.calendar.service.ExcelService;


@Controller
public class ExcelManageController {
	@Autowired
	private ExcelService excelService;
	
	/**
	 * 엑셀 읽기 (ajax) -> JSON 으로 응답
	 * 예) [["A1","B1"], ["A2","B2"]]
	 */
	@RequestMapping(value = "/excel/read.do", method = RequestMethod.GET)
	@ResponseBody
	public List<List<String>> read() throws Exception{
		List<List<String>> rows = excelService.readExcel("C:/workspace/calendar/docs/template.xlsx");

		for (List<String> row : rows) {
			System.out.println(row);
		}
		return rows;
	}

	/**
	 * 새 엑셀 파일을 만들어 브라우저로 다운로드
	 */
	@RequestMapping(value = "/excel/download.do", method = RequestMethod.GET)
	public void download(HttpServletResponse response,
			@RequestParam("year") int year,
			@RequestParam("month") int month)
			throws Exception {

		System.out.println("달력: " + year + "년 " + month + "월");

		try (Workbook workbook = new XSSFWorkbook()) { // 새 .xlsx 워크북
			excelService.makeCalendar(workbook, year, month);

			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			// 파일명
			String fileName = URLEncoder.encode("달력_" + year + "년" + month + "월.xlsx", "UTF-8").replace("+", "%20");
			response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

			workbook.write(response.getOutputStream());	// 브라우저로 전송
		}
	}
}
