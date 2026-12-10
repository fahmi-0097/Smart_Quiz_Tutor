package smartquiztutor;

/**
 * Question is the ABSTRACT PARENT class for all questions.
 * You cannot write "new Question()". You can only create its children:
 * MCQQuestion and TrueFalseQuestion.
 * OOP concept shown: ABSTRACTION.
 */
public abstract class Question {

    // private = only this class can touch these variables directly.
    // Other classes must use the getters below (ENCAPSULATION).
    private String questionText;    // the question itself
    private String correctAnswer;   // "A"/"B"/"C"/"D" for MCQ, "True"/"False" for T/F
    private String explanation;     // built-in explanation shown to the student

    // Constructor: runs when a child object is created and fills in the data.
    public Question(String questionText, String correctAnswer, String explanation) {
        this.questionText = questionText;     // "this." = the variable of this object
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
    }

    // Getters: let other classes (DataManager, GUI) READ the private data.
    public String getQuestionText() { return questionText; }
    public String getCorrectAnswer() { return correctAnswer; }
    public String getExplanation() { return explanation; }

    // ABSTRACT METHODS: no body here, just the rule.
    // Every child class MUST write its own version (METHOD OVERRIDING).
    public abstract boolean checkAnswer(String answer);   // is the answer correct?
    public abstract String getType();                     // "MCQ" or "TF"
    public abstract String toFileLine();                  // text saved in questions.txt
    public abstract String getDisplayText();              // text shown on the screen
}