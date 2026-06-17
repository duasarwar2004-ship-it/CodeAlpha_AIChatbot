
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

public class LoginFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JCheckBox showPasswordBox;

    public LoginFrame() {
        setTitle("AIChatbot - Login");
        setSize(420, 520); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        Color bgDark = new Color(20, 26, 36);       
        Color componentBg = new Color(15, 20, 28);  
        Color textLight = new Color(240, 242, 245); 
        Color textMuted = new Color(140, 148, 160); 
        Color btnBlue = new Color(44, 122, 242);    
        Color btnSecondary = new Color(38, 48, 64); 

        JPanel basePanel = new JPanel(new BorderLayout());
        basePanel.setBackground(bgDark);
        basePanel.setBorder(new EmptyBorder(30, 35, 30, 35));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(bgDark);

        JLabel logoLabel = new JLabel("📱", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 36));
        logoLabel.setForeground(btnBlue);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(logoLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JLabel titleLabel = new JLabel("AIChatbot");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(textLight);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Sign in to your account");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(textMuted);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(subtitleLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Inputs
        userField = new JTextField();
        setupInputStyle(userField, componentBg, textLight);
        addPlaceholder(userField, "Enter your username", textMuted, textLight);
        formPanel.add(userField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        passField = new JPasswordField();
        setupInputStyle(passField, componentBg, textLight);
        passField.setEchoChar((char) 0); 
        passField.setText("Enter your password");
        passField.setForeground(textMuted);
        passField.addFocusListener(new FocusListener() {
            @Override public void focusGained(FocusEvent e) { if (new String(passField.getPassword()).equals("Enter your password")) { passField.setText(""); passField.setEchoChar('•'); passField.setForeground(textLight); } }
            @Override public void focusLost(FocusEvent e) { if (new String(passField.getPassword()).isEmpty()) { passField.setEchoChar((char) 0); passField.setText("Enter your password"); passField.setForeground(textMuted); } }
        });
        formPanel.add(passField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        showPasswordBox = new JCheckBox("Show password");
        showPasswordBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPasswordBox.setBackground(bgDark);
        showPasswordBox.setForeground(textMuted);
        showPasswordBox.addActionListener(e -> passField.setEchoChar(showPasswordBox.isSelected() ? (char)0 : '•'));
        formPanel.add(showPasswordBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton loginBtn = new JButton("Login");
        setBtnStyle(loginBtn, btnBlue, Color.WHITE);
        formPanel.add(loginBtn);
        
        JButton createAccountBtn = new JButton("Create a new account");
        setBtnStyle(createAccountBtn, btnSecondary, textLight);
        formPanel.add(createAccountBtn);

        basePanel.add(formPanel, BorderLayout.CENTER);
        add(basePanel);

        loginBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword()).trim();
            if (DatabaseManager.validateUser(u, p)) {
                new ChatFrame(u).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Access Denied!");
            }
        });

        createAccountBtn.addActionListener(e -> {
            new Registerframe().setVisible(true);
            dispose();
        });
    }

    private void setupInputStyle(JTextField f, Color bg, Color fg) {
        f.setBackground(bg); f.setForeground(fg); f.setCaretColor(fg);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(48,56,70)), BorderFactory.createEmptyBorder(8,10,8,10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    private void addPlaceholder(JTextField f, String p, Color g, Color a) {
        f.setText(p); f.setForeground(g);
        f.addFocusListener(new FocusListener() {
            @Override public void focusGained(FocusEvent e) { if (f.getText().equals(p)) { f.setText(""); f.setForeground(a); } }
            @Override public void focusLost(FocusEvent e) { if (f.getText().isEmpty()) { f.setText(p); f.setForeground(g); } }
        });
    }

    private void setBtnStyle(JButton b, Color bg, Color fg) {
        b.setBackground(bg); b.setForeground(fg); b.setFocusPainted(false); b.setBorderPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); b.setAlignmentX(Component.CENTER_ALIGNMENT);
    }
}