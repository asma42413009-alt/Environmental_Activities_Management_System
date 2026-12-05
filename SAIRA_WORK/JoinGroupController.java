import java.time.LocalDate;                // Today's date
import java.time.format.DateTimeFormatter; // Date format
import java.util.ArrayList;
import java.util.List;

// JoinGroupController (Controller)
// Contains all validation and logic of the Join Group screen.
public class JoinGroupController {

    // First (not selectable) lines of the dropdowns
    public static final String SELECT_NEIGHBORHOOD = "Select Neighborhood";
    public static final String SELECT_GROUP = "Select Group";

    // Names of the fields (used by the screen if it wants to mark a field)
    public static final String NEIGHBORHOOD = "neighborhood";
    public static final String GROUP = "group";

    private final DataStore.User user; // The user who wants to join

    // If the screen is run alone (nobody logged in), the demo member is used
    public JoinGroupController() {
        user = (DataStore.currentUser != null)
                ? DataStore.currentUser
                : DataStore.findByEmail("member@eams.com");
    }

    // ---------- Information shown in the read-only fields ----------

    public String getUserId() {
        return String.valueOf(user.id);
    }

    public String getUserName() {
        return user.name;
    }

    // Today's date in dd-MM-yyyy format
    public String getTodayDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    // ---------- Information for the dropdowns ----------

    public String[] getNeighborhoods() {
        return DataStore.NEIGHBORHOODS;
    }

    // Names of the groups that belong to the given neighborhood
    public List<String> getGroupNames(String neighborhood) {
        List<String> names = new ArrayList<>();
        for (DataStore.Group group : DataStore.groups) {
            if (group.neighborhood.equals(neighborhood)) {
                names.add(group.name);
            }
        }
        return names;
    }

    // Returns the group with this name, or null if there is none
    private DataStore.Group findGroup(String groupName) {
        for (DataStore.Group group : DataStore.groups) {
            if (group.name.equals(groupName)) {
                return group;
            }
        }
        return null;
    }

    // True if the user is already a member of this group
    public boolean isAlreadyJoined(String groupName) {
        DataStore.Group group = findGroup(groupName);
        return group != null && group.memberIds.contains(user.id);
    }

    // ---------- Validation and action ----------

    // Checks the selected values. Stops at the first mistake.
    public ValidationResult validate(String neighborhood, String groupName) {

        // Check 1: only a Group Member can join
        if (!user.role.equals("Group Member")) {
            return ValidationResult.error(GROUP, "Only a Group Member can join a group.");
        }
        // Check 2: a neighborhood must be selected
        if (neighborhood == null || neighborhood.equals(SELECT_NEIGHBORHOOD)) {
            return ValidationResult.error(NEIGHBORHOOD, "Please select a neighborhood.");
        }
        // Check 3: a group must be selected
        if (groupName == null || groupName.equals(SELECT_GROUP) || findGroup(groupName) == null) {
            return ValidationResult.error(GROUP, "Please select a group.");
        }
        // Check 4: the user must not have joined this group before
        if (isAlreadyJoined(groupName)) {
            return ValidationResult.error(GROUP, "You have already joined this group.");
        }
        return ValidationResult.ok();
    }

    // Adds the user to the group. Call this only after validate() returned ok.
    public void joinGroup(String groupName) {
        findGroup(groupName).memberIds.add(user.id);
    }
}
