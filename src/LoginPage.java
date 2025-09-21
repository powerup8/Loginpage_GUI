import javax.swing.*; 
import java.awt.*; 
import java.awt.event.*; 
import java.util.HashMap;

public class LoginPage implements ActionListener {
    JFrame frame = new JFrame();
    JButton loginButton = new JButton("Login");
    JButton resetButton = new JButton("Reset");
    JTextField userIdField = new JTextField();
    JPasswordField userPasswordField = new JPasswordField();
    JLabel userIDLabel = new JLabel("User ID");
    JLabel userPasswordLabel = new JLabel("Password");
    JLabel messageLabel = new JLabel();
    HashMap<String, String> loginInfo = new HashMap<>();

    public LoginPage(HashMap<String, String> loginInfoOriginal) {
        loginInfo = loginInfoOriginal;

        // Labels
        userIDLabel.setBounds(50, 100, 80, 25);
        userPasswordLabel.setBounds(50, 150, 80, 25);

        // TextFields
        userIdField.setBounds(150, 100, 200, 25);
        userPasswordField.setBounds(150, 150, 200, 25);

        // Buttons
        loginButton.setBounds(150, 200, 100, 25);
        loginButton.addActionListener(this);

        resetButton.setBounds(260, 200, 100, 25);
        resetButton.addActionListener(this);

        // Message Label
        messageLabel.setBounds(50, 250, 300, 25);
        messageLabel.setFont(new Font(null, Font.ITALIC, 16));

        // Frame settings
        frame.add(userIDLabel);
        frame.add(userPasswordLabel);
        frame.add(userIdField);
        frame.add(userPasswordField);
        frame.add(loginButton);
        frame.add(resetButton);
        frame.add(messageLabel);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(450, 350);
        frame.setLayout(null);
        frame.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            String userID = userIdField.getText();
            String password = new String(userPasswordField.getPassword());

            if (loginInfo.containsKey(userID)) {
                if (loginInfo.get(userID).equals(password)) {
                    messageLabel.setForeground(Color.GREEN);
                    messageLabel.setText("Login successful!");
                } else {
                    messageLabel.setForeground(Color.RED);
                    messageLabel.setText("Wrong password.");
                }
            } else {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("No such user.");
            }
        }

        if (e.getSource() == resetButton) {
            userIdField.setText("");
            userPasswordField.setText("");
            messageLabel.setText("");
        }
    }

    public static void main(String[] args) {
        HashMap<String, String> sample = new HashMap<>();
        sample.put("user1", "password1");
        sample.put("admin", "1234");
        new LoginPage(sample);
    }
}

