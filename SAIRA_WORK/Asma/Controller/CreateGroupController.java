
package Asma.Controller;

import Asma.DataStore;
import Asma.Model.NeighborhoodModel;
import Asma.Model.CreateGroupModel;

import java.sql.SQLException;

public class CreateGroupController {

    private final CreateGroupModel model;
    private final NeighborhoodModel neighborhoodModel;

    public CreateGroupController() {
        model = new CreateGroupModel();
        neighborhoodModel = new NeighborhoodModel();
    }

    // Return all available neighborhoods
    public String[] getNeighborhoods() {

    var allNeighborhoods = neighborhoodModel.getAll();

    String[] neighborhoods = new String[allNeighborhoods.size() + 1];

    neighborhoods[0] = "Select Neighborhood";

    for (int i = 0; i < allNeighborhoods.size(); i++) {
        neighborhoods[i + 1] = allNeighborhoods.get(i).getName();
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

        if (groupName.length() > 100) {
            return "Group Name cannot exceed 100 characters.";
        }

        if (neighborhood.equals("Select Neighborhood")) {
            return "Please select a Neighborhood.";
        }

        return null;
    }

    // Save group through Model
    public int saveGroup(String groupName,
                         String neighborhood) throws SQLException {

        int createdBy = DataStore.currentUser.id;

        return model.saveGroup(
                groupName,
                neighborhood,
                createdBy
        );
    }
}
