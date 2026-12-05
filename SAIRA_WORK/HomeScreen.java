import javax.swing.*; // GUI components
import java.awt.*;    // Colors

// HomeScreen (View)
// Menu shown after login. All other screens are opened from here.
// HomeController decides what is shown for the user's role.
public class HomeScreen extends BaseScreen {

    // The controller that gives the user information of this screen
    private final HomeController controller = new HomeController();

    public HomeScreen() {
        super("Home");

        JPanel card = createCard(controller.getWelcomeText());
        addSubtitle(card, controller.getRoleText());

        // ---------- Menu buttons ----------
        JButton activitiesButton = createMenuButton("View Environmental Activities");
        JButton groupsButton = createMenuButton("View Neighborhoods and Groups");
        JButton joinButton = createMenuButton("Join Group");
        JButton logoutButton = createMenuButton("Logout");
        logoutButton.setBackground(new Color(200, 230, 201)); // Light, like all exit buttons
        logoutButton.setForeground(DARK_GREEN);

        int row = 1;
        addButtons(card, row++, activitiesButton);
        addButtons(card, row++, groupsButton);
        // The controller decides whether this user may see the Join Group button
        if (controller.canJoinGroup()) {
            addButtons(card, row++, joinButton);
        }
        addButtons(card, row++, logoutButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        activitiesButton.addActionListener(e -> {
            ViewActivitiesScreen screen = new ViewActivitiesScreen();
            openChild(screen);
            screen.setVisible(true);
        });

        groupsButton.addActionListener(e -> {
            ViewGroupsScreen screen = new ViewGroupsScreen();
            openChild(screen);
            screen.setVisible(true);
        });

        joinButton.addActionListener(e -> {
            JoinGroupScreen screen = new JoinGroupScreen();
            openChild(screen);
            screen.setVisible(true);
        });

        logoutButton.addActionListener(e -> {
            if (confirm("Do you want to log out?")) {
                controller.logout();
                new Login().setVisible(true);
                dispose();
            }
        });
    }

    // Runs this screen on its own
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HomeScreen().setVisible(true));
    }
}
