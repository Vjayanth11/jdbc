package customer;

import java.sql.*;
import java.util.Scanner;

public class SimpleECommerceMenu {

    private static final String URL = "jdbc:mysql://localhost:3306/customer?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Scanner sc = new Scanner(System.in)) {

            int choice;
            do {
                System.out.println("\n--- SIMPLE MENU ---");
                System.out.println("1. Place Order (Stored Procedure)");
                System.out.println("2. View Audit Log");
                System.out.println("3. View High Value Orders");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");
                choice = sc.nextInt();
                sc.nextLine(); // consume leftover newline

                switch (choice) {
                    case 1 -> placeOrder(conn, sc);
                    case 2 -> viewAuditLog(conn);
                    case 3 -> viewHighValueOrders(conn);
                    case 0 -> System.out.println("Exiting...");
                    default -> System.out.println("Invalid choice!");
                }

            } while (choice != 0);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- PLACE ORDER ---
    private static void placeOrder(Connection conn, Scanner sc) {
        try {
            System.out.print("CustomerID: ");
            int custId = sc.nextInt();
            System.out.print("ProductID: ");
            int prodId = sc.nextInt();
            System.out.print("Quantity: ");
            int qty = sc.nextInt();
            sc.nextLine(); // consume leftover newline
            System.out.print("Payment Method: ");
            String method = sc.nextLine();

            // Call existing stored procedure
            try (CallableStatement cs = conn.prepareCall("{CALL PlaceOrder(?, ?, ?, ?)}")) {
                cs.setInt(1, custId);
                cs.setInt(2, prodId);
                cs.setInt(3, qty);
                cs.setString(4, method);

                cs.execute(); // execute procedure
                System.out.println("✅ Order placed successfully!");
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // --- VIEW AUDIT LOG ---
    private static void viewAuditLog(Connection conn) {
        String query = "SELECT * FROM OrderAudit ORDER BY AuditID DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;

                // Print only existing columns
                System.out.println(
                        rs.getInt("AuditID") + " | OrderID: " + rs.getInt("OrderID") +
                                " | Action: " + rs.getString("ActionType")
                );
            }
            if (!hasData) {
                System.out.println("No audit logs found.");
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
        }
    }

    // --- VIEW HIGH VALUE ORDERS ---
    private static void viewHighValueOrders(Connection conn) {
        String query = "SELECT * FROM HighValueOrders ORDER BY TotalAmount DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.println(
                        "OrderID: " + rs.getInt("OrderID") +
                                " | Total: " + rs.getBigDecimal("TotalAmount")
                );
            }
            if (!hasData) {
                System.out.println("No high-value orders found.");
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
        }
    }
}
