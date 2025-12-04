import java.sql.*;
import java.util.Scanner;

public class ExpenseTracker {

    private static final String URL = "jdbc:mysql://localhost:3306/expense_tracker";
    private static final String USER = "root";
    private static final String PASSWORD = "hukum";

    private static Connection connect() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }

    // Display categories
    private static void listCategories(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM categories");

        System.out.println("\nAvailable Categories:");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + ") " + rs.getString("name"));
        }
        System.out.println();
    }

    // Add new expense
    private static void addExpense(Connection conn, Scanner sc) {
        try {
            listCategories(conn);

            System.out.print("Enter category ID: ");
            int categoryId = Integer.parseInt(sc.nextLine());

            System.out.print("Enter amount: ");
            double amount = Double.parseDouble(sc.nextLine());

            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = sc.nextLine();

            String sql = "INSERT INTO expenses (category_id, amount, expense_date) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, categoryId);
            stmt.setDouble(2, amount);
            stmt.setDate(3, Date.valueOf(date));

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Expense added successfully!");
            }
        } catch (Exception e) {
            System.out.println("Error adding expense: " + e.getMessage());
        }
    }

    // View all expenses
    private static void viewExpenses(Connection conn) {
        try {
            String sql =
                    "SELECT e.id, c.name AS category, e.amount, e.expense_date " +
                            "FROM expenses e " +
                            "JOIN categories c ON e.category_id = c.id " +
                            "ORDER BY e.id ASC";

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nID | Category | Amount | Date");
            System.out.println("---------------------------------------");

            while (rs.next()) {
                System.out.printf(
                        "%d | %s | %.2f | %s%n",
                        rs.getInt("id"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getDate("expense_date")
                );
            }
            System.out.println();
        } catch (SQLException e) {
            System.out.println("Error fetching expenses: " + e.getMessage());
        }
    }

    // Monthly summary
    private static void monthlySummary(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter month (1-12): ");
            int month = Integer.parseInt(sc.nextLine());

            System.out.print("Enter year (YYYY): ");
            int year = Integer.parseInt(sc.nextLine());

            String sql = "SELECT SUM(amount) AS total FROM expenses " +
                    "WHERE MONTH(expense_date)=? AND YEAR(expense_date)=?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, month);
            stmt.setInt(2, year);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                double total = rs.getDouble("total");
                System.out.println("Total expenses for " + month + "/" + year + " = " + total);
            }
        } catch (Exception e) {
            System.out.println("Error fetching monthly summary: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Connection conn = connect();

        if (conn == null) return;

        while (true) {
            System.out.println("\n====== EXPENSE TRACKER ======");
            System.out.println("1) Add Expense");
            System.out.println("2) View All Expenses");
            System.out.println("3) Monthly Summary");
            System.out.println("4) Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> addExpense(conn, sc);
                case "2" -> viewExpenses(conn);
                case "3" -> monthlySummary(conn, sc);
                case "4" -> {
                    System.out.println("Exiting...");
                    try { conn.close(); } catch (SQLException ignored) {}
                    return;
                }
                default -> System.out.println("Invalid option! Try again.");
            }
        }
    }
}
