package controller;

import dao.OrderDAO;
import java.io.IOException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Account;
import model.CartItem;
import util.CartUtil;

@WebServlet(name = "CheckoutServlet", urlPatterns = {"/checkout"})
public class CheckoutServlet extends HttpServlet {

    private final OrderDAO dao = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Account account = (Account) req.getSession().getAttribute("account");

        if (account == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (account.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        Map<Integer, CartItem> cart = CartUtil.getCart(req.getSession());
        if (cart.isEmpty()) {
            req.getSession().setAttribute("cartError", "Giỏ hàng đang trống, vui lòng chọn sản phẩm trước khi thanh toán.");
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }

        req.setAttribute("cart", cart.values());
        req.setAttribute("cartSubtotal", CartUtil.subtotal(cart));
        req.setAttribute("cartCount", CartUtil.countItems(cart));
        req.getRequestDispatcher("/views/checkout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Account account = (Account) req.getSession().getAttribute("account");

        if (account == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (account.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        Map<Integer, CartItem> cart = CartUtil.getCart(req.getSession());
        if (cart.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }

        try {
            int id = dao.placeOrder(account, cart);
            cart.clear();
            req.getSession().setAttribute(
                    "flash",
                    "Đặt hàng thành công! Mã đơn hàng của bạn là #" + id + ". Đơn hàng đã được ghi nhận và chờ shop xử lý."
            );
            resp.sendRedirect(req.getContextPath() + "/orders");
        } catch (Exception e) {
            req.getSession().setAttribute("cartError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/cart");
        }
    }
}
