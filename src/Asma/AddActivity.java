package Asma;

import Common.BaseScreen;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AddActivity extends BaseScreen {

        private static int nextActivityId = 100;

        private JTextField activityIdField;
        private JTextField activityNameField;
        private JTextArea activityDescriptionArea;
        private JTextField dateTimeField;

        private static final int DIALOG_WIDTH = 500;

        public AddActivity() {
                super("Add Activity");

                JPanel card = createCard("Add New Activity");

                // Activity ID
                activityIdField = createReadOnlyField(
                                String.valueOf(nextActivityId++));

                // Activity Name
                activityNameField = createTextField("[\\p{L} ]*");

                // Activity Description
                activityDescriptionArea = new JTextArea(4, 20);
                activityDescriptionArea.setFont(FIELD_FONT);
                activityDescriptionArea.setLineWrap(true);
                activityDescriptionArea.setWrapStyleWord(true);

                // Limit description to 300 characters
                activityDescriptionArea.setDocument(new PlainDocument() {
                        @Override
                        public void insertString(int offset, String text,
                                        AttributeSet attributes)
                                        throws BadLocationException {

                                if (text != null && getLength() + text.length() <= 300) {
                                        super.insertString(offset, text, attributes);
                                }
                        }
                });

                JScrollPane descriptionScroll = new JScrollPane(
                                activityDescriptionArea);

                descriptionScroll.setPreferredSize(
                                new Dimension(FIELD_SIZE.width, 100));

                // Restore the description box border
                descriptionScroll.setBorder(
                                BorderFactory.createLineBorder(new Color(145, 190, 145)));

                // Date and Time
                String currentDateTime = LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));

                dateTimeField = createReadOnlyField(currentDateTime);

                // Add fields to card
                addRow(card, 0, "Activity ID:", activityIdField);
                addRow(card, 1, "Activity Name:", activityNameField);
                addRow(card, 2, "Description:", descriptionScroll);
                addRow(card, 3, "Date/Time Created:", dateTimeField);

                // Buttons
                JButton submitButton = createButton("Submit");
                JButton cancelButton = createLightButton("Cancel");

                addButtons(card, 4, submitButton, cancelButton);

                submitButton.addActionListener(e -> submitActivity());
                cancelButton.addActionListener(e -> dispose());
                contentPanel.add(card);
                setVisible(true);
        }

        private void submitActivity() {

                String activityId = activityIdField.getText();
                String activityName = activityNameField.getText().trim();
                String activityDescription = activityDescriptionArea.getText().trim();
                String currentDateTime = dateTimeField.getText();

                // Validation
                if (activityName.isEmpty()) {
                        showError("Please enter the activity name.");
                        return;
                }

                if (!activityName.matches("[\\p{L} ]+")) {
                        showError("Activity name can only contain letters and spaces.");
                        return;
                }

                if (activityDescription.isEmpty()) {
                        showError("Please enter the activity description.");
                        return;
                }

                // Confirmation dialog
                int choice = showConfirmationDialog(
                                activityId,
                                activityName,
                                activityDescription,
                                currentDateTime);

                if (choice == 0) {
                        // Edit Activity
                        return;
                }

                if (choice == 1) {
                        showSuccess("Activity Saved Successfully!");
                        dispose();
                }
        }

        private int showConfirmationDialog(
                        String activityId,
                        String activityName,
                        String activityDescription,
                        String currentDateTime) {

                JPanel confirmationPanel = new JPanel();
                confirmationPanel.setLayout(
                                new BoxLayout(confirmationPanel, BoxLayout.Y_AXIS));
                confirmationPanel.setBackground(Color.WHITE);
                confirmationPanel.setBorder(
                                BorderFactory.createEmptyBorder(15, 15, 15, 15));

                // Heading
                JLabel heading = new JLabel("Please Confirm Activity Details");
                heading.setFont(HEADING_FONT);
                heading.setAlignmentX(Component.LEFT_ALIGNMENT);

                confirmationPanel.add(heading);
                confirmationPanel.add(Box.createVerticalStrut(15));

                // Details panel
                JPanel detailsPanel = new JPanel(new GridBagLayout());
                detailsPanel.setBackground(Color.WHITE);

                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(7, 5, 7, 5);
                gbc.anchor = GridBagConstraints.NORTHWEST;
                gbc.fill = GridBagConstraints.HORIZONTAL;

                // Activity ID
                addConfirmationRow(
                                detailsPanel, gbc, 0, "Activity ID:", activityId);

                // Activity Name
                addConfirmationRow(
                                detailsPanel, gbc, 1, "Activity Name:", activityName);

                // Date and Time
                addConfirmationRow(
                                detailsPanel, gbc, 2, "Date/Time Created:", currentDateTime);

                // Description label
                JLabel descriptionLabel = new JLabel("Description:");
                descriptionLabel.setFont(LABEL_FONT);

                gbc.gridx = 0;
                gbc.gridy = 3;
                gbc.weightx = 0;
                detailsPanel.add(descriptionLabel, gbc);

                // Description text
                JTextArea descriptionText = new JTextArea(activityDescription);
                descriptionText.setFont(FIELD_FONT);
                descriptionText.setForeground(Color.DARK_GRAY);
                descriptionText.setBackground(Color.WHITE);
                descriptionText.setEditable(false);
                descriptionText.setLineWrap(true);
                descriptionText.setWrapStyleWord(true);
                descriptionText.setBorder(null);

                // Set width and calculate required height
                int descriptionWidth = 270;

                descriptionText.setSize(
                                new Dimension(descriptionWidth, Short.MAX_VALUE));

                int descriptionHeight = descriptionText.getPreferredSize().height;

                descriptionText.setPreferredSize(
                                new Dimension(descriptionWidth, descriptionHeight));

                gbc.gridx = 1;
                gbc.gridy = 3;
                gbc.weightx = 1;
                gbc.fill = GridBagConstraints.HORIZONTAL;

                detailsPanel.add(descriptionText, gbc);

                confirmationPanel.add(detailsPanel);

                // Dialog buttons
                String[] options = {
                                "Edit Activity",
                                "Save and Exit"
                };

                JOptionPane optionPane = new JOptionPane(
                                confirmationPanel,
                                JOptionPane.PLAIN_MESSAGE,
                                JOptionPane.DEFAULT_OPTION,
                                null,
                                options,
                                options[0]);

                JDialog dialog = optionPane.createDialog(
                                this,
                                "Confirm Activity");

                dialog.setSize(
                                DIALOG_WIDTH,
                                Math.max(300, descriptionHeight + 230));

                dialog.setResizable(false);
                dialog.setLocationRelativeTo(this);
                dialog.setVisible(true);

                Object selectedOption = optionPane.getValue();

                if (selectedOption == null) {
                        return -1;
                }

                if (selectedOption.equals(options[0])) {
                        return 0;
                }

                if (selectedOption.equals(options[1])) {
                        return 1;
                }

                return -1;
        }

        // Adds a label and its value to the confirmation dialog
        private void addConfirmationRow(
                        JPanel panel,
                        GridBagConstraints gbc,
                        int row,
                        String labelText,
                        String valueText) {

                JLabel label = new JLabel(labelText);
                label.setFont(LABEL_FONT);

                JLabel value = new JLabel(
                                "<html><div style='width:260px;'>"
                                                + valueText.replace("&", "&amp;")
                                                                .replace("<", "&lt;")
                                                                .replace(">", "&gt;")
                                                                .replace("\n", "<br>")
                                                + "</div></html>");

                value.setFont(FIELD_FONT);
                value.setForeground(Color.DARK_GRAY);

                gbc.gridx = 0;
                gbc.gridy = row;
                gbc.weightx = 0;
                panel.add(label, gbc);

                gbc.gridx = 1;
                gbc.weightx = 1;
                panel.add(value, gbc);
        }

        public static void main(String[] args) {
                SwingUtilities.invokeLater(() -> new AddActivity());
        }
}
