package com.orderdesk;

import com.orderdesk.util.UITheme;
import com.orderdesk.view.Dashboard;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting OrderDesk Application...");
        UITheme.applyLookAndFeel();
        DBConnection.initializeDatabase();

        SwingUtilities.invokeLater(() -> {
            Dashboard dashboard = new Dashboard();
            dashboard.setVisible(true);
        });
    }
}
