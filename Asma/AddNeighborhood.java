
package Asma;

import Common.BaseScreen;
import javax.swing.*;
import java.awt.*;

// AddNeighborhoodScreen (View)
// Displays the form for adding a new neighborhood.
public class AddNeighborhood extends BaseScreen {

    private final JTextField idField =
            createTextField("[A-Za-z ]{0,30}");

    private final JTextField nameField =
            createTextField("[\\p{L}0-9 -]{0,100}");

    private final JTextArea descriptionArea =
            new JTextArea(4, 20);

    private final JScrollPane descriptionScroll =
            new JScrollPane(descriptionArea);

    // Controller
    private final AddNeighborhoodController controller =
            new AddNeighborhoodController();

    public AddNeighborhood() {
        super("Add Neighborhood");

        // ---------- Neighborhood ID ----------
        idField.setText("Auto-generated");
        idField.setEditable(false);

        // ---------- Description ----------
        descriptionArea.setFont(FIELD_FONT);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        limitInput(descriptionArea, "[\\s\\S]{0,300}");

        descriptionScroll.setPreferredSize(
                new Dimension(FIELD_SIZE.width, 100)
        );

        descriptionScroll.setBorder(
                BorderFactory.createLineBorder(LEAF_GREEN)
        );

        // ---------- Form ----------
        JPanel card = createCard("Add Neighborhood");

        addRow(card, 1, "Neighborhood ID:", idField);
        addRow(card, 2, "Neighborhood Name:", nameField);
        addRow(card, 3, "Description:", descriptionScroll);

        // ---------- Buttons ----------
        JButton submitButton = createButton("Submit");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 4, submitButton, cancelButton);

        contentPanel.add(card);

        // ---------- Button Actions ----------
        submitButton.addActionListener(e -> submitNeighborhood());

        cancelButton.addActionListener(e -> {
            if (confirm("Do you want to cancel?")) {
                goBack();
            }
        });
    }

    // Checks information and saves the neighborhood
    private void submitNeighborhood() {

        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();

        // Reset borders
        setBorderColor(nameField, LEAF_GREEN);

        descriptionScroll.setBorder(
                BorderFactory.createLineBorder(LEAF_GREEN)
        );

        // Controller validates the information
        String error = controller.validateNeighborhood(
                name,
                description
        );

        if (error != null) {

            // Highlight the incorrect field
            if (name.isEmpty()
                    || !name.matches("[\\p{L}0-9 -]+")
                    || NeighborhoodData.findByName(name) != null) {

                fail(nameField, error);

            } else {
                fail(descriptionScroll, error);
            }

            return;
        }

        // Confirmation dialog
        if (confirm(
                "Neighborhood Name: " + name
                + "\nDescription: " + description
                + "\n\nDo you want to save this neighborhood?")) {

            try {

                // Controller saves neighborhood in MySQL
                controller.saveNeighborhood(name, description);

                showSuccess("Neighborhood added successfully!");

                goBack();

            } catch (RuntimeException ex) {

                showError(
                        "Could not add neighborhood. Please try again."
                );

                ex.printStackTrace();
            }
        }
    }

    // Highlights incorrect field and displays error
    private void fail(JComponent field, String message) {

        setBorderColor(field, ERROR_RED);

        showError(message);

        field.requestFocusInWindow();
    }

    // Runs this screen independently
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new AddNeighborhood().setVisible(true)
        );
    }
}
