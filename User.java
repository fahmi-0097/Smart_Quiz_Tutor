package smartquiztutor;

/**
 * Abstract parent class representing all users
 * in the Smart Quiz & Study Tutor application.
 */
public abstract class User {

    // Attributes shared by all users
    private String userId;
    private String name;
    private String role;

    // Constructor
    public User(String userId, String name, String role) {
        this.userId = userId;
        this.name = name;
        this.role = role;
    }

    // Returns the user's ID
    public String getUserId() {
        return userId;
    }

    // Returns the user's name
    public String getName() {
        return name;
    }

    // Returns the user's role
    public String getRole() {
        return role;
    }

    // Each type of user has a different dashboard title
    public abstract String getDashboardTitle();
}

