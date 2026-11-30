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

    private static final Color MAROON      = new Color(0x6A, 0x29, 0x31);
    private static final Color MAROON_TUA  = new Color(0x53, 0x1B, 0x24);
    private static final Color KREM        = new Color(0xF3, 0xEC, 0xE2);
    private static final Color KREM_TOMBOL = new Color(0xE7, 0xD8, 0xC3);
    private static final Color KARTU       = new Color(0xFC, 0xFA, 0xF7);
    private static final Color GARIS       = new Color(0xC6, 0xB7, 0xA2);

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginButton = new JButton("MASUK");
    private final AuthService authService = new AuthService();

    public LoginForm() {
        setTitle(NAMA_APLIKASI + " | Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 500);
        setResizable(false);
        setLocationRelativeTo(null);
        buildUI();
        getRootPane().setDefaultButton(loginButton);
    }

    private void buildUI() {
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(KREM);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(KARTU);
        card.setBorder(BorderFactory.createLineBorder(MAROON, 1));
        card.setPreferredSize(new Dimension(390, 420));

        card.add(buatHeader(), BorderLayout.NORTH);
        card.add(buatForm(), BorderLayout.CENTER);

        background.add(card);
        setContentPane(background);
        loginButton.addActionListener(e -> prosesLogin());
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(MAROON);
        header.setBorder(new EmptyBorder(22, 20, 20, 20));

        JLabel logo = new JLabel(NAMA_APLIKASI);
        logo.setFont(new Font("Arial", Font.BOLD, UKURAN_FONT_JUDUL));
        logo.setForeground(KREM);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(SUBJUDUL_APLIKASI);
        subtitle.setFont(new Font("Arial", Font.PLAIN, UKURAN_FONT_NORMAL));
        subtitle.setForeground(KREM_TOMBOL);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    private JPanel buatForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(KARTU);
        form.setBorder(new EmptyBorder(24, 38, 20, 38));

        form.add(buatBarisLabel("USERNAME"));
        form.add(Box.createVerticalStrut(6));
        styleField(usernameField);
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));

        form.add(buatBarisLabel("PASSWORD"));
        form.add(Box.createVerticalStrut(6));
        styleField(passwordField);
        form.add(passwordField);
        form.add(Box.createVerticalStrut(24));

        styleTombol();
        form.add(loginButton);
        form.add(Box.createVerticalStrut(14));

        JLabel demo = new JLabel("Akun demo: admin / admin123", SwingConstants.CENTER);
        demo.setFont(new Font("Arial", Font.PLAIN, UKURAN_FONT_KECIL));
        demo.setForeground(Color.GRAY);
        demo.setAlignmentX(Component.CENTER_ALIGNMENT);
        demo.setMaximumSize(new Dimension(Integer.MAX_VALUE, demo.getPreferredSize().height));
        form.add(demo);
        return form;
    }

    /** Label dibungkus panel supaya rata kiri tanpa merusak alignment BoxLayout. */
    private JPanel buatBarisLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, UKURAN_FONT_KECIL));
        label.setForeground(MAROON);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(label, BorderLayout.WEST);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height + 2));
        return row;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, UKURAN_FONT_NORMAL));
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GARIS),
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
        loginButton.setBackground(MAROON);
        loginButton.setForeground(KREM);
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