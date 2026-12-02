import javax.swing.*;          // GUI components such as JFrame, JButton, and JTextField
import javax.swing.text.*;     // Used to control what the user can type
import java.awt.*;             // Layouts, colors, fonts, and drawing

// BaseScreen is the common template. Every EAMS screen extends this class,
// so all screens have the same size, colors, fonts, buttons, and messages.
public class BaseScreen extends JFrame {
//final → the value cannot be reassigned.
//static → belongs to the class, not an individual object.
    // ---------- Common colors ----------
    public static final Color DARK_GREEN = new Color(27, 94, 32);
    public static final Color MEDIUM_GREEN = new Color(46, 125, 50);
    public static final Color LIGHT_GREEN = new Color(241, 248, 233);
    public static final Color LEAF_GREEN = new Color(129, 199, 132);
    public static final Color ERROR_RED = new Color(198, 40, 40);

    // ---------- Common sizes ----------
    public static final Dimension WINDOW_SIZE = new Dimension(1000, 720);  // Minimum window size
    public static final Dimension CARD_SIZE = new Dimension(700, 570);     // White form box, same on every screen
    public static final Dimension FIELD_SIZE = new Dimension(320, 32);     // Text fields and dropdowns
    public static final Dimension BUTTON_SIZE = new Dimension(180, 38);   // Normal buttons
    public static final Dimension MENU_BUTTON_SIZE = new Dimension(360, 60); // Big buttons of the Home menu
    public static final int BUTTON_GAP = 28;     // Space between the last field and the buttons
    public static final int LABEL_WIDTH = 200;   // Width of the label column, so all fields line up
    public static final int MESSAGE_WIDTH = 320; // Width of text in all popup messages

    // ---------- Common fonts ----------
    public static final Font HEADING_FONT = new Font("Arial", Font.BOLD, 24);
    public static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 14);
    public static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 14);

    // Runs once, before the first screen opens. Gives popup messages the same theme.
    static {
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", FIELD_FONT);
        UIManager.put("OptionPane.buttonFont", LABEL_FONT);
    }

    // Middle area of the screen. Child screens add their components here.
    protected JPanel contentPanel;

    // Constructor receives the title of the screen
    public BaseScreen(String title) {

        setTitle("EAMS - " + title);
        setSize(WINDOW_SIZE);
        setMinimumSize(WINDOW_SIZE);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Closes only this window
        setLocationRelativeTo(null);                       // Centers the window
        //setExtendedState(JFrame.MAXIMIZED_BOTH);           // Opens in full screen size
        setSize(1000, 720);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        contentPanel = new LeafPanel();
        contentPanel.setLayout(new GridBagLayout());       // Keeps content in the center

        // Scroll bar appears only if the screen is too small for the content
        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        add(createFooter(), BorderLayout.SOUTH);
    }

    // Opens another screen. This screen comes back when the new one is closed.
    protected void openChild(BaseScreen child) {
        setVisible(false);
        child.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                setVisible(true);
            }
        });
    }

    // ================= HEADER AND FOOTER =================

    private JPanel createHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        header.setBackground(DARK_GREEN);

        // Logo: a small panel on which a leaf is drawn
        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawLeaf((Graphics2D) g, 6, 32, 42, -35, LEAF_GREEN);
            }
        };
        logo.setPreferredSize(new Dimension(50, 40));
        logo.setOpaque(false);

        JLabel systemName = new JLabel("Environmental Activities Management System");
        systemName.setFont(HEADING_FONT);
        systemName.setForeground(Color.WHITE);

        header.add(logo);
        header.add(systemName);
        return header;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel();
        footer.setBackground(DARK_GREEN);

        JLabel footerText = new JLabel("EAMS - Together for a greener environment");
        footerText.setForeground(Color.WHITE);

        footer.add(footerText);
        return footer;
    }

    // ================= COMMON COMPONENTS =================

    // Creates the white box (card) with a fixed size. The heading is at the top and
    // the form (rows of labels and fields) starts just below the heading.
    protected JPanel createCard(String headingText) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(MEDIUM_GREEN, 2));
        card.setPreferredSize(CARD_SIZE);

        JLabel heading = new JLabel(headingText, SwingConstants.CENTER);
        heading.setFont(HEADING_FONT);
        heading.setForeground(DARK_GREEN);
        heading.setBorder(BorderFactory.createEmptyBorder(22, 0, 8, 0));
        card.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // The form is placed at the top, so every screen starts at the same position
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(form, BorderLayout.NORTH);
        card.add(top, BorderLayout.CENTER);
        card.putClientProperty("form", form); // Remembered so rows can be added later
        return card;
    }

    // Returns the form part of a card. Use it to add your own components:
    // form(card).add(component, position(column, row));
    protected JPanel form(JPanel card) {
        return (JPanel) card.getClientProperty("form");
    }

    // Returns the position (column x, row y) with common spacing
    protected GridBagConstraints position(int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.insets = new Insets(5, 10, 5, 10); // Same space around every component
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    // Adds one form row: label on the left and input component on the right
    protected void addRow(JPanel card, int row, String text, JComponent input) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setPreferredSize(new Dimension(LABEL_WIDTH, FIELD_SIZE.height)); // Same label width everywhere
        form(card).add(label, position(0, row));
        form(card).add(input, position(1, row));
    }

    // Adds a small green sentence under the heading (row 0) to guide the user
    protected void addSubtitle(JPanel card, String text) {
        JLabel subtitle = new JLabel(text, SwingConstants.CENTER);
        subtitle.setFont(FIELD_FONT);
        subtitle.setForeground(MEDIUM_GREEN);
        GridBagConstraints gbc = position(0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 20, 10);
        form(card).add(subtitle, gbc);
    }

    // Adds buttons side by side in the center of one row.
    // BUTTON_GAP keeps the buttons away from the fields above them.
    protected void addButtons(JPanel card, int row, JButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        panel.setBackground(Color.WHITE);
        for (JButton button : buttons) {
            panel.add(button);
        }
        GridBagConstraints gbc = position(0, row);
        gbc.gridwidth = 2;
        if (buttons[0].getPreferredSize().equals(MENU_BUTTON_SIZE)) {
            gbc.insets = new Insets(8, 10, 8, 10);              // Home menu buttons
        } else {
            gbc.insets = new Insets(BUTTON_GAP, 10, 6, 10);     // Normal buttons
        }
        form(card).add(panel, gbc);
    }

    // Creates a green button
    protected JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(LABEL_FONT);
        button.setBackground(MEDIUM_GREEN);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(BUTTON_SIZE);
        return button;
    }

    // Creates a big green button for the Home menu
    protected JButton createMenuButton(String text) {
        JButton button = createButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(MENU_BUTTON_SIZE);
        return button;
    }

    // Creates a light button for Cancel, Back, and Exit
    protected JButton createLightButton(String text) {
        JButton button = createButton(text);
        button.setBackground(new Color(200, 230, 201));
        button.setForeground(DARK_GREEN);
        return button;
    }

    // Creates a text field that accepts only the allowed characters
    protected JTextField createTextField(String allowedPattern) {
        JTextField field = new JTextField();
        styleInput(field);
        limitInput(field, allowedPattern);
        return field;
    }

    // Creates a password field (no spaces, maximum 20 characters)
    protected JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        styleInput(field);
        limitInput(field, "\\S{0,20}");
        return field;
    }

    // Creates a read-only field for information the user must not change
    protected JTextField createReadOnlyField(String value) {
        JTextField field = new JTextField(value);
        styleInput(field);
        field.setEditable(false);
        field.setBackground(LIGHT_GREEN);
        return field;
    }

    // Creates a dropdown. The user can only select; typing is not possible.
    protected JComboBox<String> createComboBox(String... items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(FIELD_FONT);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(FIELD_SIZE);
        return box;
    }

    // Gives the same size, font, and border to all input fields
    private void styleInput(JTextField field) {
        field.setFont(FIELD_FONT);
        field.setPreferredSize(FIELD_SIZE);
        setBorderColor(field, LEAF_GREEN);
    }

    // Changes the border color of an input (red shows a mistake)
    protected void setBorderColor(JComponent input, Color color) {
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    // Blocks typing or pasting if the new text does not match the pattern
    protected void limitInput(JTextComponent input, String pattern) {
        ((AbstractDocument) input.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length,
                                String text, AttributeSet attrs) throws BadLocationException {
                String old = fb.getDocument().getText(0, fb.getDocument().getLength());
                String added = (text == null) ? "" : text;
                String result = old.substring(0, offset) + added + old.substring(offset + length);

                if (result.matches(pattern)) {
                    super.replace(fb, offset, length, text, attrs); // Accepts the text
                } else {
                    Toolkit.getDefaultToolkit().beep();             // Rejects the text
                }
            }
        });
    }

    // ================= COMMON MESSAGES =================

    // HTML is used so that every message has the same width
    private String wrap(String message) {
        return "<html><body style='width:" + MESSAGE_WIDTH + "px'>" + message + "</body></html>";
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, wrap(message), "Input Error",
                JOptionPane.ERROR_MESSAGE);
    }

    protected void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, wrap(message), "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, wrap(message), "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Returns true only if the user clicks Yes
    protected boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, wrap(question), "Please Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    // ================= LEAF DESIGN =================

    // Draws one leaf at position (x, y) with the given length and angle
    private static void drawLeaf(Graphics2D g, int x, int y, int length, int angle, Color color) {
        Graphics2D leaf = (Graphics2D) g.create();
        leaf.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        leaf.translate(x, y);
        leaf.rotate(Math.toRadians(angle));

        java.awt.geom.Path2D shape = new java.awt.geom.Path2D.Double();
        shape.moveTo(0, 0);
        shape.quadTo(length / 2.0, -length / 2.0, length, 0);
        shape.quadTo(length / 2.0, length / 2.0, 0, 0);

        leaf.setColor(color);
        leaf.fill(shape);
        leaf.setColor(DARK_GREEN);
        leaf.drawLine(0, 0, length * 3 / 4, 0);
        leaf.dispose();
    }

    // Light green panel with leaves in its corners
    private static class LeafPanel extends JPanel {

        LeafPanel() {
            setBackground(LIGHT_GREEN);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            int w = getWidth();
            int h = getHeight();

            drawLeaf(g2, 0, 0, 150, 20, LEAF_GREEN);
            drawLeaf(g2, 0, 0, 120, 60, MEDIUM_GREEN);
            drawLeaf(g2, w, h, 180, 200, LEAF_GREEN);
            drawLeaf(g2, w, h, 130, 245, MEDIUM_GREEN);
        }
    }
}
