package Saira;
import Common.BaseScreen;
import Asma.DataStore;
import javax.swing.*;       // GUI components
import javax.swing.table.*; // Table data and header
import java.awt.*;          // Sizes and colors
import java.util.ArrayList;
import java.util.List;

// ViewGroupsScreen (View)
// Shows the View Neighborhoods and Groups screen.
// ViewGroupsController decides which data and which member details may be shown.
public class ViewGroupsScreen extends BaseScreen {

    // The controller that provides data and checks of this screen
    private final ViewGroupsController controller = new ViewGroupsController();

    private final JComboBox<String> neighborhoodBox =
            createComboBox(ViewGroupsController.ALL_NEIGHBORHOODS);
    private final List<DataStore.Group> shownGroups = new ArrayList<>(); // Groups in the table rows

    // Table in which the user cannot edit any cell
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Neighborhood", "Group Name", "Members"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public ViewGroupsScreen() {
        super("View Neighborhoods and Groups");

        for (String neighborhood : controller.getNeighborhoods()) {
            neighborhoodBox.addItem(neighborhood);
        }

        // ---------- Table design ----------
        table.setFont(FIELD_FONT);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // One row only
        table.setSelectionBackground(LEAF_GREEN);
        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setBackground(MEDIUM_GREEN);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(600, 200));
        scroll.getViewport().setBackground(Color.WHITE);

        // ---------- Form ----------
        JPanel card = createCard("Neighborhoods and Groups");
        addSubtitle(card, "Select a neighborhood, then a group to view its members");
        addRow(card, 1, "Neighborhood:", neighborhoodBox);

        GridBagConstraints gbc = position(0, 2);
        gbc.gridwidth = 2;
        form(card).add(scroll, gbc);

        JButton membersButton = createButton("View Members");
        JButton exitButton = createLightButton("Exit");
        addButtons(card, 3, membersButton, exitButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        neighborhoodBox.addActionListener(e -> loadTable());
        membersButton.addActionListener(e -> viewMembers());
        exitButton.addActionListener(e -> {
            if (confirm("Do you want to exit this screen?")) {
                dispose();
            }
        });

        loadTable();
    }

    // Fills the table according to the selected neighborhood
    private void loadTable() {
        model.setRowCount(0);
        shownGroups.clear();

        shownGroups.addAll(controller.getGroups((String) neighborhoodBox.getSelectedItem()));
        for (DataStore.Group group : shownGroups) {
            model.addRow(new Object[]{group.neighborhood, group.name, group.memberIds.size()});
        }
    }

    // Runs when the View Members button is clicked
    private void viewMembers() {
        // Step 1: the controller checks that a row is selected
        ValidationResult selection = controller.validateRowSelected(table.getSelectedRow());
        if (!selection.valid) {
            showError(selection.message);
            return;
        }

        // Step 2: the controller checks whether this user may see the members
        DataStore.Group group = shownGroups.get(table.getSelectedRow());
        ValidationResult access = controller.checkMemberAccess(group);
        if (!access.valid) {
            showInfo(access.message); // Not an input mistake, so it is shown as information
            return;
        }

        // Step 3: shows the member list prepared by the controller
        showInfo(controller.buildMemberList(group));
    }

    // Runs this screen on its own (not logged in, so member details stay private)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ViewGroupsScreen().setVisible(true));
    }
}
