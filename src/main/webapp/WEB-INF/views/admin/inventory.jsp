<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý nhập kho &amp; Serial</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <%@ include file="/WEB-INF/views/_header.jsp" %>
    <%@ include file="/WEB-INF/views/_admin_nav.jsp" %>
    <div class="container">
        <c:if test="${not empty error}">
            <div class="alert-error"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${param.msg == 'imported'}">
            <div class="alert-success">Đã tạo phiếu nhập hàng và sinh mã Serial tồn kho thành công!</div>
        </c:if>
        <c:if test="${param.msg == 'supplier_added'}">
            <div class="alert-success">Đã thêm nhà cung cấp mới!</div>
        </c:if>

        <div class="grid-2">
            <div class="card">
                <h2>Tạo phiếu nhập hàng (GRN)</h2>
                <form action="${pageContext.request.contextPath}/admin/inventory" method="post">
                    <input type="hidden" name="action" value="import">
                    <div class="form-group">
                        <label for="supplierID">Nhà cung cấp</label>
                        <select id="supplierID" name="supplierID" required>
                            <c:forEach var="s" items="${suppliers}">
                                <option value="${s.supplierID}"><c:out value="${s.supplierName}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="productID">Sản phẩm nhập</label>
                        <select id="productID" name="productID" required>
                            <c:forEach var="p" items="${products}">
                                <option value="${p.productID}"><c:out value="${p.productName}"/> (Tồn: ${p.stock})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="quantity">Số lượng nhập (tự sinh Serial)</label>
                        <input type="number" id="quantity" name="quantity" min="1" max="500" value="5" required>
                    </div>
                    <div class="form-group">
                        <label for="inputPrice">Đơn giá nhập (VNĐ)</label>
                        <input type="number" id="inputPrice" name="inputPrice" min="0" step="1000" value="10000000" required>
                    </div>
                    <c:if test="${sessionScope.currentUser.staffID == null}">
                        <div class="form-group">
                            <label for="staffID">Nhân viên nhập</label>
                            <select id="staffID" name="staffID" required>
                                <c:forEach var="st" items="${staffList}">
                                    <option value="${st.staffID}"><c:out value="${st.staffName}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </c:if>
                    <button type="submit" class="btn btn-success">Nhập kho &amp; Sinh Serial</button>
                </form>
            </div>

            <div class="card">
                <h2>Thêm nhà cung cấp</h2>
                <form action="${pageContext.request.contextPath}/admin/inventory" method="post">
                    <input type="hidden" name="action" value="addSupplier">
                    <div class="form-group">
                        <label for="supplierName">Tên nhà cung cấp *</label>
                        <input type="text" id="supplierName" name="supplierName" required>
                    </div>
                    <div class="form-group">
                        <label for="phone">Điện thoại</label>
                        <input type="text" id="phone" name="phone">
                    </div>
                    <div class="form-group">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email">
                    </div>
                    <div class="form-group">
                        <label for="address">Địa chỉ</label>
                        <input type="text" id="address" name="address">
                    </div>
                    <button type="submit" class="btn">Thêm nhà cung cấp</button>
                </form>
            </div>
        </div>

        <div class="card">
            <h2>Lịch sử phiếu nhập (GRN)</h2>
            <table>
                <thead>
                    <tr>
                        <th>Mã GRN</th>
                        <th>Nhà cung cấp</th>
                        <th>Nhân viên</th>
                        <th>Ngày nhập</th>
                        <th>Tổng tiền nhập</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="g" items="${grns}">
                        <tr>
                            <td>#${g.grnID}</td>
                            <td><c:out value="${g.supplierName}"/></td>
                            <td><c:out value="${g.staffName}"/></td>
                            <td>${g.grnDate}</td>
                            <td><fmt:formatNumber value="${g.sum}" type="number" groupingUsed="true" maxFractionDigits="0"/> đ</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>

        <div class="card">
            <h2>Danh sách Serial trong kho</h2>
            <form class="filter-bar" action="${pageContext.request.contextPath}/admin/inventory" method="get">
                <select name="productId">
                    <option value="">-- Tất cả sản phẩm --</option>
                    <c:forEach var="p" items="${products}">
                        <option value="${p.productID}" ${filterProductId == p.productID ? 'selected' : ''}>
                            <c:out value="${p.productName}"/>
                        </option>
                    </c:forEach>
                </select>
                <select name="status">
                    <option value="">-- Tất cả trạng thái --</option>
                    <option value="Còn hàng" ${filterStatus == 'Còn hàng' ? 'selected' : ''}>Còn hàng</option>
                    <option value="Đã bán" ${filterStatus == 'Đã bán' ? 'selected' : ''}>Đã bán</option>
                    <option value="Đang bảo hành" ${filterStatus == 'Đang bảo hành' ? 'selected' : ''}>Đang bảo hành</option>
                </select>
                <button type="submit" class="btn btn-sm">Lọc Serial</button>
            </form>

            <table>
                <thead>
                    <tr>
                        <th>Serial ID</th>
                        <th>Sản phẩm</th>
                        <th>Hãng</th>
                        <th>Mã GRN</th>
                        <th>Trạng thái</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="sr" items="${serials}">
                        <tr>
                            <td><strong>#${sr.serialID}</strong></td>
                            <td><c:out value="${sr.productName}"/></td>
                            <td><c:out value="${sr.manufacturer}"/></td>
                            <td>#${sr.grnID}</td>
                            <td><span class="badge">${sr.productStatus}</span></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
