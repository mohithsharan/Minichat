import javax.swing.*;
import java.awt.*;
import utils.FileHandler;

public class LoginFrame extends JFrame {
    JTextField userField;
    JPasswordField passField;

    public LoginFrame() {
        setTitle("Mini Social Media - Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 1, 10, 10));

        JLabel lbl1 = new JLabel("Username:");
        JLabel lbl2 = new JLabel("Password:");
        userField = new JTextField();
        passField = new JPasswordField();

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> register());

        add(lbl1); add(userField);
        add(lbl2); add(passField);
        add(loginBtn); add(registerBtn);
    }

    private void login() {
        String user = userField.getText();
        String pass = new String(passField.getPassword());
        if (FileHandler.validateUser(user, pass)) {
            JOptionPane.showMessageDialog(this, "Login Successful!");
            new HomeFrame(user).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Credentials!");
        }
    }

    private void register() {
        String user = userField.getText();
        String pass = new String(passField.getPassword());
        if (!user.isEmpty() && !pass.isEmpty()) {
            FileHandler.saveUser(user, pass);
            JOptionPane.showMessageDialog(this, "Registered Successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Enter all fields!");
        }
    }


    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
