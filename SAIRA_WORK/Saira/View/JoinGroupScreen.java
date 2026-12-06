
package Saira.View;

import Asma.DataStore;
import Common.Model.LoginModel;
import Common.View.BaseScreen;
import Saira.Controller.JoinGroupController;

import javax.swing.*;
import java.sql.SQLException;

// JoinGroupScreen (View)
// Shows the Join Group screen.
// All checks are done by JoinGroupController and
// all data comes from the database through the controller.
public class JoinGroupScreen extends BaseScreen {

    // The controller that provides the data and checks of this screen
    private final JoinGroupController controller;

    private JComboBox<String> neighborhoodBox;
    private JComboBox<String> groupBox;
    private JButton joinButton;

    public JoinGroupScreen() {

        super("Join Group");

        // Create controller
        controller = new JoinGroupController();

        // ---------- Dropdowns ----------
        // The neighborhood dropdown is filled from the database
        neighborhoodBox = createComboBox(JoinGroupController.SELECT_NEIGHBORHOOD);
        try {
            neighborhoodBox.removeAllItems();
            for (String neighborhood : controller.getNeighborhoods()) {
                neighborhoodBox.addItem(neighborhood);
            }
        } catch (SQLException ex) {
            neighborhoodBox.removeAllItems();
            neighborhoodBox.addItem(JoinGroupController.SELECT_NEIGHBORHOOD);
            showError("Could not load the neighborhoods.<br>" + ex.getMessage());
        }

        // The group dropdown is enabled after a neighborhood is selected
        groupBox = createComboBox(JoinGroupController.SELECT_GROUP);
        groupBox.setEnabled(false);

        // ---------- Form ----------
        JPanel card = createCard("Join Environmental Group");
        addSubtitle(card, "Select your neighborhood and then the group you want to join");
        addRow(card, 1, "User ID:", createReadOnlyField(controller.getUserId()));
        addRow(card, 2, "User Name:", createReadOnlyField(controller.getUserName()));
        addRow(card, 3, "Date:", createReadOnlyField(controller.getTodayDate()));
        addRow(card, 4, "Neighborhood:", neighborhoodBox);
        addRow(card, 5, "Select Group:", groupBox);

        joinButton = createButton("Join Group");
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

        setVisible(true);
    }

    // Shows only the groups of the selected neighborhood
    private void loadGroups() {

        groupBox.removeAllItems();
        groupBox.addItem(JoinGroupController.SELECT_GROUP);

        // Position 0 is "Select Neighborhood", so there are no groups to load
        if (neighborhoodBox.getSelectedIndex() > 0) {
            try {
                String neighborhood = (String) neighborhoodBox.getSelectedItem();

                for (String name : controller.getGroupNames(neighborhood)) {
                    groupBox.addItem(name);
                }
            } catch (SQLException ex) {
                showError("Could not load the groups.<br>" + ex.getMessage());
            }
        }

        groupBox.setEnabled(neighborhoodBox.getSelectedIndex() > 0);
        updateJoinButton();
    }

    // Shows "Joined" (disabled) if the user is already in the selected group
    private void updateJoinButton() {

        boolean joined = false;

        try {
            joined = controller.isAlreadyJoined(
                    (String) neighborhoodBox.getSelectedItem(),
                    (String) groupBox.getSelectedItem());
        } catch (SQLException ex) {
            // The check is only for the button text. The real check is made when joining.
            ex.printStackTrace();
        }

        joinButton.setText(joined ? "Joined" : "Join Group");
        joinButton.setEnabled(!joined);
    }

    // Runs when the Join Group button is clicked
    private void joinGroup() {

        String neighborhood = (String) neighborhoodBox.getSelectedItem();
        String groupName = (String) groupBox.getSelectedItem();

        // The controller checks the user and the selected values
        String error = controller.validateJoin(neighborhood, groupName);

        if (error != null) {
            showError(error);
            return;
        }

        // Ask for confirmation before joining
        if (!confirm("Do you want to join the " + groupName + "?")) {
            return;
        }

        try {
            // The controller saves the membership through the Model
            String joinError = controller.joinGroup(neighborhood, groupName);

            if (joinError != null) {
                showError(joinError);
            } else {
                showSuccess("You have successfully joined the group!");
            }

            updateJoinButton();

        } catch (SQLException ex) {
            showError("Could not join the group.<br>" + ex.getMessage());
        }
    }

    // Runs this screen independently
    public static void main(String[] args) {

        // FOR TESTING ONLY: if nobody is logged in, the demo member is logged in
        // so that this screen can be tried alone. Login does this in the real program.
        if (DataStore.currentUser == null) {
            try {
                DataStore.currentUser =
                        new LoginModel().authenticate("member@eams.com", "member123");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }

        SwingUtilities.invokeLater(
                () -> new JoinGroupScreen()
        );
    }
}
