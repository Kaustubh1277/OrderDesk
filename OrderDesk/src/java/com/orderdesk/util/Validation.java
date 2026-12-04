package com.orderdesk.util;

import javax.swing.JOptionPane;
import java.awt.Component;

public class Validation {

    public static boolean isEmpty(String text, String fieldName) {
        return isEmpty(null, text, fieldName);
    }

    public static boolean isEmpty(Component parent, String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, fieldName + " cannot be empty!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return true;
        }
        return false;
    }

    public static boolean isValidPrice(String priceStr) {
        return isValidPrice(null, priceStr);
    }

    public static boolean isValidPrice(Component parent, String priceStr) {
        try {
            double price = Double.parseDouble(priceStr.trim());
            if (price <= 0) {
                JOptionPane.showMessageDialog(parent, "Price must be greater than zero!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, "Invalid price format!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public static boolean isValidQuantity(String qtyStr) {
        return isValidQuantity(null, qtyStr);
    }

    public static boolean isValidQuantity(Component parent, String qtyStr) {
        try {
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(parent, "Quantity must be greater than zero!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, "Invalid quantity format!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
