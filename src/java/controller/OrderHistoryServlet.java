package controller;

import dao.OrderDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Account;

@WebServlet(name = "OrderHistoryServlet", urlPatterns = {"/orders"})
public class OrderHistoryServlet extends HttpServlet {

    private final OrderDAO dao = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Account account = (Account) req.getSession().getAttribute("account");

        // Kiểm tra đăng nhập
        if (account == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // /orders là đơn hàng cá nhân của khách hàng, admin không được truy cập.
        if (account.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        try {
            req.setAttribute("orders", dao.findByAccount(account.getId()));
            req.getRequestDispatcher("/views/orders.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException("Không tải được đơn hàng.", e);
        }
    }
}