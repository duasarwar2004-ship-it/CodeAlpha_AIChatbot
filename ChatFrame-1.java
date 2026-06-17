import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ChatFrame extends JFrame {
    private JTextPane chatWindow;
    private JTextField inputField;
    private DefaultListModel<String> recentChatsModel;
    private String activeUser;
    private StringBuilder textHistory = new StringBuilder();
    
    private int currentUserId;
    private int currentChatId;

    public ChatFrame(String username) {
        this.activeUser = username;
        
        this.currentUserId = DatabaseManager.getUserId(username);
        this.currentChatId = DatabaseManager.createChatSession(this.currentUserId, "Session via " + username);

        // Frame Layout Sync
        setTitle("AIChatbot — " + username);
        setSize(950, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color bgDarkMain = new Color(20, 26, 36);      
        Color bgSidebar = new Color(28, 36, 48);       
        Color componentBg = new Color(15, 20, 28);    
        Color textLight = new Color(240, 242, 245);   
        Color textMuted = new Color(142, 148, 160);   
        Color accentBlue = new Color(44, 122, 242);   
        Color borderDark = new Color(48, 56, 70);     
        Color dangerRed = new Color(219, 68, 85);     // Red Color Box for Close Button

        // --- SIDEBAR PANEL (LEFT) ---
        JPanel sidebarPanel = new JPanel(new BorderLayout());
        sidebarPanel.setBackground(bgSidebar);
        sidebarPanel.setPreferredSize(new Dimension(260, Integer.MAX_VALUE));
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, borderDark));

        JPanel sideTopPanel = new JPanel();
        sideTopPanel.setLayout(new BoxLayout(sideTopPanel, BoxLayout.Y_AXIS));
        sideTopPanel.setBackground(bgSidebar);
        sideTopPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // UPDATED BRAND LABEL
        JLabel brandLabel = new JLabel("📱 AIChatbot");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brandLabel.setForeground(textLight);
        sideTopPanel.add(brandLabel);
        sideTopPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton openHistoryBtn = new JButton("📋 Chat History");
        setupButtonStyle(openHistoryBtn, accentBlue, textLight);
        sideTopPanel.add(openHistoryBtn);
        sidebarPanel.add(sideTopPanel, BorderLayout.NORTH);

        recentChatsModel = new DefaultListModel<>();
        recentChatsModel.addElement("🗎 Active Session Log");
        JList<String> recentList = new JList<>(recentChatsModel);
        recentList.setBackground(bgSidebar);
        recentList.setForeground(textLight);
        recentList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JScrollPane sideScroll = new JScrollPane(recentList);
        sideScroll.setBorder(null);
        sidebarPanel.add(sideScroll, BorderLayout.CENTER);

        // --- RED CLOSE BUTTON PANEL (ADDED AT SIDEBAR BOTTOM) ---
        JPanel sideBottomPanel = new JPanel(new BorderLayout());
        sideBottomPanel.setBackground(bgSidebar);
        sideBottomPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JButton closeBtn = new JButton("✕ Close Chat");
        setupButtonStyle(closeBtn, dangerRed, textLight);
        closeBtn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));
        
        closeBtn.addActionListener(e -> {
            dispose(); // Is window ko close karne ke liye
        });

        sideBottomPanel.add(closeBtn, BorderLayout.CENTER);
        sidebarPanel.add(sideBottomPanel, BorderLayout.SOUTH);

        add(sidebarPanel, BorderLayout.WEST);

        // --- MAIN WORKSPACE PANEL (RIGHT) ---
        JPanel mainWorkspace = new JPanel(new BorderLayout());
        mainWorkspace.setBackground(bgDarkMain);

        chatWindow = new JTextPane();
        chatWindow.setContentType("text/html");
        chatWindow.setEditable(false);
        chatWindow.setBackground(bgDarkMain);
        chatWindow.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JScrollPane mainChatScroll = new JScrollPane(chatWindow);
        mainChatScroll.setBorder(null);
        mainWorkspace.add(mainChatScroll, BorderLayout.CENTER);

        // --- INTERFACE CONSOLE INPUT PANEL ---
        JPanel interfaceInputPanel = new JPanel(new BorderLayout(15, 0));
        interfaceInputPanel.setBackground(bgDarkMain);
        interfaceInputPanel.setBorder(new EmptyBorder(15, 20, 20, 20));

        inputField = new JTextField();
        inputField.setBackground(componentBg);
        inputField.setForeground(textLight);
        inputField.setCaretColor(textLight);
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderDark, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        interfaceInputPanel.add(inputField, BorderLayout.CENTER);

        JButton sendBtn = new JButton("Send ➔");
        setupButtonStyle(sendBtn, accentBlue, textLight);
        sendBtn.setPreferredSize(new Dimension(100, 38));
        interfaceInputPanel.add(sendBtn, BorderLayout.EAST);

        mainWorkspace.add(interfaceInputPanel, BorderLayout.SOUTH);
        add(mainWorkspace, BorderLayout.CENTER);

        // HTML Base Styling Injection
        textHistory.append("<html><head><style>body{font-family:'Segoe UI',sans-serif;background-color:#141a24;color:#f0f2f5;padding:5px;margin:0;}.bot{color:#2c7af2;font-weight:bold;}.user{color:#8c94a0;font-weight:bold;}.block{margin-bottom:12px;}</style></head><body>");
        chatWindow.setText(textHistory.toString() + "</body></html>");

        // Action Trigger Processing Pipelines
        ActionListener transmitAction = e -> {
            String query = inputField.getText().trim();
            if (query.isEmpty()) return;

            // Render User UI Message node
            textHistory.append("<div class='block'><span class='user'>You:</span> ").append(query).append("</div>");
            chatWindow.setText(textHistory.toString() + "</body></html>");
            inputField.setText("");

            // Compute dynamic reply
            String response = DatabaseManager.processResponse(query);

            // UPDATED BOT TAG LABEL TO AIChatbot
            textHistory.append("<div class='block'><span class='bot'>AIChatbot:</span> ").append(response).append("</div>");
            chatWindow.setText(textHistory.toString() + "</body></html>");

            // FIXED DATABASE LOGGING PARAMETERS
            DatabaseManager.logMessage(currentChatId, currentUserId, query); // User sends query
            DatabaseManager.logMessage(currentChatId, 0, response);          // FIX: Bot logs reply using sender_id = 0

            // Smooth Auto-scroll alignment down
            SwingUtilities.invokeLater(() -> chatWindow.setCaretPosition(chatWindow.getDocument().getLength()));
        };

        sendBtn.addActionListener(transmitAction);
        inputField.addActionListener(transmitAction);
        
        openHistoryBtn.addActionListener(e -> {
            new HistoryFramee(activeUser).setVisible(true);
        });
    }

    private void setupButtonStyle(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true); // Ensured background color visibility
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}