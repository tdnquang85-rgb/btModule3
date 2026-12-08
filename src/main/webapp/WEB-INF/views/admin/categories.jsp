<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý danh mục</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <%@ include file="/WEB-INF/views/_admin_nav.jsp" %>
    <div class="container">
        <c:if test="${not empty error}">
            <div class="alert-error"><c:out value="${error}"/></div>
        </c:if>

        <div class="grid-2">
            <div class="card">
                <h2>${editCategory == null ? 'Thêm danh mục' : 'Cập nhật danh mục'}</h2>
                <form action="${pageContext.request.contextPath}/admin/categories" method="post">
                    <input type="hidden" name="categoryID" value="${editCategory.categoryID}">
                    <div class="form-group">
                        <label for="categoryName">Tên danh mục *</label>
                        <input type="text" id="categoryName" name="categoryName" value="<c:out value='${editCategory.categoryName}'/>" required>
                    </div>
                    <div class="form-group">
                        <label for="discription">Mô tả</label>
                        <textarea id="discription" name="discription" rows="3"><c:out value="${editCategory.discription}"/></textarea>
                    </div>
                    <button type="submit" class="btn">Lưu danh mục</button>
                    <c:if test="${editCategory != null}">
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/categories">Hủy</a>
                    </c:if>
                </form>
            </div>

            <div class="card">
                <h2>Danh sách danh mục</h2>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Tên danh mục</th>
                            <th>Mô tả</th>
                            <th>Hành động</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="c" items="${categories}">
                            <tr>
                                <td>${c.categoryID}</td>
                                <td><c:out value="${c.categoryName}"/></td>
                                <td class="muted"><c:out value="${c.discription}"/></td>
                                <td>
                                    <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/admin/categories?action=edit&id=${c.categoryID}">Sửa</a>
                                    <a class="btn btn-sm btn-danger" href="${pageContext.request.contextPath}/admin/categories?action=delete&id=${c.categoryID}"
                                       onclick="return confirm('Xóa danh mục này?')">Xóa</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</body>
</html>
