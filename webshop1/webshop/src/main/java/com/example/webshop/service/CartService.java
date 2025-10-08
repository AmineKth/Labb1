package com.example.webshop.service;

import com.example.webshop.model.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartService {


    public record CartItem(Product product, int qty) {
        public CartItem {
            if (product == null) throw new IllegalArgumentException("Produkten får inte vara null.");
            if (qty < 0) throw new IllegalArgumentException("Ogiltig kvantitet.");
        }
        public BigDecimal lineTotal() {
            return product.getPrice().multiply(BigDecimal.valueOf(qty));
        }
    }

    @SuppressWarnings("unchecked")
    public List<CartItem> getOrCreateCart(jakarta.servlet.http.HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    public BigDecimal calcTotal(List<CartItem> cart) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            total = total.add(ci.lineTotal());
        }
        return total;
    }
}
