
package Asma;

// AddNeighborhoodController (Controller)
// Handles validation and saving neighborhood information.

public class AddNeighborhoodController {

    // Validates neighborhood information
    public String validateNeighborhood(String name, String description) {

        if (name.isEmpty()) {
            return "Please enter a neighborhood name.";
        }

        if (!name.matches("[\\p{L}0-9 -]+")) {
            return "Neighborhood name can contain letters, numbers, spaces and hyphens only.";
        }

        if (description.isEmpty()) {
            return "Please enter a description.";
        }

        if (description.length() > 150) {
            return "Description cannot exceed 150 characters.";
        }

        if (NeighborhoodData.findByName(name) != null) {
            return "This neighborhood already exists.";
        }

        return null;
    }

    // Saves neighborhood in MySQL database
    public void saveNeighborhood(String name, String description) {
        NeighborhoodData.addNeighborhood(name, description);
    }
}
