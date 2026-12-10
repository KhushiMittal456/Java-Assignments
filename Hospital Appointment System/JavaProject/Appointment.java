package JavaProject;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Represents one hospital appointment.
 * Appointment IDs are generated automatically and are unique during one
 * application run. The appointment date and slot identify the booking time.
 */
public class Appointment {

    private static final int STARTING_ID = 1001;
    private static int nextAppointmentId = STARTING_ID;

    public static final Set<String> VALID_SLOTS =
            Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
                    "9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM",
                    "11:00 AM", "11:30 AM", "12:00 PM", "12:30 PM",
                    "1:00 PM", "1:30 PM", "2:00 PM", "2:30 PM",
                    "3:00 PM", "3:30 PM", "4:00 PM", "4:30 PM",
                    "5:00 PM", "5:30 PM"
            )));

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final int appointmentId;
    private final Doctor doctor;
    private final Patient patient;
    private final String specialization;
    private LocalDate appointmentDate;
    private String slot;
    private String status;

    public Appointment(Doctor doctor, Patient patient,
                       String specialization, String slot)
            throws InvalidSlotException {
        this(doctor, patient, specialization, LocalDate.now(), slot);
    }

    public Appointment(Doctor doctor, Patient patient, String slot)
            throws InvalidSlotException {
        this(doctor, patient, null, LocalDate.now(), slot);
    }

    public Appointment(Doctor doctor, Patient patient, String specialization,
                       LocalDate appointmentDate, String slot)
            throws InvalidSlotException {

        if (doctor == null) {
            throw new IllegalArgumentException("Doctor cannot be null.");
        }
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Appointment date cannot be null.");
        }

        String doctorSpecialization = doctor.getSpecialization();
        String requestedSpecialization =
                (specialization == null || specialization.trim().isEmpty())
                ? doctorSpecialization : specialization.trim();

        if (doctorSpecialization == null
                || !doctorSpecialization.trim().equalsIgnoreCase(requestedSpecialization)) {
            throw new IllegalArgumentException(
                    "Doctor's specialization does not match the requested specialization.");
        }

        this.appointmentId = generateNextId();
        this.doctor = doctor;
        this.patient = patient;
        this.specialization = doctorSpecialization.trim();
        this.appointmentDate = appointmentDate;
        this.slot = validateSlot(slot);
        this.status = "Scheduled";
    }

    private static synchronized int generateNextId() {
        return nextAppointmentId++;
    }

    public static synchronized int getNextAppointmentId() {
        return nextAppointmentId;
    }

    public static boolean isValidSlot(String slot) {
        return AppointmentValidator.isValidSlot(slot);
    }

    /**
     * Accepts a valid 30-minute slot between 9:00 AM and 5:30 PM.
     * Validation rules live in AppointmentValidator.
     */
    public static String validateSlot(String slot) throws InvalidSlotException {
        return AppointmentValidator.validateSlot(slot);
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Patient getPatient() {
        return patient;
    }

    public String getSpecialization() {
        return specialization;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    // Package-private: only AppointmentScheduler should change a live booking's date/slot.
    void updateSchedule(LocalDate newDate, String newSlot) throws InvalidSlotException {
        if (newDate == null) {
            throw new IllegalArgumentException("Appointment date cannot be null.");
        }
        if ("Cancelled".equalsIgnoreCase(status)) {
            throw new IllegalStateException("A cancelled appointment cannot be rescheduled.");
        }
        this.appointmentDate = newDate;
        this.slot = validateSlot(newSlot);
        this.status = "Rescheduled";
    }

    public String getSlot() {
        return slot;
    }

    /**
     * Retained for compatibility with the original project.
     * Prefer AppointmentScheduler.rescheduleAppointment() so availability
     * records are updated together with the appointment.
     */
    @Deprecated
    public void setSlot(String slot) throws InvalidSlotException {
        if ("Cancelled".equalsIgnoreCase(status)) {
            throw new IllegalStateException("A cancelled appointment cannot be rescheduled.");
        }
        this.slot = validateSlot(slot);
        this.status = "Rescheduled";
    }

    public String getStatus() {
        return status;
    }

    /** Retained for compatibility; only the supported statuses are accepted. */
    public void setStatus(String status) {
        if (status == null || !(status.equalsIgnoreCase("Scheduled")
                || status.equalsIgnoreCase("Rescheduled")
                || status.equalsIgnoreCase("Cancelled"))) {
            throw new IllegalArgumentException("Status must be Scheduled, Rescheduled or Cancelled.");
        }
        this.status = normalizeStatus(status);
    }

    private String normalizeStatus(String value) {
        if (value.equalsIgnoreCase("scheduled")) return "Scheduled";
        if (value.equalsIgnoreCase("rescheduled")) return "Rescheduled";
        return "Cancelled";
    }

    public void cancelAppointment() {
        this.status = "Cancelled";
    }

    /**
     * Retained for compatibility. For a live booking, use the scheduler's
     * reschedule method to avoid leaving the old slot marked as occupied.
     */
    @Deprecated
    public void reschedule(String newSlot) throws InvalidSlotException {
        if ("Cancelled".equalsIgnoreCase(status)) {
            throw new IllegalStateException("A cancelled appointment cannot be rescheduled.");
        }
        this.slot = validateSlot(newSlot);
        this.status = "Rescheduled";
    }

    public void displayAppointmentDetails() {
        System.out.println("Appointment ID: " + appointmentId);
        System.out.println("Date: " + appointmentDate.format(DATE_FORMAT));
        System.out.println("Doctor: " + doctor.getName());
        System.out.println("Patient: " + patient.getName());
        System.out.println("Specialization: " + specialization);
        System.out.println("Slot: " + slot);
        System.out.println("Status: " + status);
    }

    @Override
    public String toString() {
        return "Appointment[" + appointmentId + ", "
                + appointmentDate.format(DATE_FORMAT) + ", "
                + specialization + ", " + slot + ", " + status + "]";
    }
}
