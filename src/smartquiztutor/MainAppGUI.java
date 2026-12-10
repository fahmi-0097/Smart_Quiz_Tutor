package smartquiztutor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Main window. Holds the DataManager and switches between screens.
public class MainAppGUI extends JFrame {

    private DataManager dm = new DataManager();          // the ONE shared DataManager
    private CardLayout cardLayout = new CardLayout();    // shows one screen at a time
    private JPanel container = new JPanel(cardLayout);
    private JPanel currentDashboard = null;

    public MainAppGUI() {
        super("Smart Quiz & Study Tutor");
        dm.loadAll();                                    // load all .txt files at startup

        container.add(new LoginPanel(dm, this), "login");
        add(container);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dm.saveAll();                            // save everything when the window closes
            }
        });

        setSize(800, 600);
        setLocationRelativeTo(null);                     // centre on screen
        showLogin();
    }

    // Show the login screen
    public void showLogin() {
        cardLayout.show(container, "login");
    }

    // Show the correct dashboard for the user who logged in
    public void showDashboard(User user) {
        if (currentDashboard != null) {
            container.remove(currentDashboard);          // remove the old dashboard
        }

        if (user instanceof Student) {
            currentDashboard = new StudentPanel(dm, (Student) user, this);
        } else if (user instanceof Educator) {
            currentDashboard = new EducatorPanel(dm, this, (Educator) user);
        } else {
            return;
        }

        container.add(currentDashboard, "dashboard");
        cardLayout.show(container, "dashboard");
        container.revalidate();
        container.repaint();
    }

    // The program starts here
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainAppGUI().setVisible(true));
    }
}