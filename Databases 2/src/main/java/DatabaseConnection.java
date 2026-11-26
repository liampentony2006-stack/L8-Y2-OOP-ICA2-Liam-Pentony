import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/Video_Game_Industry?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found in classpath.");
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
        return connection;
    }

    // Deletes
    static final String DELETE_PLACEHOLDER_REVIEWS = "DELETE FROM reviews WHERE score IS NULL";
    static final String DELETE_PLAYER_PLATFORMS = "DELETE FROM players_platforms WHERE player_id = ?";
    static final String DELETE_PLAYER_GAMES = "DELETE FROM players_games WHERE player_id = ?";
    static final String DELETE_PLAYER = "DELETE FROM players WHERE player_id = ?";
    static final String DELETE_REVIEWER_REVIEWS = "DELETE FROM reviews WHERE reviewer_id = ?";
    static final String DELETE_REVIEWER = "DELETE FROM reviewers WHERE reviewer_id = ?";

    // Updates
    static final String UPDATE_RELEASE_DATE = "UPDATE games SET release_date = ? WHERE game_id = ?";
    static final String UPDATE_SALARY =
            "UPDATE employees JOIN departments ON departments.department_id = employees.department_id "
                    + "SET employees.salary = ROUND(employees.salary * ?, 2) WHERE departments.name = ?";
    static final String UPDATE_MERCH_PRICE = "UPDATE game_merchandise SET price = price + ? WHERE merch_type = ?";

    // Joins
    static final String JOIN_DEVS_PUBLISHERS =
            "SELECT d.name AS developer, p.name AS publisher, COUNT(g.game_id) AS games_together "
                    + "FROM games g "
                    + "JOIN games_developers d ON d.developer_id = g.developer_id "
                    + "JOIN games_publishers p ON p.publisher_id = g.publisher_id "
                    + "GROUP BY d.developer_id, d.name, p.publisher_id, p.name "
                    + "ORDER BY d.name, p.name";
    static final String JOIN_GAMES_MERCH =
            "SELECT g.name AS game, COUNT(m.merch_id) AS merch_items, IFNULL(SUM(m.price), 0) AS merch_total "
                    + "FROM games g LEFT JOIN game_merchandise m ON m.game_id = g.game_id "
                    + "GROUP BY g.game_id, g.name ORDER BY merch_items DESC";
    static final String JOIN_PRICE_HISTORY =
            "SELECT g.name AS game, pr.launch_price, pr.msrp, pr.lowest_price, "
                    + "pr.launch_price - pr.lowest_price AS max_discount "
                    + "FROM games g JOIN game_price pr ON pr.game_id = g.game_id "
                    + "ORDER BY max_discount DESC";

    // MENU

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n1. Delete placeholder reviews");
            System.out.println("2. Delete a player");
            System.out.println("3. Delete a reviewer");
            System.out.println("4. Fix a release date");
            System.out.println("5. Department salary raise");
            System.out.println("6. Raise merch prices");
            System.out.println("7. Developers and Publishers");
            System.out.println("8. Games and Merch");
            System.out.println("9. Games and Price History");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(scanner.nextLine());

            if (choice == 1) {
                runUpdate(DELETE_PLACEHOLDER_REVIEWS);
            } else if (choice == 2) {
                System.out.print("Player ID: ");
                String id = scanner.nextLine();
                runUpdate(DELETE_PLAYER_PLATFORMS, id);
                runUpdate(DELETE_PLAYER_GAMES, id);
                runUpdate(DELETE_PLAYER, id);
            } else if (choice == 3) {
                System.out.print("Reviewer ID: ");
                String id = scanner.nextLine();
                runUpdate(DELETE_REVIEWER_REVIEWS, id);
                runUpdate(DELETE_REVIEWER, id);
            } else if (choice == 4) {
                System.out.print("Game ID: ");
                String id = scanner.nextLine();
                System.out.print("New date (YYYY-MM-DD): ");
                String date = scanner.nextLine();
                runUpdate(UPDATE_RELEASE_DATE, Date.valueOf(date), id);
            } else if (choice == 5) {
                System.out.print("Department name: ");
                String dept = scanner.nextLine();
                System.out.print("Raise percent: ");
                double percent = Double.parseDouble(scanner.nextLine());
                runUpdate(UPDATE_SALARY, 1 + percent / 100, dept);
            } else if (choice == 6) {
                System.out.print("Merch type: ");
                String type = scanner.nextLine();
                System.out.print("Amount to add: ");
                double amount = Double.parseDouble(scanner.nextLine());
                runUpdate(UPDATE_MERCH_PRICE, amount, type);
            } else if (choice == 7) {
                runQuery(JOIN_DEVS_PUBLISHERS);
            } else if (choice == 8) {
                runQuery(JOIN_GAMES_MERCH);
            } else if (choice == 9) {
                runQuery(JOIN_PRICE_HISTORY);
            } else if (choice == 0) {
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }
        scanner.close();
    }

    static void runUpdate(String sql, Object... params) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
        } catch (Exception e) {
            System.out.println("Error");
        }
    }

    static void runQuery(String sql) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                for (int i = 1; i <= cols; i++) {
                    System.out.print(rs.getString(i) + " | ");
                }
                System.out.println();
            }
        } catch (Exception e) {
            System.out.println("Error");
        }
    }
}