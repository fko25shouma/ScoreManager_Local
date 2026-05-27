<%@ page contentType="text/html; charset=UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/header.jsp"/>
<jsp:include page="nav.jsp"/>

<body>

<div class="container mt-4">

    <h2 class="h3 mb-4 fw-normal bg-secondary bg-opacity-10 py-2 px-4">
        CSV一括登録
    </h2>

    <div class="card shadow-sm">
        <div class="card-body text-center py-5">

            <i class="bi bi-check-circle-fill text-success fs-1 mb-3"></i>

            <h4 class="fw-bold mb-3">CSV一括登録が完了しました</h4>

            <p class="text-muted mb-4">
                CSVファイルの内容は正常に登録されました。
            </p>

            <div class="d-grid gap-3 col-6 mx-auto mt-4">
                <a href="TestRegist.action" class="btn btn-primary btn-lg w-100">成績登録画面へ戻る</a>
                <a href="Menu.action" class="btn btn-secondary btn-lg w-100">メニューへ戻る</a>
            </div>

        </div>
    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>

<jsp:include page="/footer.jsp"/>
