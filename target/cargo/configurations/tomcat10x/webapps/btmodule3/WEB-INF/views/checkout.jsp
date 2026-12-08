<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Thanh toán đơn hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <div class="container">
        <c:if test="${not empty error}">
            <div class="alert-error"><c:out value="${error}"/></div>
        </c:if>

        <div class="grid-2">
            <div class="card">
                <h2>Thông tin nhận hàng</h2>
                <form action="${pageContext.request.contextPath}/checkout" method="post">
                    <div class="form-group">
                        <label for="customerName">Họ tên người nhận *</label>
                        <input type="text" id="customerName" name="customerName" value="<c:out value='${customer.customerName}'/>" required>
                    </div>
                    <div class="form-group">
                        <label for="phoneNumber">Số điện thoại *</label>
                        <input type="text" id="phoneNumber" name="phoneNumber" value="<c:out value='${customer.phoneNumber}'/>" required>
                    </div>
                    <div class="form-group">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email" value="<c:out value='${customer.email}'/>">
                    </div>
                    <div class="form-group">
                        <label for="address">Địa chỉ giao hàng *</label>
                        <input type="text" id="address" name="address" value="<c:out value='${customer.address}'/>" required>
                    </div>
                    <button type="submit" class="btn btn-success" style="width: 100%;">Xác nhận đặt hàng</button>
                </form>
            </div>

            <div class="card">
                <h2>Tóm tắt đơn hàng</h2>
                <table>
                    <thead>
                        <tr>
                            <th>Sản phẩm</th>
                            <th>SL</th>
                            <th>Thành tiền</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${cartItems}">
                            <tr>
                                <td><c:out value="${item.product.productName}"/></td>
                                <td>${item.quantity}</td>
                                <td><fmt:formatNumber value="${item.subtotal}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
                <p style="text-align: right; font-size: 18px; margin-top: 16px;">
                    Tổng tiền: <span class="price"><fmt:formatNumber value="${cartTotal}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</span>
                </p>
                <p class="muted">Hệ thống sẽ tự động gán mã Serial từ kho cho đơn hàng của bạn để phục vụ tra cứu bảo hành.</p>
            </div>
        </div>
    </div>
</body>
</html>
