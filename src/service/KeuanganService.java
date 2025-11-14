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

    public void tambah(Transaksi t) {
        if (t != null) daftar.add(t);
    }

    public void ubah(int index, Transaksi tBaru) {
        if (index >= 0 && index < daftar.size() && tBaru != null) {
            daftar.set(index, tBaru);
        }
    }

    public void hapus(int index) {
        if (index >= 0 && index < daftar.size()) {
            daftar.remove(index);
        }
    }

    public List<Transaksi> getSemua() {
        return new ArrayList<>(daftar);
    }

    public void setData(List<Transaksi> dataBaru) {
        daftar.clear();
        if (dataBaru != null) daftar.addAll(dataBaru);
    }

    public void clear() {
        daftar.clear();
    }

    public double totalPemasukan() {
        double t = 0;
        for (Transaksi trx : daftar) {
            if ("Pemasukan".equalsIgnoreCase(trx.getJenis())) {
                t += trx.getJumlah();
            }
        }
        return t;
    }

    public double totalPengeluaran() {
        double t = 0;
        for (Transaksi trx : daftar) {
            if ("Pengeluaran".equalsIgnoreCase(trx.getJenis())) {
                t += trx.getJumlah();
            }
        }
        return t;
    }

    public double saldo() {
        return totalPemasukan() - totalPengeluaran();
    }

    public List<Transaksi> cari(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getSemua();
        }
        String k = keyword.toLowerCase();
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : daftar) {
            if (t.getDeskripsi().toLowerCase().contains(k)
                    || t.getKategori().toLowerCase().contains(k)
                    || t.getMetode().toLowerCase().contains(k)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    // filter simpel berdasarkan bulan & tahun dari string "yyyy-MM-dd"
    public List<Transaksi> filter(String bulan, String tahun) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : daftar) {
            boolean ok = true;
            String tanggal = t.getTanggal();
            if (tanggal == null || tanggal.length() < 7) continue;

            if (tahun != null && !"Semua".equals(tahun)) {
                ok = ok && tanggal.substring(0, 4).equals(tahun);
            }
            if (bulan != null && !"Semua".equals(bulan)) {
                ok = ok && tanggal.substring(5, 7).equals(bulan);
            }
            if (ok) hasil.add(t);
        }
        return hasil;
    }
}