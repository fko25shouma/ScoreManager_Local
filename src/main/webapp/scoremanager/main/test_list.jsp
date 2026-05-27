<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/header.jsp" />
<jsp:include page="nav.jsp"/>

<div class="container mt-4">
    <h2 class="h3 mb-4 fw-normal bg-secondary bg-opacity-10 py-2 px-4">成績参照</h2>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <%-- タブヘッダー領域（エラーの発生源に応じてactiveクラスを切り替える） --%>
    <ul class="nav nav-tabs mb-4" id="searchTab" role="tablist">
        <li class="nav-item" role="presentation">
            <button class="nav-link <c:if test='${(empty studentNo and empty errorCdStudent) or not empty errorCdSubject}'>active</c:if>' id="subject-tab" data-bs-toggle="tab" data-bs-target="#subject-panel" type="button" role="tab">科目別参照</button>
        </li>
        <li class="nav-item" role="presentation">
            <button class="nav-link <c:if test='${not empty studentNo or not empty errorCdStudent}'>active</c:if>" id="student-tab" data-bs-toggle="tab" data-bs-target="#student-panel" type="button" role="tab">学生別参照</button>
        </li>
    </ul>

    <%-- タブコンテンツ領域 --%>
    <div class="tab-content" id="searchTabContent">

        <%-- 1. 科目別参照パネル --%>
        <div class="tab-pane fade <c:if test='${(empty studentNo and empty errorCdStudent) or not empty errorCdSubject}'>show active</c:if>" id="subject-panel" role="tabpanel">
            <div class="card shadow-sm bg-white">
                <div class="card-body">
                    <form action="TestListSubjectExecute.action" method="post" class="row g-3 align-items-end">
                        <div class="col-md-3">
                            <label class="form-label fw-bold">入学年度</label>
                            <select name="entYear" class="form-select">
                                <option value="">選択してください</option>
                                <c:forEach var="year" items="${ent_year_set}">
                                    <option value="${year}" <c:if test="${year == entYear}">selected</c:if>>${year}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-bold">クラス</label>
                            <select name="classNum" class="form-select">
                                <option value="">選択してください</option>
                                <c:forEach var="cNum" items="${class_num_set}">
                                    <option value="${cNum}" <c:if test="${cNum == classNum}">selected</c:if>>${cNum}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold">科目</label>
                            <select name="subjectCd" class="form-select">
                                <option value="">選択してください</option>
                                <c:forEach var="sub" items="${subjects}">
                                    <option value="${sub.cd}" <c:if test="${sub.cd == subjectCd}">selected</c:if>>${sub.name}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-2">
                            <button type="submit" class="btn btn-primary w-100">検索</button>
                        </div>
                    </form>
                    
                    <%-- 科目別エラーメッセージの出力領域 --%>
                    <c:if test="${not empty errorCdSubject}">
                        <div class="text-warning mt-3">
                            <jsp:include page="/error.jsp">
                                <jsp:param name="message" value="${errorCdSubject}" />
                            </jsp:include>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>

        <%-- 2. 学生別参照パネル --%>
        <div class="tab-pane fade <c:if test='${not empty studentNo or not empty errorCdStudent}'>show active</c:if>" id="student-panel" role="tabpanel">
            <div class="card shadow-sm bg-white">
                <div class="card-body">
                    <form action="TestListStudentExecute.action" method="post">
                        
                        <div class="row g-3">
                            <div class="col-md-4">
                                <label class="form-label fw-bold">学生番号</label>
                                <div class="input-group">
                                    <input type="text" name="studentNo" value="${studentNo}" class="form-control" placeholder="学生番号を入力してください">
                                    <button type="submit" class="btn btn-primary px-4">検索</button>
                                </div>
                                
                                <%-- 学生別エラーメッセージの出力領域（ボタンが下にズレない構造） --%>
                                <c:if test="${not empty errorCdStudent}">
                                    <div class="text-warning mt-1">
                                        <jsp:include page="/error.jsp">
                                            <jsp:param name="message" value="${errorCdStudent}" />
                                        </jsp:include>
                                    </div>
                                </c:if>
                            </div>
                        </div>

                    </form>
                </div>
            </div>
        </div>

    </div>
</div>

<jsp:include page="/footer.jsp" />
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>