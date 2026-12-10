package JavaProject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Student 4: Main driver program for the Hospital Appointment System.
 * Integrates Person, Doctor, Patient, Appointment and AppointmentScheduler.
 */
public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static final AppointmentScheduler SCHEDULER = new AppointmentScheduler();
    private static final List<Doctor> DOCTORS = new ArrayList<>();
    private static final List<Patient> PATIENTS = new ArrayList<>();

    public static void main(String[] args) {
        int choice;
        System.out.println("\n===============================================");
        System.out.println("       HOSPITAL APPOINTMENT SYSTEM");
        System.out.println("===============================================");

        do {
            displayMenu();
            choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        registerDoctor();
                        break;
                    case 2:
                        registerPatient();
                        break;
                    case 3:
                        bookAppointment();
                        break;
                    case 4:
                        showDailySchedule();
                        break;
                    case 5:
                        cancelAppointment();
                        break;
                    case 6:
                        rescheduleAppointment();
                        break;
                    case 7:
                        viewAllAppointments();
                        break;
                    case 8:
                        System.out.println("Thank you for using the Hospital Appointment System!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please select 1 to 8.");
                }
            } catch (AppointmentException e) {
                System.out.println(e.getUserMessage());
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (choice != 8);

        SC.close();
    }

    private static void displayMenu() {
        System.out.println("\n---------------- MAIN MENU ----------------");
        System.out.println("1. Register Doctor");
        System.out.println("2. Register Patient");
        System.out.println("3. Book Appointment");
        System.out.println("4. View Doctor Daily Schedule");
        System.out.println("5. Cancel Appointment");
        System.out.println("6. Reschedule Appointment");
        System.out.println("7. View All Appointments");
        System.out.println("8. Exit");
        System.out.println("-------------------------------------------");
    }

    private static void registerDoctor() {
        System.out.println("\n--- Doctor Registration ---");
        int id = readInt("Enter Doctor ID: ");
        if (findDoctor(id) != null || findPatient(id) != null) {
            System.out.println("This person ID is already in use.");
            return;
        }

        String name = readText("Enter Doctor Name: ");
        int age = readInt("Enter Age: ");
        String gender = readText("Enter Gender: ");
        String contact = readText("Enter Contact Number: ");
        String specialization = readText("Enter Specialization: ");
        int experience = readInt("Enter Years of Experience: ");
        double fees = readDouble("Enter Consultation Fees: ");

        Doctor doctor = new Doctor(id, name, age, gender, contact,
                specialization, experience, fees);
        DOCTORS.add(doctor);
        System.out.println("Doctor registered successfully.");
    }

    private static void registerPatient() {
        System.out.println("\n--- Patient Registration ---");
        int id = readInt("Enter Patient ID: ");
        if (findDoctor(id) != null || findPatient(id) != null) {
            System.out.println("This person ID is already in use.");
            return;
        }

        String name = readText("Enter Patient Name: ");
        int age = readInt("Enter Age: ");
        String gender = readText("Enter Gender: ");
        String contact = readText("Enter Contact Number: ");
        String bloodGroup = readText("Enter Blood Group: ");
        String medicalHistory = readText("Enter Medical History: ");
        String address = readText("Enter Address: ");

        Patient patient = new Patient(id, name, age, gender, contact,
                bloodGroup, medicalHistory, address);
        PATIENTS.add(patient);
        System.out.println("Patient registered successfully.");
    }

    private static void bookAppointment() throws AppointmentException {
        System.out.println("\n--- Book Appointment ---");
        if (DOCTORS.isEmpty() || PATIENTS.isEmpty()) {
            System.out.println("Please register at least one doctor and one patient first.");
            return;
        }

        showDoctors();
        int doctorId = readInt("Enter Doctor ID: ");
        Doctor doctor = findDoctor(doctorId);
        if (doctor == null) {
            System.out.println("Doctor ID not found.");
            return;
        }

        showPatients();
        int patientId = readInt("Enter Patient ID: ");
        Patient patient = findPatient(patientId);
        if (patient == null) {
            System.out.println("Patient ID not found.");
            return;
        }

        System.out.println("Specialization: " + doctor.getSpecialization());
        LocalDate date = readDate("Enter Appointment Date (dd-MM-yyyy): ");
        String slot = readText("Enter Time Slot (example: 10:00 AM): ");

        Appointment appointment = SCHEDULER.bookAppointment(
                doctor, patient, doctor.getSpecialization(), date, slot);

        System.out.println("Appointment booked successfully.");
        System.out.println("Generated Appointment ID: " + appointment.getAppointmentId());
        appointment.displayAppointmentDetails();
    }

    private static void showDailySchedule() {
        System.out.println("\n--- Doctor Daily Schedule ---");
        if (DOCTORS.isEmpty()) {
            System.out.println("No doctors are registered.");
            return;
        }

        showDoctors();
        int doctorId = readInt("Enter Doctor ID: ");
        Doctor doctor = findDoctor(doctorId);
        if (doctor == null) {
            System.out.println("Doctor ID not found.");
            return;
        }

        LocalDate date = readDate("Enter Schedule Date (dd-MM-yyyy): ");
        DailyScheduleReport.displaySchedule(doctor, date, SCHEDULER);
    }

    private static void cancelAppointment() throws AppointmentException {
        int appointmentId = readInt("Enter Appointment ID to cancel: ");
        SCHEDULER.cancelAppointment(appointmentId);
        System.out.println("Appointment cancelled successfully.");
    }

    private static void rescheduleAppointment() throws AppointmentException {
        int appointmentId = readInt("Enter Appointment ID to reschedule: ");
        LocalDate newDate = readDate("Enter New Date (dd-MM-yyyy): ");
        String newSlot = readText("Enter New Time Slot (example: 11:30 AM): ");

        Appointment updated = SCHEDULER.rescheduleAppointment(
                appointmentId, newDate, newSlot);
        System.out.println("Appointment rescheduled successfully.");
        updated.displayAppointmentDetails();
    }

    private static void viewAllAppointments() {
        System.out.println("\n--- All Active Appointments ---");
        int total = 0;

        for (Doctor doctor : DOCTORS) {
            List<Appointment> appointments =
                    SCHEDULER.getAppointmentsForDoctor(doctor.getPersonId());

            for (Appointment appointment : appointments) {
                appointment.displayAppointmentDetails();
                System.out.println("-------------------------------------------");
                total++;
            }
        }

        if (total == 0) {
            System.out.println("No active appointments available.");
        }
        System.out.println("Total Active Appointments: " + total);
    }

    private static void showDoctors() {
        System.out.println("\nRegistered Doctors:");
        for (Doctor doctor : DOCTORS) {
            System.out.println("ID: " + doctor.getPersonId()
                    + " | Name: " + doctor.getName()
                    + " | Specialization: " + doctor.getSpecialization());
        }
    }

    private static void showPatients() {
        System.out.println("\nRegistered Patients:");
        for (Patient patient : PATIENTS) {
            System.out.println("ID: " + patient.getPersonId()
                    + " | Name: " + patient.getName());
        }
    }

    private static Doctor findDoctor(int id) {
        for (Doctor doctor : DOCTORS) {
            if (doctor.getPersonId() == id) {
                return doctor;
            }
        }
        return null;
    }

    private static Patient findPatient(int id) {
        for (Patient patient : PATIENTS) {
            if (patient.getPersonId() == id) {
                return patient;
            }
        }
        return null;
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDate.parse(SC.nextLine().trim(),
                        java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            } catch (java.time.format.DateTimeParseException e) {
                System.out.println("Invalid date. Use dd-MM-yyyy, for example 18-11-2026.");
            }
        }
    }
}
