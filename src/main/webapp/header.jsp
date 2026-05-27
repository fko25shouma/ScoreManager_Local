<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">

<link href="https://fonts.googleapis.com/css2?family=Rounded+Mplus+1c:wght@400;500;700;900&display=swap" rel="stylesheet">

<style>
    /* カードにマウスを乗せた際のアニメーション効果です */
    .card-hover {
        transition: transform 0.2s ease, box-shadow 0.2s ease;
        cursor: pointer;
    }
    .card-hover:hover {
        transform: translateY(-5px);
        box-shadow: 0 6px 18px rgba(0,0,0,0.15);
    }
    .card-hover i {
        transition: 0.2s;
    }
    .card-hover:hover i {
        transform: scale(1.15);
    }

    /* システム全体のデフォルトフォントと太字を設定します */
    body {
        font-family: "Rounded Mplus 1c", "Hiragino Maru Gothic ProN", "Yu Gothic", sans-serif;
        font-weight: 700;
        background: linear-gradient(135deg, #fafafa 0%, #f2f2f2 40%, #e6e6e6 100%);
        min-height: 100vh;
    }

    /* セクションタイトルのグラデーションと文字の白縁取り効果です */
    .section-title {
        background: linear-gradient(135deg, #bbdefb, #e3f2fd);
        color: #000000;
        padding: 12px 20px;
        border-radius: 8px;
        font-weight: 700;
        margin-bottom: 25px;
        -webkit-text-stroke: 1px #ffffff;
        text-stroke: 1px #ffffff;
    }
</style>