package transaksi;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// Panel GUI untuk transaksi barang keluar beserta cek stok dan riwayatnya
public class BarangKeluarForm extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final String HINT_DETAIL = "Klik baris pada tabel untuk melihat detail transaksi.";

    private int currentUserId = 1;

    private JComboBox<String> cmbBarang;
    private JLabel lblStokTersedia;
    private JComboBox<String> cmbGudang;
    private JTextField txtJumlah;
    private JTextArea txtKeterangan;

    private JButton btnSimpan;
    private JButton btnReset;
    private JButton btnRefresh;

    private JTable tblRiwayat;
    private DefaultTableModel tableModel;
    private JLabel lblStatusDb;
    private JLabel lblDetailBaris;

    private transient List<String[]> daftarBarang = new ArrayList<>();
    private transient List<String[]> daftarGudang = new ArrayList<>();
    private boolean sedangMemuatCombo;

    @SuppressWarnings("this-escape")
    public BarangKeluarForm() {
        super(new BorderLayout(0, 20));
        initUI();
        muatData();
    }

    public BarangKeluarForm(int currentUserId) {
        this();
        if (currentUserId > 0) {
            this.currentUserId = currentUserId;
        }
    }

    public void setCurrentUserId(int currentUserId) {
        if (currentUserId > 0) {
            this.currentUserId = currentUserId;
        }
    }

    private void initUI() {
        setBackground(TransaksiUIHelper.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(buatHeaderPanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);
        centerPanel.add(buatFormCard(), BorderLayout.NORTH);
        centerPanel.add(buatTabelCard(), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buatHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblJudul = new JLabel("Transaksi Barang Keluar");
        lblJudul.setFont(TransaksiUIHelper.FONT_TITLE);
        lblJudul.setForeground(TransaksiUIHelper.PRIMARY_DARK);

        JLabel lblSub = new JLabel("Catat pengeluaran stok barang dari gudang dengan validasi ketersediaan stok");
        lblSub.setFont(TransaksiUIHelper.FONT_SUBTITLE);
        lblSub.setForeground(TransaksiUIHelper.TEXT_MUTED);

        titleBox.add(lblJudul);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblSub);

        btnRefresh = new JButton("Refresh");
        TransaksiUIHelper.styleSecondaryButton(btnRefresh);
        btnRefresh.addActionListener(this);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(btnRefresh);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel buatFormCard() {
        JPanel formCard = TransaksiUIHelper.createCardPanel();

        JLabel lblFormJudul = new JLabel("Input Barang Keluar");
        lblFormJudul.setFont(TransaksiUIHelper.FONT_BOLD);
        lblFormJudul.setForeground(TransaksiUIHelper.TEXT_DARK);
        formCard.add(lblFormJudul, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);

        cmbBarang = new JComboBox<>();
        lblStokTersedia = new JLabel("-");
        lblStokTersedia.setFont(TransaksiUIHelper.FONT_BOLD);
        lblStokTersedia.setForeground(TransaksiUIHelper.TEXT_MUTED);
        cmbGudang = new JComboBox<>();
        txtJumlah = new JTextField();
        txtKeterangan = new JTextArea(3, 20);

        TransaksiUIHelper.styleInputField(cmbBarang);
        TransaksiUIHelper.styleInputField(cmbGudang);
        TransaksiUIHelper.styleInputField(txtJumlah);
        TransaksiUIHelper.styleInputField(txtKeterangan);

        cmbBarang.addActionListener(this);

        JScrollPane scrollKet = new JScrollPane(txtKeterangan);
        TransaksiUIHelper.styleScrollPane(scrollKet);
        scrollKet.setBorder(BorderFactory.createEmptyBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        tambahFieldBaris(fieldsPanel, gbc, 0, 0, "Pilih Barang", cmbBarang);
        tambahFieldBaris(fieldsPanel, gbc, 0, 1, "Stok Tersedia", lblStokTersedia);
        tambahFieldBaris(fieldsPanel, gbc, 0, 2, "Pilih Gudang", cmbGudang);

        tambahFieldBaris(fieldsPanel, gbc, 2, 0, "Jumlah Keluar", txtJumlah);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        gbc.gridheight = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        fieldsPanel.add(buatLabelForm("Tujuan / Keterangan"), gbc);

        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.gridheight = 2;
        gbc.weightx = 0.5;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        fieldsPanel.add(scrollKet, gbc);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);

        btnReset = new JButton("Reset Form");
        TransaksiUIHelper.styleSecondaryButton(btnReset);
        btnReset.addActionListener(this);

        btnSimpan = new JButton("Simpan Transaksi");
        TransaksiUIHelper.stylePrimaryButton(btnSimpan);
        btnSimpan.addActionListener(this);

        buttonBar.add(btnReset);
        buttonBar.add(btnSimpan);

        formCard.add(fieldsPanel, BorderLayout.CENTER);
        formCard.add(buttonBar, BorderLayout.SOUTH);
        return formCard;
    }

    private void tambahFieldBaris(JPanel parent, GridBagConstraints base, int colStart, int row,
                                  String labelText, JComponent field) {
        GridBagConstraints lblGbc = (GridBagConstraints) base.clone();
        lblGbc.gridx = colStart;
        lblGbc.gridy = row;
        lblGbc.weightx = 0.0;
        lblGbc.gridheight = 1;
        lblGbc.fill = GridBagConstraints.NONE;
        lblGbc.anchor = GridBagConstraints.WEST;
        parent.add(buatLabelForm(labelText), lblGbc);

        GridBagConstraints fldGbc = (GridBagConstraints) base.clone();
        fldGbc.gridx = colStart + 1;
        fldGbc.gridy = row;
        fldGbc.weightx = 0.5;
        fldGbc.gridheight = 1;
        fldGbc.fill = GridBagConstraints.HORIZONTAL;
        fldGbc.anchor = GridBagConstraints.WEST;
        field.setPreferredSize(new Dimension(220, 32));
        parent.add(field, fldGbc);
    }

    private JLabel buatLabelForm(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(TransaksiUIHelper.FONT_BOLD);
        lbl.setForeground(TransaksiUIHelper.TEXT_DARK);
        return lbl;
    }

    private JPanel buatTabelCard() {
        JPanel tableCard = TransaksiUIHelper.createCardPanel();

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel lblTabelJudul = new JLabel("Riwayat Barang Keluar");
        lblTabelJudul.setFont(TransaksiUIHelper.FONT_BOLD);
        lblTabelJudul.setForeground(TransaksiUIHelper.TEXT_DARK);

        lblStatusDb = new JLabel("");
        lblStatusDb.setFont(TransaksiUIHelper.FONT_SMALL);
        lblStatusDb.setForeground(TransaksiUIHelper.TEXT_MUTED);

        tableHeader.add(lblTabelJudul, BorderLayout.WEST);
        tableHeader.add(lblStatusDb, BorderLayout.EAST);

        String[] kolom = {"ID", "Tanggal", "Nama Barang", "Gudang", "Jumlah", "Petugas", "Keterangan"};
        tableModel = new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblRiwayat = new JTable(tableModel);
        TransaksiUIHelper.styleTable(tblRiwayat);
        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblRiwayat.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

        tblRiwayat.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblRiwayat.getColumnModel().getColumn(1).setPreferredWidth(130);
        tblRiwayat.getColumnModel().getColumn(4).setPreferredWidth(70);

        // Tampilkan ringkasan transaksi saat baris tabel diklik
        tblRiwayat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tampilkanDetailBaris();
            }
        });

        JScrollPane scrollTable = new JScrollPane(tblRiwayat);
        TransaksiUIHelper.styleScrollPane(scrollTable);

        lblDetailBaris = new JLabel(HINT_DETAIL);
        lblDetailBaris.setFont(TransaksiUIHelper.FONT_SMALL);
        lblDetailBaris.setForeground(TransaksiUIHelper.TEXT_MUTED);
        lblDetailBaris.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scrollTable, BorderLayout.CENTER);
        tableCard.add(lblDetailBaris, BorderLayout.SOUTH);
        return tableCard;
    }

    // Muat ulang daftar barang, gudang, label stok, dan tabel riwayat
    public void muatData() {
        muatData(true);
    }

    private void muatData(boolean tampilkanError) {
        try {
            daftarBarang = BarangMasuk.getDaftarBarang();
            daftarGudang = BarangMasuk.getDaftarGudang();

            isiCombo(cmbBarang, daftarBarang, "-- Pilih Barang --");
            isiCombo(cmbGudang, daftarGudang, "-- Pilih Gudang --");
            perbaruiLabelStok();

            tableModel.setRowCount(0);
            List<BarangKeluar> riwayat = BarangKeluar.getAll();
            for (BarangKeluar bk : riwayat) {
                String ket = (bk.getKeterangan() != null && !bk.getKeterangan().isBlank())
                        ? bk.getKeterangan()
                        : "-";
                tableModel.addRow(new Object[]{
                    bk.getIdTransaksi(),
                    TransaksiUIHelper.formatTanggal(bk.getTanggal()),
                    bk.getNamaBarang(),
                    bk.getNamaGudang(),
                    TransaksiUIHelper.formatAngka(bk.getJumlah()),
                    bk.getNamaUser(),
                    ket
                });
            }

            lblStatusDb.setText("Terhubung (" + riwayat.size() + " transaksi)");
            lblDetailBaris.setText(HINT_DETAIL);
            lblDetailBaris.setForeground(TransaksiUIHelper.TEXT_MUTED);
        } catch (SQLException ex) {
            lblStatusDb.setText("Database belum terhubung");
            if (tampilkanError) {
                TransaksiUIHelper.showError(this, "Gagal memuat data barang keluar:\n" + ex.getMessage());
            }
        }
    }

    private void isiCombo(JComboBox<String> combo, List<String[]> items, String placeholder) {
        sedangMemuatCombo = true;
        try {
            combo.removeAllItems();
            combo.addItem(placeholder);
            for (String[] item : items) {
                combo.addItem(item[1]);
            }
        } finally {
            sedangMemuatCombo = false;
        }
    }

    private int ambilIdTerpilih(JComboBox<String> combo, List<String[]> items) {
        int idx = combo.getSelectedIndex();
        if (idx <= 0 || idx - 1 >= items.size()) {
            return -1;
        }
        return Integer.parseInt(items.get(idx - 1)[0]);
    }

    // Perbarui indikator stok otomatis saat barang dipilih atau di-reset
    private void perbaruiLabelStok() {
        int idBarang = ambilIdTerpilih(cmbBarang, daftarBarang);
        if (idBarang <= 0) {
            lblStokTersedia.setText("-");
            lblStokTersedia.setForeground(TransaksiUIHelper.TEXT_MUTED);
            return;
        }

        try {
            int stok = BarangKeluar.getStokBarang(idBarang);
            lblStokTersedia.setText(TransaksiUIHelper.formatAngka(stok) + " unit");
            if (stok <= 0) {
                lblStokTersedia.setForeground(TransaksiUIHelper.DANGER);
            } else if (stok <= 5) {
                lblStokTersedia.setForeground(TransaksiUIHelper.PRIMARY);
            } else {
                lblStokTersedia.setForeground(TransaksiUIHelper.PRIMARY_DARK);
            }
        } catch (SQLException ex) {
            lblStokTersedia.setText("Gagal cek stok");
            lblStokTersedia.setForeground(TransaksiUIHelper.DANGER);
            TransaksiUIHelper.showError(this, "Gagal mengecek stok barang:\n" + ex.getMessage());
        }
    }

    // Validasi input dan simpan transaksi sambil menangani stok tidak cukup
    private void prosesSimpan() {
        int idBarang = ambilIdTerpilih(cmbBarang, daftarBarang);
        if (idBarang <= 0) {
            TransaksiUIHelper.showError(this, "Silakan pilih barang terlebih dahulu.");
            cmbBarang.requestFocus();
            return;
        }

        int idGudang = ambilIdTerpilih(cmbGudang, daftarGudang);
        if (idGudang <= 0) {
            TransaksiUIHelper.showError(this, "Silakan pilih gudang terlebih dahulu.");
            cmbGudang.requestFocus();
            return;
        }

        String teksJumlah = txtJumlah.getText().trim();
        if (teksJumlah.isEmpty()) {
            TransaksiUIHelper.showError(this, "Jumlah keluar harus diisi.");
            txtJumlah.requestFocus();
            return;
        }

        int jumlah;
        try {
            jumlah = Integer.parseInt(teksJumlah);
        } catch (NumberFormatException ex) {
            TransaksiUIHelper.showError(this, "Jumlah keluar harus berupa angka bulat yang valid.");
            txtJumlah.requestFocus();
            return;
        }

        if (jumlah <= 0) {
            TransaksiUIHelper.showError(this, "Jumlah keluar harus lebih dari 0.");
            txtJumlah.requestFocus();
            return;
        }

        try {
            BarangKeluar bk = new BarangKeluar(
                    idBarang,
                    idGudang,
                    currentUserId,
                    jumlah,
                    LocalDateTime.now(),
                    txtKeterangan.getText()
            );

            if (BarangKeluar.simpan(bk)) {
                TransaksiUIHelper.showInfo(this,
                        "Transaksi barang keluar berhasil disimpan (ID: " + bk.getIdTransaksi() + ").");
                resetForm();
                muatData(true);
            } else {
                TransaksiUIHelper.showError(this, "Transaksi barang keluar gagal disimpan.");
            }
        } catch (IllegalStateException ex) {
            TransaksiUIHelper.showError(this, ex.getMessage());
            perbaruiLabelStok();
            txtJumlah.requestFocus();
        } catch (SQLException ex) {
            TransaksiUIHelper.showError(this, "Gagal menyimpan transaksi barang keluar:\n" + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            TransaksiUIHelper.showError(this, ex.getMessage());
        }
    }

    private void resetForm() {
        if (cmbBarang.getItemCount() > 0) {
            cmbBarang.setSelectedIndex(0);
        }
        if (cmbGudang.getItemCount() > 0) {
            cmbGudang.setSelectedIndex(0);
        }
        txtJumlah.setText("");
        txtKeterangan.setText("");
        perbaruiLabelStok();
    }

    private void tampilkanDetailBaris() {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0) {
            return;
        }
        Object id = tableModel.getValueAt(row, 0);
        Object tgl = tableModel.getValueAt(row, 1);
        Object barang = tableModel.getValueAt(row, 2);
        Object gudang = tableModel.getValueAt(row, 3);
        Object jumlah = tableModel.getValueAt(row, 4);
        Object petugas = tableModel.getValueAt(row, 5);
        Object ket = tableModel.getValueAt(row, 6);

        lblDetailBaris.setForeground(TransaksiUIHelper.TEXT_DARK);
        lblDetailBaris.setText(String.format(
                "Detail: ID #%s | %s | %s (-%s) | Gudang: %s | Petugas: %s | Ket: %s",
                id, tgl, barang, jumlah, gudang, petugas, ket
        ));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == cmbBarang && !sedangMemuatCombo) {
            perbaruiLabelStok();
        } else if (sumber == btnSimpan) {
            prosesSimpan();
        } else if (sumber == btnReset) {
            resetForm();
        } else if (sumber == btnRefresh) {
            muatData(true);
        }
    }
}
