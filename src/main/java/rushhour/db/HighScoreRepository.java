package rushhour.db;

import java.sql.*;

/**
 * A HighScoreRepository felelős a játékosok győzelmeinek relációs SQL tárolásáért.
 * A H2 beágyazott adatbázist használja, a mentést pedig a projekt 'data' mappájában tárolja.
 */
public class HighScoreRepository {

    // A H2 adatbázis kapcsolati URL-je
    private static final String DB_URL = "jdbc:h2:./data/rushhour";
    private static final String USER = "sa";
    private static final String PASS = "";

    public HighScoreRepository() {
        initDatabase();
    }

    /**
     * Létrehozza a highscores táblát, ha az még nem létezik az adatbázisban.
     */
    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS highscores (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "player_name VARCHAR(255) UNIQUE, " +
                    "wins INT)";
            stmt.execute(sql);

        } catch (SQLException e) {
            System.out.println("Hiba a H2 adatbázis inicializálásakor: " + e.getMessage());
        }
    }

    /**
     * Elmenti vagy frissíti a játékos győzelmét a H2 adatbázisban.
     */
    public void saveWin(String playerName) {
        String sql = "MERGE INTO highscores (player_name, wins) KEY(player_name) " +
                "VALUES (?, COALESCE((SELECT wins FROM highscores WHERE player_name = ?), 0) + 1)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, playerName);
            pstmt.setString(2, playerName);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Hiba a győzelem mentésekor az adatbázisba: " + e.getMessage());
        }
    }

    /**
     * Lekérdezi és kiírja a ranglistát SQL SELECT paranccsal.
     */
    public void printHighScores() {
        String sql = "SELECT player_name, wins FROM highscores ORDER BY wins DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n=== H2 ADATBÁZIS RANGLISTA ===");
            boolean hasResults = false;

            while (rs.next()) {
                hasResults = true;
                String name = rs.getString("player_name");
                int wins = rs.getInt("wins");
                System.out.println(" - " + name + ": " + wins + " győzelem");
            }

            if (!hasResults) {
                System.out.println("Még senki sem nyert játékot.");
            }
            System.out.println("===================================\n");

        } catch (SQLException e) {
            System.out.println("Hiba a ranglista lekérdezésekor: " + e.getMessage());
        }
    }
}