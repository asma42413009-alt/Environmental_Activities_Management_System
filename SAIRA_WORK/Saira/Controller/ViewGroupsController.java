
package Saira.Controller;

import Asma.DataStore;
import Saira.Model.GroupModel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// ViewGroupsController (Controller)
// Contains the logic and the privacy rules of the
// "View Neighborhoods and Groups" screen.
//
// Privacy rules:
//   - Everyone sees neighborhood names, group names and member counts.
//   - Member NAMES are shown only to the Admin, the leader of the group
//     (the user who created it) and the members of the group.
//   - Member IDs are shown only to the Admin and the leader of the group.
public class ViewGroupsController {

    // First line of the neighborhood dropdown (shows the groups of all neighborhoods)
    public static final String ALL_NEIGHBORHOODS = "All Neighborhoods";

    private final GroupModel model;

    public ViewGroupsController() {
        model = new GroupModel();
    }

    // ---------- Information for the screen ----------

    // Neighborhoods from the database, with "All Neighborhoods" as the first line
    public String[] getNeighborhoods() throws SQLException {

        List<String> names = new ArrayList<>();
        names.add(ALL_NEIGHBORHOODS);
        names.addAll(model.getNeighborhoodNames());

        return names.toArray(new String[0]);
    }

    // Groups of the selected neighborhood, or of all neighborhoods
    public List<GroupModel.Group> getGroups(String neighborhood) throws SQLException {

        if (neighborhood == null || neighborhood.equals(ALL_NEIGHBORHOODS)) {
            return model.getGroups(null);
        }

        return model.getGroups(neighborhood);
    }

    // ---------- Validation ----------

    // Checks that a row of the table is selected (-1 means nothing is selected).
    // Returns an error message, or null if a row is selected.
    public String validateRowSelected(int row) {

        if (row < 0) {
            return "Please select a group from the table.";
        }

        return null;
    }

    // Checks whether the logged in user may see the members of this group.
    // Returns a message that explains why not, or null if the user may see them.
    public String checkMemberAccess(GroupModel.Group group) throws SQLException {

        DataStore.User user = DataStore.currentUser;

        // Nobody is logged in
        if (user == null) {
            return "Please log in to view group members.";
        }

        boolean isAdmin = "Admin".equals(user.role);
        boolean isLeader = group.getCreatedBy() == user.id;

        // The database is asked only if the answer is still needed
        boolean isMember = !isAdmin && !isLeader
                && model.isMember(group.getId(), user.id);

        // The user is not the Admin, not the leader and not a member
        if (!isAdmin && !isLeader && !isMember) {
            return "Member details are private. Join this group to see member names.";
        }

        // The group is empty
        if (group.getMemberCount() == 0) {
            return "This group has no members yet.";
        }

        return null;
    }

    // ---------- Member list ----------

    // Builds the text of the member list (simple HTML, one member per line).
    // IDs are added only for the Admin and the leader of the group.
    // Call this only after checkMemberAccess() returned null.
    public String buildMemberList(GroupModel.Group group) throws SQLException {

        DataStore.User user = DataStore.currentUser;

        boolean showIds = "Admin".equals(user.role)
                || group.getCreatedBy() == user.id;

        StringBuilder list = new StringBuilder();
        list.append("<b>").append(escape(group.getName())).append("</b><br><br>");

        for (GroupModel.Member member : model.getMembers(group.getId())) {

            if (showIds) {
                list.append(member.getId()).append(" - ");
            }
            list.append(escape(member.getName())).append("<br>");
        }

        return list.toString();
    }

    // Replaces characters that have a special meaning in HTML
    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
