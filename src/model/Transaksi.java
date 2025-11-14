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
    private String tanggal;        
    private String jenis;          // Pemasukan / Pengeluaran
    private String kategori;       // Gaji, Makan, dst
    private String metode;         // Cash, Transfer, E-Wallet, dst
    private String deskripsi;
    private double jumlah;

    public Transaksi() {}

    public Transaksi(String tanggal, String jenis, String kategori,
                     String metode, String deskripsi, double jumlah) {
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.kategori = kategori;
        this.metode = metode;
        this.deskripsi = deskripsi;
        this.jumlah = jumlah;
    }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public double getJumlah() { return jumlah; }
    public void setJumlah(double jumlah) { this.jumlah = jumlah; }
}
