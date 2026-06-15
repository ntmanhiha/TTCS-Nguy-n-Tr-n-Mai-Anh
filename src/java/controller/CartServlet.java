package controller;

import dao.ProductDAO;
import java.io.IOException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.CartItem;
import model.Product;
import model.ProductStock;
import util.CartUtil;

@WebServlet(name = "CartServlet", urlPatterns = {"/cart"})
public class CartServlet extends HttpServlet {

    private final ProductDAO dao = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        display(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Map<Integer, CartItem> cart = CartUtil.getCart(req.getSession());
            String action = req.getParameter("action");
            int productStockId = parseInt(req.getParameter("productStockId"));
            if (productStockId == 0) {
                productStockId = parseInt(req.getParameter("id"));
            }

            if ("add".equals(action)) {
                int productId = parseInt(req.getParameter("id"));
                addToCart(cart, productId, productStockId, req);
            } else if ("increase".equals(action) && cart.containsKey(productStockId)) {
                increase(cart.get(productStockId), req);
            } else if ("decrease".equals(action) && cart.containsKey(productStockId)) {
                CartItem item = cart.get(productStockId);
                if (item.getQuantity() <= 1) {
                    cart.remove(productStockId);
                } else {
                    item.setQuantity(item.getQuantity() - 1);
                }
            } else if ("remove".equals(action)) {
                cart.remove(productStockId);
            }
            resp.sendRedirect(req.getContextPath() + "/cart");
        } catch (Exception e) {
            throw new ServletException("Không cập nhật được giỏ hàng.", e);
        }
    }

    private void addToCart(Map<Integer, CartItem> cart, int productId, int productStockId, HttpServletRequest req) throws Exception {
        Product product = dao.findById(productId);
        ProductStock productStock = dao.findProductStockById(productStockId);

        if (product == null || productStock == null || productStock.getProductId() != product.getId()) {
            req.getSession().setAttribute("cartError", "Không tìm thấy size sản phẩm hợp lệ.");
            return;
        }

        if (productStock.getStock() <= 0) {
            req.getSession().setAttribute("cartError", "Size " + productStock.getSize() + " đã hết hàng.");
            return;
        }

        CartItem item = cart.get(productStockId);
        if (item == null) {
            cart.put(productStockId, new CartItem(product, productStock, 1));
            req.getSession().setAttribute("cartSuccess", "Đã thêm " + product.getName() + " size " + productStock.getSize() + " vào giỏ.");
        } else {
            increase(item, req);
        }
    }

    private void increase(CartItem item, HttpServletRequest req) {
        if (item.getQuantity() >= item.getStock()) {
            req.getSession().setAttribute("cartError", "Không thể thêm quá tồn kho size " + item.getSize() + ".");
            return;
        }
        item.setQuantity(item.getQuantity() + 1);
    }

    private void display(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<Integer, CartItem> cart = CartUtil.getCart(req.getSession());
        req.setAttribute("cart", cart.values());
        req.setAttribute("cartSubtotal", CartUtil.subtotal(cart));
        req.setAttribute("cartCount", CartUtil.countItems(cart));
        req.getRequestDispatcher("/views/cart.jsp").forward(req, resp);
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }
}
