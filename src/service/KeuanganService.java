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
    
    /** List internal yang menyimpan semua transaksi di memori. */
    private final List<Transaksi> daftar = new ArrayList<>();

    //Menambahkan transaksi baru ke dalam list.
    public void tambah(Transaksi t) {
        if (t != null) daftar.add(t);
    }

    //Mengubah transaksi pada posisi tertentu di list.
    public void ubah(int index, Transaksi tBaru) {
        if (index >= 0 && index < daftar.size() && tBaru != null) {
            daftar.set(index, tBaru);
        }
    }
    
    //Menghapus transaksi pada posisi tertentu di list.
    public void hapus(int index) {
        if (index >= 0 && index < daftar.size()) {
            daftar.remove(index);
        }
    }

    //Mengambil semua transaksi yang tersimpan.
    public List<Transaksi> getSemua() {
        return new ArrayList<>(daftar);
    }

    public void setData(List<Transaksi> dataBaru) {
        daftar.clear();
        if (dataBaru != null) daftar.addAll(dataBaru);
    }

     /**
     * Menghapus semua data transaksi di memori.
     * Dipakai saat pengguna memilih menu "New Data".
     */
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

    //Menghitung saldo akhir.
    public double saldo() {
        return totalPemasukan() - totalPengeluaran();
    }

    //Mencari transaksi berdasarkan kata kunci.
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
        String tanggal = t.getTanggal();   // contoh: "14-11-2025"
        if (tanggal == null || tanggal.length() < 10) continue;

        boolean ok = true;

        // format dd-MM-yyyy => dd(0-1) - MM(3-4) - yyyy(6-9)
        String bulanTrx = tanggal.substring(3, 5);
        String tahunTrx = tanggal.substring(6, 10);

        if (tahun != null && !"Semua".equals(tahun)) {
            ok = ok && tahunTrx.equals(tahun);
        }
        if (bulan != null && !"Semua".equals(bulan)) {
            ok = ok && bulanTrx.equals(bulan);   // cbBulan: "01".."12"
        }

        if (ok) {
            hasil.add(t);
        }
    }

    return hasil;
}


}