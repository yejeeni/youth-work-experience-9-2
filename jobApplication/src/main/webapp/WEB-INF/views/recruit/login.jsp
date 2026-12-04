<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>입사지원 로그인</title>
<%@ include file="/WEB-INF/views/common/common.jsp"%>
<script type="text/javascript">
	$j(document).ready(function() {
		// 이름은 한글, 영어만 입력
		var isComposing = false;

		function filterName($input) {
			var cur = $input.val();
			var v = cur.replace(/[^가-힣a-zA-Z]/g, "");
			if (v !== cur) {
				$input.val(v);
			}
		}

		$j("input[name=name]").on("compositionstart", function() {
			isComposing = true;
		}).on("compositionend", function() {
			isComposing = false;
			filterName($j(this));
		}).on("input", function() {
			if (isComposing) return;
			filterName($j(this));
		});
		
		// ========= 전화번호 입력 시 숫자만 입력되게 (최대 11자리) ========= 
		$j("input[name=phone]").on("input", function() {
			var v = $j(this).val().replace(/[^0-9]/g, "").substring(0, 11);
			$j(this).val(v);
		});

		// ========= 로그인 검사 ========= 
		$j("#loginForm").on("submit", function() {
			// 이름 한글, 영어인지 검사
			var $name = $j("input[name=name]");
			var name = $j.trim($name.val());
			
			if (!/^[가-힣a-zA-Z]+$/.test(name)) {
		        alert("이름은 한글 또는 영어로 입력하세요. (예: 홍길동 또는 Hong Gildong)");
		        $name.focus();
		        return false;
		    }
			
			// 전화번호는 11자리, 010으로 시작 검사
			var $phone = $j("input[name=phone]");
			var phone = $j.trim($phone.val());

			if (!/^010\d{8}$/.test(phone)) {
				alert("휴대폰번호는 010으로 시작하는 11자리 숫자로 입력하세요. (예: 01012345678)");
				$phone.focus();
				return false;
			}
			return true;
		});
	});
</script>
</head>
<body>
	<form id="loginForm" action="${ctx}/login" method="post">
		<table align="center" border="1">
			<tr>
				<th>이름</th>
				<td><input type="text" name="name" value="${login.name}"></td>
			</tr>
			<tr>
				<th>휴대폰번호</th>
				<td><input type="text" name="phone" value="${login.phone}" maxlength="11" placeholder="01012345678"></td>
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
