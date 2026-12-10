package JavaProject;

public class Doctor extends Person {
	
	private String specialization;
	private int experience;
	private double consultationFees;
	
	//Parameterized Constructor
	public Doctor(int doctorId, String name, int age,
			String gender, String contactNum,
			String specialization, int experience,
			double consultationFees) {
		
		super(doctorId, name, age, gender, contactNum);
		
		this.specialization = specialization;
		this.experience = experience;
		this.consultationFees = consultationFees;
	}
	
	// Display Doctor Details
	public void displayDoctorDetails() {
		
		System.out.println("\n--- Doctor Details ---");
		
		super.displayDetails();
		
		System.out.println("Specialization:"+specialization);
		System.out.println("Experience:"+experience);
		System.out.println("Consultation Fees:"+consultationFees);
	}
	
	// Getter
	public String getSpecialization() {
		return specialization;
	}
	
	public int getExperience() {
		return experience;
	}
	
	public double getConsultationFee() {
		return consultationFees;
	}
	
	public double getConsultationFees() {
		return consultationFees;
	}
	
	// Setter
	public void setSpecialization(String specialization) {
		this.specialization = specialization;
	}
	
	public void setExperience(int experience) {
		this.experience = experience;
	}
	
	public void setConsultationFee(double consultationFees) {
		this.consultationFees = consultationFees;
	}
}
	
	
	
	
	
	
	
	
	
	
	
	 
	
