
package Asma;

import Common.BaseScreen;
import javax.swing.*;
import java.awt.*;

public class CreateGroup extends BaseScreen {

    private final CreateGroupController controller;

    private JTextField groupIdField;
    private JTextField groupNameField;
    private JComboBox<String> neighborhoodBox;
    private JTextField dateField;

    public CreateGroup() {

        super("Create New Group");

        // Create controller
        controller = new CreateGroupController();

        // Create common card
        JPanel card = createCard("Create New Group");

        // Group ID
        groupIdField = createReadOnlyField(
                controller.getGroupId()
        );

        // Group Name
        groupNameField = createTextField("[\\p{L} ]*");

        // Neighborhood
        neighborhoodBox = createComboBox(
                controller.getNeighborhoods()
        );

        // Creation Date
        dateField = createReadOnlyField(
                controller.getCreationDate()
        );

        // Add form rows
        addRow(card, 0, "Group ID:", groupIdField);
        addRow(card, 1, "Group Name:", groupNameField);
        addRow(card, 2, "Neighborhood:", neighborhoodBox);
        addRow(card, 3, "Group Creation Date:", dateField);

        // Buttons
        JButton submitButton = createButton("Submit");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 4, submitButton, cancelButton);

        // Submit button
        submitButton.addActionListener(e -> submitGroup());

        // Cancel button
        cancelButton.addActionListener(e -> dispose());

        // Add card to center of screen
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;

        contentPanel.add(card, gbc);

        setVisible(true);
    }

    // Handles group submission
    private void submitGroup() {

        String groupId = controller.getGroupId();

        String groupName = groupNameField.getText().trim();

        String neighborhood =
                neighborhoodBox.getSelectedItem().toString();

        String currentDate = controller.getCreationDate();

        // Validate group details using controller
        String error = controller.validateGroup(
                groupName,
                neighborhood
        );

        if (error != null) {
            showError(error);
            return;
        }

        // Confirmation message
        String message =
                "Please confirm your group details:\n\n"
                + "Group ID: " + groupId + "\n"
                + "Group Name: " + groupName + "\n"
                + "Neighborhood: " + neighborhood + "\n"
                + "Creation Date: " + currentDate;

        String[] options = {
            "Edit Group",
            "Save and Exit"
        };

        int choice = JOptionPane.showOptionDialog(
                this,
                message,
                "Confirm Group Details",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            // Keep form open for editing
        }

        else if (choice == 1) {

            showSuccess("Group Saved Successfully!");

            dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CreateGroup());
    }
}
