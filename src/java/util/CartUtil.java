package util;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.http.HttpSession;
import model.CartItem;

public final class CartUtil {
    private CartUtil() { }

    @SuppressWarnings("unchecked")
    public static Map<Integer, CartItem> getCart(HttpSession session) {
        Object value = session.getAttribute("cart");
        if (value instanceof Map) {
            return (Map<Integer, CartItem>) value;
        }
        Map<Integer, CartItem> cart = new LinkedHashMap<Integer, CartItem>();
        session.setAttribute("cart", cart);
        return cart;
    }

    public static int countItems(Map<Integer, CartItem> cart) {
        int total = 0;
        for (CartItem item : cart.values()) {
            total += item.getQuantity();
        }
        return total;
    }

    public static double subtotal(Map<Integer, CartItem> cart) {
        double total = 0;
        for (CartItem item : cart.values()) {
            total += item.getSubtotal();
        }
        return total;
    }
}