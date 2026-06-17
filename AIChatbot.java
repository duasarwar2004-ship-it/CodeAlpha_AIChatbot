import javax.swing.SwingUtilities;

public class AIChatbot {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
 