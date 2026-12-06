package medivault.structures;

import java.util.ArrayList;
import java.util.List;
import medivault.model.Patient;

/** Binary Search Tree ordered by Patient ID. Average O(log n), worst O(n). */
public class PatientBST {
    private static class Node {
        Patient patient;
        Node left, right;
        Node(Patient patient) { this.patient = patient; }
    }

    private Node root;

    public Patient find(String id) {
        Node current = root;
        while (current != null) {
            int cmp = id.compareToIgnoreCase(current.patient.getPatientId());
            if (cmp == 0) return current.patient;
            current = cmp < 0 ? current.left : current.right;
        }
        return null;
    }

    public void insert(Patient patient) {
        root = insert(root, patient);
    }

    private Node insert(Node node, Patient patient) {
        if (node == null) return new Node(patient);
        int cmp = patient.getPatientId().compareToIgnoreCase(node.patient.getPatientId());
        if (cmp < 0) node.left = insert(node.left, patient);
        else if (cmp > 0) node.right = insert(node.right, patient);
        else node.patient = patient;
        return node;
    }

    public void delete(String id) {
        root = delete(root, id);
    }

    private Node delete(Node node, String id) {
        if (node == null) return null;
        int cmp = id.compareToIgnoreCase(node.patient.getPatientId());
        if (cmp < 0) node.left = delete(node.left, id);
        else if (cmp > 0) node.right = delete(node.right, id);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node successor = minimum(node.right);
            node.patient = successor.patient;
            node.right = delete(node.right, successor.patient.getPatientId());
        }
        return node;
    }

    private Node minimum(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    public List<Patient> inOrder() {
        List<Patient> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node node, List<Patient> result) {
        if (node == null) return;
        inOrder(node.left, result);
        result.add(node.patient);
        inOrder(node.right, result);
    }
}
