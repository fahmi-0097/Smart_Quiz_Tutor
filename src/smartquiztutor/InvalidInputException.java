
package smartquiztutor;

/**
 * Custom exception used when a user enters invalid information.
 */
public class InvalidInputException extends Exception {

    // Constructor
    public InvalidInputException(String message) {
        super(message);
    }
}