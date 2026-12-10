package smartquiztutor;

import java.io.*;   // for reading and writing files (NOT a Collections class)
import java.time.LocalDate;
import java.time.LocalDateTime;   // used for dates and the AI log (NOT a Collections class)
// Manages all data: plain arrays + counters, and the text files
public class DataManager {

    private static final String USERS_FILE = "users.txt";

    // Plain arrays + one shared counter (no ArrayList!)
    // users[i] and passwords[i] belong to the same person
    private User[] users = new User[100];
    private String[] passwords = new String[100];
    private int userCount = 0;
        private static final String QUESTIONS_FILE = "questions.txt";

    // Plain array + counter for questions (holds MCQ and True/False together)
    private Question[] questions = new Question[100];
    private int questionCount = 0;
    private static final String ATTEMPTS_FILE = "attempts.txt";
    private static final String REPORT_FILE = "report.txt";
    private static final String AI_LOG_FILE = "ai_log.txt";

    // Plain array + counter for quiz attempts
    private QuizAttempt[] attempts = new QuizAttempt[500];
    private int attemptCount = 0;
    // ---------- Getters for the GUI ----------

    public int getUserCount() {
        return userCount;
    }

    public User getUser(int index) {
        if (index >= 0 && index < userCount) {
            return users[index];
        }
        return null;
    }

    // ---------- Search ----------

    // Returns the position of the user in the array, or -1 if not found
    private int findUserIndex(String userId) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUserId().equalsIgnoreCase(userId)) {
                return i;
            }
        }
        return -1;
    }

    // Returns the user, or null if not found
    public User findUser(String userId) {
        int index = findUserIndex(userId);
        if (index == -1) {
            return null;
        }
        return users[index];
    }

    // ---------- Add ----------

    // Adds a user and their password. Throws InvalidInputException for bad input.
    public void addUser(User user, String password) throws InvalidInputException {
        if (user == null) {
            throw new InvalidInputException("User cannot be empty.");
        }
        if (isBlank(user.getUserId()) || isBlank(user.getName()) || isBlank(password)) {
            throw new InvalidInputException("User ID, name and password cannot be empty.");
        }
        // "|" is our file separator, so it is not allowed inside the text
        if (hasPipe(user.getUserId()) || hasPipe(user.getName()) || hasPipe(password)) {
            throw new InvalidInputException("The character | is not allowed.");
        }
        if (user instanceof Educator && hasPipe(((Educator) user).getDepartment())) {
            throw new InvalidInputException("The character | is not allowed.");
        }
        if (findUserIndex(user.getUserId()) != -1) {
            throw new InvalidInputException("User ID already exists.");
        }
        if (userCount >= users.length) {
            throw new InvalidInputException("User list is full.");
        }
        users[userCount] = user;          // put the user in the next free place
        passwords[userCount] = password;  // same position for the password
        userCount++;                      // one more user stored
    }

    // ---------- Login ----------

    // Returns the user if the ID and password are correct, otherwise throws
    public User login(String userId, String password) throws InvalidInputException {
        if (isBlank(userId) || isBlank(password)) {
            throw new InvalidInputException("Please enter your user ID and password.");
        }
        int index = findUserIndex(userId.trim());
        if (index == -1 || !passwords[index].equals(password)) {
            throw new InvalidInputException("Wrong user ID or password.");
        }
        return users[index];
    }

    // ---------- Load users.txt ----------

    // Reads users.txt into the arrays. Called once when the program starts.
    public void loadUsers() {
        userCount = 0;                       // start with empty arrays
        File file = new File(USERS_FILE);

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) {
                        continue;            // skip empty lines
                    }
                    String[] p = line.split("\\|");   // split by the | symbol
                    try {
                        if (p[0].equals("Student") && p.length >= 4) {
                            addUser(new Student(p[1], p[2]), p[3]);
                        } else if (p[0].equals("Educator") && p.length >= 5) {
                            addUser(new Educator(p[1], p[2], p[4]), p[3]);
                        }
                    } catch (InvalidInputException e) {
                        System.out.println("Skipped bad line in users.txt: " + line);
                    }
                }
            } catch (IOException e) {
                System.out.println("Could not read users.txt: " + e.getMessage());
            }
        }

        // First run (no file or no users): create a default educator so you can log in
        if (userCount == 0) {
            try {
                addUser(new Educator("E001", "Admin", "Computer Science"), "admin123");
                saveUsers();
            } catch (InvalidInputException e) {
                System.out.println("Could not create default admin: " + e.getMessage());
            }
        }
    }

    // ---------- Save users.txt ----------

    // Writes every user to users.txt (one line per user)
    // Format: Student|userId|name|password
    //         Educator|userId|name|password|department
    public void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (int i = 0; i < userCount; i++) {
                User u = users[i];
                if (u instanceof Student) {
                    writer.println("Student|" + u.getUserId() + "|" + u.getName()
                            + "|" + passwords[i]);
                } else if (u instanceof Educator) {
                    Educator e = (Educator) u;   // treat it as an Educator to read the department
                    writer.println("Educator|" + e.getUserId() + "|" + e.getName()
                            + "|" + passwords[i] + "|" + e.getDepartment());
                }
            }
        } catch (IOException e) {
            System.out.println("Could not save users.txt: " + e.getMessage());
        }
    }
    // ================= QUESTIONS =================

    // ---------- Getters for the GUI ----------

    public int getQuestionCount() {
        return questionCount;
    }

    public Question getQuestion(int index) {
        if (index >= 0 && index < questionCount) {
            return questions[index];
        }
        return null;
    }

    // ---------- Add ----------

    // Adds a question. Throws InvalidInputException for bad input.
    public void addQuestion(Question q) throws InvalidInputException {
        if (q == null) {
            throw new InvalidInputException("Question cannot be empty.");
        }
        if (isBlank(q.getQuestionText())) {
            throw new InvalidInputException("Question text cannot be empty.");
        }
        // "|" is our file separator, so it is not allowed inside the text
        if (hasPipe(q.getQuestionText()) || hasPipe(q.getExplanation())) {
            throw new InvalidInputException("The character | is not allowed.");
        }

        if (q instanceof MCQQuestion) {
            MCQQuestion m = (MCQQuestion) q;   // treat it as MCQ to read the options
            if (isBlank(m.getOptionA()) || isBlank(m.getOptionB())
                    || isBlank(m.getOptionC()) || isBlank(m.getOptionD())) {
                throw new InvalidInputException("All four options must be filled in.");
            }
            if (hasPipe(m.getOptionA()) || hasPipe(m.getOptionB())
                    || hasPipe(m.getOptionC()) || hasPipe(m.getOptionD())) {
                throw new InvalidInputException("The character | is not allowed.");
            }
            String a = q.getCorrectAnswer();
            if (a == null || !(a.equalsIgnoreCase("A") || a.equalsIgnoreCase("B")
                    || a.equalsIgnoreCase("C") || a.equalsIgnoreCase("D"))) {
                throw new InvalidInputException("The correct answer must be A, B, C or D.");
            }
        } else if (q instanceof TrueFalseQuestion) {
            String a = q.getCorrectAnswer();
            if (a == null || !(a.equalsIgnoreCase("True") || a.equalsIgnoreCase("False"))) {
                throw new InvalidInputException("The correct answer must be True or False.");
            }
        }

        if (questionCount >= questions.length) {
            throw new InvalidInputException("Question list is full.");
        }
        questions[questionCount] = q;   // put it in the next free place
        questionCount++;                // one more question stored
    }

    // ---------- Search ----------

    // Returns the position of the first question containing the keyword, or -1
    public int searchQuestion(String keyword) {
        if (isBlank(keyword)) {
            return -1;
        }
        for (int i = 0; i < questionCount; i++) {
            if (questions[i].getQuestionText().toLowerCase()
                    .contains(keyword.trim().toLowerCase())) {
                return i;
            }
        }
        return -1;
    }

    // ---------- Delete ----------

    // Deletes the question at this position and closes the gap
    public void deleteQuestion(int index) throws InvalidInputException {
        if (index < 0 || index >= questionCount) {
            throw new InvalidInputException("Please select a valid question to delete.");
        }
        // Move every later question one place to the left
        for (int i = index; i < questionCount - 1; i++) {
            questions[i] = questions[i + 1];
        }
        questions[questionCount - 1] = null;   // clear the old last place
        questionCount--;                       // one less question stored
    }

    // ---------- Load questions.txt ----------

    // Reads questions.txt into the array. Called once when the program starts.
    public void loadQuestions() {
        questionCount = 0;
        File file = new File(QUESTIONS_FILE);

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) {
                        continue;
                    }
                    String[] p = line.split("\\|", -1);   // -1 keeps empty parts
                    try {
                        if (p[0].equals("MCQ") && p.length >= 8) {
                            addQuestion(new MCQQuestion(p[1], p[2], p[3], p[4], p[5], p[6], p[7]));
                        } else if (p[0].equals("TF") && p.length >= 4) {
                            addQuestion(new TrueFalseQuestion(p[1], p[2], p[3]));
                        }
                    } catch (InvalidInputException e) {
                        System.out.println("Skipped bad line in questions.txt: " + line);
                    }
                }
            } catch (IOException e) {
                System.out.println("Could not read questions.txt: " + e.getMessage());
            }
        }

        // First run: add sample questions so the student can test the quiz
        if (questionCount == 0) {
            try {
                addQuestion(new MCQQuestion("What is the capital of Malaysia?",
                        "Kuala Lumpur", "Penang", "Johor Bahru", "Ipoh", "A",
                        "Kuala Lumpur is the capital of Malaysia."));
                addQuestion(new TrueFalseQuestion("Java is a programming language.",
                        "True", "Java is a popular programming language."));
                addQuestion(new MCQQuestion("Which keyword creates a child class?",
                        "implements", "extends", "import", "package", "B",
                        "The keyword extends makes a class inherit from a parent class."));
                saveQuestions();
            } catch (InvalidInputException e) {
                System.out.println("Could not create sample questions: " + e.getMessage());
            }
        }
    }

    // ---------- Save questions.txt ----------

    // Writes every question to questions.txt (one line per question).
    // toFileLine() is polymorphic: MCQ and True/False each write their own format.
    public void saveQuestions() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(QUESTIONS_FILE))) {
            for (int i = 0; i < questionCount; i++) {
                writer.println(questions[i].toFileLine());
            }
        } catch (IOException e) {
            System.out.println("Could not save questions.txt: " + e.getMessage());
        }
    }
        // ================= QUIZ ATTEMPTS =================

    public int getAttemptCount() {
        return attemptCount;
    }

    public QuizAttempt getAttempt(int index) {
        if (index >= 0 && index < attemptCount) {
            return attempts[index];
        }
        return null;
    }

    // Today's date as text, e.g. "2026-12-05" (for QuizAttempt)
    public static String today() {
        return LocalDate.now().toString();
    }

    // ---------- Add ----------

    // Adds an attempt AND updates the student's statistics.
    // Throws InvalidInputException for bad input.
    public void addAttempt(QuizAttempt a) throws InvalidInputException {
        if (a == null) {
            throw new InvalidInputException("Attempt cannot be empty.");
        }
        User u = findUser(a.getUsername());
        if (!(u instanceof Student)) {
            throw new InvalidInputException("Attempt must belong to an existing student.");
        }
        if (a.getTotalQuestions() <= 0 || a.getScore() < 0
                || a.getScore() > a.getTotalQuestions()) {
            throw new InvalidInputException("Invalid score.");
        }
        if (hasPipe(a.getDate()) || hasPipe(a.getWrongQuestions())) {
            throw new InvalidInputException("The character | is not allowed.");
        }
        if (attemptCount >= attempts.length) {
            throw new InvalidInputException("Attempt list is full.");
        }
        attempts[attemptCount] = a;
        attemptCount++;

        // Update the student's quizzesTaken and averageScore (Retaj's method)
        ((Student) u).recordQuizResult(a.getPercentage());
    }

    // ---------- Search ----------

    // Returns a new array containing only this student's attempts
    public QuizAttempt[] getAttemptsForUser(String userId) {
        int count = 0;
        for (int i = 0; i < attemptCount; i++) {          // first count the matches
            if (attempts[i].getUsername().equalsIgnoreCase(userId)) {
                count++;
            }
        }
        QuizAttempt[] result = new QuizAttempt[count];    // array of the exact size
        int pos = 0;
        for (int i = 0; i < attemptCount; i++) {          // then copy the matches
            if (attempts[i].getUsername().equalsIgnoreCase(userId)) {
                result[pos] = attempts[i];
                pos++;
            }
        }
        return result;
    }

    // ---------- Load attempts.txt ----------

    // Reads attempts.txt. Call loadUsers() FIRST, and call this only ONCE at startup.
    // Each attempt goes through addAttempt(), so every student's statistics are rebuilt.
    public void loadAttempts() {
        attemptCount = 0;
        File file = new File(ATTEMPTS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);   // -1 keeps empty parts
                try {
                    if (p.length >= 5) {
                        addAttempt(new QuizAttempt(p[0], Integer.parseInt(p[1]),
                                Integer.parseInt(p[2]), p[3], p[4]));
                    }
                } catch (NumberFormatException | InvalidInputException e) {
                    System.out.println("Skipped bad line in attempts.txt: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read attempts.txt: " + e.getMessage());
        }
    }

    // ---------- Save attempts.txt ----------

    // Format: username|score|total|date|wrongQuestions
    public void saveAttempts() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ATTEMPTS_FILE))) {
            for (int i = 0; i < attemptCount; i++) {
                writer.println(attempts[i].toFileLine());
            }
        } catch (IOException e) {
            System.out.println("Could not save attempts.txt: " + e.getMessage());
        }
    }

    // ================= AI LOG =================

    // Appends one AI response to ai_log.txt (every AI answer shown to a user must be logged)
    public void logAI(String text) {
        // "true" = append to the end of the file instead of overwriting it
        try (PrintWriter writer = new PrintWriter(new FileWriter(AI_LOG_FILE, true))) {
            String oneLine = (text == null) ? "" : text.replace("\n", " ").replace("\r", " ");
            writer.println(LocalDateTime.now() + " | " + oneLine);
        } catch (IOException e) {
            System.out.println("Could not write ai_log.txt: " + e.getMessage());
        }
    }

    // ================= REPORT =================

    // Writes report.txt and also returns the text (so the GUI can show it)
    public String generateReport() throws InvalidInputException {
        StringBuilder sb = new StringBuilder();   // builds a long text step by step
        sb.append("CLASS PERFORMANCE REPORT\n");
        sb.append("Date: ").append(today()).append("\n");
        sb.append("------------------------------\n");

        int studentCount = 0;
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Student) {
                Student s = (Student) users[i];
                studentCount++;
                sb.append(s.getUserId()).append(" - ").append(s.getName())
                  .append(" | Quizzes: ").append(s.getQuizzesTaken())
                  .append(" | Average: ")
                  .append(String.format("%.1f", s.getAverageScore())).append("%\n");
            }
        }

        double total = 0;
        for (int i = 0; i < attemptCount; i++) {
            total += attempts[i].getPercentage();
        }
        double classAverage = (attemptCount == 0) ? 0 : total / attemptCount;

        sb.append("------------------------------\n");
        sb.append("Total students: ").append(studentCount).append("\n");
        sb.append("Total attempts: ").append(attemptCount).append("\n");
        sb.append("Class average: ").append(String.format("%.1f", classAverage)).append("%\n");

        try (PrintWriter writer = new PrintWriter(new FileWriter(REPORT_FILE))) {
            writer.print(sb.toString());
        } catch (IOException e) {
            throw new InvalidInputException("Could not write report.txt.");
        }
        return sb.toString();
    }

    // ================= LOAD / SAVE EVERYTHING =================

    // Call once when the program starts (order matters: users first)
    public void loadAll() {
        loadUsers();
        loadQuestions();
        loadAttempts();
    }

    // Call after changes, or when the program closes
    public void saveAll() {
        saveUsers();
        saveQuestions();
        saveAttempts();
    }
    // ---------- Small helpers ----------

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private boolean hasPipe(String text) {
        return text != null && text.contains("|");
    }
}