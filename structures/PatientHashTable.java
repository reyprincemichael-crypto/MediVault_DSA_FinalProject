package medivault.structures;

import medivault.model.Patient;

/** Custom separate-chaining hash table indexed by Patient ID. */
public class PatientHashTable {
    private static class Entry {
        String key;
        Patient value;
        Entry next;
        Entry(String key, Patient value, Entry next) {
            this.key = key; this.value = value; this.next = next;
        }
    }

    private Entry[] buckets = new Entry[31];
    private int size;

    private int index(String key) {
        return Math.floorMod(key.hashCode(), buckets.length);
    }

    public void put(Patient patient) {
        String key = patient.getPatientId().trim().toUpperCase(java.util.Locale.ROOT);
        int i = index(key);
        for (Entry e = buckets[i]; e != null; e = e.next) {
            if (e.key.equals(key)) { e.value = patient; return; }
        }
        buckets[i] = new Entry(key, patient, buckets[i]);
        size++;
        if ((double) size / buckets.length > 0.75) resize();
    }

    public Patient get(String key) {
        if (key == null) return null;
        String normalized = key.trim().toUpperCase(java.util.Locale.ROOT);
        for (Entry e = buckets[index(normalized)]; e != null; e = e.next)
            if (e.key.equals(normalized)) return e.value;
        return null;
    }

    public boolean remove(String key) {
        if (key == null) return false;
        key = key.trim().toUpperCase(java.util.Locale.ROOT);
        int i = index(key);
        Entry current = buckets[i], previous = null;
        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) buckets[i] = current.next;
                else previous.next = current.next;
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    private void resize() {
        Entry[] old = buckets;
        buckets = new Entry[old.length * 2 + 1];
        size = 0;
        for (Entry bucket : old) {
            for (Entry e = bucket; e != null; e = e.next) {
                int i = index(e.key);
                buckets[i] = new Entry(e.key, e.value, buckets[i]);
                size++;
            }
        }
    }

    public int size() { return size; }
}
