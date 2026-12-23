package hotel;

import hotel.service.DemoData;
import hotel.service.FileStorage;
import hotel.service.HotelSystem;
import hotel.ui.MainFrame;
import java.io.File;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** The start point of the application. */
public class Main {

    /** The records are saved in this folder, inside the project folder. */
    private static final String DATA_FOLDER = "data";

    public static void main(String[] args) {
        // Swing screens must be created on the event thread.
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        try {
            boolean firstRun = !new File(DATA_FOLDER).exists();
            HotelSystem hotel = new HotelSystem(new FileStorage(DATA_FOLDER));
            if (firstRun) {
                DemoData.fill(hotel);
            }
            new MainFrame(hotel).setVisible(true);
        } catch (RuntimeException e) {
            // Stop here, so a damaged file is never replaced by an empty one.
            JOptionPane.showMessageDialog(null, "Could not open the saved data.\n" + e.getMessage(),
                    "Hotel Reservation System", JOptionPane.ERROR_MESSAGE);
        }
    }
}
