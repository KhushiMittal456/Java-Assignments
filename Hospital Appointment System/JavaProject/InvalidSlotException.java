package JavaProject;

/**
 * Thrown when the requested appointment date or time slot is not acceptable:
 * empty or badly formatted slot, outside working hours (9:00 AM - 5:30 PM),
 * not in 30-minute steps, or a date/time that is already in the past.
 *
 * Author: Student 3 - Exception handling and appointment validation
 */
public class InvalidSlotException extends AppointmentException {

    private static final long serialVersionUID = 1L;

    public InvalidSlotException(String message) {
        super(message);
    }
}
