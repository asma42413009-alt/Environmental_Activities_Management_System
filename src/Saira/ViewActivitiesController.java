package Saira;
import Asma.DataStore;
import java.util.ArrayList;
import java.util.List;

// ViewActivitiesController (Controller)
// Contains all validation and logic of the View Environmental Activities screen.
public class ViewActivitiesController {

    // First (not selectable) line of the dropdown
    public static final String SELECT_ACTIVITY = "Select Activity";

    // Names of all activities, for the dropdown
    public List<String> getActivityTitles() {
        List<String> titles = new ArrayList<>();
        for (DataStore.Activity activity : DataStore.activities) {
            titles.add(activity.title);
        }
        return titles;
    }

    // Checks that a real activity is selected (not the "Select Activity" line)
    public ValidationResult validateSelection(String selectedTitle) {
        if (selectedTitle == null || selectedTitle.equals(SELECT_ACTIVITY)
                || getActivity(selectedTitle) == null) {
            return ValidationResult.error("activity", "Please select an activity.");
        }
        return ValidationResult.ok();
    }

    // Returns the activity with this title, or null if there is none
    public DataStore.Activity getActivity(String title) {
        for (DataStore.Activity activity : DataStore.activities) {
            if (activity.title.equals(title)) {
                return activity;
            }
        }
        return null;
    }
}
