<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý bảo hành</title>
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
                <h2>Tiếp nhận bảo hành mới</h2>
                <form action="${pageContext.request.contextPath}/admin/warranties" method="post">
                    <div class="form-group">
                        <label for="serialID">Mã Serial cần bảo hành *</label>
                        <input type="number" id="serialID" name="serialID" required placeholder="Nhập Serial ID (VD: 1)">
                    </div>
                    <c:if test="${not empty soldSerials}">
                        <p class="muted" style="margin-top: -6px;">
                            Serial đã bán:
                            <c:forEach var="ss" items="${soldSerials}" end="9">
                                <code>#${ss.serialID}</code>
                            </c:forEach>
                        </p>
                    </c:if>
                    <div class="form-group">
                        <label for="warrantyDescription">Mô tả lỗi / tình trạng *</label>
                        <textarea id="warrantyDescription" name="warrantyDescription" rows="3" required></textarea>
                    </div>
                    <c:if test="${sessionScope.currentUser.staffID == null}">
                        <div class="form-group">
                            <label for="staffID">Nhân viên tiếp nhận</label>
                            <select id="staffID" name="staffID" required>
                                <c:forEach var="st" items="${staffList}">
                                    <option value="${st.staffID}"><c:out value="${st.staffName}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </c:if>
                    <button type="submit" class="btn">Tạo phiếu bảo hành</button>
                </form>
            </div>

            <div class="card">
                <h2>Danh sách phiếu bảo hành</h2>
                <c:choose>
                    <c:when test="${empty warranties}">
                        <p class="muted">Chưa có phiếu bảo hành nào.</p>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th>Mã BH</th>
                                    <th>Serial / Máy</th>
                                    <th>Ngày nhận</th>
                                    <th>Mô tả lỗi</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="w" items="${warranties}">
                                    <tr>
                                        <td>#${w.warrantyID}</td>
                                        <td>
                                            <strong>Serial #${w.serialID}</strong><br>
                                            <span class="muted"><c:out value="${w.productName}"/></span>
                                        </td>
                                        <td>${w.recievingDate}</td>
                                        <td><c:out value="${w.warrantyDescription}"/></td>
                                        <td>
                                            <form action="${pageContext.request.contextPath}/admin/warranties" method="post" style="display: flex; gap: 6px; align-items: center;">
                                                <input type="hidden" name="action" value="updateStatus">
                                                <input type="hidden" name="warrantyID" value="${w.warrantyID}">
                                                <select name="warrantyStatus" style="padding: 5px; border: 1px solid #d1d5db; border-radius: 4px;">
                                                    <option value="Tiếp nhận" ${w.warrantyStatus == 'Tiếp nhận' ? 'selected' : ''}>Tiếp nhận</option>
                                                    <option value="Đang sửa" ${w.warrantyStatus == 'Đang sửa' ? 'selected' : ''}>Đang sửa</option>
                                                    <option value="Hoàn tất" ${w.warrantyStatus == 'Hoàn tất' ? 'selected' : ''}>Hoàn tất</option>
                                                </select>
                                                <button type="submit" class="btn btn-sm">Lưu</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</body>
</html>
