<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Giỏ hàng"/>
<%@ include file="includes/header.jsp" %>

<section class="page">
    <div class="section-head">
        <h1>Giỏ hàng</h1>
        <span>${cartCount} sản phẩm</span>
    </div>

    <c:if test="${not empty sessionScope.cartError}">
        <div class="alert error">${sessionScope.cartError}</div>
        <c:remove var="cartError" scope="session" />
    </c:if>

    <c:if test="${not empty sessionScope.cartSuccess}">
        <div class="alert success">${sessionScope.cartSuccess}</div>
        <c:remove var="cartSuccess" scope="session" />
    </c:if>

    <c:choose>
        <c:when test="${empty cart}">
            <div class="empty">
                <h2>Giỏ hàng đang trống</h2>
                <a class="primary" href="${pageContext.request.contextPath}/home">Tiếp tục mua sắm</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="cart-layout">
                <div class="cart-items">
                    <c:forEach var="item" items="${cart}">
                        <div class="cart-row">
                            <img src="${pageContext.request.contextPath}/assets/img/${item.product.image}">
                            <div class="cart-desc">
                                <h3>${item.product.name}</h3>
                                <p>${item.product.title}</p>
                                <p><b>Size:</b> ${item.size} &nbsp; | &nbsp; <b>Tồn kho:</b> ${item.stock}</p>
                                <b><fmt:formatNumber value="${item.product.price}" pattern="#,##0"/> đ</b>
                            </div>
                            <div class="qty">
                                <form method="post" action="${pageContext.request.contextPath}/cart">
                                    <input type="hidden" name="action" value="decrease">
                                    <input type="hidden" name="productStockId" value="${item.productStockId}">
                                    <button>−</button>
                                </form>
                                <span>${item.quantity}</span>
                                <form method="post" action="${pageContext.request.contextPath}/cart">
                                    <input type="hidden" name="action" value="increase">
                                    <input type="hidden" name="productStockId" value="${item.productStockId}">
                                    <button>+</button>
                                </form>
                            </div>
                            <strong><fmt:formatNumber value="${item.subtotal}" pattern="#,##0"/> đ</strong>
                            <form method="post" action="${pageContext.request.contextPath}/cart">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="productStockId" value="${item.productStockId}">
                                <button class="remove">Xóa</button>
                            </form>
                        </div>
                    </c:forEach>
                </div>

                <aside class="summary">
                    <h2>Thanh toán</h2>
                    <div>
                        <span>Tạm tính</span>
                        <b><fmt:formatNumber value="${cartSubtotal}" pattern="#,##0"/> đ</b>
                    </div>
                    <div>
                        <span>Vận chuyển</span>
                        <b>Miễn phí</b>
                    </div>
                    <hr>
                    <div class="total">
                        <span>Tổng cộng</span>
                        <b><fmt:formatNumber value="${cartSubtotal}" pattern="#,##0"/> đ</b>
                    </div>
                    <a class="primary wide center" href="${pageContext.request.contextPath}/checkout">Thanh toán</a>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="includes/footer.jsp" %>
