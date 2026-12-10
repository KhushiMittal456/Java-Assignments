package JavaProject;

public class PersonTest {

	public static void main(String[] args) {
		// Creating Doctor Object
        Doctor d1 = new Doctor(
            101,
            "Dr. Rahul Sharma",
            40,
            "Male",
            "9876543210",
            "Cardiologist",
            15,
            800
        );

        // Creating Patient Object
        Patient p1 = new Patient(
            201,
            "Amit Patil",
            25,
            "Male",
            "9876543211",
            "B+",
            "Diabetes",
            "Pune"
        );

        // Display Doctor Details
        d1.displayDoctorDetails();

        // Display Patient Details
        p1.displayPatientDetails();

	}

}
