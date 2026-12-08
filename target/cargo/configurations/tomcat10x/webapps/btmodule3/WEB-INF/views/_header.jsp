<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<nav class="navbar">
    <div>
        <a class="brand" href="${pageContext.request.contextPath}/">PC Store</a>
        <a href="${pageContext.request.contextPath}/shop">Cửa hàng</a>
        <a href="${pageContext.request.contextPath}/warranty-lookup">Tra cứu bảo hành</a>
        <a href="${pageContext.request.contextPath}/cart">
            Giỏ hàng<c:if test="${not empty sessionScope.cart}"> (${sessionScope.cart.size()})</c:if>
        </a>
        <c:if test="${sessionScope.currentUser != null && sessionScope.currentUser.role == 'CUSTOMER'}">
            <a href="${pageContext.request.contextPath}/my-orders">Đơn hàng của tôi</a>
        </c:if>
        <c:if test="${sessionScope.currentUser != null && sessionScope.currentUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/admin/dashboard">Quản trị</a>
        </c:if>
    </div>
    <div>
        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <span>Xin chào, <strong><c:out value="${sessionScope.currentUser.fullName}"/></strong> (${sessionScope.currentUser.role})</span>
                <a href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                <a href="${pageContext.request.contextPath}/register">Đăng ký</a>
            </c:otherwise>
        </c:choose>
    </div>
</nav>
