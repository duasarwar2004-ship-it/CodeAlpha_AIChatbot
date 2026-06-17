import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Registerframe extends JFrame {
    private JTextField nameField, userField, emailField;
    private JPasswordField passField, confirmPassField;

    public Registerframe() {
        setTitle("SmartAI - Register");
        setSize(420, 640); // Standard precise height bounds
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        Color bgDark = new Color(20, 26, 36);       
        Color componentBg = new Color(15, 20, 28);  
        Color textLight = new Color(240, 242, 245); 
        Color textMuted = new Color(140, 148, 160); 
        Color btnBlue = new Color(44, 122, 242);    
        Color btnSecondary = new Color(38, 48, 64); 

        // Main Wrapper Container
        JPanel basePanel = new JPanel(new BorderLayout());
        basePanel.setBackground(bgDark);
        basePanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        // 1. Title Block (North Area)
        JLabel titleLabel = new JLabel("Create Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(textLight);
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        basePanel.add(titleLabel, BorderLayout.NORTH);

        // 2. Centralized Form Layout Grid (10 rows, 1 column)
        JPanel formGrid = new JPanel(new GridLayout(12, 1, 0, 5));
        formGrid.setBackground(bgDark);

        // Full Name Field
        formGrid.add(createLabel("Full Name", textLight));
        nameField = new JTextField(); setupFieldStyle(nameField, componentBg, textLight);
        formGrid.add(nameField);

        // Username Field
        formGrid.add(createLabel("Username", textLight));
        userField = new JTextField(); setupFieldStyle(userField, componentBg, textLight);
        formGrid.add(userField);

        // Email Field
        formGrid.add(createLabel("Email", textLight));
        emailField = new JTextField(); setupFieldStyle(emailField, componentBg, textLight);
        formGrid.add(emailField);
        
        // Password Field
        formGrid.add(createLabel("Password", textLight));
        passField = new JPasswordField(); setupFieldStyle(passField, componentBg, textLight);
        formGrid.add(passField);

        // Confirm Password Field
        formGrid.add(createLabel("Confirm Password", textLight));
        confirmPassField = new JPasswordField(); setupFieldStyle(confirmPassField, componentBg, textLight);
        formGrid.add(confirmPassField);

        basePanel.add(formGrid, BorderLayout.CENTER);

        // 3. Action Control Block (South Area)
        JPanel actionPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        actionPanel.setBackground(bgDark);
        actionPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton regBtn = new JButton("Register");
        regBtn.setBackground(btnBlue); regBtn.setForeground(Color.WHITE);
        regBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        regBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        regBtn.setFocusPainted(false); regBtn.setBorderPainted(false);
        actionPanel.add(regBtn);

        JButton backBtn = new JButton("Back to Login");
        backBtn.setBackground(btnSecondary); backBtn.setForeground(textLight);
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        backBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        backBtn.setFocusPainted(false); backBtn.setBorderPainted(false);
        actionPanel.add(backBtn);

        basePanel.add(actionPanel, BorderLayout.SOUTH);
        add(basePanel);

        // Navigation Action Listeners
        backBtn.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        regBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String user = userField.getText().trim();
            String email = emailField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            
            if (name.isEmpty() || user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }

            if (DatabaseManager.registerUser(name, user, email, pass)) {
                JOptionPane.showMessageDialog(this, "Registration Successful! Please login.");
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration Failed or Username exists!");
            }
        });
    }

    private JLabel createLabel(String text, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(color);
        lbl.setVerticalAlignment(SwingConstants.BOTTOM);
        return lbl;
    }

    private void setupFieldStyle(JTextField f, Color bg, Color fg) {
        f.setBackground(bg); f.setForeground(fg); f.setCaretColor(fg);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(48, 56, 70), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }
}