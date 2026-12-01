package parkir.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Point2D;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import parkir.exception.ValidasiException;

/**
 * Tema visual dan komponen bersama untuk seluruh layar.
 *
 * <p>Mengikuti bahasa desain "ParkEase" versi terang: konten putih, kartu putih
 * bergaris tipis, sidebar sage, aksen hijau tua, serta tipografi Plus Jakarta
 * Sans (body) dan Inter (label kapital). Semua warna, radius, dan gaya
 * komponen dikumpulkan di sini agar tampilan konsisten antar layar.</p>
 */
public final class Tema {

    // ------------------------------------------------------------ palet

    /**
     * Palet terang: konten putih, kartu putih bergaris tipis, dan aksen hijau
     * sage yang sama dengan panel merek di layar login.
     */

    /** Latar konten aplikasi. */
    public static final Color BG = new Color(0xFFFFFF);
    /** Latar sidebar: sage, senada dengan panel kiri layar login. */
    public static final Color BG_GELAP = new Color(0xA4C6B8);
    /** Permukaan paling redup (status bar). */
    public static final Color BG_PEKAT = new Color(0xFAFBFA);
    /** Latar isian dan permukaan alternatif. */
    public static final Color PANEL_GELAP = new Color(0xF7F9F8);
    /** Permukaan kartu utama. */
    public static final Color KARTU = new Color(0xFFFFFF);
    /** Permukaan kartu sekunder (header tabel). */
    public static final Color KARTU_2 = new Color(0xF5F8F6);
    /** Garis/border tipis. */
    public static final Color BORDER = new Color(0xE2E8E5);
    /** Teks primer. */
    public static final Color TEXT = new Color(0x1F2A26);
    /** Teks sekunder. */
    public static final Color TEXT_SEKUNDER = new Color(0x44514C);
    /** Teks keterangan. */
    public static final Color MUTED = new Color(0x6B7A73);
    /** Aksen utama: hijau tua Eparking. */
    public static final Color PRIMARY = new Color(0x2F5D50);
    public static final Color PRIMARY_HOVER = new Color(0x3C7364);
    public static final Color PRIMARY_TEKAN = new Color(0x244A40);
    /** Aksen status yang tetap lolos kontras di atas putih. */
    public static final Color SUKSES = new Color(0x16794C);
    public static final Color PERINGATAN = new Color(0xB45309);
    public static final Color UNGU = new Color(0x6D28D9);
    public static final Color CYAN = new Color(0x0E7490);
    public static final Color DANGER = new Color(0xB3261E);
    /** Latar baris terpilih (sage muda). */
    public static final Color SELEKSI = new Color(0xE4EFE9);

    // Nama lama tetap dipertahankan agar panel lain tidak perlu diubah total.
    public static final Color SURFACE = KARTU;
    public static final Color SIDEBAR = BG_GELAP;
    public static final Color SIDEBAR_HOVER = new Color(0xB7D3C7);
    public static final Color SIDEBAR_AKTIF = new Color(0xFFFFFF);
    public static final Color SIDEBAR_TEKS = new Color(0x22302B);
    public static final Color SIDEBAR_REDUP = new Color(0x33544A);
    public static final Color PRIMARY_TERANG = SELEKSI;
    public static final Color BARIS_GANJIL = new Color(0xFBFCFB);

    public static final int RADIUS_INPUT = 8;
    public static final int RADIUS_KARTU = 12;
    public static final int RADIUS_PANEL = 16;

    // ------------------------------------------------------------ font

    private static final Font BODY_REG;
    private static final Font BODY_MED;
    private static final Font BODY_SEMI;
    private static final Font BODY_BOLD;
    private static final Font LABEL_REG;
    private static final Font LABEL_MED;
    private static final Font LABEL_SEMI;
    private static final Font LABEL_BOLD;
    private static final String FAMILI_BODY;
    private static final String FAMILI_LABEL;
    /** True bila Plus Jakarta Sans dan Inter berhasil dimuat dari lib/fonts. */
    public static final boolean FONT_TERBUNDEL;

    static {
        BODY_REG = muatFont("PlusJakartaSans-Regular.ttf");
        BODY_MED = muatFont("PlusJakartaSans-Medium.ttf");
        BODY_SEMI = muatFont("PlusJakartaSans-SemiBold.ttf");
        BODY_BOLD = muatFont("PlusJakartaSans-Bold.ttf");
        LABEL_REG = muatFont("Inter-Regular.ttf");
        LABEL_MED = muatFont("Inter-Medium.ttf");
        LABEL_SEMI = muatFont("Inter-SemiBold.ttf");
        LABEL_BOLD = muatFont("Inter-Bold.ttf");

        boolean bodySiap = BODY_REG != null && BODY_MED != null;
        boolean labelSiap = LABEL_REG != null && LABEL_SEMI != null;
        FONT_TERBUNDEL = bodySiap && labelSiap;
        FAMILI_BODY = bodySiap ? BODY_REG.getFamily() : keluargaTersedia("Segoe UI", "Dialog");
        FAMILI_LABEL = labelSiap ? LABEL_SEMI.getFamily()
                : keluargaTersedia("Segoe UI Semibold", "Segoe UI", "Dialog");
    }

    public static final Font FONT_JUDUL = badan(24f, 700);
    public static final Font FONT_SUBJUDUL = badan(16f, 600);
    public static final Font FONT_BADAN = badan(13f, 400);
    public static final Font FONT_TEBAL = badan(13f, 600);
    public static final Font FONT_KECIL = badan(12f, 400);
    public static final Font FONT_ANGKA = badan(28f, 700);
    public static final Font FONT_MONO = fontMono();
    public static final Font FONT_NAV = badan(14f, 500);
    /** Label kapital Inter semibold dengan spasi huruf. */
    public static final Font FONT_LABEL = label(11f, 600);
    public static final Font FONT_LABEL_KECIL = label(10f, 600);
    public static final Font FONT_BADGE = badan(11f, 600);

    public static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private Tema() {
    }

    private static Font muatFont(String nama) {
        String[] folder = { "lib/fonts", "fonts", "../lib/fonts" };
        for (String dir : folder) {
            File berkas = new File(dir, nama);
            if (!berkas.isFile()) {
                continue;
            }
            try {
                Font font = Font.createFont(Font.TRUETYPE_FONT, berkas);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                return font;
            } catch (FontFormatException | IOException e) {
                // Coba kandidat folder berikutnya.
            }
        }
        return null;
    }

    private static String keluargaTersedia(String... kandidat) {
        Set<String> tersedia = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String nama : kandidat) {
            if (tersedia.contains(nama)) {
                return nama;
            }
        }
        return Font.SANS_SERIF;
    }

    private static Font badan(float ukuran, int bobot) {
        Font dasar = switch (bobot) {
            case 500 -> BODY_MED;
            case 600 -> BODY_SEMI;
            case 700 -> BODY_BOLD;
            default -> BODY_REG;
        };
        if (dasar != null) {
            return dasar.deriveFont(ukuran);
        }
        return new Font(FAMILI_BODY, bobot >= 600 ? Font.BOLD : Font.PLAIN, 1).deriveFont(ukuran);
    }

    private static Font label(float ukuran, int bobot) {
        // Label kapital memakai Plus Jakarta Sans yang sama dengan layar login
        // agar tipografi seluruh aplikasi konsisten.
        return badan(ukuran, bobot >= 600 ? 600 : 500);
    }

    private static Font fontMono() {
        Set<String> tersedia = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        String nama = tersedia.contains("Consolas") ? "Consolas" : Font.MONOSPACED;
        return new Font(nama, Font.PLAIN, 13);
    }

    /**
     * Angka dengan satuan. Spasi biasa pada Plus Jakarta Sans sangat sempit
     * (sekitar 2 px di 13 px) sehingga angka dan satuan tampak menempel;
     * di sini dipakai en spasi agar tetap terbaca.
     */
    public static String bersatuan(long nilai, String satuan) {
        return nilai + "\u2002" + satuan;
    }

    /** Menambahkan spasi huruf tipis agar label kapital terasa seperti desain. */
    public static String renggang(String teks) {
        if (teks == null || teks.length() < 2) {
            return teks;
        }
        StringBuilder hasil = new StringBuilder(teks.length() * 2);
        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            if (c == ' ') {
                hasil.append('\u2002');
                continue;
            }
            hasil.append(c);
            if (i < teks.length() - 1 && teks.charAt(i + 1) != ' '
                    && ".,:;!?)]}%".indexOf(teks.charAt(i + 1)) < 0) {
                hasil.append('\u2009');
            }
        }
        return hasil.toString();
    }

    /** Menerapkan default komponen Swing agar seragam. */
    public static void pasang() {
        UIManager.put("Label.font", FONT_BADAN);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", KARTU);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", FONT_BADAN);
        UIManager.put("OptionPane.buttonFont", FONT_TEBAL);
        UIManager.put("Button.font", FONT_TEBAL);
        UIManager.put("Button.background", KARTU_2);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", PRIMARY);
        UIManager.put("TextField.font", FONT_BADAN);
        UIManager.put("TextField.background", PANEL_GELAP);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("PasswordField.font", FONT_BADAN);
        UIManager.put("PasswordField.background", PANEL_GELAP);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.caretForeground", TEXT);
        UIManager.put("ComboBox.font", FONT_BADAN);
        UIManager.put("ComboBox.background", PANEL_GELAP);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("CheckBox.font", FONT_BADAN);
        UIManager.put("CheckBox.foreground", TEXT_SEKUNDER);
        UIManager.put("Spinner.font", FONT_BADAN);
        UIManager.put("Table.font", FONT_BADAN);
        UIManager.put("Table.background", KARTU);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.font", FONT_LABEL);
        UIManager.put("TableHeader.background", KARTU_2);
        UIManager.put("TableHeader.foreground", TEXT_SEKUNDER);
        UIManager.put("ToolTip.font", FONT_KECIL);
        UIManager.put("ToolTip.background", KARTU_2);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", PRIMARY);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("List.selectionBackground", PRIMARY);
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("List.background", PANEL_GELAP);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("TextField.selectionBackground", PRIMARY);
        UIManager.put("TextField.selectionForeground", TEXT);
        UIManager.put("PasswordField.selectionBackground", PRIMARY);
        UIManager.put("PasswordField.selectionForeground", TEXT);
        UIManager.put("TextArea.font", FONT_MONO);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("TextArea.selectionBackground", PRIMARY);
        UIManager.put("TextArea.selectionForeground", TEXT);
        UIManager.put("Table.selectionBackground", SELEKSI);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Menu.selectionBackground", SELEKSI);
        UIManager.put("Menu.selectionForeground", TEXT);
        UIManager.put("MenuItem.selectionBackground", SELEKSI);
        UIManager.put("MenuItem.selectionForeground", TEXT);
        UIManager.put("MenuBar.background", KARTU);
        UIManager.put("MenuBar.foreground", TEXT_SEKUNDER);
        UIManager.put("Menu.background", KARTU);
        UIManager.put("Menu.foreground", TEXT_SEKUNDER);
        UIManager.put("MenuItem.background", PANEL_GELAP);
        UIManager.put("MenuItem.foreground", TEXT);
        UIManager.put("PopupMenu.background", PANEL_GELAP);
        UIManager.put("PopupMenu.foreground", TEXT);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(BORDER));
        UIManager.put("Separator.foreground", BORDER);
        UIManager.put("ScrollPane.background", KARTU);
        UIManager.put("Viewport.background", KARTU);
        UIManager.put("FileChooser.background", KARTU);
        UIManager.put("FileChooser.listFont", FONT_BADAN);
        UIManager.put("Tree.background", PANEL_GELAP);
        UIManager.put("Tree.foreground", TEXT);
        UIManager.put("ToolBar.background", KARTU);
    }

    // ------------------------------------------------------------- teks

    public static JLabel judul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_JUDUL);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel subjudul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_SUBJUDUL);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel teks(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_BADAN);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel kecil(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_KECIL);
        label.setForeground(MUTED);
        return label;
    }

    /** Keterangan di bawah tabel; diberi jarak atas agar tidak menempel. */
    public static JLabel keteranganTabel(String teks) {
        JLabel label = kecil(teks);
        label.setBorder(new EmptyBorder(10, 0, 0, 0));
        return label;
    }

    /** Label section kapital Inter semibold dengan spasi huruf. */
    public static JLabel labelKapital(String teks) {
        JLabel label = new JLabel(renggang(teks == null ? "" : teks.toUpperCase()));
        label.setFont(FONT_LABEL);
        label.setForeground(MUTED);
        // Sisa 6 px memberi ruang bagi spasi huruf yang digambar lebih lebar
        // daripada perkiraan FontMetrics.
        label.setBorder(new EmptyBorder(0, 0, 0, 6));
        return label;
    }

    /** Pil status kecil (badge) dengan latar transparan berwarna aksen. */
    public static JLabel badge(String teks, Color warna) {
        JLabel label = new JLabel(teks) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setOpaque(false);
        label.setFont(FONT_BADGE);
        label.setForeground(warna);
        label.setBorder(new EmptyBorder(4, 11, 4, 11));
        return label;
    }

    /**
     * Catatan kecil yang membungkus teks otomatis pada lebar tertentu.
     *
     * <p>Dipakai untuk keterangan panjang di dalam kartu agar tidak terpotong
     * ketika jendela berubah ukuran.</p>
     */
    public static javax.swing.JTextArea catatan(String teks, int lebar) {
        return areaBungkus(teks, lebar, FONT_KECIL, MUTED);
    }

    /** Paragraf berukuran normal yang membungkus teks otomatis. */
    public static javax.swing.JTextArea paragraf(String teks, int lebar) {
        return areaBungkus(teks, lebar, FONT_BADAN, TEXT_SEKUNDER);
    }

    /**
     * Badan teks untuk dialog (tiket, struk, detail transaksi).
     *
     * <p>Area ini transparan dan memakai warna teks primer yang sama dengan
     * komponen lain, sehingga menyatu dengan latar dialog.</p>
     */
    public static javax.swing.JTextArea areaDialog(String teks) {
        javax.swing.JTextArea area = new javax.swing.JTextArea(teks);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setFont(FONT_MONO);
        area.setForeground(TEXT);
        area.setBorder(null);
        area.setMargin(new Insets(0, 0, 0, 0));
        return area;
    }

    private static javax.swing.JTextArea areaBungkus(String teks, int lebar, Font font, Color warna) {
        javax.swing.JTextArea area = new javax.swing.JTextArea(teks);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(font);
        area.setForeground(warna);
        area.setBorder(null);
        area.setMargin(new Insets(0, 0, 0, 0));
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setSize(new Dimension(lebar, Integer.MAX_VALUE));
        Dimension ukuran = area.getPreferredSize();
        area.setPreferredSize(new Dimension(lebar, ukuran.height));
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, ukuran.height));
        return area;
    }

    public static JLabel angka(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_ANGKA);
        label.setForeground(PRIMARY);
        return label;
    }

    /** Komponen teks berkode warna untuk angka penting. */
    public static JLabel nilaiBesar(String teks, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_ANGKA);
        label.setForeground(warna);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    // ------------------------------------------------------------ input

    public static JTextField field(int kolom) {
        JTextField field = new Kotak(kolom);
        gayaInput(field);
        return field;
    }

    public static JPasswordField sandi(int kolom) {
        JPasswordField field = new KotakSandi(kolom);
        gayaInput(field);
        return field;
    }

    public static void gayaInput(JTextField field) {
        field.setOpaque(false);
        field.setFont(FONT_BADAN);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(SELEKSI);
        field.setSelectedTextColor(TEXT);
        // Latar digambar oleh paintComponent kotak; border hanya garis tepi.
        field.setBorder(new BorderBulat(null, BORDER, RADIUS_INPUT, new Insets(9, 12, 9, 12)));
    }

    /** Latar membulat untuk komponen input. */
    static void latarBulat(Graphics g, JComponent komponen) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(KARTU);
        g2.fillRoundRect(0, 0, komponen.getWidth() - 1, komponen.getHeight() - 1,
                RADIUS_INPUT, RADIUS_INPUT);
        g2.dispose();
    }

    /** Text field dengan latar membulat yang digambar sebelum teks. */
    public static class Kotak extends JTextField {

        private static final long serialVersionUID = 1L;

        public Kotak(int kolom) {
            super(kolom);
        }

        @Override
        protected void paintComponent(Graphics g) {
            latarBulat(g, this);
            super.paintComponent(g);
        }
    }

    /** Password field dengan latar membulat yang digambar sebelum teks. */
    public static class KotakSandi extends JPasswordField {

        private static final long serialVersionUID = 1L;

        public KotakSandi(int kolom) {
            super(kolom);
        }

        @Override
        protected void paintComponent(Graphics g) {
            latarBulat(g, this);
            super.paintComponent(g);
        }
    }

    // ----------------------------------------------------------- tombol

    public static JButton utama(String teks) {
        return new Tombol(teks, PRIMARY, PRIMARY_HOVER, PRIMARY_TEKAN, null, Color.WHITE);
    }

    public static JButton kedua(String teks) {
        return new Tombol(teks, KARTU, PANEL_GELAP, KARTU_2, BORDER, TEXT_SEKUNDER);
    }

    public static JButton bahaya(String teks) {
        return new Tombol(teks, new Color(0xB3, 0x26, 0x1E, 0),
                new Color(0xB3, 0x26, 0x1E, 22), new Color(0xB3, 0x26, 0x1E, 40),
                new Color(0xB3, 0x26, 0x1E, 110), DANGER);
    }

    /** Tombol utama merah pejal untuk tindakan merusak (hapus, batalkan). */
    public static JButton bahayaPejal(String teks) {
        return new Tombol(teks, DANGER, new Color(0x97, 0x1F, 0x19),
                new Color(0x7C, 0x19, 0x14), null, Color.WHITE);
    }

    /** Tombol pilihan untuk segmen dua opsi, mis. Tunai / QRIS. */
    public static JToggleButton pilihan(String teks) {
        return new TombolPilihan(teks);
    }

    /** Tombol pilihan: terisi hijau saat aktif, bergaris saat tidak. */
    public static class TombolPilihan extends JToggleButton {

        private static final long serialVersionUID = 1L;

        TombolPilihan(String teks) {
            super(teks);
            setUI(new BasicToggleButtonUI());
            setFont(FONT_TEBAL);
            setForeground(TEXT_SEKUNDER);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 12, 9, 12));
            getModel().addChangeListener(e -> repaint());
            pantauFokus(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean terpilih = isSelected();
            Color latar = terpilih ? PRIMARY
                    : getModel().isRollover() ? PANEL_GELAP : KARTU;
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS_INPUT, RADIUS_INPUT);
            if (!terpilih) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS_INPUT, RADIUS_INPUT);
            }
            g2.dispose();
            setForeground(terpilih ? Color.WHITE : TEXT_SEKUNDER);
            super.paintComponent(g);
        }
    }

    /** Tombol dengan sudut membulat, isi berlapis, dan status hover. */
    public static class Tombol extends JButton {

        private static final long serialVersionUID = 1L;

        private final Color isi;
        private final Color isiHover;
        private final Color isiTekan;
        private final Color garis;
        private final Color teksWarna;

        Tombol(String teks, Color isi, Color isiHover, Color isiTekan, Color garis, Color teksWarna) {
            super(teks);
            this.isi = isi;
            this.isiHover = isiHover;
            this.isiTekan = isiTekan;
            this.garis = garis;
            this.teksWarna = teksWarna;

            setUI(new BasicButtonUI());
            setFont(FONT_TEBAL);
            setForeground(teksWarna);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 18, 9, 18));
            getModel().addChangeListener(e -> repaint());
            addPropertyChangeListener("enabled", e -> perbaruiWarna());
        }

        private void perbaruiWarna() {
            boolean aktif = isEnabled();
            setForeground(aktif ? teksWarna : new Color(0x9A, 0xA8, 0xA3));
            setCursor(Cursor.getPredefinedCursor(aktif ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color latar = isi;
            if (!isEnabled()) {
                latar = new Color(0xED, 0xF1, 0xEF);
            } else if (getModel().isPressed()) {
                latar = isiTekan;
            } else if (getModel().isRollover()) {
                latar = isiHover;
            }
            if (latar.getAlpha() > 0) {
                g2.setColor(latar);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS_INPUT, RADIUS_INPUT);
            }
            Color tepi = isEnabled() ? garis : BORDER;
            if (tepi != null) {
                g2.setColor(tepi);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS_INPUT, RADIUS_INPUT);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Ikon garis 16 px untuk item sidebar, warnanya mengikuti teks tombol. */
    public static Icon ikonNav(String jenis) {
        return new IkonNav(jenis);
    }

    private static final class IkonNav implements Icon {

        private final String jenis;

        IkonNav(String jenis) {
            this.jenis = jenis;
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(c == null || c.getForeground() == null ? SIDEBAR_TEKS : c.getForeground());
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (jenis) {
                case "dashboard" -> {
                    for (int ix = 0; ix < 2; ix++) {
                        for (int iy = 0; iy < 2; iy++) {
                            g2.drawRoundRect(1 + ix * 8, 1 + iy * 8, 6, 6, 2, 2);
                        }
                    }
                }
                case "masuk" -> {
                    g2.drawLine(8, 1, 8, 9);
                    g2.drawLine(4, 6, 8, 10);
                    g2.drawLine(12, 6, 8, 10);
                    g2.drawLine(2, 14, 14, 14);
                }
                case "keluar" -> {
                    g2.drawLine(8, 10, 8, 2);
                    g2.drawLine(4, 6, 8, 2);
                    g2.drawLine(12, 6, 8, 2);
                    g2.drawLine(2, 14, 14, 14);
                }
                case "riwayat" -> {
                    g2.drawOval(2, 2, 12, 12);
                    g2.drawLine(8, 4, 8, 8);
                    g2.drawLine(8, 8, 11, 10);
                }
                case "slot" -> {
                    for (int ix = 0; ix < 3; ix++) {
                        g2.drawRoundRect(1 + ix * 5, 2, 4, 5, 1, 1);
                        g2.drawRoundRect(1 + ix * 5, 9, 4, 5, 1, 1);
                    }
                }
                case "petugas" -> {
                    g2.drawOval(5, 1, 6, 6);
                    g2.drawArc(2, 8, 12, 10, 20, 140);
                    g2.drawLine(2, 15, 14, 15);
                }
                case "tarif" -> {
                    g2.drawRoundRect(1, 5, 14, 9, 2, 2);
                    g2.drawLine(4, 9, 12, 9);
                    g2.drawLine(4, 12, 9, 12);
                }
                case "demo" -> {
                    // kilat: simbol mempercepat waktu pada mode demo
                    Polygon kilat = new Polygon(new int[] { 9, 4, 7, 6, 12, 8 },
                            new int[] { 1, 9, 9, 15, 7, 7 }, 6);
                    g2.fillPolygon(kilat);
                }
                default -> g2.drawOval(2, 2, 12, 12);
            }
            g2.dispose();
        }
    }

    /** Item navigasi sidebar berupa pil; aktif berarti terisi putih. */
    public static class TombolNav extends JButton {

        private static final long serialVersionUID = 1L;

        private boolean aktif;

        public TombolNav(String teks) {
            this(teks, null);
        }

        public TombolNav(String teks, Icon ikon) {
            // Spasi Plus Jakarta Sans sangat sempit; en-space menjaga keterbacaan.
            super(teks == null ? "" : teks.replace(" ", "\u2002"));
            setUI(new BasicButtonUI());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(FONT_NAV);
            setForeground(SIDEBAR_TEKS);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            if (ikon != null) {
                setIcon(ikon);
                setIconTextGap(10);
            }
            getModel().addChangeListener(e -> repaint());
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            setForeground(aktif ? SIDEBAR_TEKS : SIDEBAR_TEKS);
            setFont(aktif ? badan(14f, 600) : FONT_NAV);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (aktif) {
                g2.setColor(SIDEBAR_AKTIF);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS_INPUT, RADIUS_INPUT);
            } else if (getModel().isRollover()) {
                g2.setColor(SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS_INPUT, RADIUS_INPUT);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------ panel

    /** Kartu putih dengan garis tipis dan padding dalam. */
    public static JPanel kartu() {
        return new Kartu(RADIUS_KARTU, KARTU, BORDER, new Insets(18, 20, 18, 20));
    }

    /** Kartu besar untuk formulir utama (radius 16). */
    public static JPanel kartuBesar() {
        return new Kartu(RADIUS_PANEL, KARTU, BORDER, new Insets(26, 28, 26, 28));
    }

    /** Kotak kecil di dalam kartu (mis. petunjuk bantuan). */
    public static JPanel panelLembut() {
        return new Kartu(10, PANEL_GELAP, BORDER, new Insets(12, 14, 12, 14));
    }

    /**
     * Membungkus kartu agar tingginya mengikuti isi, bukan memenuhi sisa layar.
     * Dipakai pada halaman formulir supaya tidak menyisakan ruang kosong besar.
     */
    public static JPanel rapatAtas(Component isi) {
        JPanel wadah = new JPanel(new java.awt.BorderLayout());
        wadah.setOpaque(false);
        wadah.add(isi, java.awt.BorderLayout.NORTH);
        return wadah;
    }

    /** Varian di atas dengan lebar tetap, untuk kartu samping. */
    public static JPanel rapatAtas(Component isi, int lebar) {
        JPanel wadah = rapatAtas(isi);
        wadah.setPreferredSize(new Dimension(lebar, wadah.getPreferredSize().height));
        return wadah;
    }

    /** Latar aplikasi: putih bersih dengan sapuan sage sangat tipis di sudut. */
    public static class Latar extends JPanel {

        private static final long serialVersionUID = 1L;

        public Latar() {
            this(new java.awt.BorderLayout());
        }

        public Latar(LayoutManager layout) {
            super(layout);
            setOpaque(true);
            setBackground(BG);
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setColor(BG);
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.02f, h * 0.02f),
                    Math.max(w, h) * 0.45f, new float[] { 0f, 1f },
                    new Color[] { new Color(0xA4, 0xC6, 0xB8, 26),
                            new Color(0xA4, 0xC6, 0xB8, 0) }));
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    public static JPanel latar() {
        return new Latar();
    }

    public static JPanel latar(LayoutManager layout) {
        return new Latar(layout);
    }

    /** Kartu dengan latar membulat dan garis tipis. */
    public static class Kartu extends JPanel {

        private static final long serialVersionUID = 1L;

        private final int radius;
        private final Color isi;
        private final Color garis;

        public Kartu(int radius, Color isi, Color garis, Insets padding) {
            this.radius = radius;
            this.isi = isi;
            this.garis = garis;
            setOpaque(false);
            setBorder(new EmptyBorder(padding));
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 3; i >= 1; i--) {
                g2.setColor(new Color(31, 42, 38, 4 + i * 3));
                g2.fillRoundRect(i, i + 1, w - i * 2 - 1, h - i * 2 - 1, radius + i * 2, radius + i * 2);
            }
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
    }

    public static JPanel kartuStatistik(String judul, JLabel nilai, String catatan) {
        JPanel panel = new Kartu(RADIUS_KARTU, KARTU, BORDER, new Insets(16, 18, 16, 18));
        panel.setLayout(new java.awt.BorderLayout(0, 6));
        panel.add(labelKapital(judul), java.awt.BorderLayout.NORTH);
        nilai.setFont(FONT_ANGKA);
        panel.add(nilai, java.awt.BorderLayout.CENTER);
        panel.add(kecil(catatan), java.awt.BorderLayout.SOUTH);
        return panel;
    }

    /** Baris horizontal dengan jarak antar komponen. */
    public static JPanel baris(Component... komponen) {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component komponen1 : komponen) {
            panel.add(komponen1);
        }
        return panel;
    }

    /** Kolom vertikal dengan jarak tetap. */
    public static JPanel kolom(Component... komponen) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component komponen1 : komponen) {
            panel.add(komponen1);
            panel.add(javax.swing.Box.createVerticalStrut(10));
        }
        return panel;
    }

    /** Label kecil di atas komponen input, rata kiri dan selebar formulir. */
    public static JPanel berlabel(String label, Component input) {
        JPanel panel = new JPanel(new java.awt.BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        JLabel teks = labelKapital(label);
        teks.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(teks, java.awt.BorderLayout.NORTH);

        if (input instanceof JComponent) {
            JComponent komponen = (JComponent) input;
            komponen.setAlignmentX(Component.LEFT_ALIGNMENT);
            komponen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        }
        panel.add(input, java.awt.BorderLayout.CENTER);
        return panel;
    }

    // ----------------------------------------------------------- tabel

    public static JTable tabel(String... kolom) {
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int baris, int kolomTabel) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setFont(FONT_BADAN);
        tabel.setForeground(TEXT);
        tabel.setBackground(KARTU);
        tabel.setRowHeight(36);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(BORDER);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionBackground(SELEKSI);
        tabel.setSelectionForeground(TEXT);
        tabel.setFillsViewportHeight(true);
        tabel.setAutoCreateRowSorter(true);
        tabel.setDefaultRenderer(Object.class, new RenderBaris());

        JTableHeader header = tabel.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(KARTU_2);
        header.setForeground(TEXT_SEKUNDER);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderTabel());
        return tabel;
    }

    /** Renderer baris tabel: selang-seling putih dan abu sangat muda. */
    public static class RenderBaris extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, terpilih, fokus, baris, kolom);
            setFont(FONT_BADAN);
            setBorder(new EmptyBorder(0, 9, 0, 9));
            setHorizontalAlignment(SwingConstants.LEFT);
            if (terpilih) {
                setBackground(SELEKSI);
                setForeground(TEXT);
            } else {
                setBackground(baris % 2 == 0 ? KARTU : BARIS_GANJIL);
                setForeground(TEXT);
            }
            return this;
        }
    }

    /** Renderer header tabel: permukaan sekunder dan label Inter. */
    public static class HeaderTabel extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, terpilih, fokus, baris, kolom);
            setOpaque(true);
            setBackground(KARTU_2);
            setForeground(TEXT_SEKUNDER);
            setFont(FONT_LABEL);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    new EmptyBorder(0, 10, 0, 10)));
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }

    public static void isiTabel(JTable tabel, List<Object[]> data) {
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        model.setRowCount(0);
        for (Object[] baris : data) {
            model.addRow(baris);
        }
    }

    public static void kosongkanTabel(JTable tabel) {
        ((DefaultTableModel) tabel.getModel()).setRowCount(0);
    }

    /** Membungkus komponen (biasanya tabel) dengan scroll tipis bertema terang. */
    public static JScrollPane gulir(Component isi) {
        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(true);
        scroll.getViewport().setBackground(KARTU);
        scroll.setBackground(KARTU);
        for (JScrollBar bar : new JScrollBar[] { scroll.getVerticalScrollBar(), scroll.getHorizontalScrollBar() }) {
            bar.setUI(new GulirTipis());
            bar.setOpaque(false);
            bar.setBorder(null);
            bar.setUnitIncrement(16);
        }
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        return scroll;
    }

    /**
     * Membungkus halaman formulir agar tetap dapat dijangkau ketika jendela
     * diperkecil. Halaman bertabel tidak memakai ini karena tabel sudah
     * punya area gulir sendiri.
     */
    public static JScrollPane gulirHalaman(Component isi) {
        JScrollPane scroll = new JScrollPane(isi,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setUI(new GulirTipis());
        bar.setOpaque(false);
        bar.setBorder(null);
        bar.setUnitIncrement(16);
        bar.setPreferredSize(new Dimension(10, 0));
        return scroll;
    }

    /** Scrollbar tipis bertema terang tanpa tombol panah. */
    public static class GulirTipis extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xC7, 0xD3, 0xCE);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int orientasi) {
            return tombolKosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientasi) {
            return tombolKosong();
        }

        private JButton tombolKosong() {
            JButton tombol = new JButton();
            Dimension nol = new Dimension(0, 0);
            tombol.setPreferredSize(nol);
            tombol.setMinimumSize(nol);
            tombol.setMaximumSize(nol);
            tombol.setBorder(null);
            tombol.setFocusable(false);
            return tombol;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // Track transparan agar menyatu dengan kartu.
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? new Color(0xAE, 0xBC, 0xB6) : new Color(0xC7, 0xD3, 0xCE));
            int lebar = Math.min(r.width - 4, 7);
            int x = r.x + (r.width - lebar) / 2;
            g2.fillRoundRect(x, r.y + 2, lebar, Math.max(r.height - 4, 8), lebar, lebar);
            g2.dispose();
        }
    }

    /** Indeks baris terpilih yang sudah disesuaikan dengan pengurutan tabel. */
    public static int barisTerpilih(JTable tabel) {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? -1 : tabel.convertRowIndexToModel(baris);
    }

    // ---------------------------------------------------- komponen lain

    /** Menyelaraskan JFileChooser bawaan Swing dengan tema terang. */
    public static void gayaPemilihBerkas(javax.swing.JFileChooser chooser) {
        chooser.setBackground(KARTU);
        chooser.setForeground(TEXT);
        sisirKomponen(chooser);
    }

    private static void sisirKomponen(Component komponen) {
        if (komponen instanceof JComboBox) {
            gayaCombo((JComboBox<?>) komponen);
            return;
        } else if (komponen instanceof JTextField) {
            JTextField field = (JTextField) komponen;
            field.setOpaque(true);
            field.setBackground(PANEL_GELAP);
            field.setForeground(TEXT);
            field.setCaretColor(TEXT);
            field.setSelectionColor(SELEKSI);
            field.setSelectedTextColor(TEXT);
            field.setBorder(new BorderBulat(null, BORDER, RADIUS_INPUT, new Insets(6, 8, 6, 8)));
        } else if (komponen instanceof javax.swing.JToggleButton) {
            javax.swing.JToggleButton tombol = (javax.swing.JToggleButton) komponen;
            tombol.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
            tombol.setOpaque(true);
            tombol.setContentAreaFilled(true);
            tombol.setBackground(KARTU_2);
            tombol.setForeground(TEXT);
            tombol.setFocusPainted(false);
        } else if (komponen instanceof JButton) {
            JButton tombol = (JButton) komponen;
            tombol.setUI(new BasicButtonUI());
            tombol.setOpaque(true);
            tombol.setContentAreaFilled(true);
            tombol.setBackground(KARTU_2);
            tombol.setForeground(TEXT);
            tombol.setFocusPainted(false);
            tombol.setBorder(new EmptyBorder(6, 14, 6, 14));
        } else if (komponen instanceof JLabel) {
            ((JLabel) komponen).setForeground(TEXT);
        } else if (komponen instanceof JList) {
            JList<?> daftar = (JList<?>) komponen;
            daftar.setBackground(KARTU);
            daftar.setForeground(TEXT);
            daftar.setSelectionBackground(SELEKSI);
            daftar.setSelectionForeground(TEXT);
        } else if (komponen instanceof JScrollPane) {
            JScrollPane scroll = (JScrollPane) komponen;
            scroll.setBackground(KARTU);
            scroll.getViewport().setBackground(PANEL_GELAP);
        } else if (komponen instanceof JScrollBar) {
            JScrollBar bar = (JScrollBar) komponen;
            bar.setUI(new GulirTipis());
            bar.setOpaque(false);
            bar.setBorder(null);
        } else if (komponen instanceof JComponent) {
            ((JComponent) komponen).setBackground(KARTU);
        }
        if (komponen instanceof java.awt.Container) {
            for (Component anak : ((java.awt.Container) komponen).getComponents()) {
                sisirKomponen(anak);
            }
        }
    }

    /** Gaya combo box terang dengan panah datar. */
    public static void gayaCombo(JComboBox<?> combo) {
        combo.setOpaque(false);
        combo.setFont(FONT_BADAN);
        combo.setForeground(TEXT);
        combo.setBackground(KARTU);
        combo.setBorder(new BorderBulat(null, BORDER, RADIUS_INPUT, new Insets(4, 10, 4, 4)));
        combo.setUI(new ComboDatar());
        combo.setRenderer(new RenderCombo(combo.getRenderer()));
    }

    public static class ComboDatar extends BasicComboBoxUI {

        @Override
        protected JButton createArrowButton() {
            JButton tombol = new JButton("\u25BE");
            tombol.setFont(new Font(Font.DIALOG, Font.PLAIN, 10));
            tombol.setForeground(MUTED);
            tombol.setBackground(KARTU);
            tombol.setOpaque(false);
            tombol.setContentAreaFilled(false);
            tombol.setBorderPainted(false);
            tombol.setFocusable(false);
            tombol.setBorder(new EmptyBorder(0, 4, 0, 8));
            tombol.setPreferredSize(new Dimension(24, 24));
            return tombol;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(KARTU);
            g2.fillRoundRect(0, 0, comboBox.getWidth() - 1, comboBox.getHeight() - 1,
                    RADIUS_INPUT, RADIUS_INPUT);
            g2.dispose();
        }
    }

    private static final class RenderCombo implements ListCellRenderer<Object> {

        private final ListCellRenderer<Object> asli;

        @SuppressWarnings("unchecked")
        RenderCombo(ListCellRenderer<?> asli) {
            this.asli = (ListCellRenderer<Object>) asli;
        }

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks,
                boolean terpilih, boolean fokus) {
            Component komponen = asli.getListCellRendererComponent(list, nilai, indeks, terpilih, fokus);
            komponen.setFont(FONT_BADAN);
            if (terpilih && indeks >= 0) {
                komponen.setBackground(SELEKSI);
                komponen.setForeground(TEXT);
            } else {
                komponen.setBackground(KARTU);
                komponen.setForeground(TEXT);
            }
            if (komponen instanceof JComponent) {
                ((JComponent) komponen).setOpaque(true);
            }
            if (komponen instanceof JLabel) {
                ((JLabel) komponen).setBorder(new EmptyBorder(5, 9, 5, 9));
            }
            return komponen;
        }
    }

    /** Gaya checkbox terang dengan ikon centang gambar sendiri. */
    public static void gayaCek(JCheckBox cek) {
        cek.setOpaque(false);
        cek.setFont(FONT_BADAN);
        cek.setForeground(TEXT_SEKUNDER);
        cek.setFocusPainted(false);
        cek.setIcon(new IkonCek(false));
        cek.setSelectedIcon(new IkonCek(true));
        cek.setIconTextGap(8);
        cek.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static final class IkonCek implements Icon {

        private final boolean terpilih;

        IkonCek(boolean terpilih) {
            this.terpilih = terpilih;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(terpilih ? PRIMARY : KARTU);
            g2.fillRoundRect(1, 1, 14, 14, 5, 5);
            g2.setColor(terpilih ? PRIMARY : new Color(0xB9, 0xC6, 0xC1));
            g2.drawRoundRect(1, 1, 14, 14, 5, 5);
            if (terpilih) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[] { 4, 7, 12 }, new int[] { 8, 11, 5 }, 3);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }

    /** Gaya spinner terang dengan tombol panah datar. */
    public static void gayaSpinner(JSpinner spinner) {
        spinner.setOpaque(false);
        spinner.setBorder(new BorderBulat(KARTU, BORDER, RADIUS_INPUT, new Insets(3, 4, 3, 4)));
        spinner.setUI(new SpinnerDatar());
        if (spinner.getEditor() instanceof JComponent) {
            ((JComponent) spinner.getEditor()).setOpaque(false);
        }
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {
            JTextField field = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
            field.setOpaque(false);
            field.setForeground(TEXT);
            field.setCaretColor(TEXT);
            field.setFont(FONT_BADAN);
            field.setHorizontalAlignment(JTextField.LEFT);
            field.setBorder(new EmptyBorder(5, 8, 5, 4));
            field.setSelectionColor(SELEKSI);
            field.setSelectedTextColor(TEXT);
        }
    }

    public static class SpinnerDatar extends BasicSpinnerUI {

        @Override
        protected Component createNextButton() {
            return panah("\u25B4", true);
        }

        @Override
        protected Component createPreviousButton() {
            return panah("\u25BE", false);
        }

        private Component panah(String glyph, boolean naik) {
            JButton tombol = new JButton(new IkonPanah(naik));
            tombol.setOpaque(false);
            tombol.setContentAreaFilled(false);
            tombol.setBorderPainted(false);
            tombol.setFocusable(false);
            tombol.setBorder(new EmptyBorder(0, 0, 0, 6));
            tombol.setPreferredSize(new Dimension(22, 0));
            if (naik) {
                installNextButtonListeners(tombol);
            } else {
                installPreviousButtonListeners(tombol);
            }
            return tombol;
        }
    }

    private static final class IkonPanah implements Icon {

        private final boolean naik;

        IkonPanah(boolean naik) {
            this.naik = naik;
        }

        @Override
        public int getIconWidth() {
            return 8;
        }

        @Override
        public int getIconHeight() {
            return 5;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(MUTED);
            int[] xs = { x, x + 7, x + 3 };
            int[] ys = naik ? new int[] { y + 4, y + 4, y } : new int[] { y, y, y + 4 };
            g2.fillPolygon(xs, ys, 3);
            g2.dispose();
        }
    }

    /** Kotak input membulat: mengisi latar dan menggambar garis tepi. */
    public static class BorderBulat extends AbstractBorder {

        private static final long serialVersionUID = 1L;

        private final Color isi;
        private final Color garis;
        private final int radius;
        private final Insets padding;

        public BorderBulat(Color isi, Color garis, int radius, Insets padding) {
            this.isi = isi;
            this.garis = garis;
            this.radius = radius;
            this.padding = padding;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isi != null && isi.getAlpha() > 0) {
                g2.setColor(isi);
                g2.fillRoundRect(x, y, w - 1, h - 1, radius, radius);
            }
            if (garis != null) {
                g2.setColor(c != null && c.hasFocus() ? PRIMARY : garis);
                g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(padding.top, padding.left, padding.bottom, padding.right);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(padding.top, padding.left, padding.bottom, padding.right);
            return insets;
        }
    }

    /** Logo vektor Eparking: kotak membulat gradien dengan huruf P. */
    public static class IkonMerek extends JLabel {

        private static final long serialVersionUID = 1L;

        private final int ukuran;

        public IkonMerek(int ukuran) {
            this.ukuran = ukuran;
            setOpaque(false);
            setPreferredSize(new Dimension(ukuran, ukuran));
            setMinimumSize(new Dimension(ukuran, ukuran));
            setMaximumSize(new Dimension(ukuran, ukuran));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, PRIMARY_HOVER, ukuran, ukuran, PRIMARY_TEKAN));
            g2.fillRoundRect(0, 0, ukuran - 1, ukuran - 1, 12, 12);
            g2.setColor(new Color(255, 255, 255, 40));
            g2.drawRoundRect(0, 0, ukuran - 1, ukuran - 1, 12, 12);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(Math.max(2f, ukuran * 0.11f), BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            double x = ukuran * 0.34;
            double y = ukuran * 0.24;
            double tinggi = ukuran * 0.52;
            double lebarLengkung = ukuran * 0.34;
            g2.drawLine((int) Math.round(x), (int) Math.round(y), (int) Math.round(x),
                    (int) Math.round(y + tinggi));
            g2.draw(new Arc2D.Double(x - lebarLengkung / 2, y, lebarLengkung, tinggi * 0.56, 90, -180,
                    Arc2D.OPEN));
            g2.dispose();
        }
    }

    /** Avatar bulat berisi inisial nama petugas. */
    public static JLabel avatar(String nama, int ukuran) {
        String inisial = nama == null || nama.isBlank() ? "?" : nama.trim().substring(0, 1).toUpperCase();
        JLabel label = new JLabel("") {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, PRIMARY_HOVER, w, h, PRIMARY_TEKAN));
                g2.fillOval(0, 0, w, h);
                g2.setColor(new Color(255, 255, 255, 46));
                g2.drawOval(0, 0, w - 1, h - 1);

                // Inisial digambar manual supaya benar-benar di tengah lingkaran:
                // perataan bawaan JLabel memakai kotak teks, bukan kotak glyph.
                Font f = getFont();
                GlyphVector gv = f.createGlyphVector(g2.getFontRenderContext(), inisial);
                Rectangle2D tinta = gv.getVisualBounds();
                float x = (float) ((w - tinta.getWidth()) / 2f - tinta.getX());
                float y = (float) ((h - tinta.getHeight()) / 2f - tinta.getY());
                g2.setFont(f);
                g2.setColor(getForeground());
                g2.drawGlyphVector(gv, x, y);
                g2.dispose();
            }
        };
        label.setOpaque(false);
        label.setFont(badan(13f, 600));
        label.setForeground(Color.WHITE);
        Dimension dimensi = new Dimension(ukuran, ukuran);
        label.setPreferredSize(dimensi);
        label.setMinimumSize(dimensi);
        label.setMaximumSize(dimensi);
        return label;
    }

    // ----------------------------------------------------------- format

    /**
     * Membaca input uang yang longgar ("4000", "4.000", "Rp 4.000").
     *
     * @throws ValidasiException bila kosong, negatif, atau bukan angka
     */
    public static long bacaUang(String teks) throws ValidasiException {
        if (teks == null || teks.isBlank()) {
            throw new ValidasiException("Nilai uang wajib diisi.");
        }
        if (teks.contains("-")) {
            throw new ValidasiException("Nilai uang tidak boleh negatif.");
        }
        String bersih = teks.replaceAll("[^0-9]", "");
        if (bersih.isEmpty()) {
            throw new ValidasiException("Nilai uang harus berupa angka.");
        }
        try {
            return Long.parseLong(bersih);
        } catch (NumberFormatException e) {
            throw new ValidasiException("Nilai uang terlalu besar.");
        }
    }

    public static String waktu(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(FORMAT_WAKTU);
    }

    // ====================================================== palet terang (login)

    /** Latar putih untuk halaman bertema terang. */
    public static final Color TERANG = new Color(0xFFFFFF);
    /** Sage sebagai latar panel merek pada layar login. */
    public static final Color SAGE = new Color(0xA4C6B8);
    /** Hijau tua untuk aksen ilustrasi dan bidang kontras di atas sage. */
    public static final Color HIJAU = new Color(0x2F5D50);
    /** Merah burgundy untuk badan mobil pada ilustrasi. */
    public static final Color BURGUNDY = new Color(0x8D2438);
    /** Krem untuk jendela mobil dan garis pembatas. */
    public static final Color KREM = new Color(0xF7F1E6);
    /** Teks utama pada latar putih atau sage (kontras 12:1 dan 7:1). */
    public static final Color TEKS_GELAP = new Color(0x22302B);
    /** Teks sekunder pada latar putih (kontras 5,6:1). */
    public static final Color TEKS_GELAP_2 = new Color(0x5C6A64);
    /** Garis bawah input yang belum aktif. */
    public static final Color GARIS = new Color(0xD5DDD9);
    /** Turunan hijau tua untuk status tombol utama. */
    public static final Color HIJAU_HOVER = new Color(0x264A40);
    public static final Color HIJAU_TEKAN = new Color(0x1E3B33);
    /** Tombol nonaktif pada tema terang. */
    public static final Color CTA_MATI = new Color(0xC9CFCC);
    /** Warna galat yang tetap lolos kontras di latar putih (6,4:1). */
    public static final Color GALAT = new Color(0xB3261E);

    /** Input tema terang dengan garis bawah saja. */
    public static JTextField fieldGaris(int kolom) {
        return new KotakGaris(kolom);
    }

    /** Password field tema terang dengan garis bawah saja. */
    public static JPasswordField sandiGaris(int kolom) {
        return new KotakSandiGaris(kolom);
    }

    private static void gayaGaris(JTextField field, Color warnaTeks) {
        field.setOpaque(false);
        field.setFont(FONT_BADAN.deriveFont(14f));
        field.setForeground(warnaTeks);
        field.setCaretColor(warnaTeks);
        field.setSelectionColor(SAGE);
        field.setSelectedTextColor(TEKS_GELAP);
        field.setBorder(new EmptyBorder(7, 1, 7, 1));
    }

    /** Garis bawah yang menebal saat fokus dan memerah saat isian bermasalah. */
    static void garisBawah(Graphics g, JComponent komponen) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean fokus = komponen.hasFocus();
        boolean galat = Boolean.TRUE.equals(komponen.getClientProperty("galat"));
        int tebal = (fokus || galat) ? 2 : 1;
        g2.setColor(galat ? GALAT : fokus ? TEKS_GELAP : GARIS);
        g2.fillRect(0, komponen.getHeight() - tebal, komponen.getWidth(), tebal);
        g2.dispose();
    }

    /** Menandai sebuah isian sedang galat agar garis bawahnya berwarna merah. */
    public static void tandaiGalat(JTextField field, boolean galat) {
        field.putClientProperty("galat", galat);
        field.repaint();
    }

    /** Kotak centang minimalis dengan kotak membulat dan tanda centang sendiri. */
    public static JCheckBox kotakCentang(String teks) {
        JCheckBox kotak = new JCheckBox(teks);
        kotak.setOpaque(false);
        kotak.setFont(FONT_BADAN.deriveFont(12f));
        kotak.setForeground(TEKS_GELAP_2);
        kotak.setFocusPainted(false);
        kotak.setIcon(new IkonKotak(false));
        kotak.setSelectedIcon(new IkonKotak(true));
        kotak.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        kotak.setBorder(new EmptyBorder(0, 0, 1, 0));
        kotak.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                kotak.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TEKS_GELAP));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                kotak.setBorder(new EmptyBorder(0, 0, 1, 0));
            }
        });
        return kotak;
    }

    private static final class IkonKotak implements Icon {

        private final boolean terisi;

        IkonKotak(boolean terisi) {
            this.terisi = terisi;
        }

        @Override
        public int getIconWidth() {
            return 17;
        }

        @Override
        public int getIconHeight() {
            return 17;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(terisi ? HIJAU : TERANG);
            g2.fillRoundRect(x, y, 14, 14, 5, 5);
            g2.setColor(terisi ? HIJAU : new Color(0x93A39D));
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawRoundRect(x, y, 14, 14, 5, 5);
            if (terisi) {
                g2.setColor(TERANG);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 4, y + 7, x + 6, y + 10);
                g2.drawLine(x + 6, y + 10, x + 11, y + 4);
            }
            g2.dispose();
        }
    }

    private static void pantauFokus(JComponent komponen) {
        komponen.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                komponen.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                komponen.repaint();
            }
        });
    }

    public static class KotakGaris extends JTextField {

        private static final long serialVersionUID = 1L;

        public KotakGaris(int kolom) {
            super(kolom);
            gayaGaris(this, TEKS_GELAP);
            pantauFokus(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            garisBawah(g, this);
        }
    }

    public static class KotakSandiGaris extends JPasswordField {

        private static final long serialVersionUID = 1L;

        public KotakSandiGaris(int kolom) {
            super(kolom);
            gayaGaris(this, TEKS_GELAP);
            pantauFokus(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            garisBawah(g, this);
        }
    }

    /** Tombol kapsul untuk halaman bertema terang. */
    public static JButton tombolPil(String teks) {
        return new TombolPil(teks);
    }

    public static class TombolPil extends JButton {

        private static final long serialVersionUID = 1L;

        public TombolPil(String teks) {
            super(teks);
            setUI(new BasicButtonUI());
            setFont(FONT_TEBAL.deriveFont(13f));
            setForeground(TERANG);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 28, 11, 28));
            getModel().addChangeListener(e -> repaint());
            addPropertyChangeListener("enabled", e -> perbaruiPenampilan());
            pantauFokus(this);
        }

        private void perbaruiPenampilan() {
            boolean aktif = isEnabled();
            setForeground(aktif ? TERANG : new Color(0x6E7572));
            setCursor(Cursor.getPredefinedCursor(aktif ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color isi = !isEnabled() ? CTA_MATI
                    : getModel().isPressed() ? HIJAU_TEKAN
                            : getModel().isRollover() ? HIJAU_HOVER : HIJAU;
            int radius = getHeight();
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (isFocusOwner()) {
                g2.setColor(TERANG);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
