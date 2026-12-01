package parkir.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import parkir.exception.DataAccessException;
import parkir.model.JenisKendaraan;
import parkir.model.RincianBiaya;
import parkir.model.Tiket;
import parkir.util.Jam;
import parkir.util.Money;

/** Ringkasan kapasitas, grafik pendapatan, tiket aktif, dan tabel kendaraan di area. */
public class DashboardPanel extends JPanel implements MuatUlang {

    private static final long serialVersionUID = 1L;

    private static final String[] NAMA_HARI = {
            "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
    };

    private final MainFrame frame;

    private final JLabel nilaiMotor = Tema.angka("0/0");
    private final JLabel nilaiMobil = Tema.angka("0/0");
    private final JLabel nilaiAktif = Tema.angka("0");
    private final JLabel nilaiPendapatan = Tema.angka("Rp0");
    private final JLabel lblTotalMinggu = Tema.kecil("");
    private final Grafik.Batang grafikBatang = Grafik.batang();
    private final Grafik.Donat grafikDonat = Grafik.donat();
    private final JTable tabel = Tema.tabel("Nomor Tiket", "Slot", "Jenis", "Masuk", "Durasi", "Estimasi");

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        JPanel statistik = new JPanel(new GridLayout(1, 4, 16, 0));
        statistik.setOpaque(false);
        nilaiMotor.setForeground(Tema.CYAN);
        nilaiMobil.setForeground(Tema.PRIMARY_HOVER);
        nilaiAktif.setForeground(Tema.UNGU);
        nilaiPendapatan.setForeground(Tema.SUKSES);
        statistik.add(Tema.kartuStatistik("Motor terisi", nilaiMotor, "dari total slot motor"));
        statistik.add(Tema.kartuStatistik("Mobil terisi", nilaiMobil, "dari total slot mobil"));
        statistik.add(Tema.kartuStatistik("Tiket aktif", nilaiAktif, "kendaraan di dalam area"));
        statistik.add(Tema.kartuStatistik("Pendapatan", nilaiPendapatan, "tiket selesai hari ini"));

        JPanel grafik = new JPanel(new BorderLayout(16, 0));
        grafik.setOpaque(false);
        grafik.add(kartuBatang(), BorderLayout.CENTER);
        grafik.add(kartuDonat(), BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout(0, 16));
        atas.setOpaque(false);
        atas.add(statistik, BorderLayout.NORTH);
        atas.add(grafik, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        JPanel bawah = Tema.kartu();
        bawah.setLayout(new BorderLayout(0, 14));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(Tema.subjudul("Kendaraan sedang parkir"), BorderLayout.WEST);
        kepala.add(Tema.kecil("Estimasi memakai tarif snapshot masing-masing tiket"), BorderLayout.EAST);
        bawah.add(kepala, BorderLayout.NORTH);

        int[] lebar = { 150, 80, 80, 140, 80, 120 };
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        JScrollPane scroll = Tema.gulir(tabel);
        bawah.add(scroll, BorderLayout.CENTER);

        add(bawah, BorderLayout.CENTER);
    }

    private JPanel kartuBatang() {
        JPanel kartu = Tema.kartu();
        kartu.setLayout(new BorderLayout(0, 8));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(Tema.subjudul("Pendapatan 7 hari terakhir"), BorderLayout.WEST);
        kepala.add(lblTotalMinggu, BorderLayout.EAST);
        kartu.add(kepala, BorderLayout.NORTH);
        kartu.add(grafikBatang, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel kartuDonat() {
        JPanel kartu = Tema.kartu();
        kartu.setPreferredSize(new Dimension(350, 0));
        kartu.setLayout(new BorderLayout(0, 4));
        kartu.add(Tema.subjudul("Komposisi kendaraan"), BorderLayout.NORTH);
        kartu.add(grafikDonat, BorderLayout.CENTER);
        return kartu;
    }

    @Override
    public void muatUlang() {
        try {
            Map<JenisKendaraan, int[]> rekap = frame.parkir().kapasitas();
            int[] motor = rekap.getOrDefault(JenisKendaraan.MOTOR, new int[] { 0, 0 });
            int[] mobil = rekap.getOrDefault(JenisKendaraan.MOBIL, new int[] { 0, 0 });
            nilaiMotor.setText(motor[0] + "/" + motor[1]);
            nilaiMobil.setText(mobil[0] + "/" + mobil[1]);

            List<Tiket> aktif = frame.parkir().daftarAktif();
            nilaiAktif.setText(String.valueOf(aktif.size()));
            isiDaftarAktif(aktif);

            Map<LocalDate, long[]> grafik = frame.parkir().rekapHarian(7);
            isiGrafik(aktif, grafik);
            long hariIni = grafik.getOrDefault(Jam.sekarang().toLocalDate(), new long[] { 0, 0 })[1];
            nilaiPendapatan.setText(Money.format(hariIni));
        } catch (DataAccessException e) {
            nilaiMotor.setText("—");
            nilaiMobil.setText("—");
            nilaiAktif.setText("—");
            nilaiPendapatan.setText("—");
            lblTotalMinggu.setText("");
        }
    }

    private void isiDaftarAktif(List<Tiket> aktif) {
        List<Object[]> baris = new ArrayList<>();
        for (Tiket tiket : aktif) {
            RincianBiaya rincian = tiket.hitungRincian();
            baris.add(new Object[] {
                    tiket.getNomorTiket(),
                    tiket.getSlot().getNomor(),
                    tiket.getJenis().getLabel(),
                    Tema.waktu(tiket.getWaktuMasuk()),
                    Tema.bersatuan(rincian.getDurasiJam(), "jam"),
                    Money.format(rincian.getTotal())
            });
        }
        Tema.isiTabel(tabel, baris);
    }

    private void isiGrafik(List<Tiket> aktif, Map<LocalDate, long[]> rekap) {
        List<String> label = new ArrayList<>();
        long[] pendapatan = new long[rekap.size()];
        long total = 0;
        int i = 0;
        for (Map.Entry<LocalDate, long[]> entri : rekap.entrySet()) {
            label.add(NAMA_HARI[entri.getKey().getDayOfWeek().getValue() - 1]);
            pendapatan[i++] = entri.getValue()[1];
            total += entri.getValue()[1];
        }
        grafikBatang.setData(label, pendapatan);
        lblTotalMinggu.setText("Total " + Money.format(total));

        long motor = aktif.stream().filter(t -> t.getJenis() == JenisKendaraan.MOTOR).count();
        long mobil = aktif.size() - motor;
        grafikDonat.setData(List.of("Motor", "Mobil"), new long[] { motor, mobil },
                new java.awt.Color[] { Tema.CYAN, Tema.PRIMARY_HOVER });
    }
}
