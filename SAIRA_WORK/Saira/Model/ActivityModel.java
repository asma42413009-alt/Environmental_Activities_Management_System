package Saira.Model;

import Common.Model.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads environmental activities created by Asma's Add Activity feature.
 * That feature stores the activity name in the column activity_name
 * (not title), and always stores id, activity_name, description and created_by.
 * Scheduling may add location, activity_date and status later.
 */
public class ActivityModel {

    public static class Activity {

        private final int id;
        private final String title;
        private final String location;
        private final LocalDate date;
        private final String status;
        private final String description;

        public Activity(int id, String title, String location,
                        LocalDate date, String status, String description) {
            this.id = id;
            this.title = title;
            this.location = location;
            this.date = date;
            this.status = status;
            this.description = description;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getLocation() { return location; }
        public LocalDate getDate() { return date; }
        public String getStatus() { return status; }
        public String getDescription() { return description; }

        public String getDateText() {
            if (date == null) return "";
            return date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        }
    }

    /** Loads all activities. Optional scheduling columns are checked safely. */
    public List<Activity> getAll() throws SQLException {

        List<Activity> activities = new ArrayList<>();
        String query = "SELECT * FROM activities ORDER BY id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed. Check Common.Model.DBConnection.");
            }

            try (PreparedStatement pst = con.prepareStatement(query);
                 ResultSet rs = pst.executeQuery()) {

                boolean hasLocation = hasColumn(rs, "location");
                boolean hasDate = hasColumn(rs, "activity_date");
                boolean hasStatus = hasColumn(rs, "status");

                while (rs.next()) {
                    java.sql.Date sqlDate = hasDate ? rs.getDate("activity_date") : null;

                    activities.add(new Activity(
                            rs.getInt("id"),
                            rs.getString("activity_name"),
                            hasLocation ? rs.getString("location") : null,
                            sqlDate == null ? null : sqlDate.toLocalDate(),
                            hasStatus ? rs.getString("status") : null,
                            rs.getString("description")
                    ));
                }
            }
        }

        return activities;
    }

    private boolean hasColumn(ResultSet rs, String column) {
        try {
            rs.findColumn(column);
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }
}
