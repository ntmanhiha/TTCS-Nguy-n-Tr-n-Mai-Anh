<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Quản lý đơn hàng"/>
<%@ include file="../includes/header.jsp" %>

<section class="page admin">
    <%@ include file="nav.jsp" %>
    <div class="panel">
        <h1>Danh sách đơn hàng</h1>
        <c:forEach var="o" items="${orders}">
            <div class="admin-order-card">
                <div class="section-head">
                    <h2>#${o.id} - ${o.customerName}</h2>
                    <span><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></span>
                </div>
                <p>
                        Trạng thái:
                        <span class="badge">
                            <c:choose>
                                <c:when test="${o.status == 'PENDING'}">Đã đặt hàng</c:when>
                                <c:otherwise>${o.status}</c:otherwise>
                            </c:choose>
                        </span>
                    </p>
                <table class="table compact">
                    <thead>
                        <tr>
                            <th>Sản phẩm</th>
                            <th>Size</th>
                            <th>Số lượng</th>
                            <th>Đơn giá</th>
                            <th>Thành tiền</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="d" items="${o.details}">
                            <tr>
                                <td>${d.productName}</td>
                                <td>${d.size}</td>
                                <td>${d.quantity}</td>
                                <td><fmt:formatNumber value="${d.unitPrice}" pattern="#,##0"/> đ</td>
                                <td><fmt:formatNumber value="${d.subtotal}" pattern="#,##0"/> đ</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
                <div class="order-total">Tổng tiền: <b><fmt:formatNumber value="${o.totalAmount}" pattern="#,##0"/> đ</b></div>
            </div>
        </c:forEach>
    </div>
</section>

<%@ include file="../includes/footer.jsp" %>
