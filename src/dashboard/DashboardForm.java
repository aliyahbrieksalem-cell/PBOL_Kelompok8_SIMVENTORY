package dashboard;

import database.DBConnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class DashboardForm extends JPanel {

    private final DashboardDAO dao;

    private JLabel lblTotalStok;
    private JLabel lblInfoStok;
    private JLabel lblMasukHariIni;
    private JLabel lblInfoMasuk;
    private JLabel lblKeluarHariIni;
    private JLabel lblInfoKeluar;
    private JLabel lblStatusDb;

    private JTable tblAktivitas;
    private DefaultTableModel tableModel;

    public DashboardForm() {
        this(new DashboardDAO());
    }

    public DashboardForm(DashboardDAO dao) {
        this.dao = dao;
        initUI();
        muatData(false);
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Header atas
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblJudul = new JLabel("Dashboard");
        lblJudul.setFont(UIStyle.FONT_TITLE);
        lblJudul.setForeground(UIStyle.PRIMARY_DARK);

        JLabel lblTanggal = new JLabel("Ringkasan gudang per " + UIStyle.formatTanggalSekarang());
        lblTanggal.setFont(UIStyle.FONT_SUBTITLE);
        lblTanggal.setForeground(UIStyle.TEXT_MUTED);

        titleBox.add(lblJudul);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblTanggal);

        JButton btnRefresh = new JButton("Refresh");
        UIStyle.styleSecondaryButton(btnRefresh);
        btnRefresh.addActionListener(e -> muatData(true));

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(btnRefresh);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        // Panel tengah: 3 kartu ringkasan + tabel aktivitas
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setOpaque(false);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        cardsPanel.setOpaque(false);

        lblTotalStok = new JLabel("0");
        lblInfoStok = new JLabel("0 jenis barang | 0 stok menipis");
        cardsPanel.add(buatKartu(
            "Total Stok Barang",
            lblTotalStok,
            lblInfoStok,
            "icon_stok.png",
            UIStyle.PRIMARY_DARK
        ));

        lblMasukHariIni = new JLabel("0");
        lblInfoMasuk = new JLabel("0 transaksi hari ini");
        cardsPanel.add(buatKartu(
            "Barang Masuk Hari Ini",
            lblMasukHariIni,
            lblInfoMasuk,
            "icon_masuk.png",
            UIStyle.PRIMARY
        ));

        lblKeluarHariIni = new JLabel("0");
        lblInfoKeluar = new JLabel("0 transaksi hari ini");
        cardsPanel.add(buatKartu(
            "Barang Keluar Hari Ini",
            lblKeluarHariIni,
            lblInfoKeluar,
            "icon_keluar.png",
            UIStyle.PRIMARY_DARK
        ));

        // Panel tabel aktivitas terbaru
        JPanel tableWrapper = new JPanel(new BorderLayout(0, 10));
        tableWrapper.setBackground(UIStyle.CARD_BG);
        tableWrapper.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIStyle.BORDER_WARM, 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel lblTabelJudul = new JLabel("Aktivitas Transaksi Terbaru");
        lblTabelJudul.setFont(UIStyle.FONT_BOLD);
        lblTabelJudul.setForeground(UIStyle.TEXT_DARK);

        lblStatusDb = new JLabel("");
        lblStatusDb.setFont(UIStyle.FONT_SMALL);
        lblStatusDb.setForeground(UIStyle.TEXT_MUTED);

        tableHeader.add(lblTabelJudul, BorderLayout.WEST);
        tableHeader.add(lblStatusDb, BorderLayout.EAST);

        String[] kolom = {"Tanggal", "Jenis", "Nama Barang", "Jumlah"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblAktivitas = new JTable(tableModel);
        tblAktivitas.setFont(UIStyle.FONT_BODY);
        tblAktivitas.setRowHeight(30);
        tblAktivitas.setShowGrid(true);
        tblAktivitas.setGridColor(UIStyle.SURFACE_ALT);
        tblAktivitas.setSelectionBackground(UIStyle.SURFACE_ALT);
        tblAktivitas.setSelectionForeground(UIStyle.TEXT_DARK);
        tblAktivitas.getTableHeader().setFont(UIStyle.FONT_BOLD);
        tblAktivitas.getTableHeader().setBackground(UIStyle.SURFACE_ALT);
        tblAktivitas.getTableHeader().setForeground(UIStyle.TEXT_DARK);
        tblAktivitas.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblAktivitas.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        // Popup menu klik kanan untuk refresh tabel
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem itemRefresh = new JMenuItem("Refresh Data");
        itemRefresh.addActionListener(e -> muatData(true));
        popupMenu.add(itemRefresh);

        tblAktivitas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                cekPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                cekPopup(e);
            }

            private void cekPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblAktivitas);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.SURFACE_ALT, 1));
        scrollPane.getViewport().setBackground(UIStyle.CARD_BG);

        tableWrapper.add(tableHeader, BorderLayout.NORTH);
        tableWrapper.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(cardsPanel, BorderLayout.NORTH);
        centerPanel.add(tableWrapper, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buatKartu(String judul, JLabel lblNilai, JLabel lblInfo, String iconName, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UIStyle.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 1, 1, 1, accentColor),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        card.setPreferredSize(new Dimension(200, 118));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(UIStyle.FONT_BODY);
        lblJudul.setForeground(UIStyle.TEXT_MUTED);
        topRow.add(lblJudul, BorderLayout.WEST);

        ImageIcon icon = UIStyle.loadIcon(iconName, 22, 22);
        if (icon != null) {
            JLabel lblIcon = new JLabel(icon);
            topRow.add(lblIcon, BorderLayout.EAST);
        }

        lblNilai.setFont(UIStyle.FONT_CARD_VALUE);
        lblNilai.setForeground(UIStyle.PRIMARY_DARK);

        lblInfo.setFont(UIStyle.FONT_SMALL);
        lblInfo.setForeground(UIStyle.TEXT_MUTED);

        card.add(topRow, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        card.add(lblInfo, BorderLayout.SOUTH);

        return card;
    }

    public void muatData(boolean tampilkanError) {
        try {
            int totalStok = dao.getTotalStok();
            int jenisBarang = dao.getTotalJenisBarang();
            int stokMenipis = dao.getJumlahStokMenipis();

            int masukHariIni = dao.getTotalMasukHariIni();
            int trxMasuk = dao.getJumlahTransaksiMasukHariIni();

            int keluarHariIni = dao.getTotalKeluarHariIni();
            int trxKeluar = dao.getJumlahTransaksiKeluarHariIni();

            lblTotalStok.setText(UIStyle.formatAngka(totalStok) + " unit");
            lblInfoStok.setText(jenisBarang + " jenis barang | " + stokMenipis + " stok menipis");

            lblMasukHariIni.setText(UIStyle.formatAngka(masukHariIni) + " unit");
            lblInfoMasuk.setText(trxMasuk + " transaksi hari ini");

            lblKeluarHariIni.setText(UIStyle.formatAngka(keluarHariIni) + " unit");
            lblInfoKeluar.setText(trxKeluar + " transaksi hari ini");

            tableModel.setRowCount(0);
            List<String[]> aktivitas = dao.getAktivitasTerbaru();
            for (String[] row : aktivitas) {
                tableModel.addRow(row);
            }

            lblStatusDb.setText("Terhubung");
        } catch (SQLException ex) {
            lblStatusDb.setText("Database belum terhubung");
            if (tampilkanError) {
                UIStyle.showError(this, "Gagal memuat data dashboard:\n" + ex.getMessage());
            }
        }
    }
}

// Catatan: sesuaikan nama tabel/kolom di query jika berbeda dengan schema.sql Ainuha
class DashboardDAO {

    public static final int BATAS_STOK_MENIPIS = 5;

    public int getTotalStok() throws SQLException {
        return queryScalarInt("SELECT COALESCE(SUM(stok), 0) FROM barang");
    }

    public int getTotalJenisBarang() throws SQLException {
        return queryScalarInt("SELECT COUNT(*) FROM barang");
    }

    public int getJumlahStokMenipis() throws SQLException {
        String sql = "SELECT COUNT(*) FROM barang WHERE stok <= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, BATAS_STOK_MENIPIS);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int getTotalMasukHariIni() throws SQLException {
        return queryScalarInt("SELECT COALESCE(SUM(jumlah), 0) FROM barang_masuk WHERE DATE(tanggal) = CURDATE()");
    }

    public int getJumlahTransaksiMasukHariIni() throws SQLException {
        return queryScalarInt("SELECT COUNT(*) FROM barang_masuk WHERE DATE(tanggal) = CURDATE()");
    }

    public int getTotalKeluarHariIni() throws SQLException {
        return queryScalarInt("SELECT COALESCE(SUM(jumlah), 0) FROM barang_keluar WHERE DATE(tanggal) = CURDATE()");
    }

    public int getJumlahTransaksiKeluarHariIni() throws SQLException {
        return queryScalarInt("SELECT COUNT(*) FROM barang_keluar WHERE DATE(tanggal) = CURDATE()");
    }

    public List<String[]> getAktivitasTerbaru() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql =
            "SELECT DATE_FORMAT(bm.tanggal, '%d %b %Y') AS tgl, 'Barang Masuk' AS jenis, " +
            "b.nama_barang, bm.jumlah " +
            "FROM barang_masuk bm JOIN barang b ON bm.id_barang = b.id_barang " +
            "UNION ALL " +
            "SELECT DATE_FORMAT(bk.tanggal, '%d %b %Y') AS tgl, 'Barang Keluar' AS jenis, " +
            "b.nama_barang, bk.jumlah " +
            "FROM barang_keluar bk JOIN barang b ON bk.id_barang = b.id_barang " +
            "ORDER BY tgl DESC LIMIT 10";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("tgl"),
                    rs.getString("jenis"),
                    rs.getString("nama_barang"),
                    String.valueOf(rs.getInt("jumlah"))
                });
            }
        }
        return list;
    }

    private int queryScalarInt(String sql) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}