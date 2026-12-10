package smartquiztutor;

// Custom exception for AI problems
// (API key missing or invalid, no internet connection)
// AIHelper will THROW it, the GUI will CATCH it and show a fallback message
public class AIServiceException extends Exception {

    // Constructor: message explains what went wrong
    public AIServiceException(String message) {
        super(message); // pass the message to Java's built-in Exception
    }
}