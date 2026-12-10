package JavaProject;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Central place for all appointment rules. It never changes any data; it only
 * checks a request and either returns normally or throws a descriptive
 * exception. Used by Appointment (slot format) and AppointmentScheduler
 * (booking, cancelling, rescheduling).
 *
 * Rules enforced:
 *  1. Doctor must be free for the requested date and time.
 *  2. Double booking is prevented.
 *  3. Date and time are valid (working hours, 30-minute slots).
 *  4. Booking in the past is prevented.
 *  5. Appointment ID must exist before cancellation.
 *  6. An already cancelled appointment cannot be cancelled again.
 *  7. Rescheduling requests are validated.
 *  8. Rescheduling to an occupied slot is prevented.
 *
 * Author: Student 3 - Exception handling and appointment validation
 */
public final class AppointmentValidator {

    private static final int OPENING_MINUTES = 9 * 60;        // 9:00 AM
    private static final int CLOSING_MINUTES = 17 * 60 + 30;  // 5:30 PM
    private static final int SLOT_LENGTH = 30;

    private AppointmentValidator() {
        // utility class - no objects needed
    }

    // ---------------------------------------------------------------
    // Slot, date and time validation (rules 3 and 4)
    // ---------------------------------------------------------------

    /**
     * Validates a slot text and returns it in normalised form, e.g.
     * "9am", "09:00 am" and "9:00AM" all become "9:00 AM".
     */
    public static String validateSlot(String slot) throws InvalidSlotException {
        if (slot == null || slot.trim().isEmpty()) {
            throw new InvalidSlotException("Appointment slot cannot be empty.");
        }

        String clean = slot.trim().replaceAll("\\s+", " ");
        clean = clean.replaceAll("(?i)\\s*(AM|PM)$", " $1")
                     .trim().toUpperCase(Locale.ENGLISH);

        if (!clean.matches("(0?[1-9]|1[0-2])(:[0-5][0-9])? (AM|PM)")) {
            throw new InvalidSlotException("Invalid slot '" + slot.trim()
                    + "'. Example of a valid slot: 9:00 AM.");
        }

        String[] parts = clean.split(" ");
        String[] time = parts[0].split(":");
        int hour = Integer.parseInt(time[0]);
        int minute = time.length == 2 ? Integer.parseInt(time[1]) : 0;
        String meridiem = parts[1];

        int minutes = toMinutes(hour, minute, meridiem);

        if (minutes < OPENING_MINUTES || minutes > CLOSING_MINUTES) {
            throw new InvalidSlotException(
                    "Appointment times must be between 9:00 AM and 5:30 PM.");
        }
        if ((minutes - OPENING_MINUTES) % SLOT_LENGTH != 0) {
            throw new InvalidSlotException(
                    "Appointment slot must be in 30-minute steps (e.g. 10:00 AM, 10:30 AM).");
        }
        return hour + ":" + (minute == 0 ? "00" : "30") + " " + meridiem;
    }

    /** Returns true if the slot text is valid (no exception thrown). */
    public static boolean isValidSlot(String slot) {
        try {
            validateSlot(slot);
            return true;
        } catch (InvalidSlotException ex) {
            return false;
        }
    }

    /** The date must be given and must not be before today. */
    public static void validateDate(LocalDate date) throws InvalidSlotException {
        if (date == null) {
            throw new InvalidSlotException("Appointment date cannot be empty.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidSlotException(
                    "Appointment date " + date + " is in the past. Please choose today or a later date.");
        }
    }

    /**
     * Validates date and slot together and rejects a time that has already
     * passed today. Returns the normalised slot.
     */
    public static String validateDateAndSlot(LocalDate date, String slot)
            throws InvalidSlotException {
        validateDate(date);
        String valid = validateSlot(slot);
        if (date.equals(LocalDate.now())
                && LocalDateTime.of(date, toLocalTime(valid)).isBefore(LocalDateTime.now())) {
            throw new InvalidSlotException(
                    "The slot " + valid + " today has already passed. Please select a later slot.");
        }
        return valid;
    }

    // ---------------------------------------------------------------
    // Booking rules (rules 1 and 2)
    // ---------------------------------------------------------------

    /** Builds the key that identifies one doctor on one date at one slot. */
    public static String createBookingKey(int doctorId, LocalDate date, String slot) {
        return doctorId + "|" + date + "|" + slot;
    }

    /** Rule 1: is this doctor already booked for the date and slot? */
    public static boolean isDoctorBooked(Set<String> bookedKeys, int doctorId,
                                         LocalDate date, String slot) {
        return bookedKeys.contains(createBookingKey(doctorId, date, slot));
    }

    /** Rule 2: throws if the doctor is already booked. */
    public static void checkNoDoubleBooking(Set<String> bookedKeys, int doctorId,
                                            LocalDate date, String slot)
            throws SlotAlreadyBookedException {
        if (isDoctorBooked(bookedKeys, doctorId, date, slot)) {
            throw new SlotAlreadyBookedException();
        }
    }

    /**
     * Validates a complete booking request and returns the normalised slot.
     * Checks: people present, specialization matches the doctor, date/slot
     * valid and not in the past, and doctor not already booked.
     */
    public static String validateBooking(Doctor doctor, Patient patient,
                                         String specialization, LocalDate date,
                                         String slot, Set<String> bookedKeys)
            throws AppointmentException {
        if (doctor == null) {
            throw new AppointmentException("Doctor cannot be empty.");
        }
        if (patient == null) {
            throw new AppointmentException("Patient cannot be empty.");
        }
        String doctorSpec = doctor.getSpecialization();
        if (doctorSpec == null || doctorSpec.trim().isEmpty()) {
            throw new AppointmentException("Doctor specialization is not specified.");
        }
        if (specialization != null && !specialization.trim().isEmpty()
                && !doctorSpec.trim().equalsIgnoreCase(specialization.trim())) {
            throw new AppointmentException("Doctor " + doctor.getName()
                    + " does not belong to the " + specialization.trim() + " specialization.");
        }

        String validSlot = validateDateAndSlot(date, slot);
        checkNoDoubleBooking(bookedKeys, doctor.getPersonId(), date, validSlot);
        return validSlot;
    }

    // ---------------------------------------------------------------
    // Cancellation rules (rules 5 and 6)
    // ---------------------------------------------------------------

    /**
     * Checks that the ID exists and the appointment is not already cancelled.
     * Returns the active appointment that may be cancelled.
     */
    public static Appointment validateCancellation(int appointmentId,
                                                   Map<Integer, Appointment> activeById,
                                                   Map<Integer, Appointment> cancelledById)
            throws AppointmentException {
        Appointment active = activeById.get(appointmentId);
        if (active != null) {
            return active;
        }
        if (cancelledById.containsKey(appointmentId)) {
            throw new AppointmentException(
                    "Appointment " + appointmentId + " is already cancelled.");
        }
        throw new AppointmentException(
                "Appointment ID " + appointmentId + " does not exist.");
    }

    // ---------------------------------------------------------------
    // Rescheduling rules (rules 7 and 8)
    // ---------------------------------------------------------------

    /**
     * Validates a reschedule request and returns the normalised new slot.
     * A null newDate means "keep the current date".
     */
    public static String validateReschedule(Appointment appointment, LocalDate newDate,
                                            String newSlot, Set<String> bookedKeys,
                                            Map<Integer, Appointment> cancelledById,
                                            int appointmentId)
            throws AppointmentException {
        if (appointment == null) {
            if (cancelledById.containsKey(appointmentId)) {
                throw new AppointmentException("A cancelled appointment ("
                        + appointmentId + ") cannot be rescheduled.");
            }
            throw new AppointmentException(
                    "Appointment ID " + appointmentId + " does not exist.");
        }
        if ("Cancelled".equalsIgnoreCase(appointment.getStatus())) {
            throw new AppointmentException("A cancelled appointment cannot be rescheduled.");
        }

        LocalDate target = newDate == null ? appointment.getAppointmentDate() : newDate;
        String validSlot = validateDateAndSlot(target, newSlot);

        String oldKey = createBookingKey(appointment.getDoctor().getPersonId(),
                appointment.getAppointmentDate(), appointment.getSlot());
        String newKey = createBookingKey(appointment.getDoctor().getPersonId(),
                target, validSlot);

        if (oldKey.equals(newKey)) {
            throw new AppointmentException(
                    "The appointment is already scheduled for that date and time.");
        }
        if (bookedKeys.contains(newKey)) {
            throw new SlotAlreadyBookedException();
        }
        return validSlot;
    }

    // ---------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------

    private static int toMinutes(int hour, String minuteText, String meridiem) {
        return toMinutes(hour, Integer.parseInt(minuteText), meridiem);
    }

    private static int toMinutes(int hour, int minute, String meridiem) {
        int h24 = hour % 12;
        if ("PM".equals(meridiem)) {
            h24 += 12;
        }
        return h24 * 60 + minute;
    }

    /** Converts a normalised slot such as "1:30 PM" to a LocalTime. */
    private static LocalTime toLocalTime(String slot) {
        String[] parts = slot.split(" ");
        String[] time = parts[0].split(":");
        int minutes = toMinutes(Integer.parseInt(time[0]), time[1], parts[1]);
        return LocalTime.of(minutes / 60, minutes % 60);
    }
}
