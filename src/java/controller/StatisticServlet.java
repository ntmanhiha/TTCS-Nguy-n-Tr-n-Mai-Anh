package controller;

import dao.OrderDAO;
import dao.ProductDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "StatisticServlet", urlPatterns = {"/admin/statistics"})
public class StatisticServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("orderCount", orderDAO.countOrders());
            req.setAttribute("revenue", orderDAO.revenue());
            req.setAttribute("productCount", productDAO.countActive());
            req.setAttribute("topProducts", orderDAO.topProducts());
            req.getRequestDispatcher("/views/admin/statistics.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Không tải được thống kê.", e);
        }
    }
}