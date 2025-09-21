import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class WelcomePage extends JFrame {

    private JLabel welcomeLabel;
    private JButton proceedButton;

    public WelcomePage() {
        // Frame setup
        setTitle("Welcome");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);  // Center on screen
        setLayout(null);  // absolute positioning (for simplicity)

        // Welcome label
        welcomeLabel = new JLabel("Welcome to Registration");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setBounds(30, 30, 340, 30);
        add(welcomeLabel);

        // Proceed button
        proceedButton = new JButton("Proceed");
        proceedButton.setBounds(150, 100, 100, 30);
        proceedButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // What happens when user clicks Proceed
                // e.g., open LoginPage or Typing Test page
                dispose();  // close this welcome page
                new LoginPage(getSampleLoginInfo());  // open login
            }
        });
        add(proceedButton);

        setVisible(true);
    }

    private HashMap<String, String> getSampleLoginInfo() {
        // sample login data; replace later with real or persistent storage
        HashMap<String, String> map = new HashMap<>();
        map.put("user1", "pass1");
        map.put("admin", "1234");
        return map;
    }

    public static void main(String[] args) {
        // Ensure GUI is created on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new WelcomePage();
        });
    }
}
