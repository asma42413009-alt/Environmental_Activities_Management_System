package Asma;
import Common.BaseScreen;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CreateGroup extends BaseScreen {

    private static int nextGroupId = 100;

    private JTextField groupIdField;
    private JTextField groupNameField;
    private JComboBox<String> neighborhoodBox;
    private JTextField dateField;

    public CreateGroup() {

        super("Create New Group");

        // Create common card
        JPanel card = createCard("Create New Group");

        // Group ID
        String groupId = String.valueOf(nextGroupId++);

        groupIdField = createReadOnlyField(groupId);

        // Group Name
        groupNameField = createTextField("[\\p{L} ]*");

        // Neighborhood
        String[] neighborhoods =
                new String[NeighborhoodData.getAll().size() + 1];

        neighborhoods[0] = "Select Neighborhood";

        for (int i = 0; i < NeighborhoodData.getAll().size(); i++) {
            neighborhoods[i + 1] =
                    NeighborhoodData.getAll().get(i).getName();
        }

        neighborhoodBox = createComboBox(neighborhoods);

        // Creation Date
        String currentDate = LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy")
        );

        dateField = createReadOnlyField(currentDate);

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
        submitButton.addActionListener(e -> submitGroup(groupId));

        // Cancel button
        cancelButton.addActionListener(e -> dispose());

        // Add card to the center of the screen
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;

        contentPanel.add(card, gbc);

        setVisible(true);
    }

    // Handles group submission
    private void submitGroup(String groupId) {

        String groupName = groupNameField.getText().trim();

        String neighborhood =
                neighborhoodBox.getSelectedItem().toString();

        String currentDate = dateField.getText();

        // Validate Group Name
        if (groupName.isEmpty()) {
            showError("Please enter a Group Name.");
            return;
        }

        if (!groupName.matches("[\\p{L} ]+")) {
            showError(
                    "Group Name must contain only alphabets and spaces."
            );
            return;
        }

        // Validate Neighborhood
        if (neighborhood.equals("Select Neighborhood")) {
            showError("Please select a Neighborhood.");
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
