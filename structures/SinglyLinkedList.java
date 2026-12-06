package medivault.structures;

import java.util.ArrayList;
import java.util.List;
import medivault.model.Consultation;

/** Singly linked list with a tail pointer: append is O(1), traversal is O(n). */
public class SinglyLinkedList {
    private static class Node {
        Consultation data;
        Node next;
        Node(Consultation data) { this.data = data; }
    }

    private Node head;
    private Node tail;
    private int size;

    public void addLast(Consultation consultation) {
        Node node = new Node(consultation);
        if (head == null) head = node;
        else tail.next = node;
        tail = node;
        size++;
    }

    public List<Consultation> toList() {
        List<Consultation> result = new ArrayList<>();
        Node current = head;
        while (current != null) {
            result.add(current.data);
            current = current.next;
        }
        return result;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
}
