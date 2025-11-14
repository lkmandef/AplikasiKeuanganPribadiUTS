/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

/**
 *
 * @author loona
 */
public class Transaksi {

    // Biar simpel, tanggal disimpan sebagai String dulu
    private String tanggal;
    private String jenis;           // "Pemasukan" / "Pengeluaran"
    private String kategori;        // Gaji, Makan, dll.
    private String deskripsi;
    private double jumlah;
    private String metodePembayaran; // Cash, Transfer, E-Wallet, dll.

    public Transaksi() {
    }

    public Transaksi(String tanggal, String jenis, String kategori,
                     String deskripsi, double jumlah, String metodePembayaran) {
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.jumlah = jumlah;
        this.metodePembayaran = metodePembayaran;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public double getJumlah() {
        return jumlah;
    }

    public void setJumlah(double jumlah) {
        this.jumlah = jumlah;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }
}
