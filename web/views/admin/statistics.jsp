<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Thống kê"/>
<%@ include file="../includes/header.jsp" %>

<section class="page admin">
    <%@ include file="nav.jsp" %>
    <h1>Tổng quan kinh doanh</h1>
    
    <div class="stats">
        <div>
            <small>Sản phẩm đang bán</small>
            <strong>${productCount}</strong>
        </div>
        <div>
            <small>Số đơn hàng</small>
            <strong>${orderCount}</strong>
        </div>
        <div>
            <small>Doanh thu</small>
            <strong><fmt:formatNumber value="${revenue}" pattern="#,##0"/> đ</strong>
        </div>
    </div>
    
    <div class="panel">
        <h2>Sản phẩm bán chạy</h2>
        <table class="table">
            <thead>
                <tr>
                    <th>Sản phẩm</th>
                    <th>Số lượng bán</th>
                    <th>Doanh thu</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${topProducts}">
                    <tr>
                        <td>${p.name}</td>
                        <td>${p.quantity}</td>
                        <td><fmt:formatNumber value="${p.revenue}" pattern="#,##0"/> đ</td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="../includes/footer.jsp" %>