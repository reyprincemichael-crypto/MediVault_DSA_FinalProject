package medivault.ui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import medivault.model.Consultation;
import medivault.model.Patient;
import medivault.repository.PatientRepository;
import medivault.security.AuthService;

public class DashboardFrame extends JFrame {
    private final PatientRepository repository = new PatientRepository();
    private final AuthService.User user;
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Patient ID", "Full Name", "Age", "Sex", "Contact",
                         "Registration Date", "Diagnosis"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel status = new JLabel("Ready");

    public DashboardFrame(AuthService.User user) {
        this.user = user;
        setTitle("MediVault | MarSU Clinic - Patient Records");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel header = new JLabel("  MediVault  |  MarSU Clinic Patient Records", SwingConstants.LEFT);
        header.setOpaque(true);
        header.setBackground(new Color(22, 83, 112));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 21));
        header.setBorder(BorderFactory.createEmptyBorder(17, 10, 17, 10));
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(header, BorderLayout.NORTH);

        JPanel top = new JPanel(new BorderLayout());
        JLabel welcome = new JLabel("Logged in: " + user.getUsername() + " (" + user.getRole() + ")");
        top.add(welcome, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add Patient");
        JButton update = new JButton("Update Selected");
        JButton delete = new JButton("Delete Selected");
        JButton search = new JButton("Search");
        JButton history = new JButton("Consultation History");
        JButton addConsult = new JButton("Add Consultation");
        JButton refresh = new JButton("Show All / Sort by ID");
        actions.add(add); actions.add(update); actions.add(delete);
        actions.add(search); actions.add(history); actions.add(addConsult); actions.add(refresh);
        top.add(actions, BorderLayout.SOUTH);

        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        northPanel.add(top, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(status, BorderLayout.SOUTH);

        add.addActionListener(e -> addPatient());
        update.addActionListener(e -> updatePatient());
        delete.addActionListener(e -> deletePatient());
        search.addActionListener(e -> searchPatient());
        history.addActionListener(e -> showHistory());
        addConsult.addActionListener(e -> addConsultation());
        refresh.addActionListener(e -> refreshTable());
        refreshTable();
    }

    private Patient selectedPatient() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient first.");
            return null;
        }
        return repository.findById(String.valueOf(tableModel.getValueAt(row, 0)));
    }

    private String[] patientForm(Patient p) {
        JTextField id = new JTextField(p == null ? "" : p.getPatientId());
        if (p != null) id.setEditable(false);
        JTextField name = new JTextField(p == null ? "" : p.getFullName());
        JTextField age = new JTextField(p == null ? "" : String.valueOf(p.getAge()));
        JTextField sex = new JTextField(p == null ? "" : p.getSex());
        JTextField contact = new JTextField(p == null ? "" : p.getContact());
        JTextField diagnosis = new JTextField(p == null ? "" : p.getDiagnosis());
        JTextField registrationDate = new JTextField(
                p == null ? LocalDate.now().toString() : p.getRegistrationDate().toString());
        registrationDate.setEditable(false);

        JPanel panel = new JPanel(new GridLayout(0, 2, 7, 7));
        panel.add(new JLabel("Patient ID:")); panel.add(id);
        panel.add(new JLabel("Full name:")); panel.add(name);
        panel.add(new JLabel("Age:")); panel.add(age);
        panel.add(new JLabel("Sex:")); panel.add(sex);
        panel.add(new JLabel("Contact:")); panel.add(contact);
        panel.add(new JLabel("Diagnosis / Notes:")); panel.add(diagnosis);
        panel.add(new JLabel("Registration Date (automatic):")); panel.add(registrationDate);

        int result = JOptionPane.showConfirmDialog(this, panel,
                p == null ? "Add Patient" : "Update Patient", JOptionPane.OK_CANCEL_OPTION);
        return result == JOptionPane.OK_OPTION
                ? new String[]{id.getText(), name.getText(), age.getText(), sex.getText(),
                               contact.getText(), diagnosis.getText(), registrationDate.getText()}
                : null;
    }

    private void addPatient() {
        if (!user.getRole().equals("ADMIN") && !user.getRole().equals("CLINICIAN")) return;
        String[] v = patientForm(null);
        if (v == null) return;
        try {
            LocalDate date = LocalDate.parse(v[6].trim());
            Patient p = new Patient(v[0], v[1], Integer.parseInt(v[2].trim()),
                    v[3], v[4], v[5], date);
            repository.add(p);
            refreshTable();
            status.setText("Patient added. Initial history recorded on " + date + ".");
        } catch (Exception ex) { error(ex); }
    }

    private void updatePatient() {
        Patient p = selectedPatient();
        if (p == null) return;
        String[] v = patientForm(p);
        if (v == null) return;
        try {
            p.updateDetails(v[1], Integer.parseInt(v[2].trim()), v[3], v[4], v[5]);
            repository.update(p);
            refreshTable();
            status.setText("Patient updated. Original registration date preserved.");
        } catch (Exception ex) { error(ex); }
    }

    private void deletePatient() {
        if (!user.getRole().equals("ADMIN")) {
            JOptionPane.showMessageDialog(this, "Only an ADMIN may delete patient records.");
            return;
        }
        Patient p = selectedPatient();
        if (p == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete patient " + p.getPatientId() + "? This demo removes it from memory.",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            repository.delete(p.getPatientId());
            refreshTable();
            status.setText("Patient deleted from Hash Table and BST.");
        }
    }

    private void searchPatient() {
        String key = JOptionPane.showInputDialog(this, "Enter Patient ID or exact full name:");
        if (key == null || key.trim().isEmpty()) return;
        Patient p = repository.findById(key.trim());
        if (p == null) p = repository.findByName(key.trim());
        if (p == null) JOptionPane.showMessageDialog(this, "No matching patient found.");
        else {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 0).equals(p.getPatientId())) {
                    table.setRowSelectionInterval(i, i);
                    table.scrollRectToVisible(table.getCellRect(i, 0, true));
                    break;
                }
            }
            JOptionPane.showMessageDialog(this, "Found: " + p.getFullName()
                    + "\nPatient ID: " + p.getPatientId());
        }
    }

    private void addConsultation() {
        Patient p = selectedPatient();
        if (p == null) return;
        JTextArea notes = new JTextArea(5, 30);
        int result = JOptionPane.showConfirmDialog(this, new JScrollPane(notes),
                "New consultation notes for " + p.getFullName(), JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                p.addConsultation(new Consultation(LocalDate.now(), notes.getText()));
                status.setText("Consultation appended to the patient's Singly Linked List.");
            } catch (Exception ex) { error(ex); }
        }
    }

    private void showHistory() {
        Patient p = selectedPatient();
        if (p == null) return;
        List<Consultation> history = p.getConsultations();
        StringBuilder text = new StringBuilder("Consultation history for ")
                .append(p.getFullName()).append(" (").append(p.getPatientId()).append(")\\n\\n");
        if (history.isEmpty()) text.append("No consultation history recorded.");
        else for (int i = 0; i < history.size(); i++)
            text.append(i + 1).append(". ").append(history.get(i)).append("\n");
        JTextArea area = new JTextArea(text.toString(), 15, 55);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Consultation History",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Patient p : repository.getAllSortedById()) {
            tableModel.addRow(new Object[]{p.getPatientId(), p.getFullName(), p.getAge(),
                    p.getSex(), p.getContact(), p.getRegistrationDate().format(dateFormat),
                    p.getDiagnosis()});
        }
        status.setText("Patients: " + repository.size()
                + " | Display order: BST in-order traversal (Patient ID ascending)");
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Operation failed",
                JOptionPane.ERROR_MESSAGE);
    }
}
