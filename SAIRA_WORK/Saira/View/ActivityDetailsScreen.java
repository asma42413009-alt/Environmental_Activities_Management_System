
package Saira.View;

import Common.View.BaseScreen;
import Saira.Controller.ActivityDetailsController;
import Saira.Model.ActivityModel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

// ActivityDetailsScreen (View)
// Shows the information of ONE activity (read-only).
// ActivityDetailsController provides the information.
public class ActivityDetailsScreen extends BaseScreen {

    public ActivityDetailsScreen(ActivityModel.Activity activity) {

        super("Activity Details");

        // Create controller
        ActivityDetailsController controller =
                new ActivityDetailsController(activity);

        // The description can be long, so a text area with a scroll bar is used
        JTextArea description = new JTextArea(controller.getDescription());
        description.setFont(FIELD_FONT);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setBackground(LIGHT_GREEN);
        description.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setPreferredSize(new Dimension(FIELD_SIZE.width, 80));
        descriptionScroll.setBorder(BorderFactory.createLineBorder(LEAF_GREEN));

        // ---------- Form ----------
        JPanel card = createCard("Activity Details");
        addSubtitle(card, "Information about the selected activity");
        addRow(card, 1, "Activity ID:", createReadOnlyField(controller.getId()));
        addRow(card, 2, "Title:", createReadOnlyField(controller.getTitle()));
        addRow(card, 3, "Location:", createReadOnlyField(controller.getLocation()));
        addRow(card, 4, "Date:", createReadOnlyField(controller.getDate()));
        addRow(card, 5, "Status:", createReadOnlyField(controller.getStatus()));
        addRow(card, 6, "Description:", descriptionScroll);

        JButton closeButton = createLightButton("Close");
        addButtons(card, 7, closeButton);

        closeButton.addActionListener(e -> dispose());

        contentPanel.add(card);

        setVisible(true);
    }

    // Runs this screen independently, showing a sample activity.
    // (No database is needed because the activity is given to the screen.)
    public static void main(String[] args) {

        ActivityModel.Activity sample = new ActivityModel.Activity(
                1,
                "Tree Plantation Drive",
                "G-10 Park, Islamabad",
                LocalDate.now().plusDays(10),
                "Upcoming",
                "Volunteers will plant trees in the neighborhood park."
        );

        SwingUtilities.invokeLater(
                () -> new ActivityDetailsScreen(sample)
        );
    }
}
