<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>입사지원 로그인</title>
<%@ include file="/WEB-INF/views/common/common.jsp"%>
</head>
<body>
	<form id="loginForm" action="${ctx}/login" method="post">
		<table align="center" border="1">
			<tr>
				<th>이름</th>
				<td><input type="text" name="name"></td>
			</tr>
			<tr>
				<th>휴대폰번호</th>
				<td><input type="text" name="phone"></td>
			</tr>
			<tr>
				<td colspan="2" align="center">
					<button type="submit" id="btnLogin">입사지원</button>
				</td>
			</tr>
		</table>
	</form>
	
	<c:if test="${not empty msg}">
		<script>alert("${msg}");</script>
    </c:if>
	
</body>
</html>
