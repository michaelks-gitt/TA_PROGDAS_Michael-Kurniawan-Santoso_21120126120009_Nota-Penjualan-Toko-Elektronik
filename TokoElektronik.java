import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Locale;
import java.util.Queue;
import java.util.Stack;

public class TokoElektronik extends JFrame {

    // STACK: keranjang belanja (LIFO) -> barang terakhir ditambah = pertama dibatalkan
    private final Stack<ItemTransaksi> keranjang = new Stack<>();

    // QUEUE: antrian nota menunggu dicetak (FIFO) -> nota pertama dicetak lebih dulu
    private final Queue<Nota> antrianNota = new LinkedList<>();

    private int nomorNota = 1;     // penomoran nota otomatis
    private int nomorBarang = 1;   // penomoran kode barang otomatis (B001, B002, ...)

    // Komponen GUI
    private JTextField txtUsaha, txtNamaBarang, txtHarga;
    private JLabel lblTotal, lblAntrian;
    private JSpinner spnJumlah, spnGaransi;
    private DefaultTableModel modelTabel;
    private JTextArea areaNota;

    public TokoElektronik() {
        setTitle("Nota Penjualan Toko Elektronik");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        buatPanelInput();
        buatPanelTabel();
        buatPanelNota();

        pack();
        setLocationRelativeTo(null);
    }

    // ---------- Bagian atas: input ----------
    private void buatPanelInput() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Input Penjualan"));

        // Baris 1: nama usaha (opsional) + tanggal
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtUsaha = new JTextField(16);
        String tanggal = LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID")));
        baris1.add(new JLabel("Nama Usaha (opsional):"));
        baris1.add(txtUsaha);
        baris1.add(new JLabel("   Tanggal: " + tanggal));
        panel.add(baris1);

        // Baris 2: nama barang + harga (diketik sendiri)
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtNamaBarang = new JTextField(18);
        txtHarga = new JTextField(10);
        txtHarga.addActionListener(e -> tambahItem());   // tekan Enter di kolom harga = tambah
        baris2.add(new JLabel("Nama Barang:"));
        baris2.add(txtNamaBarang);
        baris2.add(new JLabel("Harga (Rp):"));
        baris2.add(txtHarga);
        panel.add(baris2);

        // Baris 3: jumlah + garansi + tombol tambah
        JPanel baris3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spnGaransi = new JSpinner(new SpinnerNumberModel(0, 0, 120, 1));
        JButton btnTambah = new JButton("Tambah ke Nota");
        btnTambah.addActionListener(e -> tambahItem());
        baris3.add(new JLabel("Jumlah:"));
        baris3.add(spnJumlah);
        baris3.add(new JLabel("Garansi (bulan, 0 = tanpa garansi):"));
        baris3.add(spnGaransi);
        baris3.add(btnTambah);
        panel.add(baris3);

        add(panel, BorderLayout.NORTH);
    }

    // ---------- Bagian tengah: tabel keranjang + tombol ----------
    private void buatPanelTabel() {
        String[] kolom = {"Barang", "Harga", "Jumlah", "Subtotal"};   // array String
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabel = new JTable(modelTabel);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(220);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setPreferredSize(new Dimension(520, 220));

        lblTotal = new JLabel("TOTAL: Rp0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton btnUndo = new JButton("Batalkan Item Terakhir");
        JButton btnKosong = new JButton("Kosongkan");
        JButton btnSelesai = new JButton("Selesaikan Transaksi");
        btnUndo.addActionListener(e -> batalkanItemTerakhir());
        btnKosong.addActionListener(e -> kosongkanKeranjang());
        btnSelesai.addActionListener(e -> selesaikanTransaksi());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnUndo);
        tombol.add(btnKosong);
        tombol.add(btnSelesai);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblTotal, BorderLayout.NORTH);
        bawah.add(tombol, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout(5, 5));
        tengah.setBorder(BorderFactory.createTitledBorder("Daftar Barang"));
        tengah.add(scroll, BorderLayout.CENTER);
        tengah.add(bawah, BorderLayout.SOUTH);

        add(tengah, BorderLayout.CENTER);
    }

    // ---------- Bagian kanan: tampilan nota + antrian ----------
    private void buatPanelNota() {
        areaNota = new JTextArea(22, 44);
        areaNota.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaNota.setEditable(false);

        lblAntrian = new JLabel();
        JButton btnCetak = new JButton("Cetak Nota Berikutnya");
        btnCetak.addActionListener(e -> cetakNotaBerikutnya());
        perbaruiLabelAntrian();

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(btnCetak);
        atas.add(lblAntrian);

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Nota"));
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaNota), BorderLayout.CENTER);

        add(panel, BorderLayout.EAST);
    }

    // =========================================================
    //  METHOD-METHOD LOGIKA
    // =========================================================

    private void perbaruiLabelAntrian() {
        lblAntrian.setText("Antrian nota: " + antrianNota.size());
    }

    // Method bantu: menampilkan kotak peringatan
    private void tampilkanPeringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    // Menambah barang ke keranjang (STACK.push) dengan PENGKONDISIAN
    private void tambahItem() {
        String nama = txtNamaBarang.getText().trim();
        // Titik dan spasi dihapus supaya "3.500.000" tetap bisa dibaca
        String teksHarga = txtHarga.getText().trim().replace(".", "").replace(" ", "");
        int jumlah = (int) spnJumlah.getValue();
        int garansi = (int) spnGaransi.getValue();

        // --- Validasi input (pengkondisian) ---
        if (nama.isEmpty()) {
            tampilkanPeringatan("Nama barang tidak boleh kosong.");
            txtNamaBarang.requestFocusInWindow();
        } else if (!teksHarga.matches("\\d{1,12}")) {
            tampilkanPeringatan("Harga harus berupa angka bulat (maksimal 12 digit).\nContoh: 3500000");
            txtHarga.requestFocusInWindow();
        } else if (Long.parseLong(teksHarga) <= 0) {
            tampilkanPeringatan("Harga harus lebih dari 0.");
            txtHarga.requestFocusInWindow();
        } else if (jumlah <= 0) {
            tampilkanPeringatan("Jumlah harus lebih dari 0.");
        } else {
            long harga = Long.parseLong(teksHarga);
            String kode = String.format("B%03d", nomorBarang);
            nomorBarang++;

            // Jika garansi diisi -> BarangElektronik, jika tidak -> Barang biasa
            Barang barang;
            if (garansi > 0) {
                barang = new BarangElektronik(kode, nama, harga, garansi);
            } else {
                barang = new Barang(kode, nama, harga);
            }

            keranjang.push(new ItemTransaksi(barang, jumlah));   // STACK: push

            // Kosongkan kolom input agar siap untuk barang berikutnya
            txtNamaBarang.setText("");
            txtHarga.setText("");
            spnJumlah.setValue(1);
            spnGaransi.setValue(0);
            txtNamaBarang.requestFocusInWindow();

            segarkanTampilan();
        }
    }

    // Membatalkan item terakhir (STACK.pop)
    private void batalkanItemTerakhir() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada barang di daftar.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } else {
            keranjang.pop();                                 // STACK: pop
            segarkanTampilan();
        }
    }

    // Mengosongkan seluruh keranjang dengan perulangan pop
    private void kosongkanKeranjang() {
        while (!keranjang.isEmpty()) {
            keranjang.pop();
        }
        segarkanTampilan();
    }

    // Menyelesaikan transaksi -> nota masuk ke antrian (QUEUE.add)
    private void selesaikanTransaksi() {
        if (keranjang.isEmpty()) {
            tampilkanPeringatan("Tambahkan minimal satu barang dulu.");
            return;
        }

        ItemTransaksi[] items = keranjang.toArray(new ItemTransaksi[0]);
        Nota nota = new Nota(nomorNota, LocalDate.now(), txtUsaha.getText().trim(), items);
        nomorNota++;

        antrianNota.add(nota);                              // QUEUE: enqueue
        keranjang.clear();
        segarkanTampilan();
        perbaruiLabelAntrian();

        JOptionPane.showMessageDialog(this,
                "Transaksi tersimpan. Nota No. " + nota.getNomor() + " masuk antrian cetak.",
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    // Mencetak nota paling awal dalam antrian (QUEUE.poll)
    private void cetakNotaBerikutnya() {
        Nota nota = antrianNota.poll();                     // QUEUE: dequeue
        if (nota == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada nota dalam antrian.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } else {
            areaNota.setText(nota.buatTeks());
            perbaruiLabelAntrian();
        }
    }

    // Menyegarkan tabel dan total
    private void segarkanTampilan() {
        modelTabel.setRowCount(0);
        long total = 0;
        for (ItemTransaksi it : keranjang) {
            modelTabel.addRow(new Object[] {
                it.getBarang().info(),
                Nota.formatRupiah(it.getBarang().getHarga()),
                it.getJumlah(),
                Nota.formatRupiah(it.hitungSubtotal())
            });
            total += it.hitungSubtotal();
        }
        lblTotal.setText("TOTAL: " + Nota.formatRupiah(total));
    }

    // =========================================================
    //  MAIN
    // =========================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TokoElektronik().setVisible(true));
    }
}
