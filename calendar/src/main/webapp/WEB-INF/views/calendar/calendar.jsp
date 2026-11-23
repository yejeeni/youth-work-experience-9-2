<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@include file="/WEB-INF/views/common/common.jsp"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>캘린더</title>
<script type="text/javascript" src="${ctx}/resources/js/jquery-1.10.2.js"></script>
<style>
	.top { text-align: center; margin: 20px 0; }
</style>
<script type="text/javascript">
	$(document).ready(function(){

		$("#btnExcel").on("click", function(){
			location.href = "${ctx}/excel/download.do?year=" + $("#selYear").val() + "&month=" + $("#selMonth").val();
		});
	});
</script>
</head>
<body>

<div class="top">
	<select id="selYear">
		<option value="2022">2022년</option>
		<option value="2023">2023년</option>
		<option value="2024">2024년</option>
		<option value="2025">2025년</option>
		<option value="2026" selected>2026년</option>
		<option value="2027">2027년</option>
		<option value="2028">2028년</option>
		<option value="2029">2029년</option>
		<option value="2030">2030년</option>
		<option value="2031">2031년</option>
	</select>

	<select id="selMonth">
		<option value="1" selected>1월</option>
		<option value="2">2월</option>
		<option value="3">3월</option>
		<option value="4">4월</option>
		<option value="5">5월</option>
		<option value="6">6월</option>
		<option value="7">7월</option>
		<option value="8">8월</option>
		<option value="9">9월</option>
		<option value="10">10월</option>
		<option value="11">11월</option>
		<option value="12">12월</option>
	</select>

	<button type="button" id="btnExcel">달력 엑셀 출력</button>
</div>

</body>
</html>
