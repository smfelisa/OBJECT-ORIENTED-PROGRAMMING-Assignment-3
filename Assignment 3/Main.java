import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        // Start the Swing GUI on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            StudentManagementGUI gui = new StudentManagementGUI();
            gui.setVisible(true);
        });
    }
}
