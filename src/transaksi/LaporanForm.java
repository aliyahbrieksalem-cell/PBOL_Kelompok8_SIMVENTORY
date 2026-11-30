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
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// Panel laporan gabungan barang masuk dan keluar dengan filter, ekspor CSV, dan cetak
public class LaporanForm extends JPanel implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final String HINT_DETAIL = "Klik baris pada tabel untuk melihat detail transaksi.";

    private JTextField txtTglMulai;
    private JTextField txtTglSelesai;
    private JComboBox<String> cmbJenis;

    private JButton btnFilter;
    private JButton btnResetFilter;
    private JButton btnEksporCsv;
    private JButton btnCetak;

    private JLabel lblRingkasan;
    private JLabel lblStatusDb;
    private JLabel lblDetailBaris;

    private JTable tblLaporan;
    private DefaultTableModel tableModel;

    @SuppressWarnings("this-escape")
    public LaporanForm() {
        super(new BorderLayout(0, 20));
        initUI();
        muatData();
    }

    private void initUI() {
        setBackground(TransaksiUIHelper.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(buatHeaderPanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);
        centerPanel.add(buatFilterCard(), BorderLayout.NORTH);
        centerPanel.add(buatTabelCard(), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buatHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblJudul = new JLabel("Laporan Transaksi Inventaris");
        lblJudul.setFont(TransaksiUIHelper.FONT_TITLE);
        lblJudul.setForeground(TransaksiUIHelper.PRIMARY_DARK);

        JLabel lblSub = new JLabel("Rekap riwayat barang masuk dan barang keluar beserta filter dan ekspor");
        lblSub.setFont(TransaksiUIHelper.FONT_SUBTITLE);
        lblSub.setForeground(TransaksiUIHelper.TEXT_MUTED);

        titleBox.add(lblJudul);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblSub);

        btnEksporCsv = new JButton("Ekspor CSV");
        TransaksiUIHelper.styleSecondaryButton(btnEksporCsv);
        btnEksporCsv.addActionListener(this);

        btnCetak = new JButton("Cetak Laporan");
        TransaksiUIHelper.stylePrimaryButton(btnCetak);
        btnCetak.addActionListener(this);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(btnEksporCsv);
        rightHeader.add(btnCetak);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel buatFilterCard() {
        JPanel filterCard = TransaksiUIHelper.createCardPanel();

        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setOpaque(false);

        txtTglMulai = new JTextField(LocalDate.now().withDayOfMonth(1).toString());
        txtTglSelesai = new JTextField(LocalDate.now().toString());
        cmbJenis = new JComboBox<>(new String[]{"Semua", "MASUK", "KELUAR"});

        TransaksiUIHelper.styleInputField(txtTglMulai);
        TransaksiUIHelper.styleInputField(txtTglSelesai);
        TransaksiUIHelper.styleInputField(cmbJenis);

        txtTglMulai.setPreferredSize(new Dimension(130, 32));
        txtTglSelesai.setPreferredSize(new Dimension(130, 32));
        cmbJenis.setPreferredSize(new Dimension(120, 32));

        btnFilter = new JButton("Filter");
        TransaksiUIHelper.stylePrimaryButton(btnFilter);
        btnFilter.addActionListener(this);

        btnResetFilter = new JButton("Reset Filter");
        TransaksiUIHelper.styleSecondaryButton(btnResetFilter);
        btnResetFilter.addActionListener(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 0;

        gbc.gridx = 0;
        filterPanel.add(buatLabel("Tanggal Mulai"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.25;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        filterPanel.add(txtTglMulai, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        filterPanel.add(buatLabel("Tanggal Selesai"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.25;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        filterPanel.add(txtTglSelesai, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        filterPanel.add(buatLabel("Jenis Transaksi"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        filterPanel.add(cmbJenis, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnFilter);
        btnPanel.add(btnResetFilter);

        gbc.gridx = 6;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        filterPanel.add(btnPanel, gbc);

        lblRingkasan = new JLabel("Total Transaksi: 0  |  Total Unit Masuk: 0  |  Total Unit Keluar: 0");
        lblRingkasan.setFont(TransaksiUIHelper.FONT_BOLD);
        lblRingkasan.setForeground(TransaksiUIHelper.PRIMARY_DARK);
        lblRingkasan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TransaksiUIHelper.SURFACE_ALT),
                BorderFactory.createEmptyBorder(10, 4, 0, 4)
        ));

        filterCard.add(filterPanel, BorderLayout.CENTER);
        filterCard.add(lblRingkasan, BorderLayout.SOUTH);
        return filterCard;
    }

    private JLabel buatLabel(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(TransaksiUIHelper.FONT_BOLD);
        lbl.setForeground(TransaksiUIHelper.TEXT_DARK);
        return lbl;
    }

    private JPanel buatTabelCard() {
        JPanel tableCard = TransaksiUIHelper.createCardPanel();

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel lblTabelJudul = new JLabel("Daftar Transaksi Gabungan");
        lblTabelJudul.setFont(TransaksiUIHelper.FONT_BOLD);
        lblTabelJudul.setForeground(TransaksiUIHelper.TEXT_DARK);

        lblStatusDb = new JLabel("");
        lblStatusDb.setFont(TransaksiUIHelper.FONT_SMALL);
        lblStatusDb.setForeground(TransaksiUIHelper.TEXT_MUTED);

        tableHeader.add(lblTabelJudul, BorderLayout.WEST);
        tableHeader.add(lblStatusDb, BorderLayout.EAST);

        String[] kolom = {
            "No", "Tanggal", "Jenis", "Nama Barang", "Gudang",
            "Supplier / Info", "Jumlah", "Petugas", "Keterangan"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblLaporan = new JTable(tableModel);
        TransaksiUIHelper.styleTable(tblLaporan);
        tblLaporan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tblLaporan.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblLaporan.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblLaporan.getColumnModel().getColumn(6).setCellRenderer(rightRenderer);

        tblLaporan.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblLaporan.getColumnModel().getColumn(1).setPreferredWidth(125);
        tblLaporan.getColumnModel().getColumn(2).setPreferredWidth(70);
        tblLaporan.getColumnModel().getColumn(6).setPreferredWidth(70);

        // Tampilkan detail lengkap transaksi ketika baris tabel diklik
        tblLaporan.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tampilkanDetailBaris();
            }
        });

        JScrollPane scrollTable = new JScrollPane(tblLaporan);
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

    public void muatData() {
        muatDataInternal(null, null, "Semua", false);
    }

    public void muatData(LocalDate tglMulai, LocalDate tglSelesai, String jenisFilter) {
        muatDataInternal(tglMulai, tglSelesai, jenisFilter, true);
    }

    // Gabungkan BarangMasuk dan BarangKeluar ke List<Transaksi> (polymorphism)
    private void muatDataInternal(LocalDate tglMulai, LocalDate tglSelesai,
                                  String jenisFilter, boolean tampilkanError) {
        try {
            List<Transaksi> daftarTransaksi = new ArrayList<>();
            daftarTransaksi.addAll(BarangMasuk.getAll());
            daftarTransaksi.addAll(BarangKeluar.getAll());

            daftarTransaksi.sort((a, b) -> {
                LocalDateTime ta = a.getTanggal();
                LocalDateTime tb = b.getTanggal();
                if (ta == null && tb == null) {
                    return Integer.compare(b.getIdTransaksi(), a.getIdTransaksi());
                }
                if (ta == null) {
                    return 1;
                }
                if (tb == null) {
                    return -1;
                }
                int cmp = tb.compareTo(ta);
                return (cmp != 0) ? cmp : Integer.compare(b.getIdTransaksi(), a.getIdTransaksi());
            });

            tableModel.setRowCount(0);
            int nomor = 1;
            int totalTransaksi = 0;
            long totalUnitMasuk = 0;
            long totalUnitKeluar = 0;

            for (Transaksi t : daftarTransaksi) {
                if (!lolosFilter(t, tglMulai, tglSelesai, jenisFilter)) {
                    continue;
                }

                String jenis = t.getJenisTransaksi();
                int perubahan = t.hitungPerubahanStok();
                if (perubahan >= 0) {
                    totalUnitMasuk += perubahan;
                } else {
                    totalUnitKeluar += Math.abs((long) perubahan);
                }
                totalTransaksi++;

                String info = (t instanceof BarangMasuk bm)
                        ? bm.getNamaSupplier()
                        : "Pengeluaran Gudang";
                String ket = (t.getKeterangan() != null && !t.getKeterangan().isBlank())
                        ? t.getKeterangan()
                        : "-";

                tableModel.addRow(new Object[]{
                    nomor++,
                    TransaksiUIHelper.formatTanggal(t.getTanggal()),
                    jenis,
                    t.getNamaBarang(),
                    t.getNamaGudang(),
                    info,
                    TransaksiUIHelper.formatAngka(Math.abs((long) perubahan)),
                    t.getNamaUser(),
                    ket
                });
            }

            lblRingkasan.setText(String.format(
                    "Total Transaksi: %s  |  Total Unit Masuk: %s  |  Total Unit Keluar: %s",
                    TransaksiUIHelper.formatAngka(totalTransaksi),
                    TransaksiUIHelper.formatAngka(totalUnitMasuk),
                    TransaksiUIHelper.formatAngka(totalUnitKeluar)
            ));
            lblStatusDb.setText("Terhubung (" + totalTransaksi + " data tampil)");
            lblDetailBaris.setText(HINT_DETAIL);
            lblDetailBaris.setForeground(TransaksiUIHelper.TEXT_MUTED);
        } catch (SQLException ex) {
            lblStatusDb.setText("Database belum terhubung");
            if (tampilkanError) {
                TransaksiUIHelper.showError(this, "Gagal memuat data laporan:\n" + ex.getMessage());
            }
        }
    }

    private boolean lolosFilter(Transaksi t, LocalDate tglMulai, LocalDate tglSelesai, String jenisFilter) {
        if (jenisFilter != null && !"Semua".equalsIgnoreCase(jenisFilter)) {
            if (!jenisFilter.equalsIgnoreCase(t.getJenisTransaksi())) {
                return false;
            }
        }
        if (tglMulai != null || tglSelesai != null) {
            if (t.getTanggal() == null) {
                return false;
            }
            LocalDate tglTrx = t.getTanggal().toLocalDate();
            if (tglMulai != null && tglTrx.isBefore(tglMulai)) {
                return false;
            }
            if (tglSelesai != null && tglTrx.isAfter(tglSelesai)) {
                return false;
            }
        }
        return true;
    }

    private void terapkanFilter() {
        LocalDate tglMulai = null;
        LocalDate tglSelesai = null;

        String teksMulai = txtTglMulai.getText().trim();
        String teksSelesai = txtTglSelesai.getText().trim();

        try {
            if (!teksMulai.isEmpty()) {
                tglMulai = LocalDate.parse(teksMulai);
            }
            if (!teksSelesai.isEmpty()) {
                tglSelesai = LocalDate.parse(teksSelesai);
            }
        } catch (DateTimeParseException ex) {
            TransaksiUIHelper.showError(this, "Format tanggal harus yyyy-MM-dd (contoh: 2026-12-01).");
            return;
        }

        if (tglMulai != null && tglSelesai != null && tglMulai.isAfter(tglSelesai)) {
            TransaksiUIHelper.showError(this, "Tanggal mulai tidak boleh melebihi tanggal selesai.");
            return;
        }

        String jenis = String.valueOf(cmbJenis.getSelectedItem());
        muatData(tglMulai, tglSelesai, jenis);
    }

    private void resetFilter() {
        txtTglMulai.setText(LocalDate.now().withDayOfMonth(1).toString());
        txtTglSelesai.setText(LocalDate.now().toString());
        cmbJenis.setSelectedIndex(0);
        muatDataInternal(null, null, "Semua", true);
    }

    // Susun isi CSV dari tabel memakai StringBuilder lalu tulis ke file
    private void eksporCsv() {
        if (tableModel.getRowCount() == 0) {
            TransaksiUIHelper.showError(this, "Tidak ada data laporan untuk diekspor.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("File CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new File("laporan_transaksi_" + LocalDate.now() + ".csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        StringBuilder sb = new StringBuilder();
        int colCount = tableModel.getColumnCount();
        for (int c = 0; c < colCount; c++) {
            if (c > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(tableModel.getColumnName(c)));
        }
        sb.append(System.lineSeparator());

        for (int r = 0; r < tableModel.getRowCount(); r++) {
            for (int c = 0; c < colCount; c++) {
                if (c > 0) {
                    sb.append(',');
                }
                Object val = tableModel.getValueAt(r, c);
                sb.append(escapeCsv(val != null ? val.toString() : ""));
            }
            sb.append(System.lineSeparator());
        }

        try {
            Files.writeString(file.toPath(), sb.toString(), StandardCharsets.UTF_8);
            TransaksiUIHelper.showInfo(this, "Laporan berhasil diekspor ke:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            TransaksiUIHelper.showError(this, "Gagal mengekspor file CSV:\n" + ex.getMessage());
        }
    }

    private String escapeCsv(String nilai) {
        if (nilai.contains(",") || nilai.contains("\"") || nilai.contains("\n") || nilai.contains("\r")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }

    // Cetak isi JTable menyesuaikan lebar halaman
    private void cetakLaporan() {
        if (tableModel.getRowCount() == 0) {
            TransaksiUIHelper.showError(this, "Tidak ada data laporan untuk dicetak.");
            return;
        }
        try {
            boolean selesai = tblLaporan.print(
                    JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat("Laporan Transaksi SIMVENTORY"),
                    null
            );
            if (selesai) {
                TransaksiUIHelper.showInfo(this, "Pencetakan laporan selesai.");
            }
        } catch (PrinterException ex) {
            TransaksiUIHelper.showError(this, "Gagal mencetak laporan:\n" + ex.getMessage());
        }
    }

    private void tampilkanDetailBaris() {
        int row = tblLaporan.getSelectedRow();
        if (row < 0) {
            return;
        }
        Object no = tableModel.getValueAt(row, 0);
        Object tgl = tableModel.getValueAt(row, 1);
        Object jenis = tableModel.getValueAt(row, 2);
        Object barang = tableModel.getValueAt(row, 3);
        Object gudang = tableModel.getValueAt(row, 4);
        Object info = tableModel.getValueAt(row, 5);
        Object jumlah = tableModel.getValueAt(row, 6);
        Object petugas = tableModel.getValueAt(row, 7);
        Object ket = tableModel.getValueAt(row, 8);

        lblDetailBaris.setForeground(TransaksiUIHelper.TEXT_DARK);
        lblDetailBaris.setText(String.format(
                "Detail #%s [%s]: %s | %s | Jumlah: %s | Gudang: %s | Info: %s | Petugas: %s | Ket: %s",
                no, jenis, tgl, barang, jumlah, gudang, info, petugas, ket
        ));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == btnFilter) {
            terapkanFilter();
        } else if (sumber == btnResetFilter) {
            resetFilter();
        } else if (sumber == btnEksporCsv) {
            eksporCsv();
        } else if (sumber == btnCetak) {
            cetakLaporan();
        }
    }
}
