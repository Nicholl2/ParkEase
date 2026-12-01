package parkir.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import parkir.exception.DataAccessException;
import parkir.exception.ValidasiException;
import parkir.model.MetodePembayaran;
import parkir.model.Pembayaran;
import parkir.model.RincianBiaya;
import parkir.model.Tiket;
import parkir.util.Money;

/**
 * Layar kendaraan keluar: pilih kendaraan aktif, periksa rincian biaya, lalu
 * bayar melalui Tunai atau QRIS. Kendaraan dipilih dari daftar sehingga
 * petugas tidak perlu mengetik nomor tiket secara manual.
 */
public class KeluarPanel extends JPanel implements MuatUlang {

    private static final long serialVersionUID = 1L;

    private final MainFrame frame;

    private final JComboBox<Tiket> cbTiket = new JComboBox<>();
    private final JButton btnMuat = Tema.kedua("Muat ulang");
    private final JLabel lblJumlah = Tema.kecil("");
    private final JCheckBox cbHilang = new JCheckBox("Tiket hilang (dikenakan denda)");
    private final JToggleButton btnTunai = Tema.pilihan("Tunai");
    private final JToggleButton btnQris = Tema.pilihan("QRIS");
    private final JLabel lblMetodeInfo = Tema.kecil("Uang tunai diterima di kasir.");
    private final JButton btnBayar = Tema.utama("Konfirmasi Pembayaran");
    private final JButton btnBatal = Tema.bahaya("Batalkan Tiket");

    private final JLabel lblSlot = nilai("-");
    private final JLabel lblJenis = nilai("-");
    private final JLabel lblMasuk = nilai("-");
    private final JLabel lblDurasi = nilai("-");
    private final JLabel lblTarifDasar = nilai("-");
    private final JLabel lblDendaOverstay = nilai("-");
    private final JLabel lblDendaHilang = nilai("-");
    private final JLabel lblTotal = Tema.angka("Rp0");
    private final JLabel lblTotalBayar = Tema.angka("Rp0");

    private Tiket aktif;

    /** Mencegah pemuatan ulang daftar memicu pemrosesan pilihan. */
    private boolean menataDaftar;

    public KeluarPanel(MainFrame frame) {
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout(18, 0));

        Tema.gayaCek(cbHilang);
        lblTotal.setForeground(Tema.SUKSES);
        lblTotalBayar.setForeground(Tema.SUKSES);

        add(Tema.rapatAtas(buatPanelKiri()), BorderLayout.CENTER);
        add(Tema.rapatAtas(buatPanelBayar(), 320), BorderLayout.EAST);
        pasangAksi();
        muatUlang();
    }

    private static JLabel nilai(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(Tema.FONT_TEBAL);
        label.setForeground(Tema.TEXT);
        return label;
    }

    // ------------------------------------------------------------- tampilan

    private JPanel buatPanelKiri() {
        JPanel kartu = Tema.kartu();
        kartu.setLayout(new BorderLayout(0, 16));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel labelTiket = Tema.labelKapital("Kendaraan yang akan keluar");
        labelTiket.setAlignmentX(LEFT_ALIGNMENT);
        atas.add(labelTiket);
        atas.add(Box.createVerticalStrut(5));

        JPanel baris = new JPanel(new BorderLayout(8, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(LEFT_ALIGNMENT);
        cbTiket.setMaximumRowCount(12);
        baris.add(cbTiket, BorderLayout.CENTER);
        baris.add(btnMuat, BorderLayout.EAST);
        atas.add(baris);
        atas.add(Box.createVerticalStrut(6));

        lblJumlah.setAlignmentX(LEFT_ALIGNMENT);
        atas.add(lblJumlah);

        kartu.add(atas, BorderLayout.NORTH);
        kartu.add(buatDetail(), BorderLayout.CENTER);

        JLabel catatan = Tema.kecil("Denda overstay muncul bila durasi melebihi batas reguler tarif.");
        kartu.add(catatan, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatDetail() {
        JPanel detail = new JPanel();
        detail.setOpaque(false);
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));

        detail.add(barisDetail("Slot", lblSlot));
        detail.add(barisDetail("Jenis kendaraan", lblJenis));
        detail.add(barisDetail("Waktu masuk", lblMasuk));
        detail.add(barisDetail("Durasi", lblDurasi));
        detail.add(barisDetail("Tarif dasar", lblTarifDasar));
        detail.add(barisDetail("Denda overstay", lblDendaOverstay));
        detail.add(barisDetail("Denda tiket hilang", lblDendaHilang));

        detail.add(Box.createVerticalStrut(2));
        detail.add(garisPemisah());
        detail.add(Box.createVerticalStrut(12));
        detail.add(barisTotal());
        detail.add(Box.createVerticalGlue());
        return detail;
    }

    /**
     * Satu baris rincian: label di kiri, nilai rata kanan seperti struk.
     */
    private JPanel barisDetail(String label, JLabel nilai) {
        JPanel baris = new JPanel(new BorderLayout(16, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(LEFT_ALIGNMENT);
        baris.setBorder(new EmptyBorder(0, 0, 11, 0));
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel kunci = Tema.teks(label);
        kunci.setForeground(Tema.TEXT_SEKUNDER);
        baris.add(kunci, BorderLayout.WEST);

        nilai.setHorizontalAlignment(SwingConstants.RIGHT);
        baris.add(nilai, BorderLayout.EAST);
        return baris;
    }

    private JPanel barisTotal() {
        JPanel baris = new JPanel(new BorderLayout(16, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        baris.add(Tema.labelKapital("Total"), BorderLayout.WEST);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        baris.add(lblTotal, BorderLayout.EAST);
        return baris;
    }

    private JPanel garisPemisah() {
        JPanel garis = new JPanel();
        garis.setOpaque(true);
        garis.setBackground(Tema.BORDER);
        garis.setAlignmentX(LEFT_ALIGNMENT);
        garis.setPreferredSize(new Dimension(0, 1));
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return garis;
    }

    private JPanel buatPanelBayar() {
        JPanel kartu = Tema.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));

        JLabel judul = Tema.subjudul("Pembayaran");
        judul.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(12));

        JLabel labelMetode = Tema.labelKapital("Metode pembayaran");
        labelMetode.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(labelMetode);
        kartu.add(Box.createVerticalStrut(6));

        ButtonGroup grup = new ButtonGroup();
        grup.add(btnTunai);
        grup.add(btnQris);
        btnTunai.setSelected(true);

        JPanel metode = new JPanel(new GridLayout(1, 2, 8, 0));
        metode.setOpaque(false);
        metode.setAlignmentX(LEFT_ALIGNMENT);
        metode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        metode.add(btnTunai);
        metode.add(btnQris);
        kartu.add(metode);
        kartu.add(Box.createVerticalStrut(7));

        lblMetodeInfo.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(lblMetodeInfo);
        kartu.add(Box.createVerticalStrut(14));

        cbHilang.setOpaque(false);
        cbHilang.setAlignmentX(LEFT_ALIGNMENT);
        cbHilang.setFont(Tema.FONT_BADAN);
        kartu.add(cbHilang);
        kartu.add(Box.createVerticalStrut(16));

        JLabel labelTotal = Tema.labelKapital("Jumlah dibayar");
        labelTotal.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(labelTotal);
        lblTotalBayar.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(lblTotalBayar);
        kartu.add(Box.createVerticalStrut(16));

        btnBayar.setAlignmentX(LEFT_ALIGNMENT);
        btnBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kartu.add(btnBayar);
        kartu.add(Box.createVerticalStrut(22));

        JLabel pemisah = Tema.labelKapital("Tindakan lain");
        pemisah.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(pemisah);
        kartu.add(Box.createVerticalStrut(8));

        btnBatal.setAlignmentX(LEFT_ALIGNMENT);
        btnBatal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kartu.add(btnBatal);
        kartu.add(Box.createVerticalStrut(8));

        JTextArea catatan = Tema.catatan("Pembatalan tidak menghapus riwayat; tiket tetap tersimpan "
                + "dengan status Dibatalkan.", 260);
        kartu.add(catatan);
        kartu.add(Box.createVerticalGlue());
        return kartu;
    }

    // ---------------------------------------------------------------- aksi

    private void pasangAksi() {
        cbTiket.setRenderer(new RenderTiket());
        Tema.gayaCombo(cbTiket);
        // Sedikit lebih tinggi agar sejajar dengan tombol "Muat ulang" di sebelahnya.
        cbTiket.setBorder(new Tema.BorderBulat(null, Tema.BORDER, Tema.RADIUS_INPUT,
                new java.awt.Insets(6, 10, 6, 4)));

        cbTiket.addActionListener(e -> {
            if (!menataDaftar) {
                pilihTiket((Tiket) cbTiket.getSelectedItem());
            }
        });
        btnMuat.addActionListener(e -> muatDaftar(aktif == null ? null : aktif.getNomorTiket()));
        cbHilang.addActionListener(e -> hitung());
        btnTunai.addActionListener(e -> perbaruiMetode());
        btnQris.addActionListener(e -> perbaruiMetode());
        btnBayar.addActionListener(e -> bayar());
        btnBatal.addActionListener(e -> batalkan());
    }

    @Override
    public void muatUlang() {
        muatDaftar(null);
        bersihkan();
    }

    /** Mengisi dropdown dengan kendaraan yang masih berada di area parkir. */
    private void muatDaftar(String nomorDipertahankan) {
        try {
            List<Tiket> daftar = frame.parkir().daftarAktif();
            menataDaftar = true;
            cbTiket.removeAllItems();
            cbTiket.addItem(null);
            Tiket pulih = null;
            for (Tiket tiket : daftar) {
                cbTiket.addItem(tiket);
                if (tiket.getNomorTiket().equals(nomorDipertahankan)) {
                    pulih = tiket;
                }
            }
            menataDaftar = false;

            lblJumlah.setText(daftar.isEmpty()
                    ? "Tidak ada kendaraan di dalam area saat ini."
                    : Tema.bersatuan(daftar.size(), "kendaraan")
                            + " sedang parkir. Pilih satu untuk melihat rinciannya.");

            if (pulih != null) {
                cbTiket.setSelectedItem(pulih);
            } else {
                pilihTiket(null);
            }
        } catch (DataAccessException e) {
            menataDaftar = false;
            galat("Gagal memuat daftar kendaraan: " + e.getMessage());
        }
    }

    private void pilihTiket(Tiket tiket) {
        aktif = tiket;
        if (tiket == null) {
            bersihkanDetail();
            btnBayar.setEnabled(false);
            btnBatal.setEnabled(false);
            return;
        }
        isiDetail(tiket);
        btnBayar.setEnabled(true);
        btnBatal.setEnabled(true);
    }

    private void isiDetail(Tiket tiket) {
        lblSlot.setText(tiket.getSlot().getNomor());
        lblJenis.setText(tiket.getJenis().getLabel());
        lblMasuk.setText(Tema.waktu(tiket.getWaktuMasuk()));
        hitung();
    }

    private void hitung() {
        if (aktif == null) {
            return;
        }
        try {
            RincianBiaya rincian = frame.parkir().hitungTotal(aktif.getNomorTiket(), cbHilang.isSelected());
            lblDurasi.setText(Tema.bersatuan(rincian.getDurasiJam(), "jam"));
            lblTarifDasar.setText(Money.format(rincian.getTarifDasar()));
            lblDendaOverstay.setText(Money.format(rincian.getDendaOverstay()));
            lblDendaHilang.setText(Money.format(rincian.getDendaTiketHilang()));
            lblTotal.setText(Money.format(rincian.getTotal()));
            lblTotalBayar.setText(Money.format(rincian.getTotal()));
        } catch (ValidasiException e) {
            galat(e.getMessage());
        }
    }

    private void perbaruiMetode() {
        lblMetodeInfo.setText(btnQris.isSelected()
                ? "Pindai kode QRIS pelanggan."
                : "Uang tunai diterima di kasir.");
    }

    private MetodePembayaran metode() {
        return MetodePembayaran.dariKode(btnQris.isSelected() ? "QRIS" : "TUNAI");
    }

    private void bayar() {
        if (aktif == null) {
            galat("Pilih kendaraan terlebih dahulu.");
            return;
        }
        MetodePembayaran metode = metode();
        String nomor = aktif.getNomorTiket();
        try {
            RincianBiaya rincian = frame.parkir().hitungTotal(nomor, cbHilang.isSelected());
            int pilih = JOptionPane.showConfirmDialog(this,
                    "Proses pembayaran " + Money.format(rincian.getTotal())
                            + " via " + metode.getLabel() + "?\n\n"
                            + "Tiket     : " + nomor + "\n"
                            + "Durasi    : " + Tema.bersatuan(rincian.getDurasiJam(), "jam"),
                    "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (pilih != JOptionPane.YES_OPTION) {
                return;
            }

            Pembayaran bayar = cbHilang.isSelected()
                    ? frame.parkir().tiketHilang(nomor, metode, frame.getPetugas())
                    : frame.parkir().keluar(nomor, metode, frame.getPetugas());

            tampilkanStruk(nomor, bayar, rincian, metode);
            muatUlang();
        } catch (ValidasiException e) {
            galat(e.getMessage());
        } catch (DataAccessException e) {
            galat("Gagal memproses pembayaran: " + e.getMessage());
        }
    }

    private void tampilkanStruk(String nomor, Pembayaran bayar, RincianBiaya rincian,
            MetodePembayaran metode) {
        JTextArea area = Tema.areaDialog("Pembayaran berhasil.\n\n"
                + "Nomor tiket : " + nomor + "\n"
                + "Durasi      : " + rincian.getDurasiJam() + " jam\n"
                + "Tarif dasar : " + Money.format(rincian.getTarifDasar()) + "\n"
                + "Denda       : " + Money.format(rincian.getDendaOverstay() + rincian.getDendaTiketHilang()) + "\n"
                + "Total       : " + Money.format(bayar.getJumlah()) + "\n"
                + "Metode      : " + metode.getLabel() + "\n\n"
                + "Slot sudah dikosongkan.");
        JOptionPane.showMessageDialog(this, area, "Bukti Pembayaran", JOptionPane.INFORMATION_MESSAGE);
    }

    private void batalkan() {
        if (aktif == null) {
            galat("Pilih kendaraan terlebih dahulu.");
            return;
        }
        String nomor = aktif.getNomorTiket();
        String alasan = JOptionPane.showInputDialog(this,
                "Alasan pembatalan tiket " + nomor + ":",
                "Batalkan Tiket", JOptionPane.WARNING_MESSAGE);
        if (alasan == null) {
            return;
        }
        if (alasan.isBlank()) {
            galat("Alasan pembatalan wajib diisi.");
            return;
        }
        int pilih = JOptionPane.showConfirmDialog(this,
                "Batalkan tiket " + nomor + "?\nAlasan: " + alasan.trim(),
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            frame.parkir().batalkan(nomor, alasan, frame.getPetugas());
            JOptionPane.showMessageDialog(this,
                    "Tiket " + nomor + " dibatalkan dan slotnya sudah dikosongkan.",
                    "Tiket Dibatalkan", JOptionPane.INFORMATION_MESSAGE);
            muatUlang();
        } catch (ValidasiException e) {
            galat(e.getMessage());
        } catch (DataAccessException e) {
            galat("Gagal membatalkan tiket: " + e.getMessage());
        }
    }

    private void bersihkan() {
        aktif = null;
        cbHilang.setSelected(false);
        btnTunai.setSelected(true);
        perbaruiMetode();
        btnBayar.setEnabled(false);
        btnBatal.setEnabled(false);
        menataDaftar = true;
        if (cbTiket.getItemCount() > 0) {
            cbTiket.setSelectedIndex(0);
        }
        menataDaftar = false;
        bersihkanDetail();
    }

    private void bersihkanDetail() {
        lblSlot.setText("-");
        lblJenis.setText("-");
        lblMasuk.setText("-");
        lblDurasi.setText("-");
        lblTarifDasar.setText("-");
        lblDendaOverstay.setText("-");
        lblDendaHilang.setText("-");
        lblTotal.setText("Rp0");
        lblTotalBayar.setText("Rp0");
    }

    private void galat(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Tidak dapat diproses", JOptionPane.WARNING_MESSAGE);
    }

    /** Menampilkan tiket dalam satu baris ringkas di dropdown. */
    private static final class RenderTiket extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean terpilih, boolean fokus) {
            super.getListCellRendererComponent(list, value, index, terpilih, fokus);
            if (value instanceof Tiket) {
                Tiket tiket = (Tiket) value;
                setText(tiket.getNomorTiket() + "   \u00B7   " + tiket.getSlot().getNomor()
                        + "   \u00B7   " + tiket.getJenis().getLabel());
            } else {
                setText("Pilih kendaraan yang akan keluar");
                setForeground(Tema.MUTED);
            }
            return this;
        }
    }
}
