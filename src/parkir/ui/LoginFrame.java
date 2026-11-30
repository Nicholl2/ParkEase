package parkir.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;

import parkir.exception.AutentikasiGagalException;
import parkir.exception.DataAccessException;
import parkir.model.Petugas;
import parkir.service.AuthService;

/**
 * Layar login bertema terang.
 *
 * <p>Struktur 50:50: panel kiri berwarna sage memuat ilustrasi dan penjelasan
 * singkat aplikasi, panel kanan berisi formulir di atas latar putih. Seluruh
 * teks memakai palet terang di {@link Tema} agar kontras tetap lolos standar
 * keterbacaan, dan setiap keadaan (fokus, galat, tombol nonaktif) tetap
 * terlihat jelas.</p>
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int LEBAR_FORM = 360;

    private final AuthService auth = new AuthService();

    private final JTextField txtUsername = Tema.fieldGaris(24);
    private final JPasswordField txtPassword = Tema.sandiGaris(24);
    private final JTextArea lblPesan = new JTextArea();
    private final JButton btnMasuk = Tema.tombolPil("Masuk");

    public LoginFrame() {
        setTitle("Eparking — Masuk");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1040, 680);
        setLocationRelativeTo(null);
        setBackground(Tema.TERANG);

        JPanel akar = new JPanel(new GridLayout(1, 2, 0, 0));
        akar.setBackground(Tema.TERANG);
        akar.add(buatPanelMerek());
        akar.add(buatPanelFormulir());

        setContentPane(akar);
        pasangAksi();
        getRootPane().setDefaultButton(btnMasuk);
        txtUsername.requestFocusInWindow();
    }

    // ------------------------------------------------------------- panel kiri

    private JPanel buatPanelMerek() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tema.SAGE);
        panel.setBorder(new EmptyBorder(40, 52, 40, 52));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        Ilustrasi ilustrasi = new Ilustrasi();
        ilustrasi.setAlignmentX(Component.CENTER_ALIGNMENT);
        isi.add(ilustrasi);
        isi.add(Box.createVerticalStrut(30));

        JLabel judul1 = new JLabel("Sistem Parkir Cerdas");
        judul1.setFont(Tema.FONT_JUDUL.deriveFont(23f));
        judul1.setForeground(Tema.TEKS_GELAP);
        judul1.setAlignmentX(Component.CENTER_ALIGNMENT);
        isi.add(judul1);

        JLabel judul2 = new JLabel("& Terintegrasi");
        judul2.setFont(Tema.FONT_JUDUL.deriveFont(23f));
        judul2.setForeground(Tema.TEKS_GELAP);
        judul2.setAlignmentX(Component.CENTER_ALIGNMENT);
        isi.add(judul2);
        isi.add(Box.createVerticalStrut(14));

        JLabel keterangan = new JLabel("<html><div style='text-align:center'>"
                + "Kelola akses kendaraan, pantau lahan parkir,<br>"
                + "dan proses transaksi dalam satu platform<br>"
                + "yang cepat dan aman.</div></html>", SwingConstants.CENTER);
        keterangan.setFont(Tema.FONT_BADAN.deriveFont(13f));
        keterangan.setForeground(Tema.TEKS_GELAP);
        keterangan.setAlignmentX(Component.CENTER_ALIGNMENT);
        isi.add(keterangan);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(isi, gbc);
        return panel;
    }

    // ------------------------------------------------------------- panel kanan

    private JPanel buatPanelFormulir() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tema.TERANG);
        panel.setBorder(new EmptyBorder(36, 44, 36, 44));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(0, 0, 0, 0);

        JLabel merek = new JLabel("Eparking", SwingConstants.CENTER);
        merek.setFont(Tema.FONT_JUDUL.deriveFont(28f));
        merek.setForeground(Tema.TEKS_GELAP);
        g.gridy = 0;
        form.add(merek, g);

        JLabel sapa = new JLabel("Selamat datang kembali", SwingConstants.CENTER);
        sapa.setFont(Tema.FONT_BADAN.deriveFont(15f));
        sapa.setForeground(Tema.TEKS_GELAP_2);
        g.gridy = 1;
        g.insets = new Insets(6, 0, 32, 0);
        form.add(sapa, g);

        g.insets = new Insets(0, 0, 0, 0);
        g.gridy = 2;
        form.add(label("Nama pengguna"), g);

        g.gridy = 3;
        g.insets = new Insets(2, 0, 20, 0);
        form.add(txtUsername, g);

        g.gridy = 4;
        g.insets = new Insets(0, 0, 0, 0);
        form.add(label("Kata sandi"), g);

        g.gridy = 5;
        g.insets = new Insets(2, 0, 4, 0);
        form.add(txtPassword, g);

        JCheckBox lihat = Tema.kotakCentang("Tampilkan kata sandi");
        lihat.addActionListener(e -> txtPassword.setEchoChar(
                lihat.isSelected() ? (char) 0 : '\u2022'));

        JPanel barisBawah = new JPanel(new BorderLayout());
        barisBawah.setOpaque(false);
        barisBawah.add(lihat, BorderLayout.WEST);
        barisBawah.add(tombolLupa(), BorderLayout.EAST);

        g.gridy = 6;
        g.insets = new Insets(0, 0, 14, 0);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(barisBawah, g);

        lblPesan.setFont(Tema.FONT_BADAN.deriveFont(12f));
        lblPesan.setForeground(Tema.GALAT);
        lblPesan.setOpaque(false);
        lblPesan.setEditable(false);
        lblPesan.setFocusable(false);
        lblPesan.setLineWrap(true);
        lblPesan.setWrapStyleWord(true);
        lblPesan.setRows(2);
        lblPesan.setColumns(30);
        lblPesan.setBorder(null);
        lblPesan.setMargin(new Insets(0, 0, 0, 0));
        g.gridy = 7;
        g.insets = new Insets(2, 0, 10, 0);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(lblPesan, g);

        btnMasuk.setPreferredSize(new Dimension(190, 44));
        g.gridy = 8;
        g.insets = new Insets(0, 0, 0, 0);
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.CENTER;
        form.add(bungkusTengah(btnMasuk), g);

        // patokan lebar formulir agar tetap 360 px walau isinya lebih sempit
        g.gridy = 9;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.WEST;
        form.add(Box.createHorizontalStrut(LEBAR_FORM), g);

        GridBagConstraints letak = new GridBagConstraints();
        letak.gridx = 0;
        letak.gridy = 0;
        letak.weightx = 1;
        letak.weighty = 1;
        letak.anchor = GridBagConstraints.CENTER;
        letak.fill = GridBagConstraints.NONE;
        panel.add(form, letak);
        return panel;
    }

    private JLabel label(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(Tema.FONT_BADAN.deriveFont(11.5f));
        label.setForeground(Tema.TEKS_GELAP_2);
        return label;
    }

    private JPanel bungkusTengah(JComponent isi) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panel.setOpaque(false);
        panel.add(isi);
        return panel;
    }

    private JButton tombolLupa() {
        JButton lupa = new JButton("Lupa kata sandi?");
        lupa.setUI(new BasicButtonUI());
        lupa.setFont(Tema.FONT_BADAN.deriveFont(11.5f));
        lupa.setForeground(Tema.TEKS_GELAP_2);
        lupa.setContentAreaFilled(false);
        lupa.setBorderPainted(false);
        lupa.setFocusPainted(false);
        lupa.setOpaque(false);
        lupa.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lupa.setBorder(new EmptyBorder(2, 1, 2, 1));
        lupa.addActionListener(e -> tampilkanPesan(
                "Hubungi petugas admin untuk mengatur ulang kata sandi.", Tema.TEKS_GELAP_2));
        return lupa;
    }

    // ---------------------------------------------------------------- aksi

    private void pasangAksi() {
        btnMasuk.addActionListener(e -> masuk());
        txtUsername.addActionListener(e -> masuk());
        txtPassword.addActionListener(e -> masuk());

        javax.swing.event.DocumentListener pembersih = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                bersihkanGalat();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                bersihkanGalat();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                bersihkanGalat();
            }
        };
        txtUsername.getDocument().addDocumentListener(pembersih);
        txtPassword.getDocument().addDocumentListener(pembersih);
    }

    private void masuk() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        bersihkanGalat();
        if (username.isEmpty() || password.isEmpty()) {
            Tema.tandaiGalat(txtUsername, username.isEmpty());
            Tema.tandaiGalat(txtPassword, password.isEmpty());
            tampilkanPesan("Nama pengguna dan kata sandi wajib diisi.", Tema.GALAT);
            return;
        }

        btnMasuk.setEnabled(false);
        btnMasuk.setText("Memproses...");
        try {
            Petugas petugas = auth.login(username, password);
            new MainFrame(petugas).setVisible(true);
            dispose();
        } catch (AutentikasiGagalException e) {
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
            Tema.tandaiGalat(txtUsername, true);
            Tema.tandaiGalat(txtPassword, true);
            tampilkanPesan(e.getMessage(), Tema.GALAT);
        } catch (DataAccessException e) {
            tampilkanPesan("Basis data bermasalah: " + e.getMessage(), Tema.GALAT);
        } finally {
            btnMasuk.setEnabled(true);
            btnMasuk.setText("Masuk");
        }
    }

    private void bersihkanGalat() {
        Tema.tandaiGalat(txtUsername, false);
        Tema.tandaiGalat(txtPassword, false);
        if (!lblPesan.getText().isEmpty()) {
            lblPesan.setText("");
        }
    }

    private void tampilkanPesan(String pesan, Color warna) {
        lblPesan.setForeground(warna);
        lblPesan.setText(pesan);
    }

    // ------------------------------------------------------------ ilustrasi

    /** Ilustrasi parkir sederhana yang digambar langsung dengan Java2D. */
    private static final class Ilustrasi extends JComponent {

        private static final long serialVersionUID = 1L;

        private static final int LEBAR = 320;
        private static final int TINGGI = 200;

        Ilustrasi() {
            setOpaque(false);
            setPreferredSize(new Dimension(330, 207));
            setMinimumSize(new Dimension(240, 150));
            setMaximumSize(new Dimension(340, 212));
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.scale(getWidth() / (double) LEBAR, getHeight() / (double) TINGGI);

            // bayangan alas
            g2.setColor(new Color(0x2F, 0x5D, 0x50, 38));
            g2.fillOval(48, 152, 224, 24);

            // roda (digambar lebih dulu agar tertutup badan mobil)
            g2.setColor(new Color(0x23, 0x28, 0x27));
            g2.fillOval(70, 134, 46, 46);
            g2.fillOval(180, 134, 46, 46);

            // badan dan kabin mobil
            g2.setColor(Tema.BURGUNDY);
            g2.fillRoundRect(38, 94, 218, 58, 22, 22);
            g2.fillRoundRect(80, 52, 130, 64, 24, 24);

            // kaca mobil
            g2.setColor(Tema.KREM);
            g2.fillRoundRect(88, 60, 52, 42, 12, 12);
            g2.fillRoundRect(146, 60, 54, 42, 12, 12);

            // lampu depan
            g2.setColor(Tema.KREM);
            g2.fillOval(44, 110, 13, 10);

            // pelek roda
            g2.setColor(Tema.KREM);
            g2.fillOval(85, 149, 16, 16);
            g2.fillOval(195, 149, 16, 16);

            // papan tanda parkir
            g2.setColor(Tema.HIJAU);
            g2.fillRoundRect(260, 90, 9, 76, 6, 6);
            g2.fillRoundRect(236, 32, 58, 58, 14, 14);
            g2.setColor(Tema.KREM);
            g2.setFont(Tema.FONT_JUDUL.deriveFont(Font.BOLD, 26f));
            FontMetrics fm = g2.getFontMetrics();
            String huruf = "P";
            g2.drawString(huruf, 236 + (58 - fm.stringWidth(huruf)) / 2f,
                    32 + (58 - fm.getHeight()) / 2f + fm.getAscent());

            // rumput sebagai aksen lingkungan hijau
            g2.setColor(Tema.HIJAU);
            g2.fillOval(24, 164, 28, 11);
            g2.fillOval(290, 158, 22, 9);
            g2.dispose();
        }
    }
}
