<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý sản phẩm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <%@ include file="/WEB-INF/views/_admin_nav.jsp" %>
    <div class="container">
        <div class="card">
            <div class="header-row">
                <h2 style="margin: 0;">Quản lý sản phẩm</h2>
                <a class="btn" href="${pageContext.request.contextPath}/admin/products?action=new">+ Thêm sản phẩm</a>
            </div>

            <c:if test="${not empty error}">
                <div class="alert-error"><c:out value="${error}"/></div>
            </c:if>

            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Danh mục</th>
                        <th>Tên sản phẩm</th>
                        <th>Hãng</th>
                        <th>Thông số</th>
                        <th>Giá bán</th>
                        <th>BH</th>
                        <th>Tồn kho</th>
                        <th>Hành động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty products}">
                            <tr><td colspan="9" class="muted">Chưa có sản phẩm nào.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="p" items="${products}">
                                <tr>
                                    <td>${p.productID}</td>
                                    <td><c:out value="${p.categoryName}"/></td>
                                    <td><strong><c:out value="${p.productName}"/></strong></td>
                                    <td><c:out value="${p.manufacturer}"/></td>
                                    <td class="muted"><c:out value="${p.parameters}"/></td>
                                    <td><fmt:formatNumber value="${p.price}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</td>
                                    <td>${p.warrantyPriod} th</td>
                                    <td>${p.stock}</td>
                                    <td style="white-space: nowrap;">
                                        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/admin/products?action=edit&id=${p.productID}">Sửa</a>
                                        <a class="btn btn-sm btn-danger" href="${pageContext.request.contextPath}/admin/products?action=delete&id=${p.productID}"
                                           onclick="return confirm('Xóa sản phẩm này?')">Xóa</a>
                                    </td>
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
