package medivault.model;

import java.time.LocalDate;
import java.util.List;
import medivault.structures.SinglyLinkedList;

public class Patient {
    private final String patientId;
    private final LocalDate registrationDate;
    private String fullName;
    private int age;
    private String sex;
    private String contact;
    private String diagnosis;
    private final SinglyLinkedList consultations = new SinglyLinkedList();

    public Patient(String patientId, String fullName, int age, String sex,
                   String contact, String diagnosis, LocalDate registrationDate) {
        if (patientId == null || patientId.trim().isEmpty() ||
            fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID and full name are required.");
        }
        if (age < 0 || age > 125) throw new IllegalArgumentException("Enter a valid age.");
        if (registrationDate == null)
            throw new IllegalArgumentException("Registration date is required.");

        this.patientId = patientId.trim();
        this.registrationDate = registrationDate;
        updateDetails(fullName, age, sex, contact, diagnosis);

        // Automatically record the first history entry when the patient is registered.
        consultations.addLast(new Consultation(registrationDate,
                "Initial patient information recorded."));
    }

    // Keeps compatibility with code that uses the original constructor.
    public Patient(String patientId, String fullName, int age, String sex,
                   String contact, String diagnosis) {
        this(patientId, fullName, age, sex, contact, diagnosis, LocalDate.now());
    }

    public void updateDetails(String fullName, int age, String sex,
                              String contact, String diagnosis) {
        if (fullName == null || fullName.trim().isEmpty())
            throw new IllegalArgumentException("Full name is required.");
        if (age < 0 || age > 125) throw new IllegalArgumentException("Enter a valid age.");
        this.fullName = fullName.trim();
        this.age = age;
        this.sex = sex == null ? "" : sex.trim();
        this.contact = contact == null ? "" : contact.trim();
        this.diagnosis = diagnosis == null ? "" : diagnosis.trim();
    }

    public void addConsultation(Consultation consultation) {
        consultations.addLast(consultation);
    }

    public List<Consultation> getConsultations() { return consultations.toList(); }
    public String getPatientId() { return patientId; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public String getFullName() { return fullName; }
    public int getAge() { return age; }
    public String getSex() { return sex; }
    public String getContact() { return contact; }
    public String getDiagnosis() { return diagnosis; }
}
