package masterdata;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SupplierForm extends JPanel {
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

    private int selectedId = 0;
    private JTextField txtNama;
    private JTextArea txtAlamat;
    private JTextField txtTelepon;
    private JTextField txtEmail;
    private JTextField txtCari;
    private JTable tblSupplier;
    private DefaultTableModel tableModel;

    public SupplierForm() {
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

        JLabel lblJudul = new JLabel("Data Supplier");
        lblJudul.setFont(FONT_TITLE);
        lblJudul.setForeground(PRIMARY_DARK);

        JLabel lblSub = new JLabel("Kelola informasi pemasok dan mitra pengadaan barang");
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
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel lblFormTitle = new JLabel("Form Input Supplier");
        lblFormTitle.setFont(FONT_BOLD);
        lblFormTitle.setForeground(PRIMARY_DARK);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        formFields.add(lblFormTitle, gbc);

        gbc.insets = new Insets(3, 0, 3, 0);
        txtNama = new JTextField();
        txtNama.setFont(FONT_BODY);
        txtNama.setPreferredSize(new Dimension(0, 28));

        txtAlamat = new JTextArea(3, 20);
        txtAlamat.setFont(FONT_BODY);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        txtTelepon = new JTextField();
        txtTelepon.setFont(FONT_BODY);
        txtTelepon.setPreferredSize(new Dimension(0, 28));

        txtEmail = new JTextField();
        txtEmail.setFont(FONT_BODY);
        txtEmail.setPreferredSize(new Dimension(0, 28));

        gbc.gridy = 1; formFields.add(buatLabel("Nama Supplier"), gbc);
        gbc.gridy = 2; formFields.add(txtNama, gbc);
        gbc.gridy = 3; formFields.add(buatLabel("Alamat"), gbc);
        gbc.gridy = 4; formFields.add(new JScrollPane(txtAlamat), gbc);
        gbc.gridy = 5; formFields.add(buatLabel("No. Telepon"), gbc);
        gbc.gridy = 6; formFields.add(txtTelepon, gbc);
        gbc.gridy = 7; formFields.add(buatLabel("Email"), gbc);
        gbc.gridy = 8; formFields.add(txtEmail, gbc);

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

        gbc.gridy = 9;
        gbc.insets = new Insets(14, 0, 0, 0);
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
        JLabel lblDaftar = new JLabel("Daftar Supplier");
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

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Supplier", "Alamat", "Telepon", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblSupplier = new JTable(tableModel);
        tblSupplier.setFont(FONT_BODY);
        tblSupplier.setRowHeight(30);
        tblSupplier.setShowGrid(true);
        tblSupplier.setGridColor(SURFACE_ALT);
        tblSupplier.setSelectionBackground(SURFACE_ALT);
        tblSupplier.setSelectionForeground(TEXT_DARK);
        tblSupplier.getTableHeader().setFont(FONT_BOLD);
        tblSupplier.getTableHeader().setBackground(SURFACE_ALT);
        tblSupplier.getTableHeader().setForeground(TEXT_DARK);
        tblSupplier.getTableHeader().setReorderingAllowed(false);

        tblSupplier.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblSupplier.getSelectedRow();
                if (row >= 0) {
                    selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    txtNama.setText(tableModel.getValueAt(row, 1).toString());
                    txtAlamat.setText(tableModel.getValueAt(row, 2) == null ? "" : tableModel.getValueAt(row, 2).toString());
                    txtTelepon.setText(tableModel.getValueAt(row, 3) == null ? "" : tableModel.getValueAt(row, 3).toString());
                    txtEmail.setText(tableModel.getValueAt(row, 4) == null ? "" : tableModel.getValueAt(row, 4).toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblSupplier);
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
            List<Supplier> daftar = Supplier.search(keyword);
            for (Supplier s : daftar) {
                tableModel.addRow(new Object[]{
                        s.getIdSupplier(), s.getNamaSupplier(), s.getAlamat(), s.getTelepon(), s.getEmail()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanData() {
        try {
            Supplier.insert(new Supplier(0, txtNama.getText(), txtAlamat.getText(), txtTelepon.getText(), txtEmail.getText()));
            JOptionPane.showMessageDialog(this, "Data supplier berhasil ditambahkan.");
            resetForm();
            muatData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahData() {
        try {
            Supplier.update(new Supplier(selectedId, txtNama.getText(), txtAlamat.getText(), txtTelepon.getText(), txtEmail.getText()));
            JOptionPane.showMessageDialog(this, "Data supplier berhasil diperbarui.");
            resetForm();
            muatData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih data supplier terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus data supplier ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            try {
                Supplier.delete(selectedId);
                JOptionPane.showMessageDialog(this, "Data supplier berhasil dihapus.");
                resetForm();
                muatData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = 0;
        txtNama.setText("");
        txtAlamat.setText("");
        txtTelepon.setText("");
        txtEmail.setText("");
        tblSupplier.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SIMVEN - Data Supplier");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(960, 580);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new SupplierForm());
            frame.setVisible(true);
        });
    }
}