import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class HistoryFramee extends JFrame {

    private String    currentUser;
    private JTextArea textArea;

    private static final Color BG_DARK   = new Color(13,  17,  23);
    private static final Color CARD_BG   = new Color(22,  27,  34);
    private static final Color BORDER_CLR= new Color(48,  54,  61);
    private static final Color ACCENT    = new Color(88, 166, 255);
    private static final Color ACCENT_HOV= new Color(58, 140, 230);
    private static final Color TEXT_PRI  = new Color(230, 237, 243);
    private static final Color TEXT_MUT  = new Color(139, 148, 158);
    private static final Color DANGER    = new Color(219, 68,  85);
    private static final Color DANGER_HOV= new Color(185, 45,  60);

    public HistoryFramee(String username) {
        this.currentUser = username;
        setTitle("Chat History — " + username);
        setSize(540, 480); // Window width adjusted back for 3 buttons neatly
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        buildUI();
        loadHistory();
    }

    private void buildUI() {
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD_BG);
        header.setBorder(new CompoundBorder(
            new MatteBorder(0,0,1,0,BORDER_CLR),
            new EmptyBorder(16,20,16,20)
        ));
        
        JLabel title = new JLabel("📋  Chat History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_PRI);
        
        JLabel user = new JLabel("👤 " + currentUser);
        user.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        user.setForeground(TEXT_MUT);
        
        header.add(title, BorderLayout.WEST);
        header.add(user,  BorderLayout.EAST);

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setBackground(BG_DARK);
        textArea.setForeground(TEXT_PRI);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setBorder(new EmptyBorder(16,20,16,20));
        
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_DARK);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(CARD_BG);
        footer.setBorder(new MatteBorder(1,0,0,0,BORDER_CLR));

        JButton refreshBtn = roundBtn("↻  Refresh", ACCENT, ACCENT_HOV);
        JButton deleteBtn  = roundBtn("🗑  Delete All", DANGER, DANGER_HOV);
        JButton closeBtn   = roundBtn("✕  Close",   new Color(48,54,61), new Color(60,67,75));
        
        // 1. REFRESH ACTION LOGIC
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                textArea.setText("Refreshing live history logs...");
                Timer delayTimer = new Timer(150, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent evt) {
                        loadHistory();
                    }
                });
                delayTimer.setRepeats(false);
                delayTimer.start();
            }
        });

        // 2. DELETE ALL ACTION LOGIC WITH CONFIRMATION
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int response = JOptionPane.showConfirmDialog(
                    HistoryFramee.this,
                    "Kya aap sach me saari chat history delete karna chahte hain?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                
                if (response == JOptionPane.YES_OPTION) {
                    int userId = DatabaseManager.getUserId(currentUser);
                    boolean success = DatabaseManager.deleteChatHistory(userId);
                    if (success) {
                        JOptionPane.showMessageDialog(HistoryFramee.this, "Chat history successfully deleted!");
                        loadHistory();
                    } else {
                        JOptionPane.showMessageDialog(HistoryFramee.this, "Error: History clear nahi ho saki.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        
        closeBtn.addActionListener(e -> dispose());

        footer.add(refreshBtn);
        footer.add(deleteBtn); 
        footer.add(closeBtn);

        add(header, BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
        add(footer,  BorderLayout.SOUTH);
    }

    private void loadHistory() {
        int userId = DatabaseManager.getUserId(currentUser);
        String historyText = DatabaseManager.getFullChatHistoryText(userId, currentUser);
        textArea.setText(historyText);
    }

    private JButton roundBtn(String text, Color n, Color h) {
        JButton btn = new JButton(text) {
            private Color cur = n;
            { 
                addMouseListener(new MouseAdapter(){
                    @Override public void mouseEntered(MouseEvent e){ cur = h; repaint(); }
                    @Override public void mouseExited(MouseEvent e){ cur = n; repaint(); }
                }); 
            }
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cur); 
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(Color.WHITE); 
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(120, 38)); 
        btn.setContentAreaFilled(false); 
        btn.setBorderPainted(false); 
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); 
        return btn;
    }
}