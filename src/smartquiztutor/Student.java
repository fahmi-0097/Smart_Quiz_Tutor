package smartquiztutor;

/**
 * Represents a student in the Smart Quiz & Study Tutor application.
 * Student inherits common information from the User class.
 */
public class Student extends User {

    // Student-specific attributes
    private int quizzesTaken;
    private double averageScore;

    // Constructor
    public Student(String userId, String name) {
        super(userId, name, "Student");

        this.quizzesTaken = 0;
        this.averageScore = 0.0;
    }

    // Returns the number of quizzes taken
    public int getQuizzesTaken() {
        return quizzesTaken;
    }

    // Returns the student's average score
    public double getAverageScore() {
        return averageScore;
    }

    // Updates the student's quiz statistics
    public void recordQuizResult(double score) {

        averageScore = ((averageScore * quizzesTaken) + score)
                / (quizzesTaken + 1);

        quizzesTaken++;
    }

    // Provides the student's dashboard title
    @Override
    public String getDashboardTitle() {
        return "Student Dashboard";
    }
}