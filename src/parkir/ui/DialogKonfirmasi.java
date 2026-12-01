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
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 * Dialog konfirmasi bergaya kartu putih: ikon di dalam lingkaran lembut,
 * judul tebal, keterangan abu-abu, lalu dua tombol sejajar. Warna dan
 * tipografi mengikuti {@link Tema} agar serasi dengan halaman lain.
 *
 * <p>Dipakai untuk menggantikan {@code JOptionPane.showConfirmDialog} pada
 * seluruh aplikasi. Varian {@link #bahaya} memberi ikon seru dan tombol merah
 * untuk tindakan yang tidak dapat dibatalkan.</p>
 */
public final class DialogKonfirmasi {

    /** Lebar teks di dalam kartu, di luar padding. */
    private static final int LEBAR_ISI = 360;

    /** Ruang untuk bayangan di sekeliling kartu. */
    private static final int PAD = 14;

    private static final int RADIUS_KARTU = 22;

    private DialogKonfirmasi() {
    }

    /** Konfirmasi biasa dengan ikon tanya dan tombol utama hijau. */
    public static boolean tanya(Component induk, String judul, String pesan, String labelYa) {
        return tampilkan(induk, judul, pesan, labelYa, false);
    }

    /** Konfirmasi untuk tindakan merusak: ikon seru dan tombol utama merah. */
    public static boolean bahaya(Component induk, String judul, String pesan, String labelYa) {
        return tampilkan(induk, judul, pesan, labelYa, true);
    }

    private static boolean tampilkan(Component induk, String judul, String pesan, String labelYa,
            boolean berbahaya) {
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

        Kartu kartu = new Kartu(dialog, judul, pesan, labelYa, berbahaya, tembus);
        dialog.setContentPane(kartu);
        dialog.pack();
        dialog.setLocationRelativeTo(pemilik);

        JButton fokus = berbahaya ? kartu.tombolBatal : kartu.tombolUtama;
        dialog.getRootPane().setDefaultButton(fokus);
        kartu.pasangEscape();

        SwingUtilities.invokeLater(fokus::requestFocusInWindow);
        dialog.setVisible(true);
        return kartu.disetujui;
    }

    // ------------------------------------------------------------- kartu

    private static final class Kartu extends JPanel {

        private static final long serialVersionUID = 1L;

        private final JDialog dialog;

        final JButton tombolUtama;
        final JButton tombolBatal;

        boolean disetujui;

        Kartu(JDialog dialog, String judul, String pesan, String labelYa, boolean berbahaya,
                boolean tembus) {
            this.dialog = dialog;
            setOpaque(!tembus);
            if (!tembus) {
                setBackground(Tema.BG);
            }
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(PAD, PAD, PAD, PAD));

            tombolUtama = berbahaya ? Tema.bahayaPejal(labelYa) : Tema.utama(labelYa);
            tombolBatal = Tema.kedua("Batal");
            tombolUtama.addActionListener(e -> tutup(true));
            tombolBatal.addActionListener(e -> tutup(false));

            JPanel isi = new JPanel();
            isi.setOpaque(false);
            isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
            isi.setBorder(new EmptyBorder(8, 30, 26, 30));

            JPanel kepala = new JPanel(new BorderLayout());
            kepala.setOpaque(false);
            kepala.setAlignmentX(Component.CENTER_ALIGNMENT);
            kepala.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            JButton tutup = new TombolTutup();
            tutup.addActionListener(e -> tutup(false));
            kepala.add(tutup, BorderLayout.EAST);
            isi.add(kepala);

            Lencana lencana = new Lencana(berbahaya);
            isi.add(lencana);
            isi.add(Box.createVerticalStrut(14));

            JTextPane judulPane = teksBungkus(judul, Tema.FONT_JUDUL.deriveFont(20f),
                    Tema.TEXT, 0.04f, true);
            isi.add(judulPane);
            isi.add(Box.createVerticalStrut(7));

            JTextPane pesanPane = teksBungkus(pesan, Tema.FONT_BADAN, Tema.MUTED, 0.16f, false);
            isi.add(pesanPane);
            isi.add(Box.createVerticalStrut(22));

            JPanel tombol = new JPanel(new GridLayout(1, 2, 12, 0));
            tombol.setOpaque(false);
            tombol.setAlignmentX(Component.CENTER_ALIGNMENT);
            tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            if (berbahaya) {
                tombol.add(tombolUtama);
                tombol.add(tombolBatal);
            } else {
                tombol.add(tombolBatal);
                tombol.add(tombolUtama);
            }
            isi.add(tombol);

            add(isi, BorderLayout.CENTER);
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

    // ----------------------------------------------------------- potongan

    /**
     * Teks yang dibungkus otomatis dan rata tengah. Lebarnya dikunci agar
     * kartu tidak melebar mengikuti panjang kalimat.
     */
    private static JTextPane teksBungkus(String teks, Font font, Color warna, float spasi,
            boolean tebal) {
        JTextPane pane = new JTextPane();
        pane.setText(teks);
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

        pane.setSize(new Dimension(LEBAR_ISI, Short.MAX_VALUE));
        int tinggi = pane.getPreferredSize().height;
        Dimension ukuran = new Dimension(LEBAR_ISI, tinggi);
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

    /** Lingkaran lembut berisi tanda seru (bahaya) atau tanda tanya. */
    private static final class Lencana extends JComponent {

        private static final long serialVersionUID = 1L;

        private final boolean bahaya;

        Lencana(boolean bahaya) {
            this.bahaya = bahaya;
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
            Color aksen = bahaya ? Tema.DANGER : Tema.PRIMARY;

            g2.setColor(new Color(aksen.getRed(), aksen.getGreen(), aksen.getBlue(), 28));
            g2.fillOval(x, y, d, d);

            int cx = x + d / 2;
            int cy = y + d / 2;
            g2.setColor(aksen);
            if (bahaya) {
                g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx, cy - 11, cx, cy + 2);
                g2.fillOval(cx - 3, cy + 8, 6, 6);
            } else {
                g2.setFont(Tema.FONT_JUDUL.deriveFont(Font.BOLD, 28f));
                FontMetrics fm = g2.getFontMetrics();
                String tanda = "?";
                g2.drawString(tanda, cx - fm.stringWidth(tanda) / 2,
                        cy + (fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }
}
