<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>입사 지원서</title>
<%@ include file="/WEB-INF/views/common/common.jsp"%>
<script type="text/javascript">
	$j(document).ready(function() {
		// =========== 저장 (기본정보) ===========
		$j("#btnSave").on("click", function() {
			var $frm = $j("#recruitForm");

			// 필수값 체크
			var empty = $frm.find("input[required]").filter(function() {
				return $j.trim($j(this).val()) == "";
			});
			if (empty.length > 0) {
				alert("필수 정보를 모두 입력하세요.");
				empty.first().focus();
				return;
			}
			
            // 학력 저장
            var eduParam = [];
            $j("#eduTable tr:gt(0)").each(function(i) { // tr:gt(0) = 헤더(0번 행) 제외
            	var $tr = $j(this); // 화면 input 이름(오른쪽) -> EducationVo 필드명(왼쪽)
            	var fields = {
            			eduSeq : "eduSeq",
            			startPeriod : "eduStartPeriod",
            			endPeriod : "eduEndPeriod",
            			division : "division",
            			schoolName : "schoolName",
            			location : "schoolLocation",
            			major : "major",
            			grade : "grade"
            	};
            	
            	for (var voField in fields) {
            		var value = $tr.find("[name=" +fields[voField] + "]").val();
            		eduParam.push("eduList[" + i + "]." + voField + "=" + encodeURIComponent(value));
            	}
            });
            
            // 경력 저장
            var careerParam = [];
            $j("#careerTable tr:gt(0)").each(function(i) {
            	var $tr = $j(this); 
            	var fields = {
            			carSeq : "carSeq",
            			startPeriod : "careerStartPeriod",
            			endPeriod : "careerEndPeriod",
            			compName : "compName",
            			task : "task",
            			location : "careerLocation"
            	};

            	for (var voField in fields) {
            		var value = $tr.find("[name=" + fields[voField] + "]").val();
            		careerParam.push("careerList[" + i + "]." + voField + "=" + encodeURIComponent(value));
            	}
            });
            
            // 자격증 저장
            var certParam = [];
            $j("#certTable tr:gt(0)").each(function(i) {
            	var $tr = $j(this); 
            	var fields = {
            			certSeq : "certSeq",
            			qualifiName : "qualifiName",
            			acquDate : "acquDate",
            			organizeName : "organizeName"
            	};

            	for (var voField in fields) {
            		var value = $tr.find("[name=" + fields[voField] + "]").val();
            		certParam.push("certificateList[" + i + "]." + voField + "=" + encodeURIComponent(value));
            	}
            });
            
			$j.ajax({
				url : "${ctx}/save",
				dataType : "json",
				type : "POST",
				data : $frm.serialize() + "&" + eduParam.join("&") + "&" + careerParam.join("&") + "&" + certParam.join("&"),
				success : function(data) {
					if (data.success == "Y") {
						// 신규 저장이면 발급된 seq를 넣어 둠 -> 다음 저장부터는 UPDATE
						$j("#seq").val(data.seq);
                        $j("#eduTable tr:gt(0)").each(function(i) {
                        	if (data.eduList && data.eduList[i]) {
                        		$j(this).find("[name=eduSeq]").val(data.eduList[i].eduSeq);
                        		}
                        	});
                        $j("#careerTable tr:gt(0)").each(function(i) {
                        	if (data.careerList && data.careerList[i]) {
                        		$j(this).find("[name=carSeq]").val(data.careerList[i].carSeq);
                        	}
                        });
                        $j("#certTable tr:gt(0)").each(function(i) {
                        	if (data.certificateList && data.certificateList[i]) {
                        		$j(this).find("[name=certSeq]").val(data.certificateList[i].certSeq);
                        	}
                        });
                        
						alert("저장되었습니다.");
					} else {
						alert("저장에 실패했습니다.");
					}
				},
				error : function() {
					alert("저장 중 오류가 발생했습니다.");
				}
			});
		});

		// =========== <<항목 추가/삭제>> ===========
		// =========== 학력 ===========
		// 학력 입력 행 원본 (헤더 다음 첫 번째 행을 복사해 둠)
		var eduRowTemplate = $j("#eduTable tr:eq(1)").clone();

		// 학력 추가 : 빈 입력 행을 표 맨 아래에 붙이기
		$j("#btnEduAdd").on("click", function() {
			var newRow = eduRowTemplate.clone();
			newRow.find("input[type=text], input[type=hidden]").val("");
			newRow.find("input[type=checkbox]").prop("checked", false);
			newRow.find("select").prop("selectedIndex", 0);
			newRow.find("option").removeAttr("selected");
			$j("#eduTable").append(newRow);
		});

		// 학력 삭제 : 체크된 행 삭제
		$j("#btnEduDel").on("click", function() {
			var checked = $j("#eduTable input[name=eduChk]:checked");
			var total = $j("#eduTable input[name=eduChk]").length;

			if (checked.length == 0) {
				alert("삭제할 학력을 선택하세요.");
				return;
			}
			if (checked.length == total) {
				alert("학력은 최소 1개 이상 입력해야 합니다.");
				return;
			}
			checked.closest("tr").remove();
		});
		
		// =========== 경력 ===========
		// 경력 입력 행 원본
		var careerRowTemplate = $j("#careerTable tr:eq(1)").clone();
		
		// 경력 추가
		$j("#btnCareerAdd").on("click", function() {
			var newRow = careerRowTemplate.clone();
			newRow.find("input[type=text], input[type=hidden]").val(""); // hidden(carSeq)도 비워야 새 행이 INSERT됨
			newRow.find("input[type=checkbox]").prop("checked", false);
			newRow.find("select").prop("selectedIndex", 0);
			$j("#careerTable").append(newRow);
		});
		
		// 경력 삭제
		$j("#btnCareerDel").on("click", function() {
			var checked = $j("#careerTable input[name=careerChk]:checked");
			var total = $j("#careerTable input[name=careerChk]").length;

			if (checked.length == 0) {
				alert("삭제할 경력을 선택하세요.");
				return;
			}
			if (checked.length == total) {
				alert("경력은 최소 1개 이상 입력해야 합니다.");
				return;
			}
			checked.closest("tr").remove();
		});
		
		// =========== 자격증 ===========
		// 자격증 입력 행 원본
		var certRowTemplate = $j("#certTable tr:eq(1)").clone();
		
		// 자격증 추가
		$j("#btnCertAdd").on("click", function() {
			var newRow = certRowTemplate.clone();
			newRow.find("input[type=text], input[type=hidden]").val(""); // hidden(certSeq)도 비워야 새 행이 INSERT됨
			newRow.find("input[type=checkbox]").prop("checked", false);
			newRow.find("select").prop("selectedIndex", 0);
			$j("#certTable").append(newRow);
		});
		
		// 자격증 삭제
		$j("#btnCertDel").on("click", function() {
			var checked = $j("#certTable input[name=certChk]:checked");
			var total = $j("#certTable input[name=certChk]").length;

			if (checked.length == 0) {
				alert("삭제할 자격증을 선택하세요.");
				return;
			}
			if (checked.length == total) {
				alert("자격증은 최소 1개 이상 입력해야 합니다.");
				return;
			}
			checked.closest("tr").remove();
		});
			
	});
</script>
</head>
<body>
	<h3 align="center">입사 지원서</h3>

	<form id="recruitForm" method="post">
	<%-- 지원서 PK : 신규 지원자는 비어 있고, 저장 후 채워짐 --%>
	<input type="hidden" name="seq" id="seq" value="${resume.seq}">
	<table align="center" border="1" width="900">
		<tr>
			<td>
				<table align="center" border="1">
					<tr>
						<th>이름</th>
						<td><input type="text" name="name" value="${resume.name}" readonly=""></td>
						<th>생년월일</th>
						<td><input type="text" name="birth" value="${resume.birth}" required></td>
					</tr>
					<tr>
						<th>성별</th>
						<td>
							<select name="gender" required>
								<option value="M" ${resume.gender == 'M' ? 'selected' : ''}>남자</option>
								<option value="F" ${resume.gender == 'F' ? 'selected' : ''}>여자</option>
							</select>
						</td>
						<th>연락처</th>
						<td><input type="text" name="phone" value="${resume.phone}" readonly=""></td>
					</tr>
					<tr>
						<th>email</th>
						<td><input type="text" name="email" value="${resume.email}" required></td>
						<th>주소</th>
						<td><input type="text" name="addr" value="${resume.addr}" required></td>
					</tr>
					<tr>
						<th>희망근무지</th>
						<td>
							<select name="location" required>
								<c:forEach var="r" items="서울,부산,대구,인천,광주,대전,울산,세종,경기,강원,충북,충남,전북,전남,경북,경남,제주">
									<option value="${r}" ${resume.location == r ? 'selected' : ''}>${r}</option>
								</c:forEach>
							</select>
						</td>
						<th>근무형태</th>
						<td>
							<select name="workType" required>
								<option value="정규직" ${resume.workType == '정규직' ? 'selected' : ''}>정규직</option>
								<option value="계약직" ${resume.workType == '계약직' ? 'selected' : ''}>계약직</option>
							</select>
						</td>
					</tr>
				</table>

				<!-- 2. 학력 -->
				<h3>학력</h3>
				<div align="right">
					<button type="button" id="btnEduAdd">추가</button>
					<button type="button" id="btnEduDel">삭제</button>
				</div>
				<br>
				<table align="center" border="1" width="95%" id="eduTable" required>
					<tr>
						<th></th>
						<th>재학기간</th>
						<th>구분</th>
						<th>학교명(소재지)</th>
						<th>전공</th>
						<th>학점</th>
					</tr>
					<%-- DB 학력 목록만큼 행 출력. 목록이 없으면(신규 지원자) 빈 행 1개 --%>
					<c:set var="eduLast" value="${empty eduList ? 0 : fn:length(eduList) - 1}" />
					<c:forEach begin="0" end="${eduLast}" varStatus="st">
					<c:set var="edu" value="${eduList[st.index]}" />
					<tr>
						<td>
							<input type="checkbox" name="eduChk">
							<input type="hidden" name="eduSeq" value="${edu.eduSeq}">
						</td>
						<td>
							<input type="text" name="eduStartPeriod" value="${edu.startPeriod}"><br>
							~<br>
							<input type="text" name="eduEndPeriod" value="${edu.endPeriod}">
						</td>
						<td>
							<select name="division">
								<c:forEach var="d" items="재학,중퇴,졸업">
									<option value="${d}" ${edu.division == d ? 'selected' : ''}>${d}</option>
								</c:forEach>
							</select>
						</td>
						<td>
							<input type="text" name="schoolName" value="${edu.schoolName}"><br>
							<select name="schoolLocation">
								<c:forEach var="r" items="서울,부산,대구,인천,광주,대전,울산,세종,경기,강원,충북,충남,전북,전남,경북,경남,제주">
									<option value="${r}" ${edu.location == r ? 'selected' : ''}>${r}</option>
								</c:forEach>
							</select>
						</td>
						<td><input type="text" name="major" value="${edu.major}"></td>
						<td><input type="text" name="grade" value="${edu.grade}"></td>
					</tr>
					</c:forEach>
				</table>

				<!-- 3. 경력 -->
				<h3>경력</h3>
				<div align="right">
					<button type="button" id="btnCareerAdd">추가</button>
					<button type="button" id="btnCareerDel">삭제</button>
				</div>
				<br>
				<table align="center" border="1" width="95%" id="careerTable">
					<tr>
						<th></th>
						<th>근무기간</th>
						<th>회사명</th>
						<th>부서/직급/직책</th>
						<th>지역</th>
					</tr>
					<%-- DB 경력 목록만큼 행 출력. 목록이 없으면(신규 지원자) 빈 행 1개 --%>
					<c:set var="careerLast" value="${empty careerList ? 0 : fn:length(careerList) - 1}" />
					<c:forEach begin="0" end="${careerLast}" varStatus="st">
					<c:set var="career" value="${careerList[st.index]}" />
					<tr>
						<td>
							<input type="checkbox" name="careerChk">
							<input type="hidden" name="carSeq" value="${career.carSeq}">
						</td>
						<td>
							<input type="text" name="careerStartPeriod" value="${career.startPeriod}"> ~<br>
							<input type="text" name="careerEndPeriod" value="${career.endPeriod}">
						</td>
						<td><input type="text" name="compName" value="${career.compName}"></td>
						<td><input type="text" name="task" value="${career.task}"></td>
						<td><input type="text" name="careerLocation" value="${career.location}"></td>
					</tr>
					</c:forEach>
				</table>

				<!-- 4. 자격증 -->
				<h3>자격증</h3>
				<div align="right">
					<button type="button" id="btnCertAdd">추가</button>
					<button type="button" id="btnCertDel">삭제</button>
				</div>
				<br>
				<table align="center" border="1" width="95%" id="certTable">
					<tr>
						<th></th>
						<th>자격증명</th>
						<th>취득일</th>
						<th>발행처</th>
					</tr>
					<%-- DB 자격증 목록만큼 행 출력. 목록이 없으면(신규 지원자) 빈 행 1개 --%>
					<c:set var="certLast" value="${empty certificateList ? 0 : fn:length(certificateList) - 1}" />
					<c:forEach begin="0" end="${certLast}" varStatus="st">
					<c:set var="cert" value="${certificateList[st.index]}" />
					<tr>
						<td>
							<input type="checkbox" name="certChk">
							<input type="hidden" name="certSeq" value="${cert.certSeq}">
						</td>
						<td><input type="text" name="qualifiName" value="${cert.qualifiName}"></td>
						<td><input type="text" name="acquDate" value="${cert.acquDate}"></td>
						<td><input type="text" name="organizeName" value="${cert.organizeName}"></td>
					</tr>
					</c:forEach>
				</table>
				<br>
			</td>
		</tr>
	</table>
	</form>

	<br>
	<div align="center">
		<button type="button" id="btnSave">저장</button>
		<button type="button" id="btnSubmit">제출</button>
	</div>

	<c:if test="${not empty msg}">
		<script>alert("${msg}");</script>
	</c:if>
</body>
</html>
