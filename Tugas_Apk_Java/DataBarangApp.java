import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

// Kelas data barang
class Barang {
    String kode, nama;
    int stok;
    double harga;

    public Barang(String kode, String nama, int stok, double harga) {
        this.kode = kode;
        this.nama = nama;
        this.stok = stok;
        this.harga = harga;
    }

    @Override
    public String toString() {
        return "Kode: " + kode + " | Nama: " + nama + " | Stok: " + stok + " | Harga: Rp" + harga;
    }
}

// Kelas utama aplikasi
public class DataBarangApp extends JFrame {
    private JTextField txtKode, txtNama, txtStok, txtHarga, txtCari;
    private JTextArea areaTampilan;
    private JButton btnTambah, btnLihat, btnCari, btnHapus, btnReset;
    private ArrayList<Barang> daftarBarang = new ArrayList<>();
    private final String FILE_DATA = "data_barang.txt";

    public DataBarangApp() {
        setTitle("Aplikasi Pengelola Data Barang");
        setSize(580, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel input
        JPanel panelInput = new JPanel(new GridLayout(5, 2, 8, 8));
        panelInput.setBorder(BorderFactory.createTitledBorder("Masukkan Data"));
        panelInput.add(new JLabel("Kode Barang:"));
        txtKode = new JTextField();
        panelInput.add(txtKode);
        panelInput.add(new JLabel("Nama Barang:"));
        txtNama = new JTextField();
        panelInput.add(txtNama);
        panelInput.add(new JLabel("Stok:"));
        txtStok = new JTextField();
        panelInput.add(txtStok);
        panelInput.add(new JLabel("Harga:"));
        txtHarga = new JTextField();
        panelInput.add(txtHarga);
        panelInput.add(new JLabel("Cari / Hapus:"));
        txtCari = new JTextField();
        panelInput.add(txtCari);

        // Panel tombol
        JPanel panelTombol = new JPanel(new FlowLayout());
        btnTambah = new JButton("Tambah");
        btnLihat = new JButton("Lihat Semua");
        btnCari = new JButton("Cari");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");
        panelTombol.add(btnTambah);
        panelTombol.add(btnLihat);
        panelTombol.add(btnCari);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        // Area tampilan
        areaTampilan = new JTextArea();
        areaTampilan.setEditable(false);
        areaTampilan.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaTampilan);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Barang"));

        add(panelInput, BorderLayout.NORTH);
        add(panelTombol, BorderLayout.CENTER);
        add(scroll, BorderLayout.SOUTH);

        bacaDataDariFile();

        // Aksi tombol
        btnTambah.addActionListener(e -> tambahData());
        btnLihat.addActionListener(e -> tampilkanSemua());
        btnCari.addActionListener(e -> cariData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
    }

    private void tambahData() {
        try {
            String kode = txtKode.getText().trim();
            String nama = txtNama.getText().trim();
            int stok = Integer.parseInt(txtStok.getText().trim());
            double harga = Double.parseDouble(txtHarga.getText().trim());

            if (kode.isEmpty() || nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kode dan Nama tidak boleh kosong!");
                return;
            }

            daftarBarang.add(new Barang(kode, nama, stok, harga));
            simpanKeFile();
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan!");
            resetForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stok & Harga harus angka!");
        }
    }

    private void tampilkanSemua() {
        areaTampilan.setText("=== DAFTAR SEMUA BARANG ===\n");
        if (daftarBarang.isEmpty()) {
            areaTampilan.append("Belum ada data.");
            return;
        }
        for (Barang b : daftarBarang) areaTampilan.append(b.toString() + "\n");
    }

    private void cariData() {
        String kunci = txtCari.getText().trim().toLowerCase();
        areaTampilan.setText("=== HASIL PENCARIAN ===\n");
        boolean ketemu = false;
        for (Barang b : daftarBarang) {
            if (b.kode.toLowerCase().contains(kunci) || b.nama.toLowerCase().contains(kunci)) {
                areaTampilan.append(b.toString() + "\n");
                ketemu = true;
            }
        }
        if (!ketemu) areaTampilan.append("Data tidak ditemukan.");
    }

    private void hapusData() {
        String kode = txtCari.getText().trim();
        boolean berhasil = daftarBarang.removeIf(b -> b.kode.equalsIgnoreCase(kode));
        if (berhasil) {
            simpanKeFile();
            JOptionPane.showMessageDialog(this, "Data dihapus!");
            tampilkanSemua();
        } else {
            JOptionPane.showMessageDialog(this, "Kode tidak ditemukan!");
        }
    }

    private void resetForm() {
        txtKode.setText(""); txtNama.setText(""); txtStok.setText("");
        txtHarga.setText(""); txtCari.setText("");
    }

    private void simpanKeFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_DATA))) {
            for (Barang b : daftarBarang) bw.write(b.kode + ";" + b.nama + ";" + b.stok + ";" + b.harga + "\n");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan!");
        }
    }

    private void bacaDataDariFile() {
        File f = new File(FILE_DATA);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                String[] d = baris.split(";");
                if (d.length == 4) daftarBarang.add(new Barang(d[0], d[1], Integer.parseInt(d[2]), Double.parseDouble(d[3])));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal baca data!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DataBarangApp().setVisible(true));
    }
}