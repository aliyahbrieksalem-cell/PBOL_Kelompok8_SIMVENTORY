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

// Panel GUI untuk mencatat transaksi barang masuk dan menampilkan riwayatnya
public class BarangMasukForm extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final String HINT_DETAIL = "Klik baris pada tabel untuk melihat detail transaksi.";

    // ID user default sementara sebelum terintegrasi dengan sesi login modul user
    private int currentUserId = 1;

    private JComboBox<String> cmbBarang;
    private JComboBox<String> cmbSupplier;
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
    private transient List<String[]> daftarSupplier = new ArrayList<>();
    private transient List<String[]> daftarGudang = new ArrayList<>();

    @SuppressWarnings("this-escape")
    public BarangMasukForm() {
        super(new BorderLayout(0, 20));
        initUI();
        muatData(false);
    }

    public BarangMasukForm(int currentUserId) {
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

        JLabel lblJudul = new JLabel("Transaksi Barang Masuk");
        lblJudul.setFont(TransaksiUIHelper.FONT_TITLE);
        lblJudul.setForeground(TransaksiUIHelper.PRIMARY_DARK);

        JLabel lblSub = new JLabel("Catat penerimaan stok barang dari supplier ke gudang");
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

    // Susun form input 2 kolom menggunakan GridBagLayout di dalam kartu
    private JPanel buatFormCard() {
        JPanel formCard = TransaksiUIHelper.createCardPanel();

        JLabel lblFormJudul = new JLabel("Input Barang Masuk");
        lblFormJudul.setFont(TransaksiUIHelper.FONT_BOLD);
        lblFormJudul.setForeground(TransaksiUIHelper.TEXT_DARK);
        formCard.add(lblFormJudul, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);

        cmbBarang = new JComboBox<>();
        cmbSupplier = new JComboBox<>();
        cmbGudang = new JComboBox<>();
        txtJumlah = new JTextField();
        txtKeterangan = new JTextArea(3, 20);

        TransaksiUIHelper.styleInputField(cmbBarang);
        TransaksiUIHelper.styleInputField(cmbSupplier);
        TransaksiUIHelper.styleInputField(cmbGudang);
        TransaksiUIHelper.styleInputField(txtJumlah);
        TransaksiUIHelper.styleInputField(txtKeterangan);

        JScrollPane scrollKet = new JScrollPane(txtKeterangan);
        TransaksiUIHelper.styleScrollPane(scrollKet);
        scrollKet.setBorder(BorderFactory.createEmptyBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        // Kolom kiri: Barang, Supplier, Gudang
        tambahFieldBaris(fieldsPanel, gbc, 0, 0, "Pilih Barang", cmbBarang);
        tambahFieldBaris(fieldsPanel, gbc, 0, 1, "Pilih Supplier", cmbSupplier);
        tambahFieldBaris(fieldsPanel, gbc, 0, 2, "Pilih Gudang", cmbGudang);

        // Kolom kanan: Jumlah dan Keterangan
        tambahFieldBaris(fieldsPanel, gbc, 2, 0, "Jumlah Masuk", txtJumlah);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        gbc.gridheight = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblKet = buatLabelForm("Keterangan");
        fieldsPanel.add(lblKet, gbc);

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
                                  String labelText, javax.swing.JComponent field) {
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

        JLabel lblTabelJudul = new JLabel("Riwayat Barang Masuk");
        lblTabelJudul.setFont(TransaksiUIHelper.FONT_BOLD);
        lblTabelJudul.setForeground(TransaksiUIHelper.TEXT_DARK);

        lblStatusDb = new JLabel("");
        lblStatusDb.setFont(TransaksiUIHelper.FONT_SMALL);
        lblStatusDb.setForeground(TransaksiUIHelper.TEXT_MUTED);

        tableHeader.add(lblTabelJudul, BorderLayout.WEST);
        tableHeader.add(lblStatusDb, BorderLayout.EAST);

        String[] kolom = {"ID", "Tanggal", "Nama Barang", "Supplier", "Gudang", "Jumlah", "Petugas", "Keterangan"};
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
        tblRiwayat.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        tblRiwayat.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblRiwayat.getColumnModel().getColumn(1).setPreferredWidth(130);
        tblRiwayat.getColumnModel().getColumn(5).setPreferredWidth(70);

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

    // Muat ulang item ComboBox dan riwayat tabel dari database
    public void muatData() {
        muatData(false);
    }

    private void muatData(boolean tampilkanError) {
        try {
            daftarBarang = BarangMasuk.getDaftarBarang();
            daftarSupplier = BarangMasuk.getDaftarSupplier();
            daftarGudang = BarangMasuk.getDaftarGudang();

            isiCombo(cmbBarang, daftarBarang, "-- Pilih Barang --");
            isiCombo(cmbSupplier, daftarSupplier, "-- Pilih Supplier --");
            isiCombo(cmbGudang, daftarGudang, "-- Pilih Gudang --");

            tableModel.setRowCount(0);
            List<BarangMasuk> riwayat = BarangMasuk.getAll();
            for (BarangMasuk bm : riwayat) {
                String ket = (bm.getKeterangan() != null && !bm.getKeterangan().isBlank())
                        ? bm.getKeterangan()
                        : "-";
                tableModel.addRow(new Object[]{
                    bm.getIdTransaksi(),
                    TransaksiUIHelper.formatTanggal(bm.getTanggal()),
                    bm.getNamaBarang(),
                    bm.getNamaSupplier(),
                    bm.getNamaGudang(),
                    TransaksiUIHelper.formatAngka(bm.getJumlah()),
                    bm.getNamaUser(),
                    ket
                });
            }

            lblStatusDb.setText("Terhubung (" + riwayat.size() + " transaksi)");
            lblDetailBaris.setText(HINT_DETAIL);
            lblDetailBaris.setForeground(TransaksiUIHelper.TEXT_MUTED);
        } catch (SQLException ex) {
            lblStatusDb.setText("Database belum terhubung");
            if (tampilkanError) {
                TransaksiUIHelper.showError(this, "Gagal memuat data barang masuk:\n" + ex.getMessage());
            }
        }
    }

    private void isiCombo(JComboBox<String> combo, List<String[]> items, String placeholder) {
        combo.removeAllItems();
        combo.addItem(placeholder);
        for (String[] item : items) {
            combo.addItem(item[1]);
        }
    }

    private int ambilIdTerpilih(JComboBox<String> combo, List<String[]> items) {
        int idx = combo.getSelectedIndex();
        if (idx <= 0 || idx - 1 >= items.size()) {
            return -1;
        }
        return Integer.parseInt(items.get(idx - 1)[0]);
    }

    // Validasi seluruh input form sebelum menyimpan transaksi ke database
    private void prosesSimpan() {
        int idBarang = ambilIdTerpilih(cmbBarang, daftarBarang);
        if (idBarang <= 0) {
            TransaksiUIHelper.showError(this, "Silakan pilih barang terlebih dahulu.");
            cmbBarang.requestFocus();
            return;
        }

        int idSupplier = ambilIdTerpilih(cmbSupplier, daftarSupplier);
        if (idSupplier <= 0) {
            TransaksiUIHelper.showError(this, "Silakan pilih supplier terlebih dahulu.");
            cmbSupplier.requestFocus();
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
            TransaksiUIHelper.showError(this, "Jumlah masuk harus diisi.");
            txtJumlah.requestFocus();
            return;
        }

        int jumlah;
        try {
            jumlah = Integer.parseInt(teksJumlah);
        } catch (NumberFormatException ex) {
            TransaksiUIHelper.showError(this, "Jumlah masuk harus berupa angka bulat yang valid.");
            txtJumlah.requestFocus();
            return;
        }

        if (jumlah <= 0) {
            TransaksiUIHelper.showError(this, "Jumlah masuk harus lebih dari 0.");
            txtJumlah.requestFocus();
            return;
        }

        try {
            BarangMasuk bm = new BarangMasuk(
                    idBarang,
                    idSupplier,
                    idGudang,
                    currentUserId,
                    jumlah,
                    LocalDateTime.now(),
                    txtKeterangan.getText()
            );

            if (BarangMasuk.simpan(bm)) {
                TransaksiUIHelper.showInfo(this,
                        "Transaksi barang masuk berhasil disimpan (ID: " + bm.getIdTransaksi() + ").");
                resetForm();
                muatData(true);
            } else {
                TransaksiUIHelper.showError(this, "Transaksi barang masuk gagal disimpan.");
            }
        } catch (SQLException ex) {
            TransaksiUIHelper.showError(this, "Gagal menyimpan transaksi barang masuk:\n" + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            TransaksiUIHelper.showError(this, ex.getMessage());
        }
    }

    private void resetForm() {
        if (cmbBarang.getItemCount() > 0) {
            cmbBarang.setSelectedIndex(0);
        }
        if (cmbSupplier.getItemCount() > 0) {
            cmbSupplier.setSelectedIndex(0);
        }
        if (cmbGudang.getItemCount() > 0) {
            cmbGudang.setSelectedIndex(0);
        }
        txtJumlah.setText("");
        txtKeterangan.setText("");
    }

    private void tampilkanDetailBaris() {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0) {
            return;
        }
        Object id = tableModel.getValueAt(row, 0);
        Object tgl = tableModel.getValueAt(row, 1);
        Object barang = tableModel.getValueAt(row, 2);
        Object supplier = tableModel.getValueAt(row, 3);
        Object gudang = tableModel.getValueAt(row, 4);
        Object jumlah = tableModel.getValueAt(row, 5);
        Object petugas = tableModel.getValueAt(row, 6);
        Object ket = tableModel.getValueAt(row, 7);

        lblDetailBaris.setForeground(TransaksiUIHelper.TEXT_DARK);
        lblDetailBaris.setText(String.format(
                "Detail: ID #%s | %s | %s (+%s) | Supplier: %s | Gudang: %s | Petugas: %s | Ket: %s",
                id, tgl, barang, jumlah, supplier, gudang, petugas, ket
        ));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == btnSimpan) {
            prosesSimpan();
        } else if (sumber == btnReset) {
            resetForm();
        } else if (sumber == btnRefresh) {
            muatData(true);
        }
    }
}
