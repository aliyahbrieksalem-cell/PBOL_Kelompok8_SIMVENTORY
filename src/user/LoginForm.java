package user;

import dashboard.MainMenu;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Tampilan login INVENTRA. Validasi dan autentikasi diproses oleh AuthService. */
public class LoginForm extends JFrame {
    private static final int UKURAN_FONT_KECIL = 12;
    private static final int UKURAN_FONT_NORMAL = 14;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginButton = new JButton("MASUK");
    private final AuthService authService = new AuthService();
    private final Color navy = new Color(25, 52, 85);
    private final Color gold = new Color(244, 180, 0);

    public LoginForm() {
        setTitle("INVENTRA | Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 430);
        setResizable(false);
        setLocationRelativeTo(null);
        buildUI();
        getRootPane().setDefaultButton(loginButton);
    }

    private void buildUI() {
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(239, 243, 249));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(30, 38, 28, 38));
        card.setPreferredSize(new Dimension(370, 350));

        JLabel logo = new JLabel("INVENTRA", SwingConstants.CENTER);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setFont(new Font("Arial", Font.BOLD, 29));
        logo.setForeground(navy);

        JLabel subtitle = new JLabel("Inventory Management System");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(105, 115, 130));

        card.add(logo);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(27));
        addLabel(card, "USERNAME");
        styleField(usernameField);
        card.add(usernameField);
        card.add(Box.createVerticalStrut(15));
        addLabel(card, "PASSWORD");
        styleField(passwordField);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(23));

        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.setBackground(gold);
        loginButton.setForeground(navy);
        loginButton.setFont(new Font("Arial", Font.BOLD, UKURAN_FONT_NORMAL));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(13));

        JLabel demo = new JLabel("Akun demo: admin / admin123", SwingConstants.CENTER);
        demo.setAlignmentX(Component.CENTER_ALIGNMENT);
        demo.setFont(new Font("Arial", Font.PLAIN, UKURAN_FONT_KECIL));
        demo.setForeground(Color.GRAY);
        card.add(demo);

        background.add(card);
        setContentPane(background);
        loginButton.addActionListener(e -> prosesLogin());
    }

    private void addLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, UKURAN_FONT_KECIL));
        label.setForeground(navy);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
    }

    private void styleField(JTextField field) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 37));
        field.setFont(new Font("Arial", Font.PLAIN, UKURAN_FONT_NORMAL));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 218, 230)),
            new EmptyBorder(7, 10, 7, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void prosesLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        loginButton.setEnabled(false);
        loginButton.setText("MEMERIKSA...");
        try {
            User user = authService.login(username, password);
            JOptionPane.showMessageDialog(this,
                "Selamat datang, " + user.getNama() + "!",
                "Login berhasil", JOptionPane.INFORMATION_MESSAGE);
            new MainMenu(user).setVisible(true);
            dispose();
        } catch (AuthException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Login gagal", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocus();
        } finally {
            loginButton.setEnabled(true);
            loginButton.setText("MASUK");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}