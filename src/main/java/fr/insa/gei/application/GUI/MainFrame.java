package fr.insa.gei.application.GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.People.User.User;
import fr.insa.gei.application.databases.Databasesql;
import fr.insa.gei.application.network.Udp.UdpSender;
import fr.insa.gei.application.network.messages.GenerateMessages;

/**
 * The main dashboard of the application.
 * <p>
 * This class serves as the central hub for the user, displaying the list of
 * online contacts, system notifications, and providing access to chat sessions
 * and profile management.
 * </p>
 */
public class MainFrame extends JFrame {

    private static final Logger LOGGER = LogManager.getLogger(MainFrame.class);
    private JPanel contactsContainer;
    private JPanel notificationsContainer;
    private JLabel nameLabel;
    
    private final HashMap<Long, JPanel> mapContactPanels = new HashMap<>();

    // --- Couleurs Modernes ---
    private final Color ACCENT_COLOR = new Color(0, 122, 255);
    private final Color BG_COLOR = new Color(245, 245, 247);
    private final Color CARD_BG = Color.WHITE;
    private final Color TEXT_COLOR = new Color(30, 30, 30);
    private final Color HOVER_COLOR = new Color(230, 235, 245);

    /**
     * Initializes the main application window.
     * <p>
     * Sets up the layout including the contact list, notification area, and header.
     * It also triggers the initial username prompt upon startup.
     * </p>
     *
     * @param moi The object representing the current local user.
     */
    public MainFrame() {

        setTitle("Chat-System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(950, 600)); // Un peu plus large pour les boutons
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);


        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 60));

        nameLabel = new JLabel("Welcome", SwingConstants.CENTER);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        nameLabel.setForeground(TEXT_COLOR);
        
        headerPanel.add(nameLabel, BorderLayout.CENTER);
        getContentPane().add(headerPanel, BorderLayout.NORTH);


        JPanel mainContent = new JPanel(new GridLayout(1, 2, 20, 0));
        mainContent.setBackground(BG_COLOR);
        mainContent.setBorder(new EmptyBorder(20, 20, 20, 20));


        JPanel leftPanel = createSectionPanel("Contacts");
        contactsContainer = new JPanel();
        contactsContainer.setLayout(new BoxLayout(contactsContainer, BoxLayout.Y_AXIS));
        contactsContainer.setBackground(Color.WHITE);
        
        JScrollPane scrollContacts = new JScrollPane(contactsContainer);
        scrollContacts.setBorder(null);
        scrollContacts.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        leftPanel.add(scrollContacts, BorderLayout.CENTER);


        JPanel rightPanel = createSectionPanel("Notifications");
        notificationsContainer = new JPanel();
        notificationsContainer.setLayout(new BoxLayout(notificationsContainer, BoxLayout.Y_AXIS));
        notificationsContainer.setBackground(Color.WHITE);

        JScrollPane scrollNotifs = new JScrollPane(notificationsContainer);
        scrollNotifs.setBorder(null);
        scrollNotifs.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rightPanel.add(scrollNotifs, BorderLayout.CENTER);

        mainContent.add(leftPanel);
        mainContent.add(rightPanel);
        
        getContentPane().add(mainContent, BorderLayout.CENTER);


        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(BG_COLOR);
        
        JButton changeButton = createStyledButton("To change nickname");
        changeButton.addActionListener(e -> changeName("New Nickname ?"));

        footer.add(changeButton);
        getContentPane().add(footer, BorderLayout.PAGE_END);

       
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quit();
            }
        });

       
        SwingUtilities.invokeLater(() -> {
            popupId auto = new popupId(this, "What is your name ?", this::nameParse);
            setEnabled(false);
            auto.setLocation(this.getX() + 50, this.getY() + 50);
            auto.setVisible(true);
        });

        pack();
    }

    
    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setBorder(new EmptyBorder(0, 5, 10, 0));

        panel.add(titleLabel, BorderLayout.NORTH);
        return panel;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBackground(ACCENT_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return btn;
    }

    /**
     * Updates the UI and internal state when the user selects a new nickname.
     *
     * @param texte The new nickname entered by the user.
     */
    private void nameParse(String texte) {
        LOGGER.info("Nickname chosen : " + texte);
        nameLabel.setText("Welcome, " + texte);
        this.revalidate();
        this.repaint();
        User.INSTANCE.setIsConnected(true);
    }

    /**
     * Handles the application shutdown process.
     * <p>
     * Sends a disconnection signal to the network before closing the window
     * to ensure the user is removed from other users' contact lists.
     * </p>
     */
    public void quit() {
        LOGGER.info("Goodbye !!");
        try {
            UdpSender.sendMessage(GenerateMessages.gen_message_udp("Disconnect"), "255.255.255.255");
        } catch (Exception e) {
            LOGGER.error("Erreur when to disconnect", e);
        }
        this.dispose();
    }

    /**
     * Initiates the workflow to change the user's nickname as his requests.
     * <p>
     * opens the identification popup.
     * </p>
     *
     * @param m The title message for the popup dialog.
     */
    public void changeName(String m) {
        nameLabel.setText("What is your name ?");
        contactsContainer.revalidate();
        contactsContainer.repaint();

        User.INSTANCE.setIsConnected(false);

        popupId auto = new popupId(this, m, this::nameParse);
        setEnabled(false);
        auto.setLocation(this.getX() + 50, this.getY() + 50);
        auto.setVisible(true);
    }

    /**
     * Initiates the workflow to change the user's nickname if his previous nickname was refused.
     * <p>
     * Clear all contacts and opens the identification popup.
     * </p>
     *
     * @param m The title message for the popup dialog.
     */

    public void changeRefuse(String m) {
        contactsContainer.removeAll();
        mapContactPanels.clear();
        notificationsContainer.removeAll();
        nameLabel.setText("Welcome");
        contactsContainer.revalidate();
        contactsContainer.repaint();

        User.INSTANCE.setIsConnected(false);

        SwingUtilities.invokeLater(() -> {
            popupId auto = new popupId(this, "What is your name ?", this::nameParse);
            setEnabled(false);
            auto.setLocation(this.getX() + 50, this.getY() + 50);
            auto.setVisible(true);
        });
    }

    /**
     * Adds a newly discovered contact to the visual list.
     * <p>
     * Creates a clickable card for the contact. Clicking the card opens
     * a chat session (via {@link chatFrame}) and initializes the message database
     * for this user.
     * </p>
     *
     * @param contactName The display name of the contact.
     * @param contactID   The unique identifier of the contact.
     */
    public void addContact(String contactName, Long contactID) {
        if (mapContactPanels.containsKey(contactID)) {
            return;
        }
        Databasesql.createChatTable(contactID);

        JPanel contactCard = new JPanel(new BorderLayout());
        contactCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        contactCard.setBackground(CARD_BG);
        contactCard.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(5, 5, 5, 5),
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240))
        ));
        contactCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblName = new JLabel(contactName);
        
        lblName.setBorder(new EmptyBorder(0, 10, 0, 0));
        
        JLabel lblHint = new JLabel("Chat >");
        lblHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblHint.setForeground(Color.LIGHT_GRAY);

        contactCard.add(lblName, BorderLayout.CENTER);
        contactCard.add(lblHint, BorderLayout.EAST);

        contactCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (contactCard.isEnabled()) contactCard.setBackground(HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (contactCard.isEnabled()) contactCard.setBackground(CARD_BG);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (contactCard.isEnabled()) {
                    contactCard.setEnabled(false); 
                    openChatWindow(contactName, contactID, contactCard);
                }
            }
        });

        contactsContainer.add(contactCard);
        mapContactPanels.put(contactID, contactCard);
        
        contactsContainer.revalidate();
        contactsContainer.repaint();
    }

    private void openChatWindow(String contactName, Long contactID, JPanel sourcePanel) {
        JFrame frame = new chatFrame(contactName, contactID);
        
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                sourcePanel.setEnabled(true);
                sourcePanel.setBackground(CARD_BG);
                WindowManager.unregister(contactID.toString());
            }
        });
        frame.setVisible(true);
    }

    /**
     * Removes a contact from the dashboard list.
     * <p>
     * Typically called when a "Disconnect" signal is received from a peer.
     * </p>
     *
     * @param contactID The unique identifier of the contact to remove.
     */
    public void supprimerContact(Long contactID) {
        LOGGER.info(mapContactPanels.toString());
        if (mapContactPanels.containsKey(contactID)) {
            JPanel p = mapContactPanels.get(contactID);
            contactsContainer.remove(p);
            mapContactPanels.remove(contactID);
            contactsContainer.revalidate();
            contactsContainer.repaint();
        }
    }

    /**
     * Displays a system notification on the dashboard.
     * <p>
     * Used to inform the user about events like incoming messages from closed windows
     * or contact updates.
     * </p>
     *
     * @param message The content of the notification.
     */
    public void addNotification(String message) {
        SwingUtilities.invokeLater(() -> {
            JPanel notifCard = new JPanel(new BorderLayout());
            notifCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            notifCard.setBackground(new Color(255, 250, 240));
            notifCard.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(5, 5, 5, 5),
                BorderFactory.createLineBorder(new Color(240, 230, 200), 1, true)
            ));

            JLabel msgLabel = new JLabel("<html>" + message + "</html>");
            msgLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            msgLabel.setBorder(new EmptyBorder(5, 5, 5, 5));

            JLabel timeLabel = new JLabel(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            timeLabel.setFont(new Font("SansSerif", Font.ITALIC, 10));
            timeLabel.setForeground(Color.GRAY);
            timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            notifCard.add(msgLabel, BorderLayout.CENTER);
            notifCard.add(timeLabel, BorderLayout.SOUTH);

            notificationsContainer.add(notifCard, 0); 
            
            notificationsContainer.revalidate();
            notificationsContainer.repaint();
        });
    }

    /**
     * Displays a modal error dialog to the user.
     *
     * @param title   The title of the error window.
     * @param message The detailed error message to display.
     */
    public void showError(String title, String message) {
        SwingUtilities.invokeLater(() -> {
            javax.swing.JDialog errorDialog = new javax.swing.JDialog(this, title, true);
            errorDialog.setLayout(new BorderLayout());
            errorDialog.getContentPane().setBackground(BG_COLOR);
            errorDialog.setResizable(false);

            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(Color.WHITE);
            headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
            
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            titleLabel.setForeground(new Color(220, 50, 50)); 
            titleLabel.setBorder(new EmptyBorder(15, 20, 15, 10));
            
            headerPanel.add(titleLabel, BorderLayout.CENTER);
            errorDialog.add(headerPanel, BorderLayout.NORTH);


            JPanel contentPanel = new JPanel(new BorderLayout());
            contentPanel.setBackground(BG_COLOR);
            contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            javax.swing.JTextArea textArea = new javax.swing.JTextArea(message);
            textArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
            textArea.setForeground(TEXT_COLOR);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setEditable(false);
            textArea.setBackground(Color.WHITE);

            textArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(10, 10, 10, 10)
            ));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setBorder(null);
            scrollPane.setPreferredSize(new Dimension(450, 150));
            
            contentPanel.add(scrollPane, BorderLayout.CENTER);
            errorDialog.add(contentPanel, BorderLayout.CENTER);

            JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            footerPanel.setBackground(BG_COLOR);
            footerPanel.setBorder(new EmptyBorder(0, 10, 15, 15));

            JButton closeButton = createStyledButton("Close");
            closeButton.addActionListener(e -> errorDialog.dispose());

            footerPanel.add(closeButton);
            errorDialog.add(footerPanel, BorderLayout.SOUTH);


            errorDialog.pack();
            errorDialog.setLocationRelativeTo(this);
            errorDialog.setVisible(true);
        });
    }
}