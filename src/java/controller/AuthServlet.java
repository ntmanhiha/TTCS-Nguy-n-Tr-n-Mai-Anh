package controller;

import dao.AccountDAO;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Account;

@WebServlet(name = "AuthServlet", urlPatterns = {"/login", "/signup", "/logout"})
public class AuthServlet extends HttpServlet {

    private final AccountDAO dao = new AccountDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            req.getSession().invalidate();
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        req.getRequestDispatcher("/views" + path + ".jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            if ("/login".equals(req.getServletPath())) {
                Account account = dao.authenticate(req.getParameter("username"), req.getParameter("password"));
                if (account == null) {
                    req.setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng.");
                    req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
                    return;
                }
                req.getSession().setAttribute("account", account);
                resp.sendRedirect(req.getContextPath() + "/home");
                return;
            }

            String username = req.getParameter("username");
            String password = req.getParameter("password");
            String fullName = req.getParameter("fullName");
            String email = req.getParameter("email");

            if (username == null || username.trim().length() < 3 || password == null || password.length() < 6 || fullName == null || fullName.trim().isEmpty()) {
                req.setAttribute("error", "Vui lòng nhập đủ thông tin; mật khẩu tối thiểu 6 ký tự.");
                req.getRequestDispatcher("/views/signup.jsp").forward(req, resp);
                return;
            }
            if (dao.exists(username.trim())) {
                req.setAttribute("error", "Tên đăng nhập đã tồn tại.");
                req.getRequestDispatcher("/views/signup.jsp").forward(req, resp);
                return;
            }
            dao.register(username.trim(), password, fullName.trim(), email == null ? "" : email.trim());
            req.setAttribute("success", "Đăng ký thành công. Hãy đăng nhập.");
            req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Không xử lý được tài khoản.", e);
        }
    }
}