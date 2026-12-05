
package Asma;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CreateGroupController {

    private static int nextGroupId = 100;

    private final String groupId;
    private final String creationDate;

    public CreateGroupController() {

        // Generate a new group ID
        groupId = String.valueOf(nextGroupId++);

        // Generate current date
        creationDate = LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy")
        );
    }

    // Return generated group ID
    public String getGroupId() {
        return groupId;
    }

    // Return current creation date
    public String getCreationDate() {
        return creationDate;
    }

    // Return all available neighborhoods
    public String[] getNeighborhoods() {

        String[] neighborhoods =
                new String[NeighborhoodData.getAll().size() + 1];

        neighborhoods[0] = "Select Neighborhood";

        for (int i = 0; i < NeighborhoodData.getAll().size(); i++) {
            neighborhoods[i + 1] =
                    NeighborhoodData.getAll().get(i).getName();
        }

        return neighborhoods;
    }

    // Validate group details
    public String validateGroup(String groupName, String neighborhood) {

        if (groupName.isEmpty()) {
            return "Please enter a Group Name.";
        }

        if (!groupName.matches("[\\p{L} ]+")) {
            return "Group Name must contain only alphabets and spaces.";
        }

        if (neighborhood.equals("Select Neighborhood")) {
            return "Please select a Neighborhood.";
        }

        return null;
    }
}
