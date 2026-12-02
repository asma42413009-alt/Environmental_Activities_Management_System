package Saira;
import Asma.DataStore;

import java.util.ArrayList;
import java.util.List;

// ViewGroupsController (Controller)
// Contains the logic and the privacy rules of the View Neighborhoods and Groups screen.
//
// Privacy rules:
//   - Everyone sees neighborhood names, group names and member counts.
//   - Member NAMES are shown only to the Admin, the leader of the group, and members of the group.
//   - Member IDs are shown only to the Admin and the leader of the group.
public class ViewGroupsController {

    // First line of the neighborhood dropdown (shows all groups)
    public static final String ALL_NEIGHBORHOODS = "All Neighborhoods";

    public String[] getNeighborhoods() {
        return DataStore.NEIGHBORHOODS;
    }

    // Groups of the selected neighborhood (or all groups for "All Neighborhoods")
    public List<DataStore.Group> getGroups(String neighborhood) {
        List<DataStore.Group> result = new ArrayList<>();
        for (DataStore.Group group : DataStore.groups) {
            if (neighborhood == null || neighborhood.equals(ALL_NEIGHBORHOODS)
                    || group.neighborhood.equals(neighborhood)) {
                result.add(group);
            }
        }
        return result;
    }

    // Checks that a row of the table is selected (-1 means nothing is selected)
    public ValidationResult validateRowSelected(int row) {
        if (row < 0) {
            return ValidationResult.error("group", "Please select a group from the table.");
        }
        return ValidationResult.ok();
    }

    // Checks whether the current user may see the members of this group.
    // If not, the result message explains why (the screen shows it as information).
    public ValidationResult checkMemberAccess(DataStore.Group group) {
        DataStore.User user = DataStore.currentUser;

        // Nobody logged in
        if (user == null) {
            return ValidationResult.error("access", "Please log in to view group members.");
        }

        // Not the Admin, not the leader, and not a member of this group
        if (!user.role.equals("Admin") && group.leaderId != user.id
                && !group.memberIds.contains(user.id)) {
            return ValidationResult.error("access",
                    "Member details are private. Join this group to see member names.");
        }

        // The group is empty
        if (group.memberIds.isEmpty()) {
            return ValidationResult.error("access", "This group has no members yet.");
        }
        return ValidationResult.ok();
    }

    // Builds the member list (HTML text). IDs are included only for the Admin and the leader.
    // Call this only after checkMemberAccess() returned ok.
    public String buildMemberList(DataStore.Group group) {
        DataStore.User user = DataStore.currentUser;
        boolean showIds = user.role.equals("Admin") || group.leaderId == user.id;

        StringBuilder list = new StringBuilder("<b>" + group.name + "</b><br><br>");
        for (int id : group.memberIds) {
            if (showIds) {
                list.append(id).append(" - ");
            }
            list.append(DataStore.findById(id).name).append("<br>");
        }
        return list.toString();
    }
}
