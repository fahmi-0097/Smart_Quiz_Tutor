package smartquiztutor;

// True/False question (answer is "True" or "False")
// Also a child of Question, like MCQQuestion
public class TrueFalseQuestion extends Question {

    // Constructor: no options needed, only the shared data
    public TrueFalseQuestion(String questionText, String correctAnswer, String explanation) {
        super(questionText, correctAnswer, explanation); // send shared data to parent
    }

    // Checks the answer (ignores spaces and capital letters)
    @Override
    public boolean checkAnswer(String answer) {
        return answer != null && answer.trim().equalsIgnoreCase(getCorrectAnswer());
    }

    // Question type
    @Override
    public String getType() {
        return "TF";
    }

    // Text to save in questions.txt (parts separated by |)
    @Override
    public String toFileLine() {
        return "TF|" + getQuestionText() + "|" + getCorrectAnswer() + "|" + getExplanation();
    }

    // Text shown on screen
    @Override
    public String getDisplayText() {
        return getQuestionText() + "\n(True or False)";
    }
}