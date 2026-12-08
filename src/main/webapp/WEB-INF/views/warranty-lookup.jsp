<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Tra cứu bảo hành theo Serial</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <div class="container">
        <div class="card">
            <h2>Tra cứu thông tin &amp; lịch sử bảo hành</h2>
            <form class="filter-bar" action="${pageContext.request.contextPath}/warranty-lookup" method="get">
                <input type="number" name="serialId" value="<c:out value='${param.serialId}'/>" placeholder="Nhập mã Serial (ví dụ: 1)" required>
                <button type="submit" class="btn btn-sm">Tra cứu</button>
            </form>

            <c:if test="${not empty error}">
                <div class="alert-error"><c:out value="${error}"/></div>
            </c:if>

            <c:if test="${serial != null}">
                <h3>Thông tin máy (Serial #${serial.serialID})</h3>
                <table style="max-width: 600px; margin-bottom: 20px;">
                    <tr><th style="width: 180px;">Sản phẩm</th><td><c:out value="${serial.productName}"/></td></tr>
                    <tr><th>Hãng</th><td><c:out value="${serial.manufacturer}"/></td></tr>
                    <tr><th>Thời hạn bảo hành</th><td>${serial.warrantyPriod} tháng</td></tr>
                    <tr><th>Phiếu nhập kho</th><td>GRN #${serial.grnID}</td></tr>
                    <tr><th>Trạng thái Serial</th><td><span class="badge">${serial.productStatus}</span></td></tr>
                </table>

                <h3>Lịch sử bảo hành</h3>
                <c:choose>
                    <c:when test="${empty warranties}">
                        <p class="muted">Serial này chưa có lượt tiếp nhận bảo hành nào.</p>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th>Mã BH</th>
                                    <th>Ngày tiếp nhận</th>
                                    <th>Nhân viên xử lý</th>
                                    <th>Mô tả lỗi</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="w" items="${warranties}">
                                    <tr>
                                        <td>#${w.warrantyID}</td>
                                        <td>${w.recievingDate}</td>
                                        <td><c:out value="${w.staffName}"/></td>
                                        <td><c:out value="${w.warrantyDescription}"/></td>
                                        <td><span class="badge">${w.warrantyStatus}</span></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </c:if>
        </div>
    </div>
</body>
</html>
