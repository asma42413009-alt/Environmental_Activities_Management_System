
package Saira;

import Asma.DataStore;
import Asma.NeighborhoodData;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// JoinGroupController handles the information,
// validation, and joining logic for the Join Group screen.
public class JoinGroupController {

    // Default dropdown text
    public static final String SELECT_NEIGHBORHOOD = "Select Neighborhood";
    public static final String SELECT_GROUP = "Select Group";

    // Field names used for validation errors
    public static final String NEIGHBORHOOD = "neighborhood";
    public static final String GROUP = "group";

    // Currently logged-in user
    private final DataStore.User user;

    // Constructor
    public JoinGroupController() {
        user = DataStore.currentUser;
    }

    // ---------- Information for read-only fields ----------

    // Returns the current user's ID
    public String getUserId() {
        return user == null ? "" : String.valueOf(user.id);
    }

    // Returns the current user's name
    public String getUserName() {
        return user == null ? "" : user.name;
    }

    // Returns today's date
    public String getTodayDate() {
        return LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    // ---------- Information for dropdowns ----------

    // Returns neighborhoods stored in the database
    public String[] getNeighborhoods() {

        List<String> names = new ArrayList<>();

        names.add(SELECT_NEIGHBORHOOD);

        for (NeighborhoodData.Neighborhood neighborhood
                : NeighborhoodData.getAll()) {

            names.add(neighborhood.getName());
        }

        return names.toArray(new String[0]);
    }

    // Returns groups belonging to the selected neighborhood
    public List<String> getGroupNames(String neighborhood) {

        List<String> names = new ArrayList<>();

        for (DataStore.Group group : DataStore.groups) {

            if (group.neighborhood.equals(neighborhood)) {
                names.add(group.name);
            }
        }

        return names;
    }

    // ---------- Finding a group ----------

    // Finds a group by its name
    private DataStore.Group findGroup(String groupName) {

        for (DataStore.Group group : DataStore.groups) {

            if (group.name.equals(groupName)) {
                return group;
            }
        }

        return null;
    }

    // Checks whether the current user has already joined
    public boolean isAlreadyJoined(String groupName) {

        if (user == null) {
            return false;
        }

        DataStore.Group group = findGroup(groupName);

        return group != null && group.memberIds.contains(user.id);
    }

    // ---------- Validation ----------

    public ValidationResult validate(
            String neighborhood, String groupName) {

        // Check whether a user is logged in
        if (user == null) {
            return ValidationResult.error(
                    GROUP,
                    "Please log in first.");
        }

        // Only Group Members can join groups
        if (!"Group Member".equals(user.role)) {
            return ValidationResult.error(
                    GROUP,
                    "Only a Group Member can join a group.");
        }

        // Check neighborhood selection
        if (neighborhood == null
                || neighborhood.equals(SELECT_NEIGHBORHOOD)) {

            return ValidationResult.error(
                    NEIGHBORHOOD,
                    "Please select a neighborhood.");
        }

        // Check group selection
        if (groupName == null
                || groupName.equals(SELECT_GROUP)) {

            return ValidationResult.error(
                    GROUP,
                    "Please select a group.");
        }

        // Find the selected group
        DataStore.Group group = findGroup(groupName);

        // Check whether the group exists in the selected neighborhood
        if (group == null
                || !group.neighborhood.equals(neighborhood)) {

            return ValidationResult.error(
                    GROUP,
                    "Please select a valid group.");
        }

        // Check whether the user has already joined
        if (isAlreadyJoined(groupName)) {

            return ValidationResult.error(
                    GROUP,
                    "You have already joined this group.");
        }

        // All checks passed
        return ValidationResult.ok();
    }

    // ---------- Joining a group ----------

    // Adds the current user's ID to the group's member list
    public void joinGroup(String groupName) {

        if (user == null) {
            return;
        }

        DataStore.Group group = findGroup(groupName);

        if (group != null) {
            group.memberIds.add(user.id);
        }
    }
}
