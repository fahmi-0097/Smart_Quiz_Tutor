# Smart Quiz & Study Tutor

A Java Swing desktop application where **educators** build a question bank and **students** take quizzes, review their mistakes, and ask an **AI tutor** to explain questions they got wrong. All data is stored in plain text files, so no database is needed.

## Features

**Students**
- Register a new student account or log in
- Take quizzes made of multiple-choice and true/false questions
- Ask the AI Tutor for a step-by-step explanation of a question
- View quiz history (score, date)
- Review mistakes from past attempts

**Educators**
- Add multiple-choice (A–D) and true/false questions, each with a built-in explanation
- Search, browse and delete questions (at least one question must always remain)
- Generate a class performance report (`report.txt`) with per-student averages and the class average

**AI Tutor**
- Sends the question to an AI model through the ILMU API (`https://api.ilmu.ai/v1/chat/completions`, model `nemo-super`)
- Every AI response is appended to `ai_log.txt` with a timestamp

## Requirements

- **JDK 25** (the project is compiled with `javac.source=25` / `javac.target=25`)
- Internet connection and an ILMU API key (only needed for the AI Tutor; everything else works offline)
- Optional: [Apache NetBeans](https://netbeans.apache.org/) to open and build the project

## Setup

1. **Add your API key.** Edit `config.txt` in the project root so it contains one line:

   ```
   ILMU_API_KEY=your_key_here
   ```

   If the key is missing or still set to `put_your_key_here`, the AI Tutor shows an error and the rest of the app keeps working.

2. **Run the app from the project root folder.** The data files (`users.txt`, `questions.txt`, `attempts.txt`, `config.txt`) are read using relative paths, so the working directory must be the folder that contains them.

### Run from NetBeans

Open the project folder in NetBeans, set the main class to `smartquiztutor.MainAppGUI` (Project Properties → Run), then press **Run**.

### Run from the command line

```bash
# compile
mkdir -p build/classes
javac -d build/classes src/smartquiztutor/*.java

# run (from the project root)
java -cp build/classes smartquiztutor.MainAppGUI
```

Or use the prebuilt jar:

```bash
java -cp dist/SmartQuizTutor.jar smartquiztutor.MainAppGUI
```

> **Note:** `java -jar dist/SmartQuizTutor.jar` will not work yet because the jar manifest has no `Main-Class` entry. Set `main.class=smartquiztutor.MainAppGUI` in `nbproject/project.properties` and rebuild to fix this.

## Demo accounts

| Role     | User ID | Password   |
|----------|---------|------------|
| Educator | `E001`  | `admin123` |
| Student  | `S001`  | `1234`     |
| Student  | `S002`  | `1234`     |

New students can register from the login screen. Educator accounts are added by editing `users.txt`.

## Project structure

```
SmartQuizTutor/
├── src/smartquiztutor/
│   ├── MainAppGUI.java        # Entry point; main window, switches screens
│   ├── LoginPanel.java        # Login and student registration
│   ├── StudentPanel.java      # Student dashboard, history, mistakes
│   ├── QuizPanel.java         # Quiz screen and AI explanation button
│   ├── EducatorPanel.java     # Add/manage questions, generate report
│   ├── DataManager.java       # Loads, validates and saves all data files
│   ├── AIHelper.java          # HTTP client for the ILMU API
│   ├── User.java              # Base class for users
│   ├── Student.java           # Student (extends User)
│   ├── Educator.java          # Educator (extends User)
│   ├── Question.java          # Abstract base class for questions
│   ├── MCQQuestion.java       # Multiple-choice question
│   ├── TrueFalseQuestion.java # True/false question
│   ├── QuizAttempt.java       # One completed quiz attempt
│   ├── InvalidInputException.java
│   └── AIServiceException.java
├── users.txt                  # User accounts
├── questions.txt              # Question bank
├── attempts.txt               # Quiz attempt history
├── config.txt                 # API key (do not share)
├── report.txt                 # Generated class report
├── ai_log.txt                 # Log of AI tutor responses
├── dist/SmartQuizTutor.jar    # Prebuilt jar
├── build/                     # Compiled classes
└── nbproject/, build.xml      # NetBeans / Ant build files
```

## Data file formats

Fields are separated by `|`, so that character is rejected in any user input.

```
users.txt      Educator|ID|Name|Password|Department
               Student|ID|Name|Password

questions.txt  MCQ|Question|OptA|OptB|OptC|OptD|CorrectLetter|Explanation
               TF|Question|True or False|Explanation

attempts.txt   StudentID|Score|Total|Date|Missed questions (separated by ;)
```

## OOP concepts used

- **Abstraction:** `Question` is an abstract class with abstract methods (`checkAnswer`, `getType`, `toFileLine`, `getDisplayText`)
- **Inheritance:** `MCQQuestion` and `TrueFalseQuestion` extend `Question`; `Student` and `Educator` extend `User`
- **Polymorphism / overriding:** each question type implements its own checking, display and file format
- **Encapsulation:** private fields with getters
- **Custom exceptions:** `InvalidInputException` for validation and `AIServiceException` for AI failures

## Known limits

- Capacity is fixed by array size: 100 users, 100 questions, 500 attempts
- Passwords are stored in plain text in `users.txt`
- The AI request times out after 10 seconds
- The API key is read from `config.txt` at request time and is never compiled into the code

## Security note

`config.txt` holds your private API key. Do not commit it to a public repository or include it when sharing the project. Add it to `.gitignore` if you use Git.
