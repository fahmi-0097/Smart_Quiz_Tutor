package smartquiztutor;

/**
 * Represents an educator in the Smart Quiz & Study Tutor application.
 * Educator inherits common information from the User class.
 */
public class Educator extends User {

    // Educator-specific attribute
    private String department;

    // Constructor
    public Educator(String userId, String name, String department) {
        super(userId, name, "Educator");

        this.department = department;
    }

    // Returns the educator's department
    public String getDepartment() {
        return department;
    }

    // Provides the educator's dashboard title
    @Override
    public String getDashboardTitle() {
        return "Educator Dashboard";
    }
}