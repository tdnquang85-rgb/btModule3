<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${product.productName}"/> - Chi tiết sản phẩm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <div class="container">
        <div class="card">
            <p><a href="${pageContext.request.contextPath}/shop">&larr; Quay lại cửa hàng</a></p>
            <span class="badge"><c:out value="${product.categoryName}"/></span>
            <h1 style="margin: 8px 0;"><c:out value="${product.productName}"/></h1>
            <div class="price" style="font-size: 22px; margin-bottom: 14px;">
                <fmt:formatNumber value="${product.price}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ
            </div>

            <table style="max-width: 600px; margin-bottom: 18px;">
                <tr>
                    <th style="width: 180px;">Hãng sản xuất</th>
                    <td><c:out value="${product.manufacturer}"/></td>
                </tr>
                <tr>
                    <th>Thông số kỹ thuật</th>
                    <td><c:out value="${product.parameters}"/></td>
                </tr>
                <tr>
                    <th>Bảo hành chính hãng</th>
                    <td>${product.warrantyPriod} tháng (theo từng Serial)</td>
                </tr>
                <tr>
                    <th>Tồn kho hiện tại</th>
                    <td>
                        <c:choose>
                            <c:when test="${product.stock > 0}">
                                <span class="badge badge-ok">Còn ${product.stock} máy</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge badge-err">Hết hàng</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </table>

            <c:if test="${product.stock > 0}">
                <form action="${pageContext.request.contextPath}/cart" method="post" style="display: flex; gap: 10px; align-items: center;">
                    <input type="hidden" name="action" value="add">
                    <input type="hidden" name="productId" value="${product.productID}">
                    <label for="qty">Số lượng:</label>
                    <input id="qty" type="number" name="quantity" value="1" min="1" max="${product.stock}"
                           style="width: 80px; padding: 8px; border: 1px solid #d1d5db; border-radius: 6px;">
                    <button type="submit" class="btn">Thêm vào giỏ hàng</button>
                </form>
            </c:if>
        </div>
    </div>
</body>
</html>
