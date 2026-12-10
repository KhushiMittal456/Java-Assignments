package JavaProject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Manages appointment booking, cancellation, rescheduling and daily schedules.
 * A doctor may have only one appointment for a given date and time slot.
 */
public class AppointmentScheduler {

    private final Map<Integer, Appointment> appointmentsById = new HashMap<>();
    private final Map<String, List<Appointment>> appointmentsBySpecialization = new HashMap<>();

    // Cancelled appointments are kept so a second cancel can be reported clearly.
    private final Map<Integer, Appointment> cancelledById = new HashMap<>();

    // Key format: doctorId|yyyy-MM-dd|slot
    private final Set<String> bookedDoctorSlots = new TreeSet<>();

    private String createBookingKey(int doctorId, LocalDate date, String slot) {
        return AppointmentValidator.createBookingKey(doctorId, date, slot);
    }

    /**
     * Original method retained for compatibility. It books for today's date.
     */
    public Appointment bookAppointment(Doctor doctor, Patient patient,
                                        String specialization, String slot)
            throws AppointmentException {
        return bookAppointment(doctor, patient, specialization, LocalDate.now(), slot);
    }

    /** Books an appointment for a specified date. */
    public Appointment bookAppointment(Doctor doctor, Patient patient,
                                       String specialization, LocalDate date, String slot)
            throws AppointmentException {

        // All booking rules (nulls, specialization, past date, slot format,
        // double booking) are checked by Student 3's validator.
        String validSlot = AppointmentValidator.validateBooking(
                doctor, patient, specialization, date, slot, bookedDoctorSlots);
        String key = createBookingKey(doctor.getPersonId(), date, validSlot);
        String requestedSpecialization = doctor.getSpecialization().trim();

        Appointment appointment =
                new Appointment(doctor, patient, requestedSpecialization, date, validSlot);

        appointmentsById.put(appointment.getAppointmentId(), appointment);
        appointmentsBySpecialization
                .computeIfAbsent(appointment.getSpecialization().toLowerCase(), k -> new ArrayList<>())
                .add(appointment);
        bookedDoctorSlots.add(key);

        return appointment;
    }

    /** Original method retained for compatibility; keeps the existing date. */
    public Appointment rescheduleAppointment(int appointmentId, String newSlot)
            throws AppointmentException {
        return rescheduleAppointment(appointmentId, null, newSlot);
    }

    /**
     * Reschedules an appointment. Pass null as newDate to retain its current date.
     */
    public Appointment rescheduleAppointment(int appointmentId, LocalDate newDate, String newSlot)
            throws AppointmentException {

        Appointment appointment = appointmentsById.get(appointmentId);
        String validSlot = AppointmentValidator.validateReschedule(
                appointment, newDate, newSlot, bookedDoctorSlots, cancelledById, appointmentId);
        LocalDate targetDate = newDate == null ? appointment.getAppointmentDate() : newDate;
        String oldKey = createBookingKey(
                appointment.getDoctor().getPersonId(),
                appointment.getAppointmentDate(), appointment.getSlot());
        String newKey = createBookingKey(
                appointment.getDoctor().getPersonId(), targetDate, validSlot);

        // Remove old booking and replace it only after all validation succeeds.
        bookedDoctorSlots.remove(oldKey);

        // Appointment date is immutable. A new date requires a replacement appointment.
        // To keep the existing appointment ID and date updateable, date is managed below
        // through the Appointment internal update method.
        appointment.updateSchedule(targetDate, validSlot);
        bookedDoctorSlots.add(newKey);

        return appointment;
    }

    /**
     * Cancels an appointment and frees its doctor/date/slot combination.
     * Throws AppointmentException if the ID does not exist or the
     * appointment is already cancelled.
     */
    public void cancelAppointment(int appointmentId) throws AppointmentException {
        Appointment appointment = AppointmentValidator.validateCancellation(
                appointmentId, appointmentsById, cancelledById);

        appointmentsById.remove(appointmentId);
        appointment.cancelAppointment();
        cancelledById.put(appointmentId, appointment);
        bookedDoctorSlots.remove(createBookingKey(
                appointment.getDoctor().getPersonId(),
                appointment.getAppointmentDate(), appointment.getSlot()));

        String specializationKey = appointment.getSpecialization().toLowerCase();
        List<Appointment> list = appointmentsBySpecialization.get(specializationKey);
        if (list != null) {
            list.removeIf(item -> item.getAppointmentId() == appointmentId);
            if (list.isEmpty()) {
                appointmentsBySpecialization.remove(specializationKey);
            }
        }
    }

    /** Returns active appointments for a specialization (case-insensitive). */
    public List<Appointment> getAppointmentsForSpecialization(String specialization) {
        if (specialization == null || specialization.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<Appointment> result =
                appointmentsBySpecialization.get(specialization.trim().toLowerCase());
        return result == null ? Collections.emptyList() : new ArrayList<>(result);
    }

    /** Returns all active appointments for a doctor, across all dates. */
    public List<Appointment> getAppointmentsForDoctor(int doctorId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointmentsById.values()) {
            if (appointment.getDoctor().getPersonId() == doctorId) {
                result.add(appointment);
            }
        }
        sortAppointments(result);
        return result;
    }

    /** Returns a doctor's appointments for one particular day, sorted by time. */
    public List<Appointment> getDailySchedule(int doctorId, LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Schedule date cannot be null.");
        }

        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointmentsById.values()) {
            if (appointment.getDoctor().getPersonId() == doctorId
                    && appointment.getAppointmentDate().equals(date)) {
                result.add(appointment);
            }
        }
        sortAppointments(result);
        return result;
    }

    /** Compatibility-friendly alias for daily schedule retrieval. */
    public List<Appointment> getAppointmentsForDoctor(int doctorId, LocalDate date) {
        return getDailySchedule(doctorId, date);
    }

    private void sortAppointments(List<Appointment> appointments) {
        appointments.sort(Comparator
                .comparing(Appointment::getAppointmentDate)
                .thenComparingInt(a -> slotToMinutes(a.getSlot())));
    }

    private int slotToMinutes(String slot) {
        String[] parts = slot.split(" ");
        String[] time = parts[0].split(":");
        int hour = Integer.parseInt(time[0]) % 12;
        int minute = Integer.parseInt(time[1]);
        if ("PM".equals(parts[1])) {
            hour += 12;
        }
        return hour * 60 + minute;
    }

    /** Returns a defensive copy of the specialization index. */
    public Map<String, List<Appointment>> getAppointmentsBySpecialization() {
        Map<String, List<Appointment>> copy = new HashMap<>();
        for (Map.Entry<String, List<Appointment>> entry
                : appointmentsBySpecialization.entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return copy;
    }

    public Appointment getAppointmentById(int appointmentId) {
        return appointmentsById.get(appointmentId);
    }

    public int getTotalAppointments() {
        return appointmentsById.size();
    }
}
