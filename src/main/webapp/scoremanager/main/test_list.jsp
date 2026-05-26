<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- 共通ヘッダーとナビゲーションバーを読み込む --%>
<jsp:include page="/header.jsp" />
<jsp:include page="nav.jsp"/>

<div class="container mt-4">
    <h2 class="h3 mb-4 fw-normal bg-secondary bg-opacity-10 py-2 px-4">成績参照</h2>

    <%-- システムエラーなどの深刻な例外が発生した場合のみ最上部に表示する --%>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <%-- 科目別参照と学生別参照を切り替えるためのタブ表示領域を配置する --%>
    <ul class="nav nav-tabs mb-4" id="searchTab" role="tablist">
        <li class="nav-item" role="presentation">
            <button class="nav-link <c:if test='${empty studentNo and empty errorCd}'>active</c:if>" id="subject-tab" data-bs-toggle="tab" data-bs-target="#subject-panel" type="button" role="tab">科目別参照</button>
        </li>
        <li class="nav-item" role="presentation">
            <button class="nav-link <c:if test='${not empty studentNo or not empty errorCd}'>active</c:if>" id="student-tab" data-bs-toggle="tab" data-bs-target="#student-panel" type="button" role="tab">学生別参照</button>
        </li>
    </ul>

    <%-- タブの切り替えに連動する入力パネルのコンテンツ領域を配置する --%>
    <div class="tab-content" id="searchTabContent">

        <%-- 1. 科目別参照の入力フォームパネルを配置する --%>
        <div class="tab-pane fade <c:if test='${empty studentNo and empty errorCd}'>show active</c:if>" id="subject-panel" role="tabpanel">
            <div class="card shadow-sm bg-white">
                <div class="card-body">
                    <form action="TestListSubjectExecute.action" method="post" class="row g-3 align-items-end">
                        <div class="col-md-3">
                            <label class="form-label fw-bold">入学年度</label>
                            <select name="entYear" class="form-select">
                                <option value="">選択してください</option>
                                <c:forEach var="year" items="${ent_year_set}">
                                    <option value="${year}">${year}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-bold">クラス</label>
                            <select name="classNum" class="form-select">
                                <option value="">選択してください</option>
                                <c:forEach var="cNum" items="${class_num_set}">
                                    <option value="${cNum}">${cNum}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold">科目</label>
                            <select name="subjectCd" class="form-select">
                                <option value="">選択してください</option>
                                <c:forEach var="sub" items="${subjects}">
                                    <option value="${sub.cd}">${sub.name}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-2">
                            <button type="submit" class="btn btn-primary w-100">検索</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <%-- 2. 学生別参照の入力フォームパネルを配置する --%>
        <div class="tab-pane fade <c:if test='${not empty studentNo or not empty errorCd}'>show active</c:if>" id="student-panel" role="tabpanel">
            <div class="card shadow-sm bg-white">
                <div class="card-body">
                    <form action="TestListStudentExecute.action" method="post">
                        <%-- 横並びのバランスを保ちエラー時にもボタンの位置に影響を及ぼさないグリッドを定義する --%>
                        <div class="row g-3">
                            
                            <%-- 学生番号入力フィールドの枠を配置する --%>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">学生番号</label>
                                <input type="text" name="studentNo" value="${studentNo}" class="form-control" placeholder="学生番号を入力してください">
                                
                                <%-- subject_create.jspと完全に同一のシンプルな条件分岐構造を適用する --%>
                                <c:if test="${not empty errorCd}">
                                    <div class="text-warning mt-1">
                                        <jsp:include page="/error.jsp">
                                            <jsp:param name="message" value="${errorCd}" />
                                        </jsp:include>
                                    </div>
                                </c:if>
                            </div>
                            
                            <%-- 検索ボタンの列領域を配置する。入力ボックスの高さと下端を揃えエラーメッセージの影響を受けないようにする --%>
                            <div class="col-md-2 d-flex align-items-start" style="padding-top: 32px;">
                                <button type="submit" class="btn btn-primary px-4 w-100">検索</button>
                            </div>
                            
                        </div>
                    </form>
                </div>
            </div>
        </div>

    </div>
</div>

<%-- 共通フッターと最新のBootstrap JavaScriptスクリプトを読み込む --%>
<jsp:include page="/footer.jsp" />
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>