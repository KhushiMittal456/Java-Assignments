package JavaProject;

/**
 * Thrown when a doctor already has an appointment for the requested
 * date and time slot (double booking), either when booking a new
 * appointment or when rescheduling an existing one.
 *
 * Author: Student 3 - Exception handling and appointment validation
 */
public class SlotAlreadyBookedException extends AppointmentException {

    private static final long serialVersionUID = 1L;

    public static final String DEFAULT_MESSAGE =
            "This doctor is already booked for the selected time slot. "
            + "Please select another slot.";

    public SlotAlreadyBookedException() {
        super(DEFAULT_MESSAGE);
    }

    public SlotAlreadyBookedException(String message) {
        super(message);
    }
}
