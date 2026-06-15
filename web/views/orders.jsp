<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="pageTitle" value="Đơn hàng" />
<%@ include file="includes/header.jsp" %>

<section class="page">
    <h1>Đơn hàng của tôi</h1>

    <c:if test="${not empty sessionScope.flash}">
        <div class="checkout-success">
            <div class="success-icon">✓</div>
            <div>
                <h2>Đặt hàng thành công</h2>
                <p>${sessionScope.flash}</p>
            </div>
        </div>
        <c:remove var="flash" scope="session" />
    </c:if>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="empty">Bạn chưa có đơn hàng nào.</div>
        </c:when>
        <c:otherwise>
            <c:forEach var="o" items="${orders}">
                <div class="panel order-card">
                    <div class="section-head">
                        <h2>Đơn hàng #${o.id}</h2>
                        <span><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm" /></span>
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
                                    <td><fmt:formatNumber value="${d.unitPrice}" pattern="#,##0" /> đ</td>
                                    <td><fmt:formatNumber value="${d.subtotal}" pattern="#,##0" /> đ</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                    <div class="order-total">
                        Tổng tiền: <b><fmt:formatNumber value="${o.totalAmount}" pattern="#,##0" /> đ</b>
                    </div>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="includes/footer.jsp" %>
