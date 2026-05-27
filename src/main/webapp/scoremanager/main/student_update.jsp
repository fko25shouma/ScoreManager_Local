<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>


<jsp:include page="/header.jsp"/>
<jsp:include page="nav.jsp"/>

<div class="container mt-4">

    <h2 class="h3 mb-4 fw-normal bg-secondary bg-opacity-10 py-2 px-4">
        学生情報変更
    </h2>

    <div class="card shadow-sm">
        <div class="card-body px-4 py-4">

            <form action="StudentUpdateExecute.action" method="post">

                <div class="mb-3">
                    <label class="form-label fw-bold">入学年度</label>
                    <%-- readonlyで入力不可に設定 --%>
                    <input type="text" name="ent_year" class="form-control bg-light" value="${ent_year}" readonly>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold">学生番号</label>
                    <input type="text" name="no" class="form-control bg-light" value="${no}" readonly>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold">氏名</label>
                    <%-- requiredで必須入力、maxlengthで文字数制限(30文字)を適用 --%>
                    <input type="text" name="name" class="form-control" value="${name}" maxlength="30" required placeholder="氏名を入力してください">
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold">クラス</label>
                    <select name="class_num" class="form-select">
                        <%-- 
                           【クラスリストのループ処理】
                           Actionクラスから受け取った全クラスのリスト（classList）を1つずつ取り出して「item」に格納。
                           現在選択しているクラス（class_num）と合致したときだけ「selected」を出力し、初期選択状態にする
                        --%>
                        <c:forEach var="item" items="${classList}">
                            <option value="${item}" ${item == class_num ? 'selected' : ''}>
                                ${item}
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-4 form-check">
                    <%-- 
                       【在学状態の判定】
                       Actionクラスから boolean型（true/false）で結果が届くため、EL式は ${is_attend} のみで判定。
                       trueの場合は「checked」が出力されてチェックが入った状態になり、送信時の値(value)は「1」となる。
                    --%>
                    <input type="checkbox" name="is_attend" class="form-check-input" id="is_attend" value="1" ${is_attend ? 'checked' : ''}>
                    <label class="form-check-label fw-bold" for="is_attend">在学中</label>
                </div>

                <div class="mt-4 d-grid gap-3 col-6 mx-auto">
                    <button type="submit" class="btn btn-primary btn-lg w-100">変更</button>
                    <a href="StudentList.action" class="btn btn-secondary btn-lg w-100">戻る</a>
                </div>

            </form>

        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<jsp:include page="/footer.jsp"/>