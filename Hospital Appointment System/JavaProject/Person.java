package JavaProject;

public class Person {

	private int personId;
	private String name;
	private int age;
	private String gender;
	private String contactNum;
	
	// Parameterized Constructor
	public Person(int personId, String name, int age,
			String gender, String contactNum) {
		this.personId = personId;
		this.name = name;
		this.age = age;
		this.gender = gender;
		this.contactNum = contactNum;
	}
	
	// Display Common Details
	public void displayDetails() {
		
		System.out.println("Person ID:"+personId);
		System.out.println("Name:"+name);
		System.out.println("Age:"+age);
		System.out.println("Gender:"+gender);
		System.out.println("Contact Number:"+contactNum);
	}
	
	// Getter
	public int getPersonId() {
		return personId;
	}
	
	public String getName() {
		return name;
	}
	
	public int getAge() {
		return age;
	}
	
	public String getGender() {
		return gender;
	}
	
	public String getContact() {
		return contactNum;
	}
	
	public String getContactNum() {
		return contactNum;
	}
	
	public String getContactNumber() {
		return contactNum;
	}
	
	// Setter
	public void setName(String name) {
		this.name = name;
	}
	
	public void setAge(int age) {
		this.age = age;
	}
	
	public void setGender(String gender) {
		this.gender=gender;
	}
	
	public void setContact(String contactNum) {
		this.contactNum = contactNum;
	}
	
	public void setContactNum(String contactNum) {
		this.contactNum = contactNum;
	}
}

