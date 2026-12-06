
package Saira.View;

import Asma.DataStore;
import Common.Model.LoginModel;
import Common.View.BaseScreen;
import Saira.Controller.ViewGroupsController;
import Saira.Model.GroupModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// ViewGroupsScreen (View)
// Shows the "View Neighborhoods and Groups" screen.
// ViewGroupsController decides which data and which member details may be shown,
// and all data comes from the database through the controller.
public class ViewGroupsScreen extends BaseScreen {

    // The controller that provides the data and checks of this screen
    private final ViewGroupsController controller;

    private JComboBox<String> neighborhoodBox;
    private JTable table;

    // Groups shown in the rows of the table (row 0 of the table = item 0 of the list)
    private final List<GroupModel.Group> shownGroups = new ArrayList<>();

    // Table in which the user cannot edit any cell
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Neighborhood", "Group Name", "Members"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public ViewGroupsScreen() {

        super("View Neighborhoods and Groups");

        // Create controller
        controller = new ViewGroupsController();

        // ---------- Neighborhood dropdown (filled from the database) ----------
        neighborhoodBox = createComboBox(ViewGroupsController.ALL_NEIGHBORHOODS);
        try {
            neighborhoodBox.removeAllItems();
            for (String neighborhood : controller.getNeighborhoods()) {
                neighborhoodBox.addItem(neighborhood);
            }
        } catch (SQLException ex) {
            neighborhoodBox.removeAllItems();
            neighborhoodBox.addItem(ViewGroupsController.ALL_NEIGHBORHOODS);
            showError("Could not load the neighborhoods.<br>" + ex.getMessage());
        }

        // ---------- Table design ----------
        table = new JTable(tableModel);
        table.setFont(FIELD_FONT);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // One row only
        table.setSelectionBackground(LEAF_GREEN);
        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setBackground(MEDIUM_GREEN);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(600, 200));
        tableScroll.getViewport().setBackground(Color.WHITE);

        // ---------- Form ----------
        JPanel card = createCard("Neighborhoods and Groups");
        addSubtitle(card, "Select a neighborhood, then a group to view its members");
        addRow(card, 1, "Neighborhood:", neighborhoodBox);

        GridBagConstraints gbc = position(0, 2);
        gbc.gridwidth = 2;
        form(card).add(tableScroll, gbc);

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

        // Show the groups of all neighborhoods first
        loadTable();

        setVisible(true);
    }

    // Fills the table according to the selected neighborhood
    private void loadTable() {

        tableModel.setRowCount(0);
        shownGroups.clear();

        try {
            shownGroups.addAll(controller.getGroups(
                    (String) neighborhoodBox.getSelectedItem()));

            for (GroupModel.Group group : shownGroups) {
                tableModel.addRow(new Object[]{
                        group.getNeighborhood(),
                        group.getName(),
                        group.getMemberCount()
                });
            }
        } catch (SQLException ex) {
            showError("Could not load the groups.<br>" + ex.getMessage());
        }
    }

    // Runs when the View Members button is clicked
    private void viewMembers() {

        // Step 1: the controller checks that a row is selected
        String error = controller.validateRowSelected(table.getSelectedRow());

        if (error != null) {
            showError(error);
            return;
        }

        GroupModel.Group group = shownGroups.get(table.getSelectedRow());

        try {
            // Step 2: the controller checks whether this user may see the members
            String access = controller.checkMemberAccess(group);

            if (access != null) {
                // This is not an input mistake, so it is shown as information
                showInfo(access);
                return;
            }

            // Step 3: show the member list prepared by the controller
            showInfo(controller.buildMemberList(group));

        } catch (SQLException ex) {
            showError("Could not load the members.<br>" + ex.getMessage());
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
                () -> new ViewGroupsScreen()
        );
    }
}
