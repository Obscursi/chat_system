package fr.insa.gei.application.GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.databases.Databasesql;
import fr.insa.gei.application.network.manager.TcpManager;
import fr.insa.gei.application.network.manager.ThreadManager;

/**
 * Represents the graphical user interface for a one-on-one chat session.
 * <p>
 * This window manages the display of conversation history, captures user input
 * for sending messages, and handles real-time updates when new messages are received.
 * </p>
 */
public class chatFrame extends JFrame implements updatableWindows{

    private static final Logger LOGGER = LogManager.getLogger(chatFrame.class);

    private String contactName;
    private final Long contactId;

    private JPanel chatPanel; 
    private JScrollPane scrollPane;


    private final Color MY_BG_COLOR = new Color(0, 122, 255); // Blue
    private final Color MY_TEXT_COLOR = Color.WHITE;
    private final Color OTHER_BG_COLOR = new Color(229, 229, 234); // Grey
    private final Color OTHER_TEXT_COLOR = Color.BLACK;

    /**
     * Initializes a new chat window for a specific contact.
     * <p>
     * Sets up the window layout, input controls, and registers this instance
     * with the window manager to handle incoming events.
     * </p>
     *
     * @param Name The display name of the contact.
     * @param Id   The unique identifier of the contact.
     */
    public chatFrame(String Name, Long Id) {
        this.contactName = Name;
        this.contactId = Id;

        setTitle("Chat with " + contactName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(450, 600));
        setLayout(new BorderLayout());

        WindowManager.register(this);

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(Color.WHITE);

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);

        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        inputPanel.setBackground(new Color(245, 245, 245));

        JTextField mField = new JTextField();
        mField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        JButton sendButton = new JButton("Send");
        sendButton.setBackground(MY_BG_COLOR);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setFont(new Font("SansSerif", Font.BOLD, 12));

        inputPanel.add(mField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        sendButton.addActionListener(e -> {
            if(!mField.getText().trim().isEmpty()) {
                sendMessage(mField.getText());
                mField.setText("");
            }
        });
        
        mField.addActionListener(e -> {
             if(!mField.getText().trim().isEmpty()) {
                sendMessage(mField.getText());
                mField.setText("");
            }
        });

        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(inputPanel, BorderLayout.SOUTH);

        loadHistory();

        pack();
    }

    /**
     * Retrieves and displays the conversation history from the local database.
     * <p>
     * This ensures that when the user opens the window, previous exchanges
     * are visible and correctly formatted.
     * </p>
     */
    private void loadHistory() {
        ResultSet rs = Databasesql.selectChat(contactId);
        try {
            while (rs.next()) {
                String expediteur = rs.getString("sender");
                String message = rs.getString("content");

                String timeStr = rs.getString("timestamp"); 
                LocalTime time = LocalTime.parse(timeStr);

                boolean isMe = expediteur.equals("user");
                addBubble(message, time, isMe);
            }
            rs.getStatement().getConnection().close();
            scrollToBottom();
        } catch (SQLException e) {
            LOGGER.error("Error while charging the previous message: {}", e.getMessage());
        }
    }

    /**
     * Processes a user's outgoing message.
     * <p>
     * This method performs three actions:
     * 1. Persists the message to the local database.
     * 2. Updates the UI to show the sent message immediately.
     * 3. Initiates the network transmission to the recipient.
     * </p>
     *
     * @param message The text content to be sent.
     */
    private void sendMessage(String message) {
        LocalTime time = LocalTime.now();

        Databasesql.insertChat(contactId, "user", message, time);

        addBubble(message, time, true);

        try {
            Contact contact = DatabaseContactList.getContact(contactId);

            ThreadManager.startThread(() -> TcpManager.runClientTcp(contact.getIpAddress(), message));
        } catch (Exception e) {
            LOGGER.error("Error while getting the contact : {} ", e.getMessage());
        }
    }

    /**
     * Handles incoming messages from the remote contact.
     * <p>
     * This method is triggered by the network layer. It updates the UI to display
     * the received message and saves it to the local history.
     * </p>
     *
     * @param message The content of the received message.
     */
    @Override
    public void updateData(String message) {
        SwingUtilities.invokeLater(() -> {
            addBubble(message, LocalTime.now(), false);
        });
        
        LocalTime timestamp = LocalTime.now();
        Databasesql.insertChat(contactId, "autre", message, timestamp);
    }

    /**
     * Visually appends a new message bubble to the chat conversation view.
     *
     * @param message The text to display.
     * @param time    The timestamp of the message.
     * @param isMe    {@code true} if the message was sent by the user; {@code false} if received.
     */
    private void addBubble(String message, LocalTime time, boolean isMe) {
        JPanel rowPanel = new JPanel();
        rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.X_AXIS));
        rowPanel.setBackground(Color.WHITE);
        rowPanel.setBorder(new EmptyBorder(5, 10, 5, 10));

        BubblePanel bubble = new BubblePanel(message, time, isMe);

        if (isMe) {
            rowPanel.add(Box.createHorizontalGlue());
            rowPanel.add(bubble);
        } else {
            rowPanel.add(bubble);
            rowPanel.add(Box.createHorizontalGlue());
        }

        chatPanel.add(rowPanel);

        chatPanel.revalidate();
        chatPanel.repaint();
        scrollToBottom();
    }

    /**
     * Automatically scrolls the chat view to the most recent message.
     */
    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    /**
     * Uniquely identifies this chat window instance based on the contact's ID.
     *
     * @return The contact ID associated with this window.
     */
    @Override
    public String getWindowId() {
        return this.contactId.toString();
    }

    /**
     * A custom graphical component representing a single message bubble.
     * <p>
     * Handles the rendering of the rounded background, text wrapping, and timestamp display.
     * </p>
     */
    private class BubblePanel extends JPanel {
        private final boolean isMe;

        public BubblePanel(String message, LocalTime time, boolean isMe) {
            this.isMe = isMe;
            
            setOpaque(false);
            setLayout(null);

            JTextArea textArea = new JTextArea(message);
            textArea.setWrapStyleWord(true);
            textArea.setLineWrap(true);
            textArea.setOpaque(false);
            textArea.setEditable(false);
            textArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
            textArea.setForeground(isMe ? MY_TEXT_COLOR : OTHER_TEXT_COLOR);

            JLabel timeLabel = new JLabel(time.format(DateTimeFormatter.ofPattern("HH:mm")));
            timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
            timeLabel.setForeground(isMe ? new Color(230, 230, 230) : Color.GRAY);
            timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            int MAX_W = 280;            
            int PADDING_TXT = 10;       
            int GAP_TIME = 15;          

            FontMetrics fm = getFontMetrics(textArea.getFont());
            int textWidthRaw = fm.stringWidth(message);

            int bubbleWidth = Math.min(textWidthRaw + 30, MAX_W); 
            

            bubbleWidth = Math.max(bubbleWidth, 60);

            textArea.setSize(new Dimension(bubbleWidth - (PADDING_TXT * 2), Short.MAX_VALUE));
            int textHeight = textArea.getPreferredSize().height;

            int bubbleHeight = textHeight + GAP_TIME + 20;

            textArea.setBounds(PADDING_TXT, PADDING_TXT, bubbleWidth - (PADDING_TXT * 2), textHeight);
            
            timeLabel.setBounds(bubbleWidth - 50, bubbleHeight - 20, 40, 15);

            add(textArea);
            add(timeLabel);

            setPreferredSize(new Dimension(bubbleWidth, bubbleHeight));
            setMinimumSize(new Dimension(bubbleWidth, bubbleHeight));
            setMaximumSize(new Dimension(bubbleWidth, bubbleHeight));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(isMe ? MY_BG_COLOR : OTHER_BG_COLOR);

            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}