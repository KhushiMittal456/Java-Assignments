package JavaProject;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Student 4: Displays the daily appointment schedule for one doctor.
 * Uses the existing AppointmentScheduler methods from Student 2/3.
 */
public class DailyScheduleReport {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static void displaySchedule(Doctor doctor,
                                       LocalDate date,
                                       AppointmentScheduler scheduler) {
        if (doctor == null || date == null || scheduler == null) {
            System.out.println("Unable to generate schedule. Required details are missing.");
            return;
        }

        List<Appointment> dailyAppointments =
                scheduler.getDailySchedule(doctor.getPersonId(), date);

        System.out.println("\n============================================================");
        System.out.println("                    DOCTOR DAILY SCHEDULE");
        System.out.println("============================================================");
        System.out.println("Doctor ID       : " + doctor.getPersonId());
        System.out.println("Doctor Name     : " + doctor.getName());
        System.out.println("Specialization  : " + doctor.getSpecialization());
        System.out.println("Date            : " + date.format(DATE_FORMAT));
        System.out.println("------------------------------------------------------------");

        if (dailyAppointments.isEmpty()) {
            System.out.println("No appointments available for this doctor on this date.");
        } else {
            System.out.printf("%-15s %-22s %-15s %-14s%n",
                    "Appointment ID", "Patient Name", "Time Slot", "Status");
            System.out.println("------------------------------------------------------------");

            // AppointmentScheduler already returns the daily list sorted by slot.
            for (Appointment appointment : dailyAppointments) {
                System.out.printf("%-15d %-22s %-15s %-14s%n",
                        appointment.getAppointmentId(),
                        appointment.getPatient().getName(),
                        appointment.getSlot(),
                        appointment.getStatus());
            }
        }

        System.out.println("------------------------------------------------------------");
        System.out.println("Total Appointments: " + dailyAppointments.size());
        System.out.println("============================================================");
    }
}
