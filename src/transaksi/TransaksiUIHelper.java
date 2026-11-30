package transaksi;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

// Helper styling UI modul transaksi agar seragam dengan UIStyle pada dashboard
public final class TransaksiUIHelper {

    // Palet warna utama (identik dengan dashboard.UIStyle)
    public static final Color PRIMARY_DARK = new Color(0x53, 0x1B, 0x24);
    public static final Color PRIMARY      = new Color(0x6A, 0x29, 0x31);
    public static final Color BORDER_WARM  = new Color(0xC6, 0xB7, 0xA2);
    public static final Color SURFACE_ALT  = new Color(0xE7, 0xD8, 0xC3);
    public static final Color BG_MAIN      = new Color(0xF3, 0xEC, 0xE2);

    // Warna pendukung
    public static final Color CARD_BG      = new Color(0xFC, 0xFA, 0xF7);
    public static final Color TEXT_DARK    = new Color(0x2B, 0x16, 0x19);
    public static final Color TEXT_MUTED   = new Color(0x6E, 0x5B, 0x5D);
    public static final Color DANGER       = new Color(0x9E, 0x2A, 0x2B);

    // Font seragam
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_CARD_VALUE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD       = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 12);

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL_ID =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", LOCALE_ID);

    private TransaksiUIHelper() {
    }

    // Panel kartu dengan warna latar, border tepi, dan padding seragam DashboardForm
    public static JPanel createCardPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_WARM, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        return card;
    }

    public static void stylePrimaryButton(JButton btn) {
        applyButtonStyle(
                btn,
                PRIMARY_DARK,
                BG_MAIN,
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        );
        attachHover(btn, PRIMARY_DARK, PRIMARY);
    }

    public static void styleSecondaryButton(JButton btn) {
        applyButtonStyle(
                btn,
                SURFACE_ALT,
                TEXT_DARK,
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_WARM, 1),
                        BorderFactory.createEmptyBorder(7, 14, 7, 14)
                )
        );
    }

    public static void styleDangerButton(JButton btn) {
        applyButtonStyle(
                btn,
                DANGER,
                BG_MAIN,
                BorderFactory.createEmptyBorder(9, 14, 9, 14)
        );
    }

    // Seragamkan font, warna, dan border untuk field input transaksi
    public static void styleInputField(JComponent field) {
        if (field == null) {
            return;
        }
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(CARD_BG);

        if (field instanceof JTextComponent textComp) {
            textComp.setCaretColor(PRIMARY_DARK);
            textComp.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_WARM, 1),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
            if (textComp instanceof JTextArea ta) {
                ta.setLineWrap(true);
                ta.setWrapStyleWord(true);
            }
        } else {
            field.setBorder(BorderFactory.createLineBorder(BORDER_WARM, 1));
        }
    }

    // Seragamkan tampilan JTable dan header agar identik dengan tabel DashboardForm
    public static void styleTable(JTable table) {
        if (table == null) {
            return;
        }
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_DARK);
        table.setBackground(CARD_BG);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(SURFACE_ALT);
        table.setSelectionBackground(SURFACE_ALT);
        table.setSelectionForeground(TEXT_DARK);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(FONT_BOLD);
            header.setBackground(SURFACE_ALT);
            header.setForeground(TEXT_DARK);
            header.setReorderingAllowed(false);
        }
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        if (scrollPane == null) {
            return;
        }
        scrollPane.setBorder(BorderFactory.createLineBorder(SURFACE_ALT, 1));
        scrollPane.getViewport().setBackground(CARD_BG);
    }

    public static String formatAngka(long nilai) {
        return NumberFormat.getIntegerInstance(LOCALE_ID).format(nilai);
    }

    public static String formatTanggal(LocalDateTime dt) {
        if (dt == null) {
            return "-";
        }
        return dt.format(FORMAT_TANGGAL_ID);
    }

    public static void showError(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void applyButtonStyle(JButton btn, Color bg, Color fg, Border border) {
        if (btn == null) {
            return;
        }
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(border);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Efek hover warna tombol mengikuti pola navigasi MainMenu
    private static void attachHover(JButton btn, Color normal, Color hover) {
        if (btn == null) {
            return;
        }
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(normal);
            }
        });
    }
}
