<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="pageTitle" value="Thanh toán" />
<%@ include file="includes/header.jsp" %>

<section class="checkout-v2">
    <div class="checkout-hero">
        <div>
            <p class="checkout-kicker">XÁC NHẬN ĐƠN HÀNG</p>
            <h1>Thanh toán</h1>
            <p class="checkout-subtitle">Kiểm tra lại thông tin đơn hàng trước khi xác nhận đặt hàng.</p>
        </div>
        <div class="checkout-count">
            <strong>${cartCount}</strong>
            <span>sản phẩm</span>
        </div>
    </div>

    <div class="checkout-v2-layout">
        <div class="checkout-left">
            <div class="checkout-box customer-box">
                <div class="box-title">
                    <div class="box-icon">1</div>
                    <h2>Thông tin khách hàng</h2>
                </div>

                <div class="customer-grid">
                    <div class="customer-field">
                        <span>Họ tên</span>
                        <b>${sessionScope.account.fullName}</b>
                    </div>
                    <div class="customer-field">
                        <span>Email</span>
                        <b>${sessionScope.account.email}</b>
                    </div>
                </div>
            </div>

            <div class="checkout-box payment-box-v2">
                <div class="box-title">
                    <div class="box-icon">2</div>
                    <h2>Phương thức thanh toán</h2>
                </div>

                <label class="cod-card">
                    <div class="cod-radio"></div>
                    <div class="cod-main">
                        <div class="cod-head">
                            <b>Thanh toán khi nhận hàng (COD)</b>
                            
                        </div>
                        <p>Khách hàng thanh toán trực tiếp khi nhận sản phẩm.</p>
                    </div>
                </label>
            </div>

            
        </div>

        <aside class="checkout-box order-summary-v2">
            <div class="summary-title-v2">
                <h2>Thông tin đơn hàng</h2>
                <span>${cartCount} sản phẩm</span>
            </div>

            <div class="checkout-products-v2">
                <c:forEach var="item" items="${cart}">
                    <div class="checkout-product-v2">
                        <img src="${pageContext.request.contextPath}/assets/img/${item.product.image}" alt="${item.product.name}">
                        <div class="checkout-product-info">
                            <h3>${item.product.name}</h3>
                            <div class="product-tags-v2">
                                <span>Size ${item.size}</span>
                                <span>x${item.quantity}</span>
                            </div>
                            <b><fmt:formatNumber value="${item.subtotal}" pattern="#,##0" /> đ</b>
                        </div>
                    </div>
                </c:forEach>
            </div>

            <div class="money-card-v2">
                <div>
                    <span>Tạm tính</span>
                    <b><fmt:formatNumber value="${cartSubtotal}" pattern="#,##0" /> đ</b>
                </div>
                <div>
                    <span>Phí vận chuyển</span>
                    <b class="free-ship">Miễn phí</b>
                </div>
                <div>
                    <span>Phương thức</span>
                    <b>COD</b>
                </div>
                <hr>
                <div class="grand-total-v2">
                    <span>Tổng cộng</span>
                    <b><fmt:formatNumber value="${cartSubtotal}" pattern="#,##0" /> đ</b>
                </div>
            </div>

            <form method="post" action="${pageContext.request.contextPath}/checkout">
                <button class="confirm-order-btn">Xác nhận đặt hàng</button>
            </form>
            <a class="return-cart-v2" href="${pageContext.request.contextPath}/cart">← Quay lại giỏ hàng</a>
        </aside>
    </div>
</section>

<%@ include file="includes/footer.jsp" %>
