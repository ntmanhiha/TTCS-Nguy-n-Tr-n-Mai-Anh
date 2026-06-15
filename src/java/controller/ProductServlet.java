package controller;

import dao.ProductDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Product;

@WebServlet(name = "ProductServlet", urlPatterns = {"/home", "/product"})
public class ProductServlet extends HttpServlet {

    private final ProductDAO dao = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if ("/product".equals(req.getServletPath())) {
                int id = Integer.parseInt(req.getParameter("id"));
                Product product = dao.findById(id);
                if (product == null) {
                    resp.sendRedirect(req.getContextPath() + "/home");
                    return;
                }
                req.setAttribute("product", product);
                req.setAttribute("productStocks", dao.findProductStocksByProductId(id));
                req.setAttribute("latest", dao.findLatest(3));
                req.getRequestDispatcher("/views/product-detail.jsp").forward(req, resp);
                return;
            }

            String keyword = req.getParameter("q");
            Integer category = null;
            if (req.getParameter("category") != null && !req.getParameter("category").trim().isEmpty()) {
                category = Integer.parseInt(req.getParameter("category"));
            }

            req.setAttribute("products", dao.findProducts(keyword, category));
            req.setAttribute("categories", dao.findCategories());
            req.setAttribute("keyword", keyword == null ? "" : keyword);
            req.setAttribute("selectedCategory", category);
            req.getRequestDispatcher("/views/home.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Không tải được sản phẩm.", e);
        }
    }
}
