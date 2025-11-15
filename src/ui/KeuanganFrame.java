/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ui;
import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;   
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import model.Transaksi;
import service.KeuanganService;
import storage.KeuanganStorage;
import java.awt.Font;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.SwingWrapper;
/**
 *
 * @author loona
 */
public class KeuanganFrame extends javax.swing.JFrame {

    /**
     * Creates new form KeuanganFrame
     */
    public KeuanganFrame() {
        initComponents();
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        service = new KeuanganService();
        storage = new KeuanganStorage();

        initTable();
        initComboKategoriMetode();
        initComboFilter();
        tampilkanSemuaTransaksi();
        updateRingkasan();
        setupTableSelectionListener(); 
        setupHeaderUI();
        
        menuHelp.setText("Help");
        menuHelp.add(miAbout);
        menuBar.add(menuHelp);

        
        txtJumlah.addActionListener(new java.awt.event.ActionListener() {
        @Override
        public void actionPerformed(java.awt.event.ActionEvent e) {
            tambahTransaksi();
        }
    });

    //perbesar kolom pencarian
    txtCari.setColumns(20);
    txtCari.setText("");
    }

    // ================== INISIALISASI TABEL & COMBO ===================

    private void initTable() {
    tableModel = new DefaultTableModel(
            new Object[]{"Tanggal", "Jenis", "Kategori", "Metode", "Deskripsi", "Jumlah"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    tblTransaksi.setModel(tableModel);

    // === Format kolom Jumlah sebagai Rupiah ===
    javax.swing.table.TableColumn kolomJumlah =
            tblTransaksi.getColumnModel().getColumn(5); // index 5 = kolom "Jumlah"

    kolomJumlah.setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
        @Override
        protected void setValue(Object value) {
            if (value instanceof Number) {
                setHorizontalAlignment(RIGHT);
                setText(rupiahFormat.format(value)); // pakai NumberFormat Rupiah yang sudah ada
            } else {
                super.setValue(value);
            }
        }
    });
}

    private void initComboKategoriMetode() {
        cbKategori.removeAllItems();
        cbKategori.addItem("Gaji");
        cbKategori.addItem("Makan");
        cbKategori.addItem("Transport");
        cbKategori.addItem("Hiburan");
        cbKategori.addItem("Lainnya");

        cbMetode.removeAllItems();
        cbMetode.addItem("Cash");
        cbMetode.addItem("Transfer");
        cbMetode.addItem("E-Wallet");
        cbMetode.addItem("Lainnya");
    }

    private void initComboFilter() {
        lblCari.setText("Kata kunci");
        txtCari.setText("");

        lblBulan.setText("Bulan");
        cbBulan.removeAllItems();
        cbBulan.addItem("Semua");
        cbBulan.addItem("01");
        cbBulan.addItem("02");
        cbBulan.addItem("03");
        cbBulan.addItem("04");
        cbBulan.addItem("05");
        cbBulan.addItem("06");
        cbBulan.addItem("07");
        cbBulan.addItem("08");
        cbBulan.addItem("09");
        cbBulan.addItem("10");
        cbBulan.addItem("11");
        cbBulan.addItem("12");

        lblTahun.setText("Tahun");
        cbTahun.removeAllItems();
        cbTahun.addItem("Semua");
        cbTahun.addItem("2023");
        cbTahun.addItem("2024");
        cbTahun.addItem("2025");
    }

    // ================== HELPER DATA & RINGKASAN ===================

    private void tampilkanSemuaTransaksi() {
        tampilkanData(service.getSemua());
    }

    private void tampilkanData(List<Transaksi> data) {
        tableModel.setRowCount(0);
        for (Transaksi t : data) {
            tableModel.addRow(new Object[]{
                t.getTanggal(),
                t.getJenis(),
                t.getKategori(),
                t.getMetode(),
                t.getDeskripsi(),
                t.getJumlah()
            });
        }
    }

    private void updateRingkasan() {
    double totalMasuk = service.totalPemasukan();
    double totalKeluar = service.totalPengeluaran();
    double saldo = service.saldo();

    // === TAMPILKAN ANGKA KE LABEL ===
    lblSaldo.setText("Saldo: " + rupiahFormat.format(saldo));
    lblTotalPemasukan.setText("Total Pemasukan: " + rupiahFormat.format(totalMasuk));
    lblTotalPengeluaran.setText("Total Pengeluaran: " + rupiahFormat.format(totalKeluar));

    // === STYLING FONT (dijalankan sekali saja) ===
    if (!ringkasanStyled) {
        Font base = lblSaldo.getFont();
        Font boldBigger = base.deriveFont(Font.BOLD, base.getSize() + 2f);

        lblSaldo.setFont(boldBigger);
        lblTotalPengeluaran.setFont(boldBigger);
        lblTotalPemasukan.setFont(boldBigger);

        // kalau mau, judul juga dibesarin di sini (opsional)
        Font titleFont = lblTitle.getFont();
        lblTitle.setFont(titleFont.deriveFont(Font.BOLD, titleFont.getSize() + 3f));

        ringkasanStyled = true;
    }
}

    
    
    private String getTanggalFromChooser() {
        Date d = dateChooserTanggal.getDate();
        if (d == null) {
            return "";
        }
        return sdf.format(d);
    }

    private void resetForm() {
    // 1. Bersihkan pilihan di tabel dulu
    tblTransaksi.clearSelection();

    // 2. Kosongkan form transaksi
    dateChooserTanggal.setDate(null);
    cbJenis.setSelectedIndex(0);
    cbKategori.setSelectedIndex(0);
    cbMetode.setSelectedIndex(0);
    txtDeskripsi.setText("");
    txtJumlah.setText("");

    // 3. Reset bagian filter & pencarian
    txtCari.setText("");
    cbBulan.setSelectedItem("Semua");
    cbTahun.setSelectedItem("Semua");

    // 4. Tampilkan lagi semua transaksi di tabel
    tampilkanSemuaTransaksi();
}

    
    // ================== CRUD ===================

    private void tambahTransaksi() {
        try {
            String tanggal = getTanggalFromChooser();
            String jenis = (String) cbJenis.getSelectedItem();
            String kategori = (String) cbKategori.getSelectedItem();
            String metode = (String) cbMetode.getSelectedItem();
            String deskripsi = txtDeskripsi.getText().trim();
            String jumlahText = txtJumlah.getText().trim();

            if (tanggal.isEmpty() || deskripsi.isEmpty() || jumlahText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tanggal, deskripsi, dan jumlah harus diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double jumlah = Double.parseDouble(jumlahText);

            Transaksi t = new Transaksi(tanggal, jenis, kategori, metode, deskripsi, jumlah);
            service.tambah(t);

            tampilkanSemuaTransaksi();
            updateRingkasan();
            resetForm();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah harus berupa angka.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahTransaksi() {
        int row = tblTransaksi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang akan diubah.");
            return;
        }

        try {
            String tanggal = getTanggalFromChooser();
            String jenis = (String) cbJenis.getSelectedItem();
            String kategori = (String) cbKategori.getSelectedItem();
            String metode = (String) cbMetode.getSelectedItem();
            String deskripsi = txtDeskripsi.getText().trim();
            String jumlahText = txtJumlah.getText().trim();

            if (tanggal.isEmpty() || deskripsi.isEmpty() || jumlahText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tanggal, deskripsi, dan jumlah harus diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double jumlah = Double.parseDouble(jumlahText);

            Transaksi tBaru = new Transaksi(tanggal, jenis, kategori, metode, deskripsi, jumlah);
            service.ubah(row, tBaru);

            tampilkanSemuaTransaksi();
            updateRingkasan();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil diubah.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah harus berupa angka.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusTransaksi() {
        int row = tblTransaksi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang akan dihapus.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus transaksi ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            service.hapus(row);
            tampilkanSemuaTransaksi();
            updateRingkasan();
            resetForm();
        }
    }
    
    // ================== CARI, FILTER, JSON ===================

    private void cariTransaksi() {
        String keyword = txtCari.getText().trim();
        List<Transaksi> hasil = service.cari(keyword);
        tampilkanData(hasil);
    }

    private void filterTransaksi() {
        String bulan = (String) cbBulan.getSelectedItem();
        String tahun = (String) cbTahun.getSelectedItem();
        if (bulan == null) {
            bulan = "Semua";
        }
        if (tahun == null) {
            tahun = "Semua";
        }

        List<Transaksi> hasil = service.filter(bulan, tahun);
        tampilkanData(hasil);
    }
    
private void tampilkanGrafikPengeluaran() {
    try {
        // ambil semua transaksi dari service
        List<Transaksi> semua = service.getSemua();
        if (semua.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada data transaksi.");
            return;
        }

        // kelompokkan PENGELUARAN per kategori
        Map<String, Double> mapKategori = new LinkedHashMap<>();
        for (Transaksi t : semua) {
            if (!"Pengeluaran".equalsIgnoreCase(t.getJenis())) {
                continue; // cuma pengeluaran yang digrafikkan
            }
            mapKategori.merge(t.getKategori(), t.getJumlah(), Double::sum);
        }

        if (mapKategori.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada data pengeluaran untuk digrafikkan.");
            return;
        }

        java.util.List<String> kategori = new ArrayList<>(mapKategori.keySet());
        java.util.List<Double> nilai    = new ArrayList<>(mapKategori.values());

        final CategoryChart chart = new CategoryChartBuilder()
                .width(800)
                .height(600)
                .title("Pengeluaran per Kategori")
                .xAxisTitle("Kategori")
                .yAxisTitle("Jumlah (Rp)")
                .build();

        chart.addSeries("Pengeluaran", kategori, nilai);
        //=== Supaya sumbu Y tidak pakai notasi E (eksponensial) ===
        chart.getStyler().setYAxisDecimalPattern("#,###"); // contoh: 50.000, 100.000
        // optional: mulai dari 0 biar lebih enak dilihat
        chart.getStyler().setYAxisMin(0.0);

        // ==== tampilkan chart di thread terpisah dan ubah close operation ====
        new Thread(() -> {
            try {
                SwingWrapper<CategoryChart> wrapper = new SwingWrapper<>(chart);
                javax.swing.JFrame frame = wrapper.displayChart();
                frame.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            } catch (Throwable ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(
                        this,
                        "Terjadi error saat membuka window grafik:\n"
                                + ex.getClass().getName() + ": " + ex.getMessage(),
                        "Error Grafik",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }, "XChart-Display-Thread").start();

    } catch (Throwable ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(
                this,
                "Terjadi error saat menyiapkan data grafik:\n"
                        + ex.getClass().getName() + ": " + ex.getMessage(),
                "Error Grafik",
                JOptionPane.ERROR_MESSAGE
        );
    }
}



    private void simpanJson() {
        try {
            File f = new File("data_keuangan.json");
            storage.simpanKeJson(f, service.getSemua());
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke " + f.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan data: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatJson() {
        try {
            File f = new File("data_keuangan.json");
            if (!f.exists()) {
                JOptionPane.showMessageDialog(this, "File JSON belum ada.");
                return;
            }
            List<Transaksi> data = storage.muatDariJson(f);
            service.setData(data);
            tampilkanSemuaTransaksi();
            updateRingkasan();
            JOptionPane.showMessageDialog(this, "Data berhasil dimuat dari " + f.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ================== LISTENER TABEL (klik baris → isi form) ===================

    private void setupTableSelectionListener() {
        tblTransaksi.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (e.getValueIsAdjusting()) {
                    return;
                }

                int row = tblTransaksi.getSelectedRow();
                if (row < 0) {
                    return;
                }

                String tanggalStr = tableModel.getValueAt(row, 0).toString();
                String jenis = tableModel.getValueAt(row, 1).toString();
                String kategori = tableModel.getValueAt(row, 2).toString();
                String metode = tableModel.getValueAt(row, 3).toString();
                String deskripsi = tableModel.getValueAt(row, 4).toString();
                String jumlahStr = tableModel.getValueAt(row, 5).toString();

                try {
                    Date d = sdf.parse(tanggalStr);
                    dateChooserTanggal.setDate(d);
                } catch (ParseException ex) {
                    dateChooserTanggal.setDate(null);
                }

                cbJenis.setSelectedItem(jenis);
                cbKategori.setSelectedItem(kategori);
                cbMetode.setSelectedItem(metode);
                txtDeskripsi.setText(deskripsi);
                txtJumlah.setText(jumlahStr);
            }
        });
    }
    
    //header
    private void setupHeaderUI() {
    // Layout vertikal (judul di atas, ringkasan di bawah)
    pnlHeader.removeAll();
    pnlHeader.setLayout(new javax.swing.BoxLayout(pnlHeader, javax.swing.BoxLayout.Y_AXIS));

    // ====== JUDUL ======
    lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    lblTitle.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

    // (optional) font judul sedikit lebih besar
    java.awt.Font titleFont = lblTitle.getFont();
    lblTitle.setFont(titleFont.deriveFont(java.awt.Font.BOLD, titleFont.getSize() + 2f));

    // ====== PANEL RINGKASAN ======
    javax.swing.JPanel pnlRingkasan = new javax.swing.JPanel(
            new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 25, 5)); // 25 = jarak antar label
    pnlRingkasan.setOpaque(false); // biar warna sama dengan header

    pnlRingkasan.add(lblSaldo);
    pnlRingkasan.add(lblTotalPemasukan);
    pnlRingkasan.add(lblTotalPengeluaran);

    // (optional) warna beda biar mudah dibaca
    lblSaldo.setForeground(new java.awt.Color(0, 102, 204));        // biru
    lblTotalPemasukan.setForeground(new java.awt.Color(0, 153, 0)); // hijau
    lblTotalPengeluaran.setForeground(new java.awt.Color(204, 0, 0)); // merah

    pnlHeader.add(lblTitle);
    pnlHeader.add(pnlRingkasan);

    // refresh tampilan
    pnlHeader.revalidate();
    pnlHeader.repaint();
}

    // ================== FIELD & FORMAT ===================

    private KeuanganService service;
    private boolean ringkasanStyled = false;
    private KeuanganStorage storage;
    private DefaultTableModel tableModel;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
    private final NumberFormat rupiahFormat
            = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSaldo = new javax.swing.JLabel();
        lblTotalPengeluaran = new javax.swing.JLabel();
        lblTotalPemasukan = new javax.swing.JLabel();
        pnlCenter = new javax.swing.JPanel();
        pnlInput = new javax.swing.JPanel();
        lblTanggal = new javax.swing.JLabel();
        dateChooserTanggal = new com.toedter.calendar.JDateChooser();
        lblJenis = new javax.swing.JLabel();
        cbJenis = new javax.swing.JComboBox<>();
        lblKategori = new javax.swing.JLabel();
        cbKategori = new javax.swing.JComboBox<>();
        lblMetode = new javax.swing.JLabel();
        cbMetode = new javax.swing.JComboBox<>();
        lblDeskripsi = new javax.swing.JLabel();
        scrollDeskripsi = new javax.swing.JScrollPane();
        txtDeskripsi = new javax.swing.JTextArea();
        lblJumlah = new javax.swing.JLabel();
        txtJumlah = new javax.swing.JTextField();
        pnlCrudButtons = new javax.swing.JPanel();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        pnlFilter = new javax.swing.JPanel();
        lblCari = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        lblTahun = new javax.swing.JLabel();
        cbTahun = new javax.swing.JComboBox<>();
        lblBulan = new javax.swing.JLabel();
        cbBulan = new javax.swing.JComboBox<>();
        btnFilter = new javax.swing.JButton();
        pnlTable = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTransaksi = new javax.swing.JTable();
        pnlFooter = new javax.swing.JPanel();
        btnSaveJson = new javax.swing.JButton();
        btnLoadJson = new javax.swing.JButton();
        btnGrafik = new javax.swing.JButton();
        menuBar = new javax.swing.JMenuBar();
        menuFile = new javax.swing.JMenu();
        miNewData = new javax.swing.JMenuItem();
        miLoadJson = new javax.swing.JMenuItem();
        miSaveJson = new javax.swing.JMenuItem();
        miExit = new javax.swing.JMenuItem();
        menuLaporan = new javax.swing.JMenu();
        miTampilGrafik = new javax.swing.JMenuItem();
        menuHelp = new javax.swing.JMenu();
        miAbout = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlHeader.setBorder(javax.swing.BorderFactory.createTitledBorder("Ringkasan Keuangan"));

        lblTitle.setText("Aplikasi Keuangan Pribadi");
        pnlHeader.add(lblTitle);

        lblSaldo.setText("Saldo: 0");
        pnlHeader.add(lblSaldo);

        lblTotalPengeluaran.setText("Total Pengeluaran: 0");
        pnlHeader.add(lblTotalPengeluaran);

        lblTotalPemasukan.setText("Total Pemasukan: 0");
        pnlHeader.add(lblTotalPemasukan);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setLayout(new java.awt.BorderLayout());

        pnlInput.setBorder(javax.swing.BorderFactory.createTitledBorder("Form Transaksi"));

        lblTanggal.setText("Tanggal");

        dateChooserTanggal.setDateFormatString("dd-MM-yyyy");

        lblJenis.setText("Jenis");

        cbJenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pemasukan", "Pengeluaran" }));

        lblKategori.setText("Kategori");

        cbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblMetode.setText("Metode");

        cbMetode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblDeskripsi.setText("Deskripsi");

        txtDeskripsi.setColumns(20);
        txtDeskripsi.setRows(5);
        scrollDeskripsi.setViewportView(txtDeskripsi);

        lblJumlah.setText("Jumlah");

        btnTambah.setText("Tambah");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });
        pnlCrudButtons.add(btnTambah);

        btnUbah.setText("Ubah");
        btnUbah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahActionPerformed(evt);
            }
        });
        pnlCrudButtons.add(btnUbah);

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });
        pnlCrudButtons.add(btnHapus);

        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });
        pnlCrudButtons.add(btnReset);

        javax.swing.GroupLayout pnlInputLayout = new javax.swing.GroupLayout(pnlInput);
        pnlInput.setLayout(pnlInputLayout);
        pnlInputLayout.setHorizontalGroup(
            pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInputLayout.createSequentialGroup()
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlInputLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTanggal)
                            .addComponent(lblJenis)
                            .addComponent(lblKategori)
                            .addComponent(lblMetode)
                            .addComponent(lblDeskripsi)
                            .addComponent(lblJumlah))
                        .addGap(23, 23, 23)
                        .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(dateChooserTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, 738, Short.MAX_VALUE)
                            .addComponent(cbJenis, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cbKategori, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cbMetode, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtJumlah)
                            .addComponent(scrollDeskripsi)))
                    .addComponent(pnlCrudButtons, javax.swing.GroupLayout.DEFAULT_SIZE, 813, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlInputLayout.setVerticalGroup(
            pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInputLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblTanggal)
                    .addComponent(dateChooserTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(cbJenis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblJenis))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(cbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKategori))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(cbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMetode))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDeskripsi)
                    .addComponent(scrollDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJumlah)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlCrudButtons, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlCenter.add(pnlInput, java.awt.BorderLayout.NORTH);

        lblCari.setText("Pencarian");
        pnlFilter.add(lblCari);

        txtCari.setText("                        ");
        pnlFilter.add(txtCari);

        btnCari.setText("Cari");
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });
        pnlFilter.add(btnCari);

        lblTahun.setText("Tahun");
        lblTahun.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                lblTahunAncestorAdded(evt);
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        pnlFilter.add(lblTahun);

        cbTahun.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlFilter.add(cbTahun);

        lblBulan.setText("Bulan");
        pnlFilter.add(lblBulan);

        cbBulan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlFilter.add(cbBulan);

        btnFilter.setText("Filter");
        btnFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFilterActionPerformed(evt);
            }
        });
        pnlFilter.add(btnFilter);

        pnlCenter.add(pnlFilter, java.awt.BorderLayout.SOUTH);

        pnlTable.setLayout(new java.awt.BorderLayout());

        tblTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblTransaksi);

        pnlTable.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        pnlCenter.add(pnlTable, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlCenter, java.awt.BorderLayout.CENTER);

        btnSaveJson.setText("Simpan JSON");
        btnSaveJson.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveJsonActionPerformed(evt);
            }
        });
        pnlFooter.add(btnSaveJson);

        btnLoadJson.setText("Muat JSON");
        btnLoadJson.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoadJsonActionPerformed(evt);
            }
        });
        pnlFooter.add(btnLoadJson);

        btnGrafik.setText("Tampilkan Grafik");
        btnGrafik.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGrafikActionPerformed(evt);
            }
        });
        pnlFooter.add(btnGrafik);

        getContentPane().add(pnlFooter, java.awt.BorderLayout.SOUTH);

        menuFile.setText("File");

        miNewData.setText("New Data");
        miNewData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miNewDataActionPerformed(evt);
            }
        });
        menuFile.add(miNewData);

        miLoadJson.setText("Load JSON");
        miLoadJson.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miLoadJsonActionPerformed(evt);
            }
        });
        menuFile.add(miLoadJson);

        miSaveJson.setText("Save JSON");
        miSaveJson.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miSaveJsonActionPerformed(evt);
            }
        });
        menuFile.add(miSaveJson);

        miExit.setText("Exit");
        miExit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miExitActionPerformed(evt);
            }
        });
        menuFile.add(miExit);

        menuBar.add(menuFile);

        menuLaporan.setText("Laporan");

        miTampilGrafik.setText("Tampilkan Grafik Pengeluaran");
        miTampilGrafik.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miTampilGrafikActionPerformed(evt);
            }
        });
        menuLaporan.add(miTampilGrafik);

        menuBar.add(menuLaporan);

        menuHelp.setText("Help");

        miAbout.setText("About");
        miAbout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                miAboutActionPerformed(evt);
            }
        });
        menuHelp.add(miAbout);

        menuBar.add(menuHelp);

        setJMenuBar(menuBar);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
    tambahTransaksi();        // TODO add your handling code here:
    }//GEN-LAST:event_btnTambahActionPerformed

    private void miLoadJsonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miLoadJsonActionPerformed
    muatJson();        // TODO add your handling code here:
    }//GEN-LAST:event_miLoadJsonActionPerformed

    private void miExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miExitActionPerformed
    dispose();        // TODO add your handling code here:
    }//GEN-LAST:event_miExitActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
    ubahTransaksi();        // TODO add your handling code here:
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
    hapusTransaksi();        // TODO add your handling code here:
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
    resetForm();        // TODO add your handling code here:
    }//GEN-LAST:event_btnResetActionPerformed

    private void lblTahunAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_lblTahunAncestorAdded
       // TODO add your handling code here:
    }//GEN-LAST:event_lblTahunAncestorAdded

    private void btnFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterActionPerformed
    filterTransaksi();        // TODO add your handling code here:
    }//GEN-LAST:event_btnFilterActionPerformed

    private void btnSaveJsonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveJsonActionPerformed
    simpanJson();        // TODO add your handling code here:
    }//GEN-LAST:event_btnSaveJsonActionPerformed

    private void btnLoadJsonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoadJsonActionPerformed
    muatJson();        // TODO add your handling code here:
    }//GEN-LAST:event_btnLoadJsonActionPerformed

    private void miSaveJsonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miSaveJsonActionPerformed
    simpanJson();        // TODO add your handling code here:
    }//GEN-LAST:event_miSaveJsonActionPerformed

    private void miNewDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miNewDataActionPerformed
    service.clear();
    tampilkanSemuaTransaksi();
    updateRingkasan();        // TODO add your handling code here:
    }//GEN-LAST:event_miNewDataActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
    cariTransaksi();        // TODO add your handling code here:
    }//GEN-LAST:event_btnCariActionPerformed

    private void btnGrafikActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGrafikActionPerformed
    tampilkanGrafikPengeluaran();        // TODO add your handling code here:
    }//GEN-LAST:event_btnGrafikActionPerformed

    private void miTampilGrafikActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miTampilGrafikActionPerformed
    tampilkanGrafikPengeluaran();        // TODO add your handling code here:
    }//GEN-LAST:event_miTampilGrafikActionPerformed

    private void miAboutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miAboutActionPerformed
    JOptionPane.showMessageDialog(
        this,
        "Aplikasi Keuangan Pribadi\n"
      + "Versi : 1.0\n"
      + "Pengembang : Lukmanul Hakim (2310010398)\n"
      + "Kelas : TI-5C Reg BJM - UNISKA\n\n"
      + "Fitur utama:\n"
      + "- Input pemasukan & pengeluaran\n"
      + "- Filter berdasarkan bulan & tahun\n"
      + "- Simpan & muat data JSON\n"
      + "- Grafik pengeluaran per kategori",
        "Tentang Aplikasi",
        JOptionPane.INFORMATION_MESSAGE
    );        // TODO add your handling code here:
    }//GEN-LAST:event_miAboutActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(KeuanganFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(KeuanganFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(KeuanganFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(KeuanganFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new KeuanganFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnGrafik;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnLoadJson;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSaveJson;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cbBulan;
    private javax.swing.JComboBox<String> cbJenis;
    private javax.swing.JComboBox<String> cbKategori;
    private javax.swing.JComboBox<String> cbMetode;
    private javax.swing.JComboBox<String> cbTahun;
    private com.toedter.calendar.JDateChooser dateChooserTanggal;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBulan;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblJenis;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblMetode;
    private javax.swing.JLabel lblSaldo;
    private javax.swing.JLabel lblTahun;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotalPemasukan;
    private javax.swing.JLabel lblTotalPengeluaran;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuFile;
    private javax.swing.JMenu menuHelp;
    private javax.swing.JMenu menuLaporan;
    private javax.swing.JMenuItem miAbout;
    private javax.swing.JMenuItem miExit;
    private javax.swing.JMenuItem miLoadJson;
    private javax.swing.JMenuItem miNewData;
    private javax.swing.JMenuItem miSaveJson;
    private javax.swing.JMenuItem miTampilGrafik;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlCrudButtons;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlInput;
    private javax.swing.JPanel pnlTable;
    private javax.swing.JScrollPane scrollDeskripsi;
    private javax.swing.JTable tblTransaksi;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextArea txtDeskripsi;
    private javax.swing.JTextField txtJumlah;
    // End of variables declaration//GEN-END:variables
}
