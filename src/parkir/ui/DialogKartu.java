package parkir.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 * Dialog bergaya kartu putih: ikon di dalam lingkaran pastel, judul tebal,
 * keterangan abu-abu, lalu tombol aksi sejajar. Warna dan tipografi mengikuti
 * {@link Tema} agar serasi dengan halaman lain.
 *
 * <p>Dipakai untuk seluruh dialog aplikasi: konfirmasi, pesan informasi,
 * pesan berhasil, peringatan, rincian transaksi, dan masukan teks. Semua
 * memakai bingkai yang sama sehingga tidak ada lagi kotak bawaan sistem
 * operasi.</p>
 */
public final class DialogKartu {

    /** Lebar teks di dalam kartu, di luar padding. */
    private static final int LEBAR_ISI = 360;

    /** Lebar blok rincian monospasi. */
    private static final int LEBAR_RINCIAN = 400;

    /** Ruang untuk bayangan di sekeliling kartu. */
    private static final int PAD = 14;

    private static final int RADIUS_KARTU = 22;

    /** Jenis ikon dan warna pastel yang menyertainya. */
    private enum Jenis {
        TANYA, BAHAYA, INFO, SUKSES, PERINGATAN
    }

    private DialogKartu() {
    }

    // -------------------------------------------------------- konfirmasi

    /** Konfirmasi biasa dengan ikon tanya dan tombol utama hijau. */
    public static boolean konfirmasi(Component induk, String judul, String pesan, String labelYa) {
        return buka(induk, Jenis.TANYA, judul, teks(pesan, LEBAR_ISI, 0.16f, false),
                labelYa, "Batal", true, null).disetujui;
    }

    /** Konfirmasi untuk tindakan merusak: ikon seru dan tombol utama merah. */
    public static boolean bahaya(Component induk, String judul, String pesan, String labelYa) {
        return buka(induk, Jenis.BAHAYA, judul, teks(pesan, LEBAR_ISI, 0.16f, false),
                labelYa, "Batal", false, null).disetujui;
    }

    // -------------------------------------------------------------- pesan

    /** Pesan informasi dengan ikon "i" pastel teal. */
    public static void info(Component induk, String judul, String pesan) {
        buka(induk, Jenis.INFO, judul, teks(pesan, LEBAR_ISI, 0.16f, false),
                "Mengerti", null, true, null);
    }

    /** Pesan berhasil dengan ikon centang pastel hijau. */
    public static void sukses(Component induk, String judul, String pesan) {
        buka(induk, Jenis.SUKSES, judul, teks(pesan, LEBAR_ISI, 0.16f, false),
                "Mengerti", null, true, null);
    }

    /** Pesan peringatan/galat dengan ikon seru pastel kuning. */
    public static void galat(Component induk, String judul, String pesan) {
        buka(induk, Jenis.PERINGATAN, judul, teks(pesan, LEBAR_ISI, 0.16f, false),
                "Mengerti", null, true, null);
    }

    // ------------------------------------------------------------ rincian

    /**
     * Rincian transaksi: kalimat pembuka, blok monospasi di dalam kotak lembut,
     * lalu kalimat penutup. Bagian pembuka atau penutup boleh {@code null}.
     */
    public static void rincian(Component induk, String judul, String pembuka, String baris,
            String penutup) {
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setAlignmentX(Component.CENTER_ALIGNMENT);

        if (pembuka != null && !pembuka.isBlank()) {
            isi.add(teks(pembuka, LEBAR_RINCIAN, 0.16f, false));
            isi.add(Box.createVerticalStrut(12));
        }

        JTextArea area = new JTextArea(baris);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setFont(Tema.FONT_MONO);
        area.setForeground(Tema.TEXT);
        area.setBorder(null);
        area.setMargin(new Insets(0, 0, 0, 0));

        JPanel kotak = new Tema.Kartu(10, Tema.PANEL_GELAP, Tema.BORDER,
                new Insets(14, 16, 14, 16));
        kotak.setLayout(new BorderLayout());
        kotak.add(area, BorderLayout.CENTER);
        kotak.setAlignmentX(Component.CENTER_ALIGNMENT);
        isi.add(kotak);

        if (penutup != null && !penutup.isBlank()) {
            isi.add(Box.createVerticalStrut(12));
            isi.add(teks(penutup, LEBAR_RINCIAN, 0.16f, false));
        }

        buka(induk, Jenis.INFO, judul, isi, "Mengerti", null, true, null);
    }

    // ------------------------------------------------------------ masukan

    /**
     * Meminta satu baris teks. Mengembalikan isi yang sudah dirapikan, atau
     * {@code null} bila pengguna membatalkan.
     */
    public static String masukan(Component induk, String judul, String pesan, String nilaiAwal) {
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setAlignmentX(Component.CENTER_ALIGNMENT);

        isi.add(teks(pesan, LEBAR_ISI, 0.16f, false));
        isi.add(Box.createVerticalStrut(14));

        JTextField field = Tema.field(20);
        field.setText(nilaiAwal == null ? "" : nilaiAwal);
        Dimension ukuran = new Dimension(LEBAR_ISI, 40);
        field.setPreferredSize(ukuran);
        field.setMinimumSize(ukuran);
        field.setMaximumSize(ukuran);
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        isi.add(field);

        Kartu kartu = buka(induk, Jenis.TANYA, judul, isi, "Lanjutkan", "Batal", true, field);
        return kartu.disetujui ? field.getText().trim() : null;
    }

    // ------------------------------------------------------------- bingkai

    private static Kartu buka(Component induk, Jenis jenis, String judul, JComponent isi,
            String labelUtama, String labelBatal, boolean fokusUtama, JComponent fokusAwal) {
        Window pemilik = induk instanceof Window ? (Window) induk
                : induk == null ? null : SwingUtilities.getWindowAncestor(induk);
        JDialog dialog = new JDialog(pemilik, judul, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setResizable(false);

        boolean tembus = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().isWindowTranslucencySupported(
                        GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
        if (tembus) {
            dialog.setBackground(new Color(0, 0, 0, 0));
            dialog.getRootPane().setOpaque(false);
        }

        Kartu kartu = new Kartu(dialog, jenis, judul, isi, labelUtama, labelBatal, tembus);
        dialog.setContentPane(kartu);
        dialog.pack();
        dialog.setLocationRelativeTo(pemilik);

        JButton utama = kartu.tombolUtama;
        JButton batal = kartu.tombolBatal;
        JButton fokus = fokusAwal != null ? null : fokusUtama ? utama : batal;
        boolean bawaanBatal = jenis == Jenis.BAHAYA && batal != null;
        dialog.getRootPane().setDefaultButton(bawaanBatal ? batal : utama);
        kartu.pasangEscape();

        SwingUtilities.invokeLater(() -> {
            if (fokusAwal != null) {
                fokusAwal.requestFocusInWindow();
            } else if (fokus != null) {
                fokus.requestFocusInWindow();
            }
        });
        dialog.setVisible(true);
        return kartu;
    }

    // ---------------------------------------------------------------- kartu

    private static final class Kartu extends JPanel {

        private static final long serialVersionUID = 1L;

        private final JDialog dialog;

        final JButton tombolUtama;
        final JButton tombolBatal;

        boolean disetujui;

        Kartu(JDialog dialog, Jenis jenis, String judul, JComponent isi, String labelUtama,
                String labelBatal, boolean tembus) {
            this.dialog = dialog;
            setOpaque(!tembus);
            if (!tembus) {
                setBackground(Tema.BG);
            }
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(PAD, PAD, PAD, PAD));

            tombolUtama = jenis == Jenis.BAHAYA
                    ? Tema.bahayaPejal(labelUtama)
                    : Tema.utama(labelUtama);
            tombolBatal = labelBatal == null ? null : Tema.kedua(labelBatal);
            tombolUtama.addActionListener(e -> tutup(true));
            if (tombolBatal != null) {
                tombolBatal.addActionListener(e -> tutup(false));
            }

            JPanel wadah = new JPanel();
            wadah.setOpaque(false);
            wadah.setLayout(new BoxLayout(wadah, BoxLayout.Y_AXIS));
            wadah.setBorder(new EmptyBorder(8, 30, 26, 30));

            JPanel kepala = new JPanel(new BorderLayout());
            kepala.setOpaque(false);
            kepala.setAlignmentX(Component.CENTER_ALIGNMENT);
            kepala.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            JButton tutup = new TombolTutup();
            tutup.addActionListener(e -> tutup(false));
            kepala.add(tutup, BorderLayout.EAST);
            wadah.add(kepala);

            wadah.add(new Lencana(jenis));
            wadah.add(Box.createVerticalStrut(14));

            wadah.add(teks(judul, LEBAR_ISI, 0.04f, true, Tema.TEXT,
                    Tema.FONT_JUDUL.deriveFont(20f)));
            wadah.add(Box.createVerticalStrut(7));
            wadah.add(isi);
            wadah.add(Box.createVerticalStrut(22));

            JPanel tombol = new JPanel(labelBatal == null ? new BorderLayout()
                    : new GridLayout(1, 2, 12, 0));
            tombol.setOpaque(false);
            tombol.setAlignmentX(Component.CENTER_ALIGNMENT);
            tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            if (labelBatal == null) {
                tombol.add(tombolUtama, BorderLayout.CENTER);
            } else if (jenis == Jenis.BAHAYA) {
                tombol.add(tombolUtama);
                tombol.add(tombolBatal);
            } else {
                tombol.add(tombolBatal);
                tombol.add(tombolUtama);
            }
            wadah.add(tombol);

            add(wadah, BorderLayout.CENTER);
        }

        private void tutup(boolean setuju) {
            disetujui = setuju;
            dialog.dispose();
        }

        void pasangEscape() {
            dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "batal");
            dialog.getRootPane().getActionMap().put("batal", new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    tutup(false);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x = PAD;
            int y = PAD;
            int lebar = getWidth() - 2 * PAD;
            int tinggi = getHeight() - 2 * PAD;

            // bayangan lembut berlapis di sekeliling kartu
            for (int i = 8; i >= 1; i--) {
                g2.setColor(new Color(31, 42, 38, 6));
                g2.fillRoundRect(x - i, y - i + 4, lebar + 2 * i, tinggi + 2 * i,
                        RADIUS_KARTU + i * 2, RADIUS_KARTU + i * 2);
            }

            g2.setColor(Tema.KARTU);
            g2.fillRoundRect(x, y, lebar, tinggi, RADIUS_KARTU, RADIUS_KARTU);
            g2.setColor(Tema.BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, lebar - 1, tinggi - 1, RADIUS_KARTU, RADIUS_KARTU);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ potongan

    /**
     * Teks yang dibungkus otomatis dan rata tengah. Lebarnya dikunci agar
     * kartu tidak melebar mengikuti panjang kalimat.
     */
    private static JTextPane teks(String teks, int lebar, float spasi, boolean tebal) {
        return teks(teks, lebar, spasi, tebal, Tema.MUTED, Tema.FONT_BADAN);
    }

    private static JTextPane teks(String teks, int lebar, float spasi, boolean tebal,
            Color warna, Font font) {
        JTextPane pane = new JTextPane();
        // Spasi biasa Plus Jakarta Sans hanya sekitar 2 px di ukuran 13 px
        // sehingga kata tampak menempel; en spasi membuat kalimat tetap terbaca.
        pane.setText(tebal ? teks : teks.replace(' ', '\u2002'));
        SimpleAttributeSet gaya = new SimpleAttributeSet();
        StyleConstants.setFontFamily(gaya, font.getFamily());
        StyleConstants.setFontSize(gaya, font.getSize());
        StyleConstants.setBold(gaya, tebal);
        StyleConstants.setForeground(gaya, warna);
        StyleConstants.setAlignment(gaya, StyleConstants.ALIGN_CENTER);
        StyleConstants.setLineSpacing(gaya, spasi);
        StyledDocument dokumen = pane.getStyledDocument();
        dokumen.setCharacterAttributes(0, dokumen.getLength(), gaya, true);
        dokumen.setParagraphAttributes(0, dokumen.getLength(), gaya, true);
        pane.setEditable(false);
        pane.setFocusable(false);
        pane.setOpaque(false);
        pane.setBorder(null);
        pane.setMargin(new Insets(0, 0, 0, 0));

        pane.setSize(new Dimension(lebar, Short.MAX_VALUE));
        int tinggi = pane.getPreferredSize().height;
        Dimension ukuran = new Dimension(lebar, tinggi);
        pane.setPreferredSize(ukuran);
        pane.setMinimumSize(ukuran);
        pane.setMaximumSize(ukuran);
        pane.setAlignmentX(Component.CENTER_ALIGNMENT);
        return pane;
    }

    /** Tombol silang di pojok kanan atas. */
    private static final class TombolTutup extends JButton {

        private static final long serialVersionUID = 1L;

        TombolTutup() {
            setUI(new BasicButtonUI());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(32, 32));
            setToolTipText("Tutup");
            getModel().addChangeListener(e -> repaint());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover()) {
                g2.setColor(Tema.PANEL_GELAP);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            int r = 5;
            g2.setColor(Tema.TEXT_SEKUNDER);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - r, cy - r, cx + r, cy + r);
            g2.drawLine(cx + r, cy - r, cx - r, cy + r);
            g2.dispose();
        }
    }

    /**
     * Lingkaran pastel dengan simbol sesuai jenis dialog: tanda tanya, huruf i,
     * centang, atau tanda seru.
     */
    private static final class Lencana extends JComponent {

        private static final long serialVersionUID = 1L;

        private final Jenis jenis;

        Lencana(Jenis jenis) {
            this.jenis = jenis;
            Dimension ukuran = new Dimension(56, 56);
            setPreferredSize(ukuran);
            setMinimumSize(ukuran);
            setMaximumSize(ukuran);
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int d = Math.min(getWidth(), getHeight());
            int x = (getWidth() - d) / 2;
            int y = (getHeight() - d) / 2;

            Color latar = switch (jenis) {
                case TANYA, SUKSES -> Tema.PASTEL_HIJAU;
                case INFO -> Tema.PASTEL_TEAL;
                case PERINGATAN -> Tema.PASTEL_KUNING;
                case BAHAYA -> Tema.PASTEL_MERAH;
            };
            Color aksen = switch (jenis) {
                case TANYA, SUKSES -> Tema.PRIMARY;
                case INFO -> Tema.CYAN;
                case PERINGATAN -> Tema.PERINGATAN;
                case BAHAYA -> Tema.DANGER;
            };

            g2.setColor(latar);
            g2.fillOval(x, y, d, d);

            int cx = x + d / 2;
            int cy = y + d / 2;
            g2.setColor(aksen);

            switch (jenis) {
                case SUKSES -> {
                    g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND));
                    g2.drawLine(cx - 9, cy + 1, cx - 3, cy + 7);
                    g2.drawLine(cx - 3, cy + 7, cx + 10, cy - 8);
                }
                case INFO -> {
                    g2.fillOval(cx - 2, cy - 12, 5, 5);
                    g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND));
                    g2.drawLine(cx, cy - 3, cx, cy + 10);
                }
                case PERINGATAN, BAHAYA -> {
                    g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND));
                    g2.drawLine(cx, cy - 11, cx, cy + 2);
                    g2.fillOval(cx - 3, cy + 8, 6, 6);
                }
                case TANYA -> {
                    g2.setFont(Tema.FONT_JUDUL.deriveFont(Font.BOLD, 28f));
                    FontMetrics fm = g2.getFontMetrics();
                    String tanda = "?";
                    g2.drawString(tanda, cx - fm.stringWidth(tanda) / 2,
                            cy + (fm.getAscent() - fm.getDescent()) / 2);
                }
            }
            g2.dispose();
        }
    }
}
