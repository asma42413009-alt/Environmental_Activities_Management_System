package Asma;

import Common.BaseScreen;
import javax.swing.*;

// Manage Neighborhoods screen
public class ManageNeighborhoods extends BaseScreen {

    public ManageNeighborhoods() {
        super("Manage Neighborhoods");

        // ---------- Form ----------
        JPanel card = createCard("Manage Neighborhoods");

        // ---------- Buttons ----------
        JButton addButton = createMenuButton("Add Neighborhood");
        JButton removeButton = createMenuButton("Remove Neighborhood");
        JButton updateButton = createMenuButton("Update Neighborhood");
        JButton backButton = createMenuButton("Back to Home");

        // ---------- Add Buttons ----------
        addButtons(card, 1, addButton);
        addButtons(card, 2, removeButton);
        addButtons(card, 3, updateButton);
        addButtons(card, 4, backButton);

        contentPanel.add(card);

        // ---------- Button Actions ----------
        addButton.addActionListener(e -> {
            AddNeighborhood screen = new AddNeighborhood();
            openChild(screen);
            screen.setVisible(true);
        });

        removeButton.addActionListener(e -> {
            RemoveNeighborhood screen = new RemoveNeighborhood();
            openChild(screen);
            screen.setVisible(true);
        });

        updateButton.addActionListener(e -> {
            UpdateNeighborhood screen = new UpdateNeighborhood();
            openChild(screen);
            screen.setVisible(true);
        });

        // Return to the existing HomeScreen
        backButton.addActionListener(e -> {
            goBack();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new ManageNeighborhoods().setVisible(true)
        );
    }
}
