<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>입사 지원서</title>
<%@ include file="/WEB-INF/views/common/common.jsp"%>
<script type="text/javascript">
	$j(document).ready(function() {
		// 셀렉트박스 저장값: <select data-value="저장값"> 의 값으로 option 선택
		// 값이 없으면 첫 번째 option 유지
		$j("select[data-value]").each(function() {
			var v = $j(this).attr("data-value");
			if (v) {
				$j(this).val(v);
			}
		});

		// 제출된 폼은 로그인 시 수정 불가능
		if ("${resume.submit}" == "Y") {
			lockForm();
		}
		
		// 화면에서 삭제한 항목들 모아두는 배열
		var deleteEduSeqList = [];
		var deleteCareerSeqList = [];
		var deleteCertSeqList = [];
		
		// 유효성 검사 모음
		function validateForm() {
			if (!checkRequired() 
					|| !checkEmail() || !checkBirth() || !checkPeriod() || !checkGrade() 
					|| !checkTask()
					|| !isRowFilled()) { 
				return false;
			}
			return true;
		}
		
		// =============== 제출 버튼 ===============
		$j("#btnSubmit").on("click", function() {
			// 필수 입력 정보, 포맷 확인
			if (!validateForm()) {
			    return;
			}
			
			var $frm = $j("#recruitForm");
			$j.ajax({
				url : "${ctx}/submit",
				dataType : "json",
				type : "POST",
				data : makeParam(),
                success : function(data) {
                	if (data.success == "Y") {
                		$j("#seq").val(data.seq);
                		alert("제출되었습니다.");
                		lockForm();
                    } else {
                    	alert("제출에 실패했습니다.");
                    }
            	},
	            error : function() {
	            	alert("제출 오류가 발생했습니다.");
	            }
			});
		});
		
		// =========== 제출 폼 잠금 ==========
		function lockForm() {
		    var $frm = $j("#recruitForm");

		    $frm.find("input").prop("readonly", true);

		    $frm.find("select, input[type=checkbox]").prop("disabled", true);

		    $j("#btnEduAdd, #btnEduDel").prop("disabled", true);
		    $j("#btnCareerAdd, #btnCareerDel").prop("disabled", true);
		    $j("#btnCertAdd, #btnCertDel").prop("disabled", true);

		    $j("#btnSave").prop("disabled", true);
		    $j("#btnSubmit").prop("disabled", true);
		}
		
		// ================================================
		// 필수 입력 정보, 포맷 확인 시작
		// =========== 필수값 체크 ===========
		function checkRequired() {
			var empty = $j("#recruitForm").find("input[required]").filter(function() {
				return $j.trim($j(this).val()) == "";
			});
			
			if (empty.length > 0) {
				alert("필수 정보를 모두 입력하세요.");
				empty.first().focus();
				return false;
			}
			
			return true;
		}
		
		// =========== 이메일 형식 체크 ===========
		function checkEmail() {
		    var $email = $j("input[name=email]");
		    var email = $j.trim($email.val());

		    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
		        alert("올바른 이메일 형식으로 입력하세요. (예: test@test.com)");
		        $email.focus();
		        return false;
		    }

		    return true;
		}
		
		// =========== 생년월일 입력 시 YYYY.MM.DD 자동 포맷 ===========
	  $j(document).on("input", ".ymd", function() {
	      var v = $j(this).val().replace(/[^0-9]/g, "").substring(0, 8);
	      if (v.length > 6) {
	          v = v.substring(0, 4) + "." + v.substring(4, 6) + "." + v.substring(6); // 1999.01.01
	      } else if (v.length > 4) {
	          v = v.substring(0, 4) + "." + v.substring(4); // 1999.01
	      }
	      
	      $j(this).val(v);
	  });
		

	  // =========== 생년월일 형식 체크 ===========
	  function checkBirth() {
	      var $birth = $j("#recruitForm .ymd");
	      var v = $j.trim($birth.val());
	      if (v == "") {
	          return true; // 빈 값은 required로 체크
	      }

	      // 형식 검사 (월 01~12, 일 01~31)
	      if (!/^\d{4}\.(0[1-9]|1[0-2])\.(0[1-9]|[12]\d|3[01])$/.test(v)) {
	          alert("생년월일은 YYYY.MM.DD 형식으로 입력하세요. (예: 1999.01.01)");
	          $birth.focus();
	          return false;
	      }

	      // 실제 존재하는 날짜인지 검사 (2월 30일 같은 값 차단)
	      var p = v.split(".");
	      var d = new Date(p[0], p[1] - 1, p[2]);
	      if (d.getMonth() != p[1] - 1 || d.getDate() != p[2]) {
	          alert("존재하지 않는 날짜입니다.");
	          $birth.focus();
	          return false;
	      }
	      return true;
	  }


		// =========== 기간 입력 시 YYYY.MM 자동 포맷 ===========
		// 숫자만 남기고 4자리 뒤에 '.' 삽입 (202003 -> 2020.03)
		$j(document).on("input", ".ym", function() {
			var v = $j(this).val().replace(/[^0-9]/g, "").substring(0, 6); // 숫자만 받고 6자리까지만
			if (v.length > 4) { // 4자 뒤에 '.' 추가
				v = v.substring(0, 4) + "." + v.substring(4);
			}
			
			$j(this).val(v);
		});

		// =========== 기간 형식/순서 체크 ===========
		function checkPeriod() {
			var ymReg = /^\d{4}\.(0[1-9]|1[0-2])$/; // 월 01~12
			var ok = true;

			$j("#recruitForm .ym").each(function() {
				var v = $j.trim($j(this).val());
				if (v == "") {
					return true; // 빈 값은 required로 체크
				}
				
				if (!ymReg.test(v)) {
					alert("기간은 YYYY.MM 형식으로 입력하세요. (예: 2020.03)");
					$j(this).focus();
					ok = false;
					return false;
				}
			});
			
			if (!ok) {
				return false;
			}

			// 시작, 종료 기간 범위 검사
			$j("#eduTable tr:gt(0), #careerTable tr:gt(0)").each(function() {
				var $ym = $j(this).find(".ym");
				var start = $ym.eq(0).val();
				var end = $ym.eq(1).val();
				
				if (start && end && start > end) {
					alert("종료 기간이 시작 기간보다 빠릅니다.");
					$ym.eq(1).focus();
					ok = false;
					return false;
				}
			});

			return ok;
		}
		
		// ============ 학점 형식 자동 포맷 ============
		// 숫자만 남기고 1자리 뒤에 '.' 삽입
		$j(document).on("input", ".grade", function() {
			var v = $j(this).val().replace(/[^0-9]/g, "").substring(0, 2); // 숫자만 받고 2자리까지만
			
			if (v.length > 1) { // 1자 뒤에 '.' 추가
				v = v.substring(0, 1) + "." + v.substring(1);
			}
			
			$j(this).val(v);
		});
		
		// =========== 학점 형식 체크 ===========
		function checkGrade() {
			var gradeReg = /^\d\.\d$/; // 숫자1자리.숫자1자리 (예: 4.0)
			var ok = true;

			$j("#eduTable .grade").each(function() {
				var v = $j.trim($j(this).val());
				if (v == "") {
					return true; // 빈 값은 required로 체크
				}
				
				// 형식 검사
				if (!gradeReg.test(v)) {
					alert("학점은 0.0 형식으로 입력하세요. (예: 4.0)");
					$j(this).focus();
					ok = false;
					return false;
				}
				
				// 범위 검사
				if (parseFloat(v) > 4.5) {
					alert("학점은 4.5를 넘을 수 없습니다.");
					$j(this).focus();
					ok = false;
					return false;
				}
			});

			return ok;
		}

		// =========== 부서/직급/직책 형식 체크 ===========
		// '/'로 구분된 3개 항목이 모두 입력되어야 함 (예: 개발팀/대리/1년차)
		function checkTask() {
			var ok = true;

			$j("#careerTable [name=task]").each(function() {
				var v = $j.trim($j(this).val());
				if (v == "") {
					return true; // 경력은 선택 항목이라 빈 값 허용
				}
				// 슬래쉬로 분리
				var parts = v.split("/");
				var emptyPart = $j.grep(parts, function(p) {
					return $j.trim(p) == "";
				});
				
				// 항목이 3개여야함
				if (parts.length != 3 || emptyPart.length > 0) {
					alert("부서/직급/직책은 '/'(슬래쉬)로 구분하여 입력하세요. (예: 개발팀/대리/1년차)");
					$j(this).focus();
					ok = false;
					return false;
				}
			});

			return ok;
		}
		// ========= 필수 입력 정보, 포맷 확인 끝 =========
		// ================================================
			
		// ========= 작성 중인 행 모두 채웠는지 체크 =========
		function isRowFilled() {
			var ok = true;
			$j("#careerTable tr:gt(0), #certTable tr:gt(0)").each(function() { // 학력은 필수 조건에서 검사 중
				
				var $inputs = $j(this).find("input[type=text]"); // 입력칸
				
				var $filled = $inputs.filter(function() {
					return $j.trim($j(this).val()) != "";
				});
				
				// 작성하다 만 행인지 검사
				if ($filled.length > 0 && $filled.length < $inputs.length) { // 0보다는 큰데 전체 항목 수보다 적게 채워짐
					var $empty = $inputs.filter(function() {
						return $j.trim($j(this).val()) == ""; // 빈칸 반환
					});
						
					alert("작성 중인 항목의 모든 칸을 입력해주세요.");
	                $empty.first().focus();
	                    
	                ok = false;
	                return false;
				}
			});
			
			return ok;
		}


		// =========== 저장/제출에서 전송할 데이터 생성 ===========
		// 기본정보, 학력, 경력, 자격증, 삭제 목록을 하나의 문자열로 생성
		function makeParam() {
            // 학력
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
            
            // 경력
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
            
            // 자격증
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
            
            // DB에 저장된 항목이었는데 작성자가 화면에서 삭제한 값들
            var deleteParam = [];
            for (var i = 0; i < deleteEduSeqList.length; i++) {
            	deleteParam.push("deleteEduSeqList=" + encodeURIComponent(deleteEduSeqList[i]));
            }
            for (var i = 0; i < deleteCareerSeqList.length; i++) {
            	deleteParam.push("deleteCareerSeqList=" + encodeURIComponent(deleteCareerSeqList[i]));
            }
            for (var i = 0; i < deleteCertSeqList.length; i++) {
            	deleteParam.push("deleteCertSeqList=" + encodeURIComponent(deleteCertSeqList[i]));
            }

			return $j("#recruitForm").serialize()
					+ "&" + eduParam.join("&")
					+ "&" + careerParam.join("&")
					+ "&" + certParam.join("&")
					+ "&" + deleteParam.join("&");
		}

		// =========== 저장 ===========
		$j("#btnSave").on("click", function() {
			if (!validateForm()) {
			    return;
			}

			$j.ajax({
				url : "${ctx}/save",
				dataType : "json",
				type : "POST",
				data : makeParam(),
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
						
						deleteEduSeqList = []; // 삭제 목록 비우기
						deleteCareerSeqList = [];
						deleteCertSeqList = [];
					} else {
						alert("저장에 실패했습니다.");
					}
				},
				error : function() {
					alert("저장 중 오류가 발생했습니다.");
				}
			});
		});

		// =========== <<화면에서 항목 추가/삭제>> ===========
		// 1. 일부 행만 체크 : 체크된 행 삭제
		// 2. 모든 행 체크 : 첫 행 하나만 남기고 삭제, 남은 행은 입력값만 비움
		// 3. 하나밖에 없는 행을 체크했을 경우에도, 2번처럼 빈 행이 되게
		// DB에 저장된 행(seq 있음)은 저장할 때 DB에서도 지우도록 deleteList에 기억해야 함
		function deleteRows(tableId, chkName, seqName, deleteList) {
			var checked = $j("#" + tableId + " input[name=" + chkName + "]:checked");
			var total = $j("#" + tableId + " input[name=" + chkName + "]").length;

			checked.each(function() {
				var seq = $j(this).closest("tr").find("[name=" + seqName + "]").val();
				if (seq) {
					deleteList.push(seq);
				}
			});

			if (checked.length == total) {
				var $keepRow = checked.first().closest("tr");
				checked.not(checked.first()).closest("tr").remove();

				// 남은 행 값 비우기
				$keepRow.find("input[type=text], input[type=hidden]").val("");
				$keepRow.find("input[type=checkbox]").prop("checked", false);
				$keepRow.find("select").prop("selectedIndex", 0);
			} else {
				checked.closest("tr").remove();
			}
		}

		// =========== 학력 ===========
		// 학력 입력 행 원본 (헤더 다음 첫 번째 행을 복사해둠)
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

		// 학력 삭제 : 체크된 행 화면에서 삭제
		$j("#btnEduDel").on("click", function() {
			var checked = $j("#eduTable input[name=eduChk]:checked");
			var total = $j("#eduTable input[name=eduChk]").length;
			if (checked.length == 0) {
				alert("삭제할 학력을 선택하세요.");
				return;
			}

			deleteRows("eduTable", "eduChk", "eduSeq", deleteEduSeqList);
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

			deleteRows("careerTable", "careerChk", "carSeq", deleteCareerSeqList);
		});
		
		// =========== 자격증 ===========
		// 자격증 입력 행 원본
		var certRowTemplate = $j("#certTable tr:eq(1)").clone();
		
		// 자격증 추가
		$j("#btnCertAdd").on("click", function() {
			var newRow = certRowTemplate.clone();
			newRow.find("input[type=text], input[type=hidden]").val("");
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

			deleteRows("certTable", "certChk", "certSeq", deleteCertSeqList);
		});
			
	});
</script>
</head>
<body>
	<h3 align="center">입사 지원서</h3>

	<form id="recruitForm" method="post">
	<%-- 지원서 PK --%>
	<input type="hidden" name="seq" id="seq" value="${resume.seq}">
	<table align="center" border="1" width="900">
		<tr>
			<td>
				<table align="center" border="1">
					<tr>
						<th>이름</th>
						<td><input type="text" name="name" value="${resume.name}" readonly=""></td>
						<th>생년월일</th>
						<td><input type="text" name="birth" class="ymd" value="${resume.birth}" placeholder="YYYY.MM.DD" required></td>
					</tr>
					<tr>
						<th>성별</th>
						<td>
							<select name="gender" data-value="${resume.gender}" required>
								<c:forEach var="g" items="${genders}">
									<option value="${g.key}">${g.value}</option>
								</c:forEach>
							</select>
						</td>
						<th>연락처</th>
						<td><input type="text" name="phone" value="${resume.phone}" readonly=""></td>
					</tr>
					<tr>
						<th>email</th>
						<td><input type="email" name="email" value="${resume.email}" required></td>
						<th>주소</th>
						<td><input type="text" name="addr" value="${resume.addr}" required></td>
					</tr>
					<tr>
						<th>희망근무지</th>
						<td>
							<select name="location" data-value="${resume.location}" required>
								<c:forEach var="r" items="${regions}">
									<option value="${r}">${r}</option>
								</c:forEach>
							</select>
						</td>
						<th>근무형태</th>
						<td>
							<select name="workType" data-value="${resume.workType}" required>
								<c:forEach var="w" items="${workTypes}">
									<option value="${w}">${w}</option>
								</c:forEach>
							</select>
						</td>
					</tr>
				</table>
				<!-- 제출 후 정보 요약 테이블 (제출된 지원서만 표시) -->
				<c:if test="${resume.submit == 'Y'}">
				<table align="center" border="1" width="95%" id="summaryTable">
					<tr>
						<th>학력사항</th>
						<th>경력사항</th>
						<th>희망연봉</th>
						<th>희망근무지/근무형태</th>
					</tr>	
					<tr>
						<td>${educationPeriod}</td>
						<td>${careerPeriod}</td>
						<td>${expectedSalary}</td>
						<td>${resume.location}전체<br>${resume.workType}</td>
					</tr>
				</table>
				</c:if>
				
				<br>*생년월일은 YYYY.MM.DD 형식으로 입력하세요. (예: 2020.03.15)

				<!-- 학력 -->
				<h3>학력</h3>
				<div align="right">
					<button type="button" id="btnEduAdd">추가</button>
					<button type="button" id="btnEduDel">삭제</button>
				</div>
				<br>
				<table align="center" border="1" width="95%" id="eduTable">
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
							<input type="text" name="eduStartPeriod" class="ym" value="${edu.startPeriod}" maxlength="7" placeholder="YYYY.MM" required><br>
							~<br>
							<input type="text" name="eduEndPeriod" class="ym" value="${edu.endPeriod}" maxlength="7" placeholder="YYYY.MM" required>
						</td>
						<td>
							<select name="division" data-value="${edu.division}" required>
								<c:forEach var="d" items="${eduDivisions}">
									<option value="${d}">${d}</option>
								</c:forEach>
							</select>
						</td>
						<td>
							<input type="text" name="schoolName" value="${edu.schoolName}" required><br>
							<select name="schoolLocation" data-value="${edu.location}" required>
								<c:forEach var="r" items="${regions}">
									<option value="${r}">${r}</option>
								</c:forEach>
							</select>
						</td>
						<td><input type="text" name="major" value="${edu.major}" required></td>
						<td>
							<input type="text" name="grade" class="grade" value="${edu.grade}" maxlength="4" placeholder="0.0" required>
						</td>
					</tr>
					</c:forEach>
				</table>
				*기간은 YYYY.MM 형식으로 입력하세요. (예: 2020.03)
				<br>*학점은 0.0 형식으로 입력하세요. (예: 4.0)

				<!-- 경력 -->
				<h3>경력 (필수 X)</h3>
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
							<input type="text" name="careerStartPeriod" class="ym" value="${career.startPeriod}" maxlength="7" placeholder="YYYY.MM"> ~<br>
							<input type="text" name="careerEndPeriod" class="ym" value="${career.endPeriod}" maxlength="7" placeholder="YYYY.MM">
						</td>
						<td><input type="text" name="compName" value="${career.compName}"></td>
						<td><input type="text" name="task" value="${career.task}" placeholder="부서/직급/직책"></td>
						<td><input type="text" name="careerLocation" value="${career.location}"></td>
					</tr>
					</c:forEach>
				</table>
				
				*기간은 YYYY.MM 형식으로 입력하세요. (예: 2020.03)
				<br>*부서/직급/직책은 '/'(슬래쉬)로 구분하여 입력하세요. (예: 개발팀/대리/1년차)

				<!-- 자격증 -->
				<h3>자격증 (필수 X)</h3>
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
						<td><input type="text" name="acquDate" class="ym" value="${cert.acquDate}" placeholder="YYYY.MM"></td>
						<td><input type="text" name="organizeName" value="${cert.organizeName}"></td>
					</tr>
					</c:forEach>
				</table>
				*기간은 YYYY.MM 형식으로 입력하세요. (예: 2020.03)
				<br><br>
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
