
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            StudentManagementGUI gui =
                    new StudentManagementGUI();

            gui.setVisible(true);
        });
    }
}
