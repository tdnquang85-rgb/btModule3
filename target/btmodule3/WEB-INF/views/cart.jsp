<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Giỏ hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <div class="container">
        <div class="card">
            <div class="header-row">
                <h2 style="margin: 0;">Giỏ hàng của bạn</h2>
                <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/shop">Tiếp tục mua sắm</a>
            </div>

            <c:if test="${not empty sessionScope.cartMessage}">
                <div class="alert-error"><c:out value="${sessionScope.cartMessage}"/></div>
                <c:remove var="cartMessage" scope="session"/>
            </c:if>

            <c:choose>
                <c:when test="${empty cartItems}">
                    <p class="muted">Giỏ hàng đang trống.</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Sản phẩm</th>
                                <th>Đơn giá</th>
                                <th>Số lượng</th>
                                <th>Thành tiền</th>
                                <th>Xóa</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${cartItems}">
                                <tr>
                                    <td>
                                        <strong><c:out value="${item.product.productName}"/></strong><br>
                                        <span class="muted"><c:out value="${item.product.manufacturer}"/> | Còn: ${item.product.stock}</span>
                                    </td>
                                    <td><fmt:formatNumber value="${item.product.price}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/cart" method="post" style="display: flex; gap: 6px; align-items: center;">
                                            <input type="hidden" name="action" value="update">
                                            <input type="hidden" name="productId" value="${item.product.productID}">
                                            <input type="number" name="quantity" value="${item.quantity}" min="1" max="${item.product.stock}"
                                                   style="width: 68px; padding: 5px; border: 1px solid #d1d5db; border-radius: 4px;">
                                            <button type="submit" class="btn btn-sm btn-secondary">Cập nhật</button>
                                        </form>
                                    </td>
                                    <td><strong><fmt:formatNumber value="${item.subtotal}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</strong></td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/cart" method="post">
                                            <input type="hidden" name="action" value="remove">
                                            <input type="hidden" name="productId" value="${item.product.productID}">
                                            <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>

                    <div class="header-row" style="margin-top: 18px; margin-bottom: 0;">
                        <div>
                            <form action="${pageContext.request.contextPath}/cart" method="post">
                                <input type="hidden" name="action" value="clear">
                                <button type="submit" class="btn btn-sm btn-secondary">Xóa toàn bộ giỏ</button>
                            </form>
                        </div>
                        <div style="text-align: right;">
                            <div style="font-size: 18px; margin-bottom: 8px;">
                                Tổng cộng: <span class="price"><fmt:formatNumber value="${cartTotal}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</span>
                            </div>
                            <a class="btn btn-success" href="${pageContext.request.contextPath}/checkout">Tiến hành đặt hàng</a>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>
