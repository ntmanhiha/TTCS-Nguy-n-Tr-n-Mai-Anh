<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Quản lý sản phẩm"/>
<%@ include file="../includes/header.jsp" %>

<section class="page admin">
    <%@ include file="nav.jsp" %>
    <div class="admin-grid">
        <form class="panel form" method="post" action="${pageContext.request.contextPath}/admin/products">
            <h2>${empty editProduct ? 'Thêm sản phẩm' : 'Sửa sản phẩm'}</h2>
            <input type="hidden" name="action" value="save">
            <input type="hidden" name="id" value="${empty editProduct ? 0 : editProduct.id}">

            <label>Tên sản phẩm
                <input name="name" value="${editProduct.name}" required>
            </label>
            <label>Ảnh trong assets/img
                <input name="image" value="${editProduct.image}" required>
            </label>
            <label>Giá
                <input name="price" type="number" min="0" value="${editProduct.price}" required>
            </label>
            <label>Tiêu đề
                <input name="title" value="${editProduct.title}" required>
            </label>
            <label>Mô tả
                <textarea name="description" required>${editProduct.description}</textarea>
            </label>
            <label>Danh mục
                <select name="categoryId">
                    <c:forEach var="c" items="${categories}">
                        <option value="${c.id}" ${editProduct.categoryId == c.id ? 'selected' : ''}>${c.name}</option>
                    </c:forEach>
                </select>
            </label>

            <h3>Size và tồn kho</h3>
            <p class="form-note">Nhập các size đang bán. Dòng trống sẽ được bỏ qua.</p>
            <div class="product-stock-editor">
                <c:forEach var="v" items="${editProductStocks}">
                    <div>
                        <input name="size" value="${v.size}" placeholder="Size">
                        <input name="stock" type="number" min="0" value="${v.stock}" placeholder="Tồn kho">
                    </div>
                </c:forEach>
                <c:forEach begin="1" end="5">
                    <div>
                        <input name="size" placeholder="Size">
                        <input name="stock" type="number" min="0" placeholder="Tồn kho">
                    </div>
                </c:forEach>
            </div>

            <button class="primary">Lưu sản phẩm</button>
        </form>

        <div class="panel">
            <h2>Danh sách sản phẩm</h2>
            <table class="table compact">
                <thead>
                    <tr>
                        <th>Sản phẩm</th>
                        <th>Giá</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${products}">
                        <tr>
                            <td>
                                <b>${p.name}</b><br>
                                <small>${p.categoryName}</small>
                            </td>
                            <td><fmt:formatNumber value="${p.price}" pattern="#,##0"/> đ</td>
                            <td>${p.active ? 'Đang bán' : 'Ẩn'}</td>
                            <td class="actions">
                                <a href="${pageContext.request.contextPath}/admin/products?edit=${p.id}">Sửa</a>
                                <form method="post" action="${pageContext.request.contextPath}/admin/products">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="id" value="${p.id}">
                                    <input type="hidden" name="active" value="${!p.active}">
                                    <button>${p.active ? 'Ẩn' : 'Hiện'}</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</section>

<%@ include file="../includes/footer.jsp" %>
