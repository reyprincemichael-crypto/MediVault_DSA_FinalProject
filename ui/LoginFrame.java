package medivault.ui;

import java.awt.*;
import javax.swing.*;
import medivault.security.AuthService;

public class LoginFrame extends JFrame {
    public LoginFrame(AuthService auth) {
        setTitle("MediVault | MarSU Clinic Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 310);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(22, 35, 22, 35));
        panel.setBackground(new Color(245, 249, 252));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 5, 7, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        JLabel title = new JLabel("MediVault", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(new Color(22, 83, 112));
        panel.add(title, c);
        c.gridy++;
        JLabel subtitle = new JLabel("MarSU Clinic Patient Records", SwingConstants.CENTER);
        panel.add(subtitle, c);
        c.gridwidth = 1; c.gridy++;
        panel.add(new JLabel("Username:"), c);
        JTextField username = new JTextField(18);
        c.gridx = 1; panel.add(username, c);
        c.gridx = 0; c.gridy++;
        panel.add(new JLabel("Password:"), c);
        JPasswordField password = new JPasswordField(18);
        c.gridx = 1; panel.add(password, c);
        c.gridx = 0; c.gridy++; c.gridwidth = 2;
        JButton login = new JButton("LOGIN");
        login.setBackground(new Color(22, 105, 139));
        login.setForeground(Color.BLACK);
        panel.add(login, c);
        c.gridy++;
        JLabel demo = new JLabel("admin / admin123   |   staff / staff123", SwingConstants.CENTER);
        demo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        panel.add(demo, c);

        login.addActionListener(e -> {
            AuthService.User user = auth.login(username.getText(), password.getPassword());
            password.setText("");
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
            } else {
                dispose();
                new DashboardFrame(user).setVisible(true);
            }
        });
        password.addActionListener(e -> login.doClick());
        setContentPane(panel);
    }
}
