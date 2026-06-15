package controller;

import dao.ProductDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Product;

@WebServlet(name = "AdminProductServlet", urlPatterns = {"/admin/products"})
public class AdminProductServlet extends HttpServlet {

    private final ProductDAO dao = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String edit = req.getParameter("edit");
            if (edit != null && !edit.isEmpty()) {
                int productId = Integer.parseInt(edit);
                req.setAttribute("editProduct", dao.findByIdForAdmin(productId));
                req.setAttribute("editProductStocks", dao.findProductStocksByProductId(productId));
            }
            req.setAttribute("products", dao.findAllForAdmin());
            req.setAttribute("categories", dao.findCategories());
            req.getRequestDispatcher("/views/admin/products.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Không tải được quản lý sản phẩm.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String action = req.getParameter("action");
            int id = parseInt(req.getParameter("id"));

            if ("save".equals(action)) {
                Product p = new Product();
                p.setId(id);
                p.setName(req.getParameter("name"));
                p.setImage(req.getParameter("image"));
                p.setPrice(Double.parseDouble(req.getParameter("price")));
                p.setTitle(req.getParameter("title"));
                p.setDescription(req.getParameter("description"));
                p.setCategoryId(Integer.parseInt(req.getParameter("categoryId")));

                String[] sizes = req.getParameterValues("size");
                String[] stocks = req.getParameterValues("stock");
                if (id == 0) {
                    dao.insert(p, sizes, stocks);
                } else {
                    dao.update(p, sizes, stocks);
                }
            } else if ("toggle".equals(action)) {
                dao.setActive(id, Boolean.parseBoolean(req.getParameter("active")));
            }
            resp.sendRedirect(req.getContextPath() + "/admin/products");
        } catch (Exception e) {
            throw new ServletException("Không lưu được sản phẩm.", e);
        }
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }
}
