package product;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("StitchGrid");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 500);
            frame.setLocationRelativeTo(null);

            WelcomePage welcome = new WelcomePage(frame);
            frame.setContentPane(welcome.getMainPanel());

            frame.setVisible(true);
        });
    }
}
