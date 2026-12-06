package medivault.app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import medivault.security.AuthService;
import medivault.ui.LoginFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new LoginFrame(new AuthService()).setVisible(true);
        });
    }
}
