package Saira;
import Asma.DataStore;

import java.time.LocalDate;                // Gets today's date
import java.time.format.DateTimeFormatter; // Formats the date
import java.util.ArrayList;                // Creates a list
import java.util.List;                     // Uses List

// JoinGroupController (Controller)
// Handles the information, validation, and joining logic for the Join Group screen.
public class JoinGroupController {

    // Default text displayed before the user selects an option
    public static final String SELECT_NEIGHBORHOOD = "Select Neighborhood";
    public static final String SELECT_GROUP = "Select Group";

    // Field names used by the screen to identify validation errors
    public static final String NEIGHBORHOOD = "neighborhood";
    public static final String GROUP = "group";

    // Stores the user who wants to join a group
    private final DataStore.User user;

    // Constructor
    // Gets the currently logged-in user.
    // If no user is logged in, the demo member is used.
    public JoinGroupController() {
        user = (DataStore.currentUser != null)
                ? DataStore.currentUser
                : DataStore.findByEmail("member@eams.com");
    }

    // ---------- Information for read-only fields ----------

    // Returns the logged-in user's ID
    public String getUserId() {
        return String.valueOf(user.id);
    }

    // Returns the logged-in user's name
    public String getUserName() {
        return user.name;
    }

    // Returns today's date in dd-MM-yyyy format
    public String getTodayDate() {
        return LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    // ---------- Information for dropdowns ----------

    // Returns the available neighborhood names
    public String[] getNeighborhoods() {
        return DataStore.NEIGHBORHOODS;
    }

    // Returns the names of groups belonging to the selected neighborhood
    public List<String> getGroupNames(String neighborhood) {

        List<String> names = new ArrayList<>();

        // Check every group and add matching groups to the list
        for (DataStore.Group group : DataStore.groups) {
            if (group.neighborhood.equals(neighborhood)) {
                names.add(group.name);
            }
        }

        return names;
    }

    // Finds a group by its name.
    // Returns null if the group does not exist.
    private DataStore.Group findGroup(String groupName) {

        for (DataStore.Group group : DataStore.groups) {
            if (group.name.equals(groupName)) {
                return group;
            }
        }

        return null;
    }

    // Checks whether the current user is already a member of this group
    public boolean isAlreadyJoined(String groupName) {

        DataStore.Group group = findGroup(groupName);

        return group != null && group.memberIds.contains(user.id);
    }

    // ---------- Validation and joining action ----------

    // Checks the user's selections before allowing them to join
    public ValidationResult validate(String neighborhood, String groupName) {

        // Check 1: Only Group Members are allowed to join groups
        if (!user.role.equals("Group Member")) {
            return ValidationResult.error(
                    GROUP,
                    "Only a Group Member can join a group.");
        }

        // Check 2: The user must select a neighborhood
        if (neighborhood == null
                || neighborhood.equals(SELECT_NEIGHBORHOOD)) {

            return ValidationResult.error(
                    NEIGHBORHOOD,
                    "Please select a neighborhood.");
        }

        // Check 3: The user must select a valid group
        if (groupName == null
                || groupName.equals(SELECT_GROUP)
                || findGroup(groupName) == null) {

            return ValidationResult.error(
                    GROUP,
                    "Please select a group.");
        }

        // Check 4: The user must not already belong to this group
        if (isAlreadyJoined(groupName)) {
            return ValidationResult.error(
                    GROUP,
                    "You have already joined this group.");
        }

        // All validation checks passed
        return ValidationResult.ok();
    }

    // Adds the current user's ID to the selected group's member list.
    // This method should be called only after successful validation.
    public void joinGroup(String groupName) {

        DataStore.Group group = findGroup(groupName);

        if (group != null) {
            group.memberIds.add(user.id);
        }
    }
}
