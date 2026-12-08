<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đơn hàng của tôi</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <div class="container">
        <div class="card">
            <h2>Đơn hàng của tôi</h2>

            <c:if test="${not empty param.ordered}">
                <div class="alert-success">Đặt hàng thành công! Mã đơn hàng của bạn là <strong>#${param.ordered}</strong>.</div>
            </c:if>
            <c:if test="${not empty info}">
                <div class="alert-error"><c:out value="${info}"/></div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="alert-error"><c:out value="${error}"/></div>
            </c:if>

            <c:choose>
                <c:when test="${empty orders}">
                    <p class="muted">Bạn chưa có đơn hàng nào.</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Mã đơn</th>
                                <th>Ngày đặt</th>
                                <th>Sản phẩm</th>
                                <th>Mã Serial</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="o" items="${orders}">
                                <tr>
                                    <td><strong>#${o.orderID}</strong></td>
                                    <td>${o.orderDate}</td>
                                    <td>
                                        <c:forEach var="it" items="${o.items}">
                                            <div><c:out value="${it.productName}"/> &times; ${it.quantity} (BH ${it.warrantyPriod}th)</div>
                                        </c:forEach>
                                    </td>
                                    <td>
                                        <c:forEach var="sid" items="${o.serialIds}">
                                            <a class="badge" href="${pageContext.request.contextPath}/warranty-lookup?serialId=${sid}">#${sid}</a>
                                        </c:forEach>
                                    </td>
                                    <td><strong><fmt:formatNumber value="${o.sum}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</strong></td>
                                    <td><span class="badge">${o.orderStatus}</span></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>
