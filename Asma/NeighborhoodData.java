package Asma;

import Common.DBConnection;
import java.util.ArrayList;
import java.sql.*;

public class NeighborhoodData {

    public static class Neighborhood {

        private int id;
        private String name;
        private String description;

        public Neighborhood(int id, String name, String description) {
            this.id = id;
            this.name = name;
            this.description = description;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static ArrayList<Neighborhood> neighborhoods =
            new ArrayList<>();

    // Loads neighborhoods from database
    public static void loadNeighborhoods() {

        neighborhoods.clear();

        String sql = "SELECT * FROM neighborhoods";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Neighborhood n = new Neighborhood(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("description")
                    );

                    neighborhoods.add(n);
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RuntimeException("Could not load neighborhoods.", ex);
        }
    }

    // Returns all neighborhoods
    public static ArrayList<Neighborhood> getAll() {
        loadNeighborhoods();
        return neighborhoods;
    }

    // Finds a neighborhood by name
    public static Neighborhood findByName(String name) {

        loadNeighborhoods();

        for (Neighborhood n : neighborhoods) {

            if (n.getName().equalsIgnoreCase(name)) {
                return n;
            }
        }

        return null;
    }

    // Adds a new neighborhood to database
    public static void addNeighborhood(String name, String description) {

        String sql = "INSERT INTO neighborhoods (name, description) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, description);

                ps.executeUpdate();
            }

            loadNeighborhoods();

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RuntimeException("Could not add neighborhood.", ex);
        }
    }

    // Updates an existing neighborhood
    public static void updateNeighborhood(int id, String name, String description) {

        String sql = "UPDATE neighborhoods SET name = ?, description = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, description);
                ps.setInt(3, id);

                ps.executeUpdate();
            }

            loadNeighborhoods();

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RuntimeException("Could not update neighborhood.", ex);
        }
    }

    // Removes a neighborhood from database
    public static void removeNeighborhood(Neighborhood neighborhood) {

        String sql = "DELETE FROM neighborhoods WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, neighborhood.getId());

                ps.executeUpdate();
            }

            loadNeighborhoods();

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RuntimeException("Could not remove neighborhood.", ex);
        }
    }

    // Adds sample neighborhoods only when the table is empty
    public static void initializeSampleData() {

        String sql = "SELECT COUNT(*) FROM neighborhoods";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next() && rs.getInt(1) == 0) {

                    addNeighborhood("F-6", "Sector F-6, Islamabad");
                    addNeighborhood("F-7", "Sector F-7, Islamabad");
                    addNeighborhood("F-8", "Sector F-8, Islamabad");
                    addNeighborhood("F-10", "Sector F-10, Islamabad");
                    addNeighborhood("F-11", "Sector F-11, Islamabad");
                    addNeighborhood("G-6", "Sector G-6, Islamabad");
                    addNeighborhood("G-7", "Sector G-7, Islamabad");
                    addNeighborhood("G-8", "Sector G-8, Islamabad");
                    addNeighborhood("G-9", "Sector G-9, Islamabad");
                    addNeighborhood("G-10", "Sector G-10, Islamabad");
                }
            }

            loadNeighborhoods();

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RuntimeException("Could not initialize neighborhoods.", ex);
        }
    }
}
