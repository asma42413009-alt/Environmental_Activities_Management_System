
package Saira;

import Asma.DataStore;
import Asma.NeighborhoodData;
import Common.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// ViewGroupsController handles the logic and privacy rules
// of the View Neighborhoods and Groups screen.
public class ViewGroupsController {

    // First option in the neighborhood dropdown
    public static final String ALL_NEIGHBORHOODS = "All Neighborhoods";

    // ---------- Neighborhood information ----------

    // Returns all neighborhood names from the database
    public String[] getNeighborhoods() {

        List<String> names = new ArrayList<>();

        names.add(ALL_NEIGHBORHOODS);

        for (NeighborhoodData.Neighborhood neighborhood
                : NeighborhoodData.getAll()) {

            names.add(neighborhood.getName());
        }

        return names.toArray(new String[0]);
    }

    // ---------- Group information ----------

    // Returns groups belonging to the selected neighborhood
    // or all groups if "All Neighborhoods" is selected.
    public List<DataStore.Group> getGroups(String neighborhood) {

        List<DataStore.Group> result = new ArrayList<>();

        for (DataStore.Group group : DataStore.groups) {

            if (neighborhood == null
                    || neighborhood.equals(ALL_NEIGHBORHOODS)
                    || group.neighborhood.equals(neighborhood)) {

                result.add(group);
            }
        }

        return result;
    }

    // ---------- Table selection validation ----------

    // Checks whether a group row is selected
    public ValidationResult validateRowSelected(int row) {

        if (row < 0) {
            return ValidationResult.error(
                    "group",
                    "Please select a group from the table.");
        }

        return ValidationResult.ok();
    }

    // ---------- Member privacy rules ----------

    // Checks whether the current user can view group members
    public ValidationResult checkMemberAccess(DataStore.Group group) {

        DataStore.User user = DataStore.currentUser;

        // Check whether someone is logged in
        if (user == null) {
            return ValidationResult.error(
                    "access",
                    "Please log in to view group members.");
        }

        // Only Admin, group leader, or group members can view names
        if (!"Admin".equals(user.role)
                && group.leaderId != user.id
                && !group.memberIds.contains(user.id)) {

            return ValidationResult.error(
                    "access",
                    "Member details are private. Join this group to see member names.");
        }

        // Check whether the group has members
        if (group.memberIds.isEmpty()) {
            return ValidationResult.error(
                    "access",
                    "This group has no members yet.");
        }

        return ValidationResult.ok();
    }

    // ---------- Building the member list ----------

    // Retrieves member names from the MySQL users table.
    // Member IDs are shown only to Admin and group leader.
    public String buildMemberList(DataStore.Group group) {

        DataStore.User user = DataStore.currentUser;

        if (user == null) {
            return "Please log in to view group members.";
        }

        boolean showIds = "Admin".equals(user.role)
                || group.leaderId == user.id;

        StringBuilder list = new StringBuilder();

        list.append("<html><b>")
                .append(group.name)
                .append("</b><br><br>");

        String sql = "SELECT name FROM users WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            // Retrieve each member's name using their ID
            for (int id : group.memberIds) {

                pst.setInt(1, id);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {

                        if (showIds) {
                            list.append(id).append(" - ");
                        }

                        list.append(rs.getString("name"))
                                .append("<br>");
                    }
                }
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            return "Unable to load member details from the database.";
        }

        list.append("</html>");

        return list.toString();
    }
}
