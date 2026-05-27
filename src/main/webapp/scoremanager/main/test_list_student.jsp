<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- 共通ヘッダーとナビゲーションバーを読み込む --%>
<jsp:include page="/header.jsp" />
<jsp:include page="nav.jsp"/>

<div class="container mt-4">
    <h2 class="h3 mb-4 fw-normal bg-secondary bg-opacity-10 py-2 px-4">学生別成績一覧</h2>

    <%-- システムエラーなどの深刻な例外が発生した場合のみ最上部に表示する --%>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <%-- 学生番号の入力フォームエリアを配置する --%>
    <div class="card shadow-sm mb-4">
        <div class="card-body">
            <form action="TestListStudentExecute.action" method="post" class="row g-3">
                
                <%-- 横幅を最適に制御するグリッド列を定義する --%>
                <div class="col-md-6">
                    <label class="form-label fw-bold">学生番号</label>
                    
                    <%-- 入力欄とボタンを一つのグループにまとめることで、高さのズレを構造的に防ぐ --%>
                    <div class="input-group">
                        <input type="text" name="studentNo" value="${studentNo}" class="form-control" placeholder="学生番号を入力してください">
                        <button type="submit" class="btn btn-primary px-4">検索</button>
                    </div>
                    
                    <%-- サーバーからエラーメッセージが渡ってきた場合に入力欄の真下へ出力する --%>
                    <%-- ボタンは上のグループ内に固定されているため、このメッセージが出現しても絶対に位置がズレない --%>
                    <c:if test="${not empty errorCd}">
                        <div class="text-warning mt-1">
                            <jsp:include page="/error.jsp">
                                <jsp:param name="message" value="${errorCd}" />
                            </jsp:include>
                        </div>
                    </c:if>
                </div>
                
            </form>
        </div>
    </div>

    <%-- 検索に成功して学生情報が存在する場合に氏名を表示する --%>
    <c:if test="${not empty student}">
        <div class="mb-3 border-bottom pb-2">
            <span class="fw-bold">氏名：</span>${student.name} (${student.no})
        </div>
    </c:if>

    <%-- 成績リストのデータ有無に応じて表示内容を切り替える --%>
    <c:choose>
        <%-- 検索実行後であり、エラーもなく、リストも空の場合はデータなしの警告を出す --%>
        <c:when test="${empty list && empty errorCd && not empty studentNo}">
            <div class="alert alert-warning">成績情報が存在しません</div>
        </c:when>
        
        <%-- 成績データが存在する場合はテーブル形式で一覧を出力する --%>
        <c:when test="${not empty list}">
            <div class="card shadow-sm">
                <div class="card-body p-0">
                    <form action="TestCsvExport.action" method="post" class="text-end p-3 mb-0">
                        <input type="hidden" name="student_no" value="${student.no}">
                        <button type="submit" class="btn btn-outline-primary">CSV出力</button>
                    </form>
                    
                    <table class="table table-hover mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>科目名</th>
                                <th>回数</th>
                                <th>点数</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="row" items="${list}">
                                <tr>
                                    <td>${row.subjectName}</td>
                                    <td>${row.num}回</td>
                                    <td>${row.point}点</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </c:when>
    </c:choose>

    <%-- 複数回受験した科目の平均点データが存在する場合に集計用カードを表示する --%>
    <c:if test="${not empty avg_map}">
        <div class="card mt-4 shadow-sm border-primary border-opacity-25">
            <div class="card-header bg-primary bg-opacity-10 fw-bold text-primary">
                科目別 平均点（複数回受験した科目のみ）
            </div>
            <div class="card-body p-0">
                <table class="table table-hover mb-0 w-50">
                    <thead class="table-light">
                        <tr>
                            <th>科目名</th>
                            <th>平均点</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="entry" items="${avg_map}">
                            <tr>
                                <td class="align-middle">${entry.key}</td>
                                <td class="text-primary fw-bold align-middle">${entry.value} 点</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </c:if>

    <div class="mt-4 text-end">
        <a href="TestList.action" class="btn btn-secondary px-4">戻る</a>
    </div>
</div>

<%-- 共通フッターを読み込む --%>
<jsp:include page="/footer.jsp" />