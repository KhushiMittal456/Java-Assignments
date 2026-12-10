package JavaProject;

public class Patient extends Person{

	    private String bloodGroup;
	    private String medicalHistory;
	    private String address;

	    // Parameterized Constructor
	    public Patient(int patientId, String name, int age,
	                   String gender, String contactNumber,
	                   String bloodGroup, String medicalHistory,
	                   String address) {

	        super(patientId, name, age, gender, contactNumber);

	        this.bloodGroup = bloodGroup;
	        this.medicalHistory = medicalHistory;
	        this.address = address;
	    }

	    // Display Patient Details
	    public void displayPatientDetails() {

	        System.out.println("\n--- Patient Details ---");

	        super.displayDetails();

	        System.out.println("Blood Group: " + bloodGroup);
	        System.out.println("Medical History: " + medicalHistory);
	        System.out.println("Address: " + address);
	    }

	    // Getter
	    public String getBloodGroup() {
	        return bloodGroup;
	    }

	    public String getMedicalHistory() {
	        return medicalHistory;
	    }

	    public String getAddress() {
	        return address;
	    }

	    
	    // Setter
	    public void setBloodGroup(String bloodGroup) {
	        this.bloodGroup = bloodGroup;
	    }

	    public void setMedicalHistory(String medicalHistory) {
	        this.medicalHistory = medicalHistory;
	    }

	    public void setAddress(String address) {
	        this.address = address;
	    }
	}

