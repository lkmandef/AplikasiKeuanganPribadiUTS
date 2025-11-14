/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service;

/**
 *
 * @author loona
 */
import java.util.ArrayList;
import java.util.List;
import model.Transaksi;

public class KeuanganService {

    private final List<Transaksi> daftar = new ArrayList<>();

    public void tambahTransaksi(Transaksi t) {
        if (t != null) {
            daftar.add(t);
        }
    }

    public void ubahTransaksi(int index, Transaksi tBaru) {
        if (index >= 0 && index < daftar.size() && tBaru != null) {
            daftar.set(index, tBaru);
        }
    }

    public void hapusTransaksi(int index) {
        if (index >= 0 && index < daftar.size()) {
            daftar.remove(index);
        }
    }

    public List<Transaksi> getSemua() {
        // supaya tidak bisa diubah langsung dari luar
        return new ArrayList<>(daftar);
    }

    public void setData(List<Transaksi> dataBaru) {
        daftar.clear();
        if (dataBaru != null) {
            daftar.addAll(dataBaru);
        }
    }

    public double hitungTotalPemasukan() {
        double total = 0;
        for (Transaksi t : daftar) {
            if ("Pemasukan".equalsIgnoreCase(t.getJenis())) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    public double hitungTotalPengeluaran() {
        double total = 0;
        for (Transaksi t : daftar) {
            if ("Pengeluaran".equalsIgnoreCase(t.getJenis())) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    public double hitungSaldo() {
        return hitungTotalPemasukan() - hitungTotalPengeluaran();
    }

    public List<Transaksi> cari(String keyword) {
        List<Transaksi> hasil = new ArrayList<>();
        if (keyword == null || keyword.isEmpty()) {
            return getSemua();
        }
        String k = keyword.toLowerCase();
        for (Transaksi t : daftar) {
            if (t.getDeskripsi().toLowerCase().contains(k)
                    || t.getKategori().toLowerCase().contains(k)
                    || t.getMetodePembayaran().toLowerCase().contains(k)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    // Filter sederhana berdasarkan bulan, tahun, dan kategori/metode (opsional)
    // Misal format tanggal: "2025-11-14" (YYYY-MM-DD)
    public List<Transaksi> filter(String bulan, String tahun,
                                  String kategori, String metode) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : daftar) {
            boolean cocok = true;

            if (tahun != null && !tahun.isEmpty()) {
                cocok = cocok && t.getTanggal().startsWith(tahun);
            }

            if (bulan != null && !bulan.isEmpty()) {
                // asumsi bulan 2 digit, contoh "2025-11"
                String prefixBulan = tahun + "-" + bulan;
                if (tahun != null && !tahun.isEmpty()) {
                    cocok = cocok && t.getTanggal().startsWith(prefixBulan);
                }
            }

            if (kategori != null && !kategori.equalsIgnoreCase("Semua")) {
                cocok = cocok && kategori.equalsIgnoreCase(t.getKategori());
            }

            if (metode != null && !metode.equalsIgnoreCase("Semua")) {
                cocok = cocok && metode.equalsIgnoreCase(t.getMetodePembayaran());
            }

            if (cocok) {
                hasil.add(t);
            }
        }
        return hasil;
    }
}

