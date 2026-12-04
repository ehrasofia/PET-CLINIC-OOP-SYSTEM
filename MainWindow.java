
import java.awt.*;
import java.awt.event.WindowAdapter; //windowlistener para sa confirmation dialog kapag nag close ng window
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.JTableHeader;

public class MainWindow extends JFrame {

    // ================= THEME: colors and fonts =================
    // Change a color here and the whole app changes with it.
    public static final Color INDIGO = new Color(61, 52, 128);    // main purple (buttons, table header)
    public static final Color BAR_TOP = new Color(150, 140, 205);  // top of the gradient bars
    public static final Color BAR_BOT = new Color(236, 233, 250);  // bottom of the gradient bars
    public static final Color CARD = new Color(236, 236, 240);  // light gray background
    public static final Color SELECTED = new Color(205, 199, 238);  // selected row in tables
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font PLAIN = new Font("SansSerif", Font.PLAIN, 13);

    // Styles ONE button: colored background, white bold text, thin black outline.
    public static void styleButton(JButton button, Color background) {
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(BOLD);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
    }

    // Styles ONE table: purple header, light-purple selected row, taller rows.
    public static void styleTable(JTable table) {
        table.setFont(PLAIN);
        table.setRowHeight(26);
        table.setGridColor(new Color(210, 210, 225));
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setBackground(INDIGO);
        header.setForeground(Color.WHITE);
        header.setFont(BOLD);
    }

    // A panel with a purple-to-light gradient background (the "bar" look from the inspo).
    public static JPanel gradientBar(LayoutManager layout) {
        return new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, BAR_TOP, 0, getHeight(), BAR_BOT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
    }

    // The one-line shortcut used by OwnerPanel, PetPanel and VisitPanel:
    // it goes through everything inside a panel and styles the buttons, text boxes,
    // drop-downs, tables and box titles. (The panels then recolor a few buttons to black.)
    public static void applyTheme(Container parent) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JButton) {
                styleButton((JButton) c, INDIGO);
            } else if (c instanceof JTextField) {
                c.setFont(PLAIN);
                c.setBackground(Color.WHITE);
                ((JTextField) c).setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.BLACK, 1),
                        BorderFactory.createEmptyBorder(3, 6, 3, 6)));
            } else if (c instanceof JComboBox) {
                c.setFont(PLAIN);
                c.setBackground(Color.WHITE);
            } else if (c instanceof JTable) {
                styleTable((JTable) c);
            } else if (c instanceof JScrollPane) {
                JScrollPane scroll = (JScrollPane) c;
                scroll.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                scroll.getViewport().setBackground(Color.WHITE);
                applyTheme(scroll.getViewport());
            } else if (c instanceof JPanel) {
                JPanel panel = (JPanel) c;
                if (panel.getBorder() instanceof TitledBorder) {
                    TitledBorder title = (TitledBorder) panel.getBorder();
                    title.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                    title.setTitleColor(INDIGO);
                    title.setTitleFont(new Font("SansSerif", Font.BOLD, 14));
                }
                applyTheme(panel);
            }
        }
    }

    // Loads logo.png (it sits in the same folder as the .java files) and shrinks it to the given height.
    private ImageIcon loadLogo(int height) {
        java.net.URL url = MainWindow.class.getResource("logo.png");
        ImageIcon icon = (url != null) ? new ImageIcon(url) : new ImageIcon("logo.png");
        if (icon.getIconWidth() <= 0) {
            icon = new ImageIcon("PetClinic/logo.png");   // in case the program is run from the parent folder
        }
        if (icon.getIconWidth() <= 0) {
            return null;                                   // logo not found: the menu just shows without it
        }
        return new ImageIcon(icon.getImage().getScaledInstance(-1, height, Image.SCALE_SMOOTH));
    }
    // ===========================================================
    private Clinic clinic = new Clinic();

    private CardLayout cardLayout = new CardLayout();
    private JPanel cardPanel = new JPanel(cardLayout);

    private OwnerPanel ownerPanel;
    private PetPanel petPanel;
    private VisitPanel visitPanel;

    public MainWindow() {
        super("Veterinary Record System");
        setIconImage(loadLogo(32).getImage()); //calls the JFrame constructor to set the title
        setSize(950, 620);
        setLocationRelativeTo(null);  //center on screen
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); //dito yung may "x" button sa window, pero hindi pa nag eexit agad, may confirmation muna
        setLayout(new BorderLayout()); //north-center panel

        // closing the window with the X button also asks for confirmation
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        //clinic is an object that contains the data and methods for managing the pet clinic records.
        //It is passed to the three panels so they can access and modify the data as needed.
        ownerPanel = new OwnerPanel(clinic);
        petPanel = new PetPanel(clinic);
        visitPanel = new VisitPanel(clinic);

        // CHANGED: MAIN MENU HEADER
        JLabel title = new JLabel("PET PARADISE VETERINARY CLINIC", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.BLACK);

        JLabel subtitle = new JLabel(
                "Where Every Paw Finds its Paradise",
                SwingConstants.CENTER
        );
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        subtitle.setForeground(INDIGO);

        JPanel header = gradientBar(new GridLayout(2, 1));   // purple gradient bar
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 1),
                BorderFactory.createEmptyBorder(12, 10, 12, 10)));
        header.add(title);
        header.add(subtitle);

        // CHANGED: Create four large menu buttons
        JButton ownersButton = createMenuButton("Owners Management");
        JButton petsButton = createMenuButton("Pets Management");
        JButton visitsButton = createMenuButton("Visits & Billing");
        JButton exitButton = createMenuButton("Exit");
        exitButton.setBackground(Color.BLACK);   // Exit is black, the other three are purple

        // CHANGED: Arrange the four buttons in 2 rows and 2 columns
        JPanel menuButtons = new JPanel(new GridLayout(2, 2, 12, 12));
        menuButtons.setBorder(
                BorderFactory.createEmptyBorder(10, 120, 30, 120) //larger numbers if want pa liitian
        );

        menuButtons.add(ownersButton);
        menuButtons.add(petsButton);
        menuButtons.add(visitsButton);
        menuButtons.add(exitButton);

        // CHANGED: Combine the header and menu buttons
        JPanel menuPanel = new JPanel(new BorderLayout(10, 20));
        menuPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        menuPanel.add(header, BorderLayout.NORTH);

        // the logo sits above the four buttons
        JPanel centerArea = new JPanel(new BorderLayout(0, 5));
        ImageIcon logo = loadLogo(170);
        if (logo != null) {
            centerArea.add(new JLabel(logo, SwingConstants.CENTER), BorderLayout.NORTH);
        }
        centerArea.add(menuButtons, BorderLayout.CENTER);
        menuPanel.add(centerArea, BorderLayout.CENTER);

        //this registers the panels with the card layout, so that they can be switched between using the showScreen method.
        //These names are important because you'll use them to switch screens later.
        // CHANGED: Register Main Menu and management screens
        cardPanel.add(menuPanel, "Menu");
        cardPanel.add(createScreenPanel(ownerPanel), "Owners");
        cardPanel.add(createScreenPanel(petPanel), "Pets");
        cardPanel.add(createScreenPanel(visitPanel), "Visits");

        //lambda expressions are used to define the action listeners for the buttons. When a button is clicked,
        //  it calls the showScreen method with the appropriate screen name or closes it
        ownersButton.addActionListener(e -> showScreen("Owners"));
        petsButton.addActionListener(e -> showScreen("Pets"));
        visitsButton.addActionListener(e -> showScreen("Visits"));
        exitButton.addActionListener(e -> exitApplication());

        // CHANGED: Display the card panel
        add(cardPanel, BorderLayout.CENTER);

        // CHANGED: Show Main Menu when the application starts
        cardLayout.show(cardPanel, "Menu");

    }

    // CHANGED: CREATE MENU BUTTON STYLE
    private JButton createMenuButton(String text) {

        JButton button = new JButton(text);

        styleButton(button, INDIGO);
        button.setFont(new Font("SansSerif", Font.BOLD, 18));

        return button;
    }

    // CHANGED: ADD BACK TO MAIN MENU BUTTON
    private JPanel createScreenPanel(JPanel screen) {

        JPanel panel = new JPanel(new BorderLayout());

        JButton backButton = new JButton("Back to Main Menu");
        styleButton(backButton, Color.BLACK);

        backButton.addActionListener(e -> showScreen("Menu"));

        JPanel topPanel = gradientBar(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        topPanel.add(backButton);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(screen, BorderLayout.CENTER);

        return panel;
    }

    /**
     * for switching between the three screens, this method is called with the
     * name of the screen to show. It first refreshes the data in the panel to
     * ensure that the latest records are displayed, and then it uses the
     * CardLayout to show the appropriate panel.
     */
    private void showScreen(String name) {
        // refresh first so the lists and drop-down boxes show the latest records

        // Added a separate case for Visits and handled the Main Menu
        switch (name) {
            case "Owners":
                ownerPanel.refresh();
                break;
            case "Pets":
                petPanel.refresh();
                break;
            case "Visits":
                visitPanel.refresh();
                break;
        }

        cardLayout.show(cardPanel, name);
    }

    //changed
    private void exitApplication() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?",
                "Exit",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == 0) {
            dispose();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        // app-wide look: set BEFORE any window is created
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // if it fails we just keep the default look
        }
        UIManager.put("Panel.background", CARD);          // light gray background everywhere
        UIManager.put("OptionPane.background", CARD);     // same for the pop-up dialogs
        UIManager.put("Label.font", BOLD);                // bold text for all labels
        UIManager.put("Label.foreground", Color.BLACK);

        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
        //Makes sure the GUI is created and displayed on Swing's Event Dispatch Thread (EDT), which is the thread Swing uses for GUI operations.
    }
}
