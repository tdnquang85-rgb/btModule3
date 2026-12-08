<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản trị - Tổng quan</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <%@ include file="/WEB-INF/views/_admin_nav.jsp" %>
    <div class="container">
        <c:if test="${not empty error}">
            <div class="alert-error"><c:out value="${error}"/></div>
        </c:if>

        <div class="stat-grid">
            <div class="stat-card">
                <div class="stat-label">Doanh thu (không tính đơn hủy)</div>
                <div class="stat-value"><fmt:formatNumber value="${stats.revenue}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Tổng đơn hàng</div>
                <div class="stat-value">${stats.totalOrders}</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Mẫu sản phẩm</div>
                <div class="stat-value">${stats.totalProducts}</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Máy sẵn kho (Serial còn hàng)</div>
                <div class="stat-value">${stats.availableSerials}</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Phiếu bảo hành đang xử lý</div>
                <div class="stat-value">${stats.activeWarranties}</div>
            </div>
        </div>

        <div class="card">
            <div class="header-row">
                <h2 style="margin: 0;">Đơn hàng gần đây</h2>
                <a class="btn btn-sm" href="${pageContext.request.contextPath}/admin/orders">Quản lý tất cả đơn hàng</a>
            </div>
            <table>
                <thead>
                    <tr>
                        <th>Mã đơn</th>
                        <th>Khách hàng</th>
                        <th>Ngày đặt</th>
                        <th>Tổng tiền</th>
                        <th>Trạng thái</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty orders}">
                            <tr><td colspan="5" class="muted">Chưa có đơn hàng nào.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="o" items="${orders}" end="9">
                                <tr>
                                    <td>#${o.orderID}</td>
                                    <td><c:out value="${o.customerName}"/></td>
                                    <td>${o.orderDate}</td>
                                    <td><fmt:formatNumber value="${o.sum}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</td>
                                    <td><span class="badge">${o.orderStatus}</span></td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
