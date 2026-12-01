package parkir.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

import javax.swing.JComponent;

/**
 * Grafik ringan untuk dashboard, digambar langsung dengan Java2D supaya tidak
 * perlu pustaka pihak ketiga. Warna dan tipografi mengikuti {@link Tema}.
 */
public final class Grafik {

    private Grafik() {
    }

    // ------------------------------------------------------------- batang

    /** Grafik batang vertikal untuk deret nilai harian. */
    public static Batang batang() {
        return new Batang();
    }

    public static final class Batang extends JComponent {

        private static final long serialVersionUID = 1L;

        private static final int PAD_ATAS = 24;
        private static final int PAD_BAWAH = 26;
        private static final int PAD_KIRI = 46;
        private static final int PAD_KANAN = 10;

        private String[] label = new String[0];
        private long[] nilai = new long[0];

        Batang() {
            setOpaque(false);
            setPreferredSize(new Dimension(360, 160));
        }

        /** Mengisi deret baru; {@code label} dan {@code nilai} harus sama panjang. */
        public void setData(List<String> label, long[] nilai) {
            this.label = label.toArray(new String[0]);
            this.nilai = nilai.clone();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int lebar = getWidth();
            int tinggi = getHeight();
            int dasar = tinggi - PAD_BAWAH;
            int areaLebar = Math.max(1, lebar - PAD_KIRI - PAD_KANAN);
            int areaTinggi = Math.max(1, dasar - PAD_ATAS);

            long maksimum = 0;
            for (long v : nilai) {
                maksimum = Math.max(maksimum, v);
            }
            long skala = skalaSumbu(maksimum);

            if (skala <= 0) {
                g2.setColor(Tema.BORDER);
                g2.drawLine(PAD_KIRI, dasar, lebar - PAD_KANAN, dasar);
                String pesan = "Belum ada transaksi pada rentang ini.";
                g2.setFont(Tema.FONT_KECIL);
                g2.setColor(Tema.MUTED);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(pesan, PAD_KIRI + (areaLebar - fm.stringWidth(pesan)) / 2,
                        dasar - areaTinggi / 2);
                g2.dispose();
                return;
            }

            // garis bantu horizontal + label sumbu Y (empat bagian rapi)
            g2.setFont(Tema.FONT_KECIL.deriveFont(10f));
            FontMetrics fmKecil = g2.getFontMetrics();
            for (int i = 0; i <= 4; i++) {
                long v = skala * i / 4;
                int y = dasar - (int) Math.round(areaTinggi * (i / 4.0));
                g2.setColor(i == 0 ? Tema.BORDER : Tema.KARTU_2.darker());
                g2.drawLine(PAD_KIRI, y, lebar - PAD_KANAN, y);
                String teks = i == 0 ? "0" : ringkas(v);
                g2.setColor(Tema.MUTED);
                g2.drawString(teks, PAD_KIRI - 8 - fmKecil.stringWidth(teks), y + 4);
            }

            int jumlah = nilai.length;
            double slot = (double) areaLebar / Math.max(1, jumlah);
            int lebarBatang = (int) Math.max(8, Math.min(38, slot * 0.48));

            for (int i = 0; i < jumlah; i++) {
                int pusat = PAD_KIRI + (int) Math.round(slot * (i + 0.5));
                int x = pusat - lebarBatang / 2;
                int tinggiBatang = (int) Math.round(areaTinggi * (nilai[i] / (double) skala));

                if (nilai[i] > 0) {
                    g2.setColor(Tema.PRIMARY);
                    g2.fill(new RoundRectangle2D.Double(x, dasar - tinggiBatang,
                            lebarBatang, tinggiBatang, 8, 8));
                    // nilai di atas batang
                    g2.setFont(Tema.FONT_KECIL.deriveFont(Font.BOLD, 10f));
                    g2.setColor(Tema.TEXT_SEKUNDER);
                    String teks = ringkas(nilai[i]);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(teks, pusat - fm.stringWidth(teks) / 2,
                            dasar - tinggiBatang - 7);
                } else {
                    g2.setColor(Tema.BORDER);
                    g2.fillRoundRect(x, dasar - 3, lebarBatang, 3, 3, 3);
                }

                g2.setFont(Tema.FONT_KECIL.deriveFont(11f));
                g2.setColor(Tema.TEXT_SEKUNDER);
                FontMetrics fm = g2.getFontMetrics();
                String teks = i < label.length ? label[i] : "";
                g2.drawString(teks, pusat - fm.stringWidth(teks) / 2, dasar + 17);
            }

            g2.dispose();
        }
    }

    // -------------------------------------------------------------- donat

    /** Grafik donat dengan legenda di sisi kanan. */
    public static Donat donat() {
        return new Donat();
    }

    public static final class Donat extends JComponent {

        private static final long serialVersionUID = 1L;

        private String[] label = new String[0];
        private long[] nilai = new long[0];
        private Color[] warna = new Color[0];

        Donat() {
            setOpaque(false);
            setPreferredSize(new Dimension(320, 160));
        }

        public void setData(List<String> label, long[] nilai, Color[] warna) {
            this.label = label.toArray(new String[0]);
            this.nilai = nilai.clone();
            this.warna = warna.clone();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int tinggi = getHeight();
            int diameter = (int) Math.min(130, tinggi - 26);
            int x = 6;
            int y = (tinggi - diameter) / 2;
            int tebal = 16;

            long total = 0;
            for (long v : nilai) {
                total += v;
            }

            g2.setStroke(new BasicStroke(tebal, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            if (total == 0) {
                g2.setColor(Tema.KARTU_2.darker());
                g2.draw(new Arc2D.Double(x + tebal / 2.0, y + tebal / 2.0,
                        diameter - tebal, diameter - tebal, 0, 360, Arc2D.OPEN));
            } else {
                double awal = 90;
                for (int i = 0; i < nilai.length; i++) {
                    if (nilai[i] <= 0) {
                        continue;
                    }
                    double luas = 360.0 * nilai[i] / total;
                    double potong = Math.min(2.0, luas / 3);
                    g2.setColor(warna[i]);
                    g2.draw(new Arc2D.Double(x + tebal / 2.0, y + tebal / 2.0,
                            diameter - tebal, diameter - tebal,
                            awal - potong / 2, -(luas - potong), Arc2D.OPEN));
                    awal -= luas;
                }
            }

            // tengah: jumlah total
            g2.setFont(Tema.FONT_ANGKA.deriveFont(24f));
            String angka = String.valueOf(total);
            FontMetrics fmAngka = g2.getFontMetrics();
            g2.setColor(Tema.TEXT);
            g2.drawString(angka, x + diameter / 2 - fmAngka.stringWidth(angka) / 2,
                    y + diameter / 2 + fmAngka.getAscent() / 2 - 4);

            g2.setFont(Tema.FONT_KECIL.deriveFont(10f));
            String satuan = "kendaraan";
            FontMetrics fmKecil = g2.getFontMetrics();
            g2.setColor(Tema.MUTED);
            g2.drawString(satuan, x + diameter / 2 - fmKecil.stringWidth(satuan) / 2,
                    y + diameter / 2 + fmKecil.getAscent() + 12);

            // legenda
            int legendaX = x + diameter + 30;
            int barisY = y + 18;
            int lebarLegenda = getWidth() - legendaX - 8;
            for (int i = 0; i < label.length; i++) {
                int yBaris = barisY + i * 46;

                g2.setColor(warna[i]);
                g2.fillRoundRect(legendaX, yBaris, 10, 10, 3, 3);

                g2.setFont(Tema.FONT_KECIL);
                g2.setColor(Tema.TEXT_SEKUNDER);
                g2.drawString(label[i], legendaX + 18, yBaris + 10);

                g2.setFont(Tema.FONT_BADAN.deriveFont(Font.BOLD, 14f));
                g2.setColor(Tema.TEXT);
                String jumlah = String.valueOf(nilai[i]);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(jumlah, getWidth() - 6 - fm.stringWidth(jumlah), yBaris + 12);

                g2.setFont(Tema.FONT_KECIL.deriveFont(10f));
                g2.setColor(Tema.MUTED);
                String persen = total == 0 ? "0%"
                        : Math.round(nilai[i] * 100.0 / total) + "% dari kendaraan";
                g2.drawString(persen, legendaX + 18, yBaris + 26);
            }

            g2.dispose();
        }
    }

    // ------------------------------------------------------------ bantuan

    /**
     * Skala sumbu Y yang habis dibagi empat, sehingga garis bantu selalu
     * menampilkan angka bulat (25rb, 50rb, 75rb, 100rb, ...).
     */
    static long skalaSumbu(long maksimum) {
        if (maksimum <= 0) {
            return 0;
        }
        double target = maksimum / 4.0;
        double pangkat = Math.pow(10, Math.floor(Math.log10(target)));
        for (double k : new double[] { 1, 2, 2.5, 5, 10 }) {
            double langkah = k * pangkat;
            if (langkah >= target) {
                return Math.round(langkah * 4);
            }
        }
        return Math.round(target * 4);
    }

    /** Format ringkas untuk sumbu: 95000 menjadi "95rb", 1.200.000 menjadi "1,2jt". */
    static String ringkas(long nilai) {
        if (nilai >= 1_000_000) {
            double juta = nilai / 1_000_000.0;
            String angka = juta == Math.rint(juta)
                    ? String.valueOf((long) Math.rint(juta))
                    : String.format("%.1f", juta).replace('.', ',');
            return angka + "jt";
        }
        if (nilai >= 1_000) {
            return Math.round(nilai / 1000.0) + "rb";
        }
        return String.valueOf(nilai);
    }
}
