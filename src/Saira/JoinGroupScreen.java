package Saira;
import Common.BaseScreen;
import javax.swing.*; // GUI components

// JoinGroupScreen (View)
// Shows the Join Group screen. All checks are done by JoinGroupController.
public class JoinGroupScreen extends BaseScreen {

    // The controller that validates the input of this screen
    private final JoinGroupController controller = new JoinGroupController();

    private final JComboBox<String> neighborhoodBox =
            createComboBox(JoinGroupController.SELECT_NEIGHBORHOOD);
    private final JComboBox<String> groupBox = createComboBox(JoinGroupController.SELECT_GROUP);
    private final JButton joinButton = createButton("Join Group");

    public JoinGroupScreen() {
        super("Join Group");

        // Fills the neighborhood dropdown
        for (String neighborhood : controller.getNeighborhoods()) {
            neighborhoodBox.addItem(neighborhood);
        }
        groupBox.setEnabled(false); // Enabled after a neighborhood is selected

        // ---------- Form ----------
        JPanel card = createCard("Join Environmental Group");
        addSubtitle(card, "Select your neighborhood and then the group you want to join");
        addRow(card, 1, "User ID:", createReadOnlyField(controller.getUserId()));
        addRow(card, 2, "User Name:", createReadOnlyField(controller.getUserName()));
        addRow(card, 3, "Date:", createReadOnlyField(controller.getTodayDate()));
        addRow(card, 4, "Neighborhood:", neighborhoodBox);
        addRow(card, 5, "Select Group:", groupBox);

        JButton cancelButton = createLightButton("Cancel");
        addButtons(card, 6, joinButton, cancelButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        neighborhoodBox.addActionListener(e -> loadGroups());
        groupBox.addActionListener(e -> updateJoinButton());
        joinButton.addActionListener(e -> joinGroup());

        cancelButton.addActionListener(e -> {
            if (confirm("Do you want to cancel?")) {
                dispose();
            }
        });
    }

    // Shows only the groups of the selected neighborhood
    private void loadGroups() {
        groupBox.removeAllItems();
        groupBox.addItem(JoinGroupController.SELECT_GROUP);

        for (String name : controller.getGroupNames((String) neighborhoodBox.getSelectedItem())) {
            groupBox.addItem(name);
        }
        groupBox.setEnabled(neighborhoodBox.getSelectedIndex() > 0);
        updateJoinButton();
    }

    // Shows "Joined" (disabled) if the user is already in the selected group
    private void updateJoinButton() {
        boolean joined = controller.isAlreadyJoined((String) groupBox.getSelectedItem());
        joinButton.setText(joined ? "Joined" : "Join Group");
        joinButton.setEnabled(!joined);
    }

    // Runs when the Join Group button is clicked
    private void joinGroup() {
        String neighborhood = (String) neighborhoodBox.getSelectedItem();
        String groupName = (String) groupBox.getSelectedItem();

        // The controller checks the selected values
        ValidationResult result = controller.validate(neighborhood, groupName);
        if (!result.valid) {
            showError(result.message);
            return;
        }

        // Asks for confirmation, then asks the controller to join the group
        if (confirm("Do you want to join the " + groupName + "?")) {
            controller.joinGroup(groupName);
            showSuccess("You have successfully joined the group!");
            updateJoinButton();
        }
    }

    // Runs this screen on its own
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JoinGroupScreen().setVisible(true));
    }
}
