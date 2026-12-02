import javax.swing.SwingUtilities; // Used to start the GUI safely

// Main class starts the complete application from the Login screen
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}
