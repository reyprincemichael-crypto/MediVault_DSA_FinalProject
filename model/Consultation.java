package medivault.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Consultation implements Serializable {
    private static final long serialVersionUID = 1L;
    private final LocalDate date;
    private final String notes;

    public Consultation(LocalDate date, String notes) {
        if (date == null || notes == null || notes.trim().isEmpty()) {
            throw new IllegalArgumentException("Consultation date and notes are required.");
        }
        this.date = date;
        this.notes = notes.trim();
    }

    public LocalDate getDate() { return date; }
    public String getNotes() { return notes; }

    @Override
    public String toString() {
        return date.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")) + " - " + notes;
    }
}
