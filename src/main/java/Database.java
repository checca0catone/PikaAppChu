import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private final String url = "jdbc:sqlite:pokemon.db";

    public void init() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS pokemon (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL UNIQUE,
                    type1 TEXT NOT NULL,
                    type2 TEXT
                )
                """;
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public Pokemon findPokemon(String query) throws SQLException {
        String cleanQuery = query.trim().toLowerCase();
        boolean isNumber = true;
        for (int i = 0; i < cleanQuery.length(); i++) {
            if (!Character.isDigit(cleanQuery.charAt(i))) {
                isNumber = false;
                break;
            }
        }

        String sql;
        if (isNumber && !cleanQuery.isEmpty()) {
            sql = "SELECT id, name, type1, type2 FROM pokemon WHERE id = ?";
        } else {
            sql = "SELECT id, name, type1, type2 FROM pokemon WHERE LOWER(name) = ?";
        }

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (isNumber && !cleanQuery.isEmpty()) {
                pstmt.setInt(1, Integer.parseInt(cleanQuery));
            } else {
                pstmt.setString(1, cleanQuery);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Pokemon(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("type1"),
                            rs.getString("type2")
                    );
                }
            }
        }
        return null;
    }

    public void savePokemon(Pokemon pokemon) throws SQLException {
        String sql = "INSERT OR IGNORE INTO pokemon (id, name, type1, type2) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, pokemon.id());
            pstmt.setString(2, pokemon.name());
            pstmt.setString(3, pokemon.type1());
            pstmt.setString(4, pokemon.type2());
            pstmt.executeUpdate();
        }
    }
}