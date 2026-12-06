package medivault.repository;

import java.util.List;
import medivault.model.Patient;
import medivault.structures.PatientBST;
import medivault.structures.PatientHashTable;

/** Keeps the hash table and BST synchronized for every patient operation. */
public class PatientRepository {
    private final PatientHashTable hashTable = new PatientHashTable();
    private final PatientBST bst = new PatientBST();

    public void add(Patient patient) {
        if (findById(patient.getPatientId()) != null)
            throw new IllegalArgumentException("Patient ID already exists.");
        hashTable.put(patient);
        bst.insert(patient);
    }

    public Patient findById(String id) { return hashTable.get(id == null ? null : id.trim()); }

    public Patient findByName(String name) {
        if (name == null) return null;
        for (Patient p : bst.inOrder())
            if (p.getFullName().equalsIgnoreCase(name.trim())) return p;
        return null;
    }

    public void update(Patient patient) {
        if (findById(patient.getPatientId()) == null)
            throw new IllegalArgumentException("Patient not found.");
        hashTable.put(patient);
        bst.insert(patient);
    }

    public void delete(String id) {
        if (findById(id) == null) throw new IllegalArgumentException("Patient not found.");
        hashTable.remove(id);
        bst.delete(id);
    }

    public List<Patient> getAllSortedById() { return bst.inOrder(); }
    public int size() { return hashTable.size(); }
}
