package dashboard;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import masterdata.BarangForm;
import masterdata.GudangForm;
import masterdata.SupplierForm;
import transaksi.BarangKeluarForm;
import transaksi.BarangMasukForm;
import transaksi.LaporanForm;

public class MainMenu extends JFrame {

    private static final String CARD_DASHBOARD = "dashboard";
    private static final String CARD_BARANG    = "barang";
    private static final String CARD_SUPPLIER  = "supplier";
    private static final String CARD_GUDANG    = "gudang";
    private static final String CARD_MASUK     = "masuk";
    private static final String CARD_KELUAR    = "keluar";
    private static final String CARD_LAPORAN   = "laporan";

    private final String username;
    private final String role;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel lblStatusNav;

    private DashboardForm dashboardForm;
    private BarangForm barangForm;
    private SupplierForm supplierForm;
    private GudangForm gudangForm;
    private BarangMasukForm barangMasukForm;
    private BarangKeluarForm barangKeluarForm;
    private LaporanForm laporanForm;

    private final Map<String, JButton> sidebarButtons = new LinkedHashMap<>();
    private String activeCard = CARD_DASHBOARD;

    public MainMenu() {
        this("Admin", "Admin");
    }

    public MainMenu(String username, String role) {
        this.username = username;
        this.role = role;
        initFrame();
        initMenuBar();
        initLayout();
        tampilkanPanel(CARD_DASHBOARD);
    }

    private void initFrame() {
        setTitle("SIMVEN - Sistem Manajemen Gudang");
        setSize(1080, 660);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ImageIcon logo = UIStyle.loadLogo(64);
        if (logo != null) {
            setIconImage(logo.getImage());
        }
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuFile = new JMenu("File");
        JMenuItem itemDashboard = new JMenuItem("Dashboard");
        JMenuItem itemRefresh = new JMenuItem("Refresh Dashboard");
        JMenuItem itemLogout = new JMenuItem("Logout");
        JMenuItem itemKeluar = new JMenuItem("Keluar");

        UIStyle.setInspectable(itemDashboard, "menu_dashboard", "Tampilkan halaman Dashboard");
        UIStyle.setInspectable(itemRefresh, "menu_refresh_dashboard", "Muat ulang data Dashboard");
        UIStyle.setInspectable(itemLogout, "menu_logout", "Logout dari akun saat ini");
        UIStyle.setInspectable(itemKeluar, "menu_keluar", "Tutup aplikasi SIMVEN");

        itemDashboard.addActionListener(e -> tampilkanPanel(CARD_DASHBOARD));
        itemRefresh.addActionListener(e -> {
            tampilkanPanel(CARD_DASHBOARD);
            dashboardForm.muatData(true);
        });
        itemLogout.addActionListener(e -> prosesLogout());
        itemKeluar.addActionListener(e -> prosesKeluar());

        menuFile.add(itemDashboard);
        menuFile.add(itemRefresh);
        menuFile.addSeparator();
        menuFile.add(itemLogout);
        menuFile.add(itemKeluar);
        menuBar.add(menuFile);

        // Role Petugas tidak mendapat akses menu Data Master
        if (isAdmin()) {
            JMenu menuMaster = new JMenu("Data Master");
            JMenuItem itemBarang = new JMenuItem("Data Barang");
            JMenuItem itemSupplier = new JMenuItem("Data Supplier");
            JMenuItem itemGudang = new JMenuItem("Data Gudang");

            UIStyle.setInspectable(itemBarang, "menu_barang", "Kelola data barang");
            UIStyle.setInspectable(itemSupplier, "menu_supplier", "Kelola data supplier");
            UIStyle.setInspectable(itemGudang, "menu_gudang", "Kelola data gudang");

            itemBarang.addActionListener(e -> tampilkanPanel(CARD_BARANG));
            itemSupplier.addActionListener(e -> tampilkanPanel(CARD_SUPPLIER));
            itemGudang.addActionListener(e -> tampilkanPanel(CARD_GUDANG));

            menuMaster.add(itemBarang);
            menuMaster.add(itemSupplier);
            menuMaster.add(itemGudang);
            menuBar.add(menuMaster);
        }

        JMenu menuTransaksi = new JMenu("Transaksi");
        JMenuItem itemMasuk = new JMenuItem("Barang Masuk");
        JMenuItem itemKeluarApp = new JMenuItem("Barang Keluar");
        JMenuItem itemLaporan = new JMenuItem("Laporan");

        UIStyle.setInspectable(itemMasuk, "menu_barang_masuk", "Catat transaksi barang masuk");
        UIStyle.setInspectable(itemKeluarApp, "menu_barang_keluar", "Catat transaksi barang keluar");
        UIStyle.setInspectable(itemLaporan, "menu_laporan", "Lihat dan ekspor laporan");

        itemMasuk.addActionListener(e -> tampilkanPanel(CARD_MASUK));
        itemKeluarApp.addActionListener(e -> tampilkanPanel(CARD_KELUAR));
        itemLaporan.addActionListener(e -> tampilkanPanel(CARD_LAPORAN));

        menuTransaksi.add(itemMasuk);
        menuTransaksi.add(itemKeluarApp);
        menuTransaksi.addSeparator();
        menuTransaksi.add(itemLaporan);
        menuBar.add(menuTransaksi);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem itemTentang = new JMenuItem("Tentang Aplikasi");
        UIStyle.setInspectable(itemTentang, "menu_tentang", "Informasi tentang aplikasi SIMVEN");
        itemTentang.addActionListener(e -> UIStyle.showInfo(
            this,
            "SIMVEN - Sistem Manajemen Gudang\nPBOL Kelompok 8"
        ));
        menuBantuan.add(itemTentang);
        menuBar.add(menuBantuan);

        setJMenuBar(menuBar);
    }

    private void initLayout() {
        setLayout(new BorderLayout());

        JPanel sidebar = buatSidebar();
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIStyle.BG_MAIN);

        dashboardForm = new DashboardForm();
        contentPanel.add(dashboardForm, CARD_DASHBOARD);

        barangForm = new BarangForm();
        supplierForm = new SupplierForm();
        gudangForm = new GudangForm();
        contentPanel.add(barangForm, CARD_BARANG);
        contentPanel.add(supplierForm, CARD_SUPPLIER);
        contentPanel.add(gudangForm, CARD_GUDANG);

        barangMasukForm = new BarangMasukForm();
        barangKeluarForm = new BarangKeluarForm();
        laporanForm = new LaporanForm();
        contentPanel.add(barangMasukForm, CARD_MASUK);
        contentPanel.add(barangKeluarForm, CARD_KELUAR);
        contentPanel.add(laporanForm, CARD_LAPORAN);

        lblStatusNav = new JLabel("Siap • Halaman aktif: Dashboard");
        lblStatusNav.setFont(UIStyle.FONT_SMALL);
        lblStatusNav.setForeground(UIStyle.TEXT_MUTED);
        lblStatusNav.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_WARM),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(UIStyle.BG_MAIN);
        rightContainer.add(contentPanel, BorderLayout.CENTER);
        rightContainer.add(lblStatusNav, BorderLayout.SOUTH);

        add(rightContainer, BorderLayout.CENTER);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBackground(UIStyle.PRIMARY_DARK);

        // Brand atas
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.PRIMARY));

        ImageIcon logo = UIStyle.loadLogo(40);
        if (logo != null) {
            JLabel lblLogo = new JLabel(logo);
            lblLogo.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_WARM, 1));
            brandPanel.add(lblLogo);
        }

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel lblApp = new JLabel("SIMVEN");
        lblApp.setFont(UIStyle.FONT_TITLE);
        lblApp.setForeground(UIStyle.BG_MAIN);

        JLabel lblSub = new JLabel("Sistem Gudang");
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.SURFACE_ALT);

        brandText.add(lblApp);
        brandText.add(lblSub);
        brandPanel.add(brandText);

        // Daftar tombol navigasi
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setOpaque(false);
        navPanel.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));

        tambahTombolNav(navPanel, "Dashboard", CARD_DASHBOARD);

        if (isAdmin()) {
            tambahLabelBagian(navPanel, "DATA MASTER");
            tambahTombolNav(navPanel, "Data Barang", CARD_BARANG);
            tambahTombolNav(navPanel, "Data Supplier", CARD_SUPPLIER);
            tambahTombolNav(navPanel, "Data Gudang", CARD_GUDANG);
        }

        tambahLabelBagian(navPanel, "TRANSAKSI");
        tambahTombolNav(navPanel, "Barang Masuk", CARD_MASUK);
        tambahTombolNav(navPanel, "Barang Keluar", CARD_KELUAR);
        tambahTombolNav(navPanel, "Laporan", CARD_LAPORAN);

        // Bagian bawah: info user & logout
        JPanel footerPanel = new JPanel(new BorderLayout(0, 10));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.PRIMARY),
            BorderFactory.createEmptyBorder(12, 16, 14, 16)
        ));

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        userBox.setOpaque(false);
        ImageIcon userIcon = UIStyle.loadIcon("icon_user.png", 20, 20);
        if (userIcon != null) {
            userBox.add(new JLabel(userIcon));
        }

        JLabel lblUser = new JLabel(username + " (" + role + ")");
        lblUser.setFont(UIStyle.FONT_SMALL);
        lblUser.setForeground(UIStyle.SURFACE_ALT);
        userBox.add(lblUser);

        JButton btnLogout = new JButton("Logout");
        UIStyle.styleDangerButton(btnLogout);
        UIStyle.setInspectable(btnLogout, "btn_logout", "Keluar dari akun " + username);
        btnLogout.addActionListener(e -> prosesLogout());

        footerPanel.add(userBox, BorderLayout.NORTH);
        footerPanel.add(btnLogout, BorderLayout.SOUTH);

        sidebar.add(brandPanel, BorderLayout.NORTH);
        sidebar.add(navPanel, BorderLayout.CENTER);
        sidebar.add(footerPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private void tambahLabelBagian(JPanel parent, String teks) {
        parent.add(Box.createVerticalStrut(12));
        JLabel lbl = new JLabel(teks);
        lbl.setFont(UIStyle.FONT_SMALL);
        lbl.setForeground(UIStyle.BORDER_WARM);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 18, 4, 14));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
    }

    private void tambahTombolNav(JPanel parent, String teks, String cardKey) {
        JButton btn = new JButton(teks);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        UIStyle.styleSidebarButton(btn, cardKey.equals(activeCard));
        UIStyle.setInspectable(btn, "btn_nav_" + cardKey, "Buka halaman " + teks);

        btn.addActionListener(e -> tampilkanPanel(cardKey));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!cardKey.equals(activeCard)) {
                    btn.setBackground(UIStyle.PRIMARY);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!cardKey.equals(activeCard)) {
                    btn.setBackground(UIStyle.PRIMARY_DARK);
                }
            }
        });

        sidebarButtons.put(cardKey, btn);
        parent.add(btn);
    }

    public void tampilkanPanel(String cardKey) {
        activeCard = cardKey;

        if (CARD_DASHBOARD.equals(cardKey)) {
            dashboardForm.muatData(false);
        } else if (CARD_BARANG.equals(cardKey)) {
            barangForm.muatData();
        } else if (CARD_SUPPLIER.equals(cardKey)) {
            supplierForm.muatData();
        } else if (CARD_GUDANG.equals(cardKey)) {
            gudangForm.muatData();
        } else if (CARD_MASUK.equals(cardKey)) {
            barangMasukForm.muatData();
        } else if (CARD_KELUAR.equals(cardKey)) {
            barangKeluarForm.muatData();
        } else if (CARD_LAPORAN.equals(cardKey)) {
            laporanForm.muatData();
        }

        cardLayout.show(contentPanel, cardKey);

        for (Map.Entry<String, JButton> entry : sidebarButtons.entrySet()) {
            boolean aktif = entry.getKey().equals(cardKey);
            UIStyle.styleSidebarButton(entry.getValue(), aktif);
        }

        if (lblStatusNav != null) {
            String namaMenu = switch (cardKey) {
                case CARD_DASHBOARD -> "Dashboard";
                case CARD_BARANG -> "Data Barang";
                case CARD_SUPPLIER -> "Data Supplier";
                case CARD_GUDANG -> "Data Gudang";
                case CARD_MASUK -> "Barang Masuk";
                case CARD_KELUAR -> "Barang Keluar";
                case CARD_LAPORAN -> "Laporan";
                default -> cardKey;
            };
            lblStatusNav.setText("Halaman aktif: " + namaMenu + " • Login sebagai " + username + " (" + role + ")");
        }
    }

    private boolean isAdmin() {
        return "Admin".equalsIgnoreCase(role);
    }

    private void prosesLogout() {
        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin logout dari akun " + username + "?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION
        );
        if (pilihan == JOptionPane.YES_OPTION) {
            dispose();
            // Hubungkan ke LoginForm milik Aliyah:
            // new user.LoginForm().setVisible(true);
        }
    }

    private void prosesKeluar() {
        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Tutup aplikasi SIMVEN?",
            "Konfirmasi Keluar",
            JOptionPane.YES_NO_OPTION
        );
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainMenu menu = new MainMenu("Vascha", "Admin");
            menu.setVisible(true);
        });
    }
}

class UIStyle {

    public static final Color PRIMARY_DARK = new Color(0x53, 0x1B, 0x24);
    public static final Color PRIMARY      = new Color(0x6A, 0x29, 0x31);
    public static final Color BORDER_WARM  = new Color(0xC6, 0xB7, 0xA2);
    public static final Color SURFACE_ALT  = new Color(0xE7, 0xD8, 0xC3);
    public static final Color BG_MAIN      = new Color(0xF3, 0xEC, 0xE2);

    public static final Color CARD_BG      = new Color(0xFC, 0xFA, 0xF7);
    public static final Color TEXT_DARK    = new Color(0x2B, 0x16, 0x19);
    public static final Color TEXT_MUTED   = new Color(0x6E, 0x5B, 0x5D);
    public static final Color DANGER       = new Color(0x9E, 0x2A, 0x2B);

    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_CARD_VALUE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD       = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 12);

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    public static void setInspectable(JComponent comp, String name, String deskripsi) {
        comp.setName(name);
        comp.setToolTipText(deskripsi);
        comp.getAccessibleContext().setAccessibleName(name);
        comp.getAccessibleContext().setAccessibleDescription(deskripsi);
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.setFont(FONT_BOLD);
        btn.setBackground(PRIMARY_DARK);
        btn.setForeground(BG_MAIN);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleSecondaryButton(JButton btn) {
        btn.setFont(FONT_BOLD);
        btn.setBackground(SURFACE_ALT);
        btn.setForeground(TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_WARM, 1),
            BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleSidebarButton(JButton btn, boolean aktif) {
        btn.setFont(FONT_BODY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBackground(aktif ? PRIMARY : PRIMARY_DARK);
        btn.setForeground(BG_MAIN);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleDangerButton(JButton btn) {
        btn.setFont(FONT_BOLD);
        btn.setBackground(DANGER);
        btn.setForeground(BG_MAIN);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static ImageIcon loadLogo(int size) {
        String[] names = {"logo.png", "logo.jpg", "logo.jpeg"};
        for (String name : names) {
            ImageIcon icon = loadIcon(name, size, size);
            if (icon != null) {
                return icon;
            }
        }
        return null;
    }

    public static ImageIcon loadIcon(String fileName, int width, int height) {
        String[] paths = {
            "assets/" + fileName,
            "../assets/" + fileName
        };
        for (String path : paths) {
            File file = new File(path);
            if (file.exists()) {
                ImageIcon raw = new ImageIcon(file.getAbsolutePath());
                Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        }
        return null;
    }

    public static String formatAngka(int angka) {
        return NumberFormat.getIntegerInstance(LOCALE_ID).format(angka);
    }

    public static String formatTanggalSekarang() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", LOCALE_ID);
        return sdf.format(new Date());
    }

    public static void showError(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
}