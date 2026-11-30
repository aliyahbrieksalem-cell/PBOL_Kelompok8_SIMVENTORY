package masterdata;

import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class BarangForm extends JPanel {
    private static final Color PRIMARY_DARK = new Color(0x53, 0x1B, 0x24);
    private static final Color PRIMARY      = new Color(0x6A, 0x29, 0x31);
    private static final Color BORDER_WARM  = new Color(0xC6, 0xB7, 0xA2);
    private static final Color SURFACE_ALT  = new Color(0xE7, 0xD8, 0xC3);
    private static final Color BG_MAIN      = new Color(0xF3, 0xEC, 0xE2);
    private static final Color CARD_BG      = new Color(0xFC, 0xFA, 0xF7);
    private static final Color TEXT_DARK    = new Color(0x2B, 0x16, 0x19);
    private static final Color TEXT_MUTED   = new Color(0x6E, 0x5B, 0x5D);
    private static final Color DANGER       = new Color(0x9E, 0x2A, 0x2B);

    private static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD     = new Font("Segoe UI", Font.BOLD, 13);
    private static final NumberFormat FORMAT_RP = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private List<Barang> daftarBarangAktif = new ArrayList<>();
    private int selectedId = 0;

    private JTextField txtKode;
    private JTextField txtNama;
    private JComboBox<String> cmbKategori;
    private JSpinner spnStok;
    private JComboBox<String> cmbSatuan;
    private JSpinner spnHarga;
    private JTextField txtCari;
    private JTable tblBarang;
    private DefaultTableModel tableModel;

    public BarangForm() {
        initUI();
        muatData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblJudul = new JLabel("Data Barang");
        lblJudul.setFont(FONT_TITLE);
        lblJudul.setForeground(PRIMARY_DARK);

        JLabel lblSub = new JLabel("Kelola katalog barang, stok awal, satuan, dan harga satuan");
        lblSub.setFont(FONT_SUBTITLE);
        lblSub.setForeground(TEXT_MUTED);

        titleBox.add(lblJudul);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblSub);
        headerPanel.add(titleBox, BorderLayout.WEST);

        JPanel utama = new JPanel(new BorderLayout(16, 0));
        utama.setOpaque(false);
        utama.add(buatPanelForm(), BorderLayout.WEST);
        utama.add(buatPanelTabel(), BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(utama, BorderLayout.CENTER);
    }

    private JPanel buatPanelForm() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(320, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 1, 1, 1, PRIMARY_DARK),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 0, 3, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel lblFormTitle = new JLabel("Form Input Barang");
        lblFormTitle.setFont(FONT_BOLD);
        lblFormTitle.setForeground(PRIMARY_DARK);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        formFields.add(lblFormTitle, gbc);

        gbc.insets = new Insets(2, 0, 2, 0);
        txtKode = new JTextField();
        txtKode.setFont(FONT_BODY);
        txtKode.setPreferredSize(new Dimension(0, 28));

        txtNama = new JTextField();
        txtNama.setFont(FONT_BODY);
        txtNama.setPreferredSize(new Dimension(0, 28));

        cmbKategori = new JComboBox<>(new String[]{"Elektronik", "Aksesoris", "Penyimpanan", "Jaringan", "ATK", "Lainnya"});
        cmbKategori.setFont(FONT_BODY);

        spnStok = new JSpinner(new SpinnerNumberModel(0, 0, 1000000, 1));
        spnStok.setFont(FONT_BODY);

        cmbSatuan = new JComboBox<>(new String[]{"Unit", "Pcs", "Box", "Rim", "Roll"});
        cmbSatuan.setFont(FONT_BODY);

        spnHarga = new JSpinner(new SpinnerNumberModel(10000.0, 0.0, 1000000000.0, 5000.0));
        spnHarga.setFont(FONT_BODY);

        gbc.gridy = 1;  formFields.add(buatLabel("Kode Barang (cth: BRG011)"), gbc);
        gbc.gridy = 2;  formFields.add(txtKode, gbc);
        gbc.gridy = 3;  formFields.add(buatLabel("Nama Barang"), gbc);
        gbc.gridy = 4;  formFields.add(txtNama, gbc);
        gbc.gridy = 5;  formFields.add(buatLabel("Kategori"), gbc);
        gbc.gridy = 6;  formFields.add(cmbKategori, gbc);
        gbc.gridy = 7;  formFields.add(buatLabel("Stok"), gbc);
        gbc.gridy = 8;  formFields.add(spnStok, gbc);
        gbc.gridy = 9;  formFields.add(buatLabel("Satuan"), gbc);
        gbc.gridy = 10; formFields.add(cmbSatuan, gbc);
        gbc.gridy = 11; formFields.add(buatLabel("Harga Satuan (Rp)"), gbc);
        gbc.gridy = 12; formFields.add(spnHarga, gbc);

        JPanel panelTombol = new JPanel(new GridLayout(2, 2, 8, 8));
        panelTombol.setOpaque(false);
        JButton btnTambah = buatTombol("Tambah", PRIMARY_DARK, BG_MAIN);
        JButton btnUbah   = buatTombol("Ubah", PRIMARY, BG_MAIN);
        JButton btnHapus  = buatTombol("Hapus", DANGER, BG_MAIN);
        JButton btnReset  = buatTombol("Reset", SURFACE_ALT, TEXT_DARK);

        btnTambah.addActionListener(e -> simpanData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        gbc.gridy = 13;
        gbc.insets = new Insets(12, 0, 0, 0);
        formFields.add(panelTombol, gbc);

        card.add(formFields, BorderLayout.NORTH);
        return card;
    }

    private JPanel buatPanelTabel() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_WARM, 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);
        JLabel lblDaftar = new JLabel("Daftar Barang");
        lblDaftar.setFont(FONT_BOLD);
        lblDaftar.setForeground(TEXT_DARK);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBox.setOpaque(false);
        JLabel lblCari = new JLabel("Cari:");
        lblCari.setFont(FONT_BODY);
        lblCari.setForeground(TEXT_MUTED);
        txtCari = new JTextField(18);
        txtCari.setFont(FONT_BODY);
        txtCari.setPreferredSize(new Dimension(200, 28));
        txtCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                muatData(txtCari.getText());
            }
        });
        searchBox.add(lblCari);
        searchBox.add(txtCari);

        topBar.add(lblDaftar, BorderLayout.WEST);
        topBar.add(searchBox, BorderLayout.EAST);

        tableModel = new DefaultTableModel(new String[]{"ID", "Kode", "Nama Barang", "Kategori", "Stok", "Satuan", "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblBarang = new JTable(tableModel);
        tblBarang.setFont(FONT_BODY);
        tblBarang.setRowHeight(30);
        tblBarang.setShowGrid(true);
        tblBarang.setGridColor(SURFACE_ALT);
        tblBarang.setSelectionBackground(SURFACE_ALT);
        tblBarang.setSelectionForeground(TEXT_DARK);
        tblBarang.getTableHeader().setFont(FONT_BOLD);
        tblBarang.getTableHeader().setBackground(SURFACE_ALT);
        tblBarang.getTableHeader().setForeground(TEXT_DARK);
        tblBarang.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblBarang.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        tblBarang.getColumnModel().getColumn(6).setCellRenderer(rightRenderer);

        tblBarang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblBarang.getSelectedRow();
                if (row >= 0 && row < daftarBarangAktif.size()) {
                    Barang b = daftarBarangAktif.get(row);
                    selectedId = b.getIdBarang();
                    txtKode.setText(b.getKodeBarang());
                    txtNama.setText(b.getNamaBarang());
                    cmbKategori.setSelectedItem(b.getKategori());
                    spnStok.setValue(b.getStok());
                    cmbSatuan.setSelectedItem(b.getSatuan());
                    spnHarga.setValue(b.getHarga());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblBarang);
        scrollPane.setBorder(BorderFactory.createLineBorder(SURFACE_ALT, 1));
        scrollPane.getViewport().setBackground(CARD_BG);

        card.add(topBar, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JLabel buatLabel(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    private JButton buatTombol(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void muatData() {
        muatData(txtCari == null ? "" : txtCari.getText());
    }

    private void muatData(String keyword) {
        try {
            tableModel.setRowCount(0);
            daftarBarangAktif = Barang.search(keyword);
            for (Barang b : daftarBarangAktif) {
                tableModel.addRow(new Object[]{
                        b.getIdBarang(), b.getKodeBarang(), b.getNamaBarang(),
                        b.getKategori(), b.getStok(), b.getSatuan(), FORMAT_RP.format(b.getHarga())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Barang ambilInput() {
        return new Barang(
                selectedId,
                txtKode.getText(),
                txtNama.getText(),
                cmbKategori.getSelectedItem().toString(),
                (Integer) spnStok.getValue(),
                cmbSatuan.getSelectedItem().toString(),
                ((Number) spnHarga.getValue()).doubleValue()
        );
    }

    private void simpanData() {
        try {
            Barang.insert(ambilInput());
            JOptionPane.showMessageDialog(this, "Data barang berhasil ditambahkan.");
            resetForm();
            muatData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahData() {
        try {
            Barang.update(ambilInput());
            JOptionPane.showMessageDialog(this, "Data barang berhasil diperbarui.");
            resetForm();
            muatData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih data barang terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus data barang ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            try {
                Barang.delete(selectedId);
                JOptionPane.showMessageDialog(this, "Data barang berhasil dihapus.");
                resetForm();
                muatData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = 0;
        txtKode.setText("");
        txtNama.setText("");
        cmbKategori.setSelectedIndex(0);
        spnStok.setValue(0);
        cmbSatuan.setSelectedIndex(0);
        spnHarga.setValue(10000.0);
        tblBarang.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SIMVEN - Data Barang");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1020, 600);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new BarangForm());
            frame.setVisible(true);
        });
    }
}