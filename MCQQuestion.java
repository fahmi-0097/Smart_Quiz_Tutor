package smartquiztutor;

// Multiple-choice question (options A, B, C, D)
// "extends Question" = inherits from the parent class
public class MCQQuestion extends Question {

    // Options (only MCQ has these)
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    // Constructor: creates a new MCQ
    public MCQQuestion(String questionText, String optionA, String optionB,
                       String optionC, String optionD,
                       String correctAnswer, String explanation) {
        super(questionText, correctAnswer, explanation); // send shared data to parent
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
    }

    // Getters: let other classes read the options
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }

    // Checks the answer (ignores spaces and capital letters)
    @Override
    public boolean checkAnswer(String answer) {
        return answer != null && answer.trim().equalsIgnoreCase(getCorrectAnswer());
    }

    // Question type
    @Override
    public String getType() {
        return "MCQ";
    }

    // Text to save in questions.txt (parts separated by |)
    @Override
    public String toFileLine() {
        return "MCQ|" + getQuestionText() + "|" + optionA + "|" + optionB + "|"
                + optionC + "|" + optionD + "|" + getCorrectAnswer() + "|" + getExplanation();
    }

    // Text shown on screen
    @Override
    public String getDisplayText() {
        return getQuestionText() + "\nA) " + optionA + "\nB) " + optionB
                + "\nC) " + optionC + "\nD) " + optionD;
    }
}