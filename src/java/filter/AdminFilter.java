package filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Account;

@WebFilter(filterName="AdminFilter", urlPatterns={"/admin/*"})
public class AdminFilter implements Filter {
    public void init(FilterConfig config) { }
    public void destroy() { }
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req=(HttpServletRequest)request; HttpServletResponse resp=(HttpServletResponse)response;
        Account account=(Account)req.getSession().getAttribute("account");
        if(account==null){resp.sendRedirect(req.getContextPath()+"/login");return;}
        if(!account.isAdmin()){resp.sendRedirect(req.getContextPath()+"/home");return;}
        chain.doFilter(request,response);
    }
}
