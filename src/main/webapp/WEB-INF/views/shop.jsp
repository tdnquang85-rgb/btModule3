<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Cửa hàng máy tính - Sản phẩm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <div class="container">
        <div class="card">
            <div class="header-row">
                <h2 style="margin: 0;">Danh sách máy tính &amp; linh kiện</h2>
                <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/cart">Xem giỏ hàng</a>
            </div>

            <form class="filter-bar" action="${pageContext.request.contextPath}/shop" method="get">
                <select name="categoryId">
                    <option value="">-- Tất cả danh mục --</option>
                    <c:forEach var="c" items="${categories}">
                        <option value="${c.categoryID}" ${selectedCategoryId == c.categoryID ? 'selected' : ''}>
                            <c:out value="${c.categoryName}"/>
                        </option>
                    </c:forEach>
                </select>
                <input type="text" name="q" value="<c:out value='${keyword}'/>" placeholder="Tìm theo tên, hãng, cấu hình...">
                <button type="submit" class="btn btn-sm">Lọc / Tìm</button>
                <a href="${pageContext.request.contextPath}/shop" class="btn btn-sm btn-secondary">Đặt lại</a>
            </form>

            <c:if test="${not empty error}">
                <div class="alert-error"><c:out value="${error}"/></div>
            </c:if>

            <c:choose>
                <c:when test="${empty products}">
                    <p class="muted">Không tìm thấy sản phẩm phù hợp.</p>
                </c:when>
                <c:otherwise>
                    <div class="product-grid">
                        <c:forEach var="p" items="${products}">
                            <div class="product-card">
                                <div>
                                    <span class="badge"><c:out value="${p.categoryName}"/></span>
                                    <h3 style="margin: 8px 0 4px;">
                                        <a href="${pageContext.request.contextPath}/product?id=${p.productID}" style="color: inherit; text-decoration: none;">
                                            <c:out value="${p.productName}"/>
                                        </a>
                                    </h3>
                                    <div class="muted">Hãng: <c:out value="${p.manufacturer}"/> | BH: ${p.warrantyPriod} tháng</div>
                                    <p class="muted" style="margin: 8px 0;"><c:out value="${p.parameters}"/></p>
                                </div>
                                <div>
                                    <div class="price"><fmt:formatNumber value="${p.price}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</div>
                                    <div class="muted" style="margin: 4px 0 10px;">
                                        <c:choose>
                                            <c:when test="${p.stock > 0}">Còn ${p.stock} máy</c:when>
                                            <c:otherwise><span style="color: #dc2626;">Hết hàng</span></c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div style="display: flex; gap: 8px;">
                                        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/product?id=${p.productID}">Chi tiết</a>
                                        <c:if test="${p.stock > 0}">
                                            <form action="${pageContext.request.contextPath}/cart" method="post" style="margin: 0;">
                                                <input type="hidden" name="action" value="add">
                                                <input type="hidden" name="productId" value="${p.productID}">
                                                <input type="hidden" name="quantity" value="1">
                                                <button type="submit" class="btn btn-sm">Thêm vào giỏ</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>
