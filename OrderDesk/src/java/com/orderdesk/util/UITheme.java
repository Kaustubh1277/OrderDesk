package com.orderdesk.util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;

public final class UITheme {
    public static final Color SIDEBAR_BG = new Color(30, 41, 59);
    public static final Color SIDEBAR_BUTTON = new Color(51, 65, 85);
    public static final Color SIDEBAR_ACTIVE = new Color(8, 145, 178);
    public static final Color PAGE_BG = new Color(241, 245, 249);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(203, 213, 225);
    public static final Color PRIMARY = new Color(14, 116, 144);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color TEXT = new Color(15, 23, 42);
    public static final Color MUTED = new Color(71, 85, 105);

    public static final int CONTROL_HEIGHT = 32;

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font MONO = new Font("Consolas", Font.PLAIN, 14);

    private UITheme() {}

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Keep the platform look and feel if Nimbus is unavailable.
        }
        UIManager.put("control", PAGE_BG);
        UIManager.put("nimbusBase", PRIMARY);
    }

    public static void stylePage(JComponent panel) {
        panel.setBackground(PAGE_BG);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));
        panel.setFont(BODY);
    }

    public static JPanel cardPanel() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        return card;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JButton button(String text) {
        return createSolidButton(text, new Color(226, 232, 240), TEXT, 120, CONTROL_HEIGHT, 8);
    }

    public static JButton primaryButton(String text) {
        return createSolidButton(text, PRIMARY, Color.WHITE, 130, CONTROL_HEIGHT, 8);
    }

    public static JButton successButton(String text) {
        return createSolidButton(text, SUCCESS, Color.WHITE, 140, CONTROL_HEIGHT, 8);
    }

    public static JButton dangerButton(String text) {
        return createSolidButton(text, DANGER, Color.WHITE, 120, CONTROL_HEIGHT, 8);
    }

    /**
     * Builds a custom-painted button so Nimbus Look & Feel does not override explicit background colors.
     */
    public static JButton createSolidButton(String text, Color background, Color foreground, int width, int height, int radius) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getBackground();
                if (!isEnabled()) {
                    base = new Color(203, 213, 225);
                } else if (getModel().isPressed()) {
                    base = base.darker();
                } else if (getModel().isRollover()) {
                    base = blend(base, Color.BLACK, 0.10f);
                }
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(BUTTON);
        btn.setBackground(background);
        btn.setForeground(foreground);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(width, height));
        return btn;
    }

    public static void fixInputHeight(JComponent comp, int width) {
        comp.setFont(BODY);
        comp.setPreferredSize(new Dimension(width, CONTROL_HEIGHT));
        comp.setMinimumSize(new Dimension(Math.min(width, 60), CONTROL_HEIGHT));
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(BODY);
        table.getTableHeader().setFont(SECTION);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(186, 230, 253));
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(226, 232, 240));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(8, 1));
    }

    public static void alignColumn(JTable table, int columnIndex, int horizontalAlignment) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(horizontalAlignment);
        table.getColumnModel().getColumn(columnIndex).setCellRenderer(renderer);
    }

    public static String money(BigDecimal amount) {
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        return String.format("Rs %.2f", amount.doubleValue());
    }

    public static String money(double amount) {
        return String.format("Rs %.2f", amount);
    }

    private static Color blend(Color c1, Color c2, float ratio) {
        float inv = 1.0f - ratio;
        int r = Math.round(c1.getRed() * inv + c2.getRed() * ratio);
        int g = Math.round(c1.getGreen() * inv + c2.getGreen() * ratio);
        int b = Math.round(c1.getBlue() * inv + c2.getBlue() * ratio);
        return new Color(r, g, b);
    }
}
