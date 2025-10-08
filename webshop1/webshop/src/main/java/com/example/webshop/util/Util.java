package com.example.webshop.util;

import com.example.webshop.error.WebshopException;

import java.math.BigDecimal;

public class Util {

    public static String trim(String s) {
        return s == null ? null : s.trim();
    }

    public static BigDecimal parsePrice(String priceStr) {
        try {
            if (priceStr == null || priceStr.isEmpty())
                throw new WebshopException.Validation("Pris krävs.");
            BigDecimal bd = new BigDecimal(priceStr);
            if (bd.signum() < 0) throw new WebshopException.Validation("Pris kan inte vara negativt.");
            return bd;
        } catch (NumberFormatException nfe) {
            throw new WebshopException.Validation("Ogiltigt prisformat.");
        }
    }

    public static int parseStock(String stockStr) {
        try {
            if (stockStr == null || stockStr.isEmpty())
                throw new WebshopException.Validation("Lagersaldo krävs.");
            int v = Integer.parseInt(stockStr);
            if (v < 0) throw new WebshopException.Validation("Lagersaldo kan inte vara negativt.");
            return v;
        } catch (NumberFormatException nfe) {
            throw new WebshopException.Validation("Ogiltigt lagersaldo.");
        }
    }

}
