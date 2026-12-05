
package Asma;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// AddActivityController (Controller)
// Handles activity ID, date/time and input validation.
public class AddActivityController {

    private static int nextActivityId = 100;

    private final String activityId;
    private final String dateTime;

    public AddActivityController() {

        // Generate activity ID
        activityId = String.valueOf(nextActivityId++);

        // Generate current date and time
        dateTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
        );
    }

    // Returns the activity ID
    public String getActivityId() {
        return activityId;
    }

    // Returns the creation date and time
    public String getDateTime() {
        return dateTime;
    }

    // Validates activity information
    public String validateActivity(String activityName,
                                   String activityDescription) {

        if (activityName.isEmpty()) {
            return "Please enter the activity name.";
        }

        if (!activityName.matches("[\\p{L} ]+")) {
            return "Activity name can only contain letters and spaces.";
        }

        if (activityDescription.isEmpty()) {
            return "Please enter the activity description.";
        }

        return null;
    }
}
