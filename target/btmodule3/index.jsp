<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>PC Store - Cửa hàng bán máy tính</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <div class="container">
        <div class="card">
            <h1>Hệ thống bán máy tính &amp; linh kiện (quanlybanmaytinh)</h1>
            <p class="muted">
                Quản lý danh mục, sản phẩm theo thông số &amp; bảo hành, nhập kho theo serial, đặt hàng trực tuyến và tiếp nhận bảo hành.
            </p>
            <div style="display: flex; gap: 10px; flex-wrap: wrap; margin-top: 16px;">
                <a class="btn" href="${pageContext.request.contextPath}/shop">Mua sắm ngay</a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/warranty-lookup">Tra cứu bảo hành</a>
                <c:choose>
                    <c:when test="${empty sessionScope.currentUser}">
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/register">Đăng ký khách hàng</a>
                    </c:when>
                    <c:when test="${sessionScope.currentUser.role == 'ADMIN'}">
                        <a class="btn btn-success" href="${pageContext.request.contextPath}/admin/dashboard">Vào trang quản trị</a>
                    </c:when>
                </c:choose>
            </div>
        </div>
    </div>
</body>
</html>
