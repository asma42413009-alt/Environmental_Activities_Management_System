package Saira;
import Asma.DataStore;
// ActivityDetailsController (Controller)
// Gives the Activity Details screen the information of one activity.
// This screen has no input, so it has nothing to validate.
public class ActivityDetailsController {

    private final DataStore.Activity activity; // The activity to be shown

    public ActivityDetailsController(DataStore.Activity activity) {
        this.activity = activity;
    }

    public String getId() { return activity.id; }
    public String getTitle() { return activity.title; }
    public String getLocation() { return activity.location; }
    public String getDate() { return activity.date; }
    public String getStatus() { return activity.status; }
    public String getDescription() { return activity.description; }
}
