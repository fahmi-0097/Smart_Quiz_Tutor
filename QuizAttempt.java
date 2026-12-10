package smartquiztutor;

// Stores the result of ONE finished quiz by one student
public class QuizAttempt {

    private String username;        // who took the quiz (same as Retaj's userId)
    private int score;              // number of correct answers
    private int totalQuestions;     // number of questions in the quiz
    private String date;            // e.g. "2026-12-05"
    private String wrongQuestions;  // short text listing the questions missed

    // Constructor: creates a new attempt
    public QuizAttempt(String username, int score, int totalQuestions,
                       String date, String wrongQuestions) {
        this.username = username;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.date = date;
        this.wrongQuestions = wrongQuestions;
    }

    // Getters: let other classes read the data
    public String getUsername() { return username; }
    public int getScore() { return score; }
    public int getTotalQuestions() { return totalQuestions; }
    public String getDate() { return date; }
    public String getWrongQuestions() { return wrongQuestions; }

    // Score as a percentage (the "if" avoids dividing by zero)
    public double getPercentage() {
        if (totalQuestions == 0) {
            return 0;
        }
        return (score * 100.0) / totalQuestions;
    }

    // Text to save in attempts.txt (parts separated by |)
    // Format: username|score|total|date|wrongQuestions
    public String toFileLine() {
        return username + "|" + score + "|" + totalQuestions + "|" + date + "|" + wrongQuestions;
    }

    // Short text for lists, e.g. "2026-12-05 - 8/10"
    @Override
    public String toString() {
        return date + " - " + score + "/" + totalQuestions;
    }
}