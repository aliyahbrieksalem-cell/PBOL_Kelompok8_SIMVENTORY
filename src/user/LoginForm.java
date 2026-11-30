package user;

import dashboard.MainMenu;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Tampilan login SIMVENTORY. Validasi dan autentikasi diproses oleh AuthService. */
public class LoginForm extends JFrame {
    private static final String NAMA_APLIKASI = "SIMVENTORY";
    private static final String SUBJUDUL_APLIKASI = "Sistem Manajemen Inventaris";
    private static final int UKURAN_FONT_KECIL = 12;
    private static final int UKURAN_FONT_NORMAL = 14;
    private static final int UKURAN_FONT_JUDUL = 30;
    private static final int TINGGI_FIELD = 38;
    private static final int TINGGI_TOMBOL = 42;

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginButton = new JButton("MASUK");
    private final AuthService authService = new AuthService();
    private final Color navy = new Color(25, 52, 85);
    private final Color gold = new Color(244, 180, 0);

    public LoginForm() {
        setTitle(NAMA_APLIKASI + " | Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 460);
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
        card.setPreferredSize(new Dimension(390, 380));

        JLabel logo = new JLabel(NAMA_APLIKASI, SwingConstants.CENTER);
        logo.setFont(new Font("Arial", Font.BOLD, UKURAN_FONT_JUDUL));
        logo.setForeground(navy);
        tengahkan(logo);

        JLabel subtitle = new JLabel(SUBJUDUL_APLIKASI, SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(105, 115, 130));
        tengahkan(subtitle);

        card.add(logo);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(27));

        card.add(buatBarisLabel("USERNAME"));
        card.add(Box.createVerticalStrut(6));
        styleField(usernameField);
        card.add(usernameField);
        card.add(Box.createVerticalStrut(15));

        card.add(buatBarisLabel("PASSWORD"));
        card.add(Box.createVerticalStrut(6));
        styleField(passwordField);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(23));

        styleTombol();
        card.add(loginButton);
        card.add(Box.createVerticalStrut(13));

        JLabel demo = new JLabel("Akun demo: admin / admin123", SwingConstants.CENTER);
        demo.setFont(new Font("Arial", Font.PLAIN, UKURAN_FONT_KECIL));
        demo.setForeground(Color.GRAY);
        tengahkan(demo);
        card.add(demo);

        background.add(card);
        setContentPane(background);
        loginButton.addActionListener(e -> prosesLogin());
    }

    /** Semua komponen memakai alignment yang sama agar BoxLayout tidak menggeser. */
    private void tengahkan(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
    }

    /** Label dibungkus panel supaya tetap rata kiri tanpa merusak alignment card. */
    private JPanel buatBarisLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, UKURAN_FONT_KECIL));
        label.setForeground(navy);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(label, BorderLayout.WEST);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height + 2));
        return row;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, UKURAN_FONT_NORMAL));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 218, 230)),
            new EmptyBorder(7, 10, 7, 10)
        ));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setPreferredSize(new Dimension(100, TINGGI_FIELD));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, TINGGI_FIELD));
    }

    private void styleTombol() {
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setPreferredSize(new Dimension(100, TINGGI_TOMBOL));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, TINGGI_TOMBOL));
        loginButton.setBackground(gold);
        loginButton.setForeground(navy);
        loginButton.setFont(new Font("Arial", Font.BOLD, UKURAN_FONT_NORMAL));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setOpaque(true);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
            new MainMenu(user.getUsername(), user.getRole()).setVisible(true);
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