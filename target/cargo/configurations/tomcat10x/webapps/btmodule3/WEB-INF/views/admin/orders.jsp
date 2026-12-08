<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý đơn hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <%@ include file="/WEB-INF/views/_admin_nav.jsp" %>
    <div class="container">
        <div class="card">
            <h2>Quản lý đơn hàng</h2>
            <c:if test="${not empty error}">
                <div class="alert-error"><c:out value="${error}"/></div>
            </c:if>

            <c:choose>
                <c:when test="${empty orders}">
                    <p class="muted">Chưa có đơn hàng nào.</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Mã đơn</th>
                                <th>Khách hàng</th>
                                <th>Ngày đặt</th>
                                <th>Sản phẩm &amp; Serial</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="o" items="${orders}">
                                <tr>
                                    <td><strong>#${o.orderID}</strong></td>
                                    <td>
                                        <c:out value="${o.customerName}"/><br>
                                        <span class="muted"><c:out value="${o.customerPhone}"/> - <c:out value="${o.customerAddress}"/></span>
                                    </td>
                                    <td>${o.orderDate}</td>
                                    <td>
                                        <c:forEach var="it" items="${o.items}">
                                            <div><c:out value="${it.productName}"/> &times; ${it.quantity}</div>
                                        </c:forEach>
                                        <div class="muted">
                                            Serial:
                                            <c:forEach var="sid" items="${o.serialIds}">#${sid} </c:forEach>
                                        </div>
                                    </td>
                                    <td><strong><fmt:formatNumber value="${o.sum}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</strong></td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/admin/orders" method="post" style="display: flex; gap: 6px; align-items: center;">
                                            <input type="hidden" name="orderID" value="${o.orderID}">
                                            <select name="orderStatus" style="padding: 5px; border: 1px solid #d1d5db; border-radius: 4px;">
                                                <option value="Chờ xử lý" ${o.orderStatus == 'Chờ xử lý' ? 'selected' : ''}>Chờ xử lý</option>
                                                <option value="Đang giao" ${o.orderStatus == 'Đang giao' ? 'selected' : ''}>Đang giao</option>
                                                <option value="Hoàn thành" ${o.orderStatus == 'Hoàn thành' ? 'selected' : ''}>Hoàn thành</option>
                                                <option value="Đã hủy" ${o.orderStatus == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
                                            </select>
                                            <button type="submit" class="btn btn-sm">Lưu</button>
                                        </form>
                                    </td>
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
