/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package storage;

/**
 *
 * @author loona
 */
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import model.Transaksi;

public class KeuanganStorage {

    private final Gson gson = new Gson();

    //Menyimpan daftar transaksi ke dalam file JSON.
    public void simpanKeJson(File file, List<Transaksi> data) throws IOException {
        if (file == null || data == null) return;
        try (Writer w = new BufferedWriter(new FileWriter(file))) {
            gson.toJson(data, w);
        }
    }
    //Membaca data transaksi dari file JSON.
    public List<Transaksi> muatDariJson(File file) throws IOException {
        if (file == null || !file.exists()) return new ArrayList<>();
        try (Reader r = new BufferedReader(new FileReader(file))) {
            Type listType = new TypeToken<List<Transaksi>>(){}.getType();
            List<Transaksi> data = gson.fromJson(r, listType);
            return (data != null) ? data : new ArrayList<>();
        }
    }
}