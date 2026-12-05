// HomeController (Controller)
// Contains the logic of the Home screen: who is logged in, what to show them,
// and which buttons their role may see.
public class HomeController {

    private final DataStore.User user; // The logged in user

    // If the Home screen is run alone (nobody logged in), the demo member is used
    public HomeController() {
        if (DataStore.currentUser == null) {
            DataStore.currentUser = DataStore.findByEmail("member@eams.com");
        }
        user = DataStore.currentUser;
    }

    // Text for the heading, for example "Welcome, Miss Alia"
    public String getWelcomeText() {
        return "Welcome, " + user.name;
    }

    // Text under the heading, for example "Logged in as Admin | ID: 1001"
    public String getRoleText() {
        return "Logged in as " + user.role + "   |   ID: " + user.id;
    }

    // Only a Group Member can join groups
    public boolean canJoinGroup() {
        return user.role.equals("Group Member");
    }

    // Logs the user out
    public void logout() {
        DataStore.currentUser = null;
    }
}
