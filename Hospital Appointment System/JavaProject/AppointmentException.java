package JavaProject;

/**
 * Base (checked) exception for every appointment-related rule violation.
 * Specific problems have their own subclasses (SlotAlreadyBookedException,
 * InvalidSlotException), so callers can catch either one precise problem or
 * all appointment errors at once with a single catch block.
 *
 * Author: Student 3 - Exception handling and appointment validation
 */
public class AppointmentException extends Exception {

    private static final long serialVersionUID = 1L;

    public AppointmentException(String message) {
        super(message);
    }

    public AppointmentException(String message, Throwable cause) {
        super(message, cause);
    }

    /** Message in the format shown to the end user by the menu. */
    public String getUserMessage() {
        return "ERROR: " + getMessage();
    }
}
