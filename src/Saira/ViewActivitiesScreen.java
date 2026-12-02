package Saira;
import Common.BaseScreen;
import javax.swing.*; // GUI components

// ViewActivitiesScreen (View)
// Shows the View Environmental Activities screen.
// All checks are done by ViewActivitiesController.
public class ViewActivitiesScreen extends BaseScreen {

    // The controller that validates the input of this screen
    private final ViewActivitiesController controller = new ViewActivitiesController();

    private final JComboBox<String> activityBox =
            createComboBox(ViewActivitiesController.SELECT_ACTIVITY);

    public ViewActivitiesScreen() {
        super("View Environmental Activities");

        // Fills the dropdown with activity titles
        for (String title : controller.getActivityTitles()) {
            activityBox.addItem(title);
        }

        // ---------- Form ----------
        JPanel card = createCard("View Environmental Activities");
        addSubtitle(card, "Select an activity to see its full information");
        addRow(card, 1, "Activity:", activityBox);

        JButton viewButton = createButton("View Details");
        JButton exitButton = createLightButton("Exit");
        addButtons(card, 2, viewButton, exitButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        viewButton.addActionListener(e -> {
            String selected = (String) activityBox.getSelectedItem();

            // The controller checks that a real activity is selected
            ValidationResult result = controller.validateSelection(selected);
            if (!result.valid) {
                showError(result.message);
                return;
            }

            // Opens the details window of the selected activity
            ActivityDetailsScreen details =
                    new ActivityDetailsScreen(controller.getActivity(selected));
            openChild(details);
            details.setVisible(true);
        });

        exitButton.addActionListener(e -> {
            if (confirm("Do you want to exit this screen?")) {
                dispose();
            }
        });
    }

    // Runs this screen on its own
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ViewActivitiesScreen().setVisible(true));
    }
}
