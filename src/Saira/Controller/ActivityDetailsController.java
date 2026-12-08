
package Saira.Controller;

import Saira.Model.ActivityModel;

public class ActivityDetailsController {

    private final ActivityModel.Activity activity;

    public ActivityDetailsController(ActivityModel.Activity activity) {
        this.activity = activity;
    }

    public int getId() {
        return activity.getId();
    }

    public String getTitle() {
        return activity.getTitle();
    }

    public String getType() {
        return activity.getType() == null ? "Not Provided" : activity.getType();
    }

    public String getLocation() {
        return activity.getLocation() == null ? "Not Provided" : activity.getLocation();
    }

    public String getDate() {
        return activity.getDateText().isEmpty()
                ? "Not Provided" : activity.getDateText();
    }

    public String getTime() {
        return activity.getTimeText().isEmpty()
                ? "Not Provided" : activity.getTimeText();
    }

    public String getStatus() {
        return activity.getStatus() == null ? "Not Provided" : activity.getStatus();
    }

    public String getDescription() {
        return activity.getDescription() == null
                ? "No description available" : activity.getDescription();
    }
}
