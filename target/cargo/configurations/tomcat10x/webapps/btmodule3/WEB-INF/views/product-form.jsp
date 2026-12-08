<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>${product == null ? 'Thêm' : 'Sửa'} sản phẩm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <%@ include file="/WEB-INF/views/_admin_nav.jsp" %>
    <div class="container">
        <div class="card card-narrow">
            <h2>${product == null ? 'Thêm sản phẩm mới' : 'Cập nhật sản phẩm'}</h2>

            <c:if test="${not empty error}">
                <div class="alert-error"><c:out value="${error}"/></div>
            </c:if>

            <form action="${pageContext.request.contextPath}/admin/products" method="post">
                <input type="hidden" name="productID" value="${product.productID}">

                <div class="form-group">
                    <label for="categoryID">Danh mục *</label>
                    <select id="categoryID" name="categoryID" required>
                        <c:forEach var="c" items="${categories}">
                            <option value="${c.categoryID}" ${product != null && product.categoryID == c.categoryID ? 'selected' : ''}>
                                <c:out value="${c.categoryName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="productName">Tên sản phẩm *</label>
                    <input type="text" id="productName" name="productName" value="<c:out value='${product.productName}'/>" required>
                </div>

                <div class="form-group">
                    <label for="manufacturer">Hãng sản xuất *</label>
                    <input type="text" id="manufacturer" name="manufacturer" value="<c:out value='${product.manufacturer}'/>" required>
                </div>

                <div class="form-group">
                    <label for="parameters">Thông số kỹ thuật</label>
                    <input type="text" id="parameters" name="parameters" value="<c:out value='${product.parameters}'/>" placeholder="VD: Core i5 / RAM 16GB / SSD 512GB">
                </div>

                <div class="form-group">
                    <label for="price">Giá bán (VNĐ) *</label>
                    <input type="number" id="price" step="1000" min="0" name="price" value="${product != null ? product.price : 0}" required>
                </div>

                <div class="form-group">
                    <label for="warrantyPriod">Thời gian bảo hành (tháng) *</label>
                    <input type="number" id="warrantyPriod" min="0" name="warrantyPriod" value="${product != null ? product.warrantyPriod : 12}" required>
                </div>

                <div style="display: flex; gap: 10px;">
                    <button type="submit" class="btn">Lưu</button>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/products">Hủy</a>
                </div>
            </form>
        </div>
    </div>
</body>
</html>
