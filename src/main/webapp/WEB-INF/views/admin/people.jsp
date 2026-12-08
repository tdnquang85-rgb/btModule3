<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Nhân viên &amp; Khách hàng</title>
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
                <h2>Thêm nhân viên</h2>
                <form action="${pageContext.request.contextPath}/admin/people" method="post">
                    <div class="form-group">
                        <label for="staffName">Họ tên nhân viên *</label>
                        <input type="text" id="staffName" name="staffName" required>
                    </div>
                    <div class="form-group">
                        <label for="position">Chức vụ</label>
                        <input type="text" id="position" name="position" placeholder="Bán hàng / Kỹ thuật">
                    </div>
                    <div class="form-group">
                        <label for="phoneNumber">Số điện thoại</label>
                        <input type="text" id="phoneNumber" name="phoneNumber">
                    </div>
                    <div class="form-group">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email">
                    </div>
                    <button type="submit" class="btn">Thêm nhân viên</button>
                </form>
            </div>

            <div class="card">
                <h2>Danh sách nhân viên</h2>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Tên</th>
                            <th>Chức vụ</th>
                            <th>SĐT / Email</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="st" items="${staffList}">
                            <tr>
                                <td>${st.staffID}</td>
                                <td><c:out value="${st.staffName}"/></td>
                                <td><c:out value="${st.position}"/></td>
                                <td class="muted"><c:out value="${st.phoneNumber}"/><br><c:out value="${st.email}"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <h2>Danh sách khách hàng</h2>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Họ tên</th>
                        <th>Số điện thoại</th>
                        <th>Email</th>
                        <th>Địa chỉ</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="cu" items="${customers}">
                        <tr>
                            <td>${cu.customerID}</td>
                            <td><c:out value="${cu.customerName}"/></td>
                            <td><c:out value="${cu.phoneNumber}"/></td>
                            <td><c:out value="${cu.email}"/></td>
                            <td><c:out value="${cu.address}"/></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
