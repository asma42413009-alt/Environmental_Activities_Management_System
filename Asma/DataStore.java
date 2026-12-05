package Asma;

import java.util.*; // Lists and sets

// DataStore keeps temporary sample data while the program is running.
// All data added by the user is lost when the program is closed.
// A database can replace this class later.
public class DataStore {

    public static class User {
        public final int id;
        public final String name, email, password, role;

        public User(int id, String name, String email, String password, String role) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.password = password;
            this.role = role;
        }
    }

    // Information about one group
   // Stores information about a group
public static class Group {

    // Group information accessible from other packages
    public final String name;
    public final String neighborhood;
    public final int leaderId;

    // Stores the IDs of members who joined this group
    public final Set<Integer> memberIds = new LinkedHashSet<>();

    // Constructor
    public Group(String name, String neighborhood, int leaderId,
                 Integer... members) {

        this.name = name;
        this.neighborhood = neighborhood;
        this.leaderId = leaderId;

        memberIds.addAll(Arrays.asList(members));
    }
}

    // Information about one environmental activity
    public static class Activity {
        public final String id, title, location, date, status, description;

        public Activity(String id, String title, String location,
                String date, String status, String description) {
            this.id = id;
            this.title = title;
            this.location = location;
            this.date = date;
            this.status = status;
            this.description = description;
        }
    }

    public static final String[] NEIGHBORHOODS = { "G-10", "G-11", "F-10", "F-6" };

    public static final List<User> users = new ArrayList<>();
    public static final List<Group> groups = new ArrayList<>();
    public static final List<Activity> activities = new ArrayList<>();

    public static User currentUser = null; // The logged in user (null = not logged in)

    // Adds the sample data once
    static {
        users.add(new User(1001, "System Admin", "admin@eams.com", "admin123", "Admin"));
        users.add(new User(1002, "Ali Khan", "leader@eams.com", "leader123", "Group Leader"));
        users.add(new User(1025, "Miss Alia", "member@eams.com", "member123", "Group Member"));
        users.add(new User(1026, "Sara Ahmed", "sara@eams.com", "sara1234", "Group Member"));

        groups.add(new Group("Tree Plantation Group", "G-10", 1002, 1002, 1026));
        groups.add(new Group("Clean Islamabad Group", "G-11", 0, 1025, 1026));
        groups.add(new Group("Recycling Awareness Group", "F-10", 0));
        groups.add(new Group("Green Environment Group", "F-6", 0, 1026));

        activities.add(new Activity("A-101", "Tree Plantation Drive", "G-10 Park",
                "15-12-2026", "Upcoming",
                "Volunteers will plant trees in the neighborhood park."));
        activities.add(new Activity("A-102", "Clean Islamabad Campaign", "G-11 Markaz",
                "20-11-2026", "Completed",
                "Members collected litter from streets and public places."));
        activities.add(new Activity("A-103", "Recycling Awareness Program", "F-10 Markaz",
                "22-12-2026", "Upcoming",
                "People will learn how to separate and recycle household waste."));
        activities.add(new Activity("A-104", "Environmental Awareness Seminar",
                "F-6 Community Hall", "10-01-2027", "Upcoming",
                "A seminar on protecting the environment in daily life."));
    }

    // Returns the user with this email, or null if not found
    public static User findByEmail(String email) {
        for (User user : users) {
            if (user.email.equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }

    // Returns the user with this ID, or null if not found
    public static User findById(int id) {
        for (User user : users) {
            if (user.id == id) {
                return user;
            }
        }
        return null;
    }

    // Creates a new account. Every new user becomes a Group Member.
    public static User addMember(String name, String email, String password) {
        int newId = users.get(users.size() - 1).id + 1;
        User user = new User(newId, name, email, password, "Group Member");
        users.add(user);
        return user;
    }
}
