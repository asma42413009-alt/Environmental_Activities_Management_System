
package Saira.Controller;

import Asma.DataStore;
import Saira.Model.GroupModel;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// JoinGroupController (Controller)
// Contains the validation and logic of the Join Group screen.
// It asks GroupModel for the data and never shows anything on the screen.
public class JoinGroupController {

    // First (not selectable) lines of the dropdowns
    public static final String SELECT_NEIGHBORHOOD = "Select Neighborhood";
    public static final String SELECT_GROUP = "Select Group";

    private final GroupModel model;

    // The user who is logged in (null if nobody is logged in)
    private final DataStore.User user;

    public JoinGroupController() {
        model = new GroupModel();
        user = DataStore.currentUser;
    }

    // ---------- Information for the read-only fields ----------

    public String getUserId() {
        return user == null ? "" : String.valueOf(user.id);
    }

    public String getUserName() {
        return user == null ? "" : user.name;
    }

    // Today's date in dd-MM-yyyy format
    public String getTodayDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    // ---------- Information for the dropdowns ----------

    // Neighborhoods from the database, with "Select Neighborhood" as the first line
    public String[] getNeighborhoods() throws SQLException {

        List<String> names = new ArrayList<>();
        names.add(SELECT_NEIGHBORHOOD);
        names.addAll(model.getNeighborhoodNames());

        return names.toArray(new String[0]);
    }

    // Names of the groups that belong to the selected neighborhood
    public List<String> getGroupNames(String neighborhood) throws SQLException {

        List<String> names = new ArrayList<>();

        for (GroupModel.Group group : model.getGroups(neighborhood)) {
            names.add(group.getName());
        }

        return names;
    }

    // True if the logged in user is already a member of the selected group.
    // Used to show the "Joined" button.
    public boolean isAlreadyJoined(String neighborhood, String groupName) throws SQLException {

        // Nothing real is selected, so nothing can be joined yet
        if (user == null || !isRealSelection(neighborhood, groupName)) {
            return false;
        }

        int groupId = model.findGroupId(neighborhood, groupName);

        return groupId != 0 && model.isMember(groupId, user.id);
    }

    // ---------- Validation ----------

    // Checks the user and the selected values.
    // Returns an error message, or null if everything is correct.
    public String validateJoin(String neighborhood, String groupName) {

        // Check 1: somebody must be logged in
        if (user == null) {
            return "Please log in first.";
        }

        // Check 2: only a Group Member can join a group
        if (!"Group Member".equals(user.role)) {
            return "Only a Group Member can join a group.";
        }

        // Check 3: a neighborhood must be selected
        if (neighborhood == null || neighborhood.equals(SELECT_NEIGHBORHOOD)) {
            return "Please select a neighborhood.";
        }

        // Check 4: a group must be selected
        if (groupName == null || groupName.equals(SELECT_GROUP)) {
            return "Please select a group.";
        }

        return null; // All checks passed
    }

    // ---------- Joining ----------

    // Adds the logged in user to the selected group.
    // Returns an error message, or null if the user joined successfully.
    // Call this only after validateJoin() returned null.
    public String joinGroup(String neighborhood, String groupName) throws SQLException {

        int groupId = model.findGroupId(neighborhood, groupName);

        // The group may have been deleted after the dropdown was filled
        if (groupId == 0) {
            return "This group no longer exists. Please select another group.";
        }

        // Check 5: the user must not have joined this group before
        if (model.isMember(groupId, user.id)) {
            return "You have already joined this group.";
        }

        model.addMember(groupId, user.id);
        return null;
    }

    // True if both dropdowns have a real value (not a "Select ..." line)
    private boolean isRealSelection(String neighborhood, String groupName) {
        return neighborhood != null && !neighborhood.equals(SELECT_NEIGHBORHOOD)
                && groupName != null && !groupName.equals(SELECT_GROUP);
    }
}
