package Saira;
import Common.BaseScreen;
import Asma.DataStore;

import javax.swing.*; // GUI components
import java.awt.*;    // Sizes

// ActivityDetailsScreen (View)
// Shows the information of one activity (read-only).
// ActivityDetailsController provides the information.
public class ActivityDetailsScreen extends BaseScreen {

    public ActivityDetailsScreen(DataStore.Activity activity) {
        super("Activity Details");

        ActivityDetailsController controller = new ActivityDetailsController(activity);

        // The description can be long, so a text area is used
        JTextArea description = new JTextArea(controller.getDescription());
        description.setFont(FIELD_FONT);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setBackground(LIGHT_GREEN);
        JScrollPane scroll = new JScrollPane(description);
        scroll.setPreferredSize(new Dimension(FIELD_SIZE.width, 80));
        scroll.setBorder(BorderFactory.createLineBorder(LEAF_GREEN));

        // ---------- Form ----------
        JPanel card = createCard("Activity Details");
        addSubtitle(card, "Information about the selected activity");
        addRow(card, 1, "Activity ID:", createReadOnlyField(controller.getId()));
        addRow(card, 2, "Title:", createReadOnlyField(controller.getTitle()));
        addRow(card, 3, "Location:", createReadOnlyField(controller.getLocation()));
        addRow(card, 4, "Date:", createReadOnlyField(controller.getDate()));
        addRow(card, 5, "Status:", createReadOnlyField(controller.getStatus()));
        addRow(card, 6, "Description:", scroll);

        JButton closeButton = createLightButton("Close");
        addButtons(card, 7, closeButton);
        closeButton.addActionListener(e -> dispose());

        contentPanel.add(card);
    }

    // Runs this screen on its own, showing the first sample activity
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new ActivityDetailsScreen(DataStore.activities.get(0)).setVisible(true));
    }
}
