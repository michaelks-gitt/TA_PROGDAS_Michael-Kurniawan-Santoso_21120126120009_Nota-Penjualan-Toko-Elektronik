import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Locale;
import java.util.Queue;
import java.util.Stack;

/* ============================================================
 *  PROGRAM NOTA PENJUALAN TOKO ELEKTRONIK
 *  Unsur yang dipakai:
 *   1. Pengkondisian        -> if / else if / else (validasi, diskon)
 *   2. Array, variabel, tipe data -> Barang[] katalog, int, long, String, dll
 *   3. Function / method    -> hitungSubtotal(), formatRupiah(), dll
 *   4. OOP                  -> class Barang, BarangElektronik (inheritance),
 *                              ItemTransaksi, Nota (enkapsulasi)
 *   5. Stack & Queue        -> Stack = keranjang (undo item terakhir)
 *                              Queue = antrian nota yang menunggu dicetak
 *   6. GUI                  -> Java Swing
 * ============================================================ */

// ---------------------------------------------------------------
// CLASS 1: Barang (induk) - contoh enkapsulasi (atribut private)
// ---------------------------------------------------------------
class Barang {
    private String kode;
    private String nama;
    private long harga;   // long supaya aman untuk nilai jutaan
    private int stok;

    public Barang(String kode, String nama, long harga, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public long getHarga()  { return harga; }
    public int getStok()    { return stok; }

    public void kurangiStok(int jumlah) { stok -= jumlah; }
    public void tambahStok(int jumlah)  { stok += jumlah; }

    // Method yang akan di-override oleh class turunan
    public String info() {
        return nama;
    }
}

// ---------------------------------------------------------------
// CLASS 2: BarangElektronik (turunan Barang) - contoh inheritance
// ---------------------------------------------------------------
class BarangElektronik extends Barang {
    private int garansiBulan;

    public BarangElektronik(String kode, String nama, long harga, int stok, int garansiBulan) {
        super(kode, nama, harga, stok);   // memanggil constructor induk
        this.garansiBulan = garansiBulan;
    }

    public int getGaransiBulan() { return garansiBulan; }

    @Override
    public String info() {            // contoh polymorphism (override)
        return getNama() + " (garansi " + garansiBulan + " bln)";
    }
}

// ---------------------------------------------------------------
// CLASS 3: ItemTransaksi - satu baris barang pada nota
// ---------------------------------------------------------------
class ItemTransaksi {
    private Barang barang;
    private int jumlah;

    public ItemTransaksi(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = jumlah;
    }

    public Barang getBarang() { return barang; }
    public int getJumlah()    { return jumlah; }

    // Function: menghitung subtotal = harga x jumlah
    public long hitungSubtotal() {
        return barang.getHarga() * jumlah;
    }
}

// ---------------------------------------------------------------
// CLASS 4: Nota - satu transaksi lengkap
// ---------------------------------------------------------------
class Nota {
    private int nomor;
    private LocalDate tanggal;
    private String namaUsaha;
    private ItemTransaksi[] items;   // array item

    public Nota(int nomor, LocalDate tanggal, String namaUsaha, ItemTransaksi[] items) {
        this.nomor = nomor;
        this.tanggal = tanggal;
        this.namaUsaha = namaUsaha;
        this.items = items;
    }

    public int getNomor() { return nomor; }

    // Function: total seluruh subtotal (sebelum diskon)
    public long hitungTotalKotor() {
        long total = 0;
        for (int i = 0; i < items.length; i++) {
            total += items[i].hitungSubtotal();
        }
        return total;
    }

    // Function: persentase diskon ditentukan dengan PENGKONDISIAN
    public int tentukanPersenDiskon() {
        long total = hitungTotalKotor();
        if (total >= 10_000_000) {
            return 5;
        } else if (total >= 5_000_000) {
            return 2;
        } else {
            return 0;
        }
    }

    public long hitungDiskon() {
        return hitungTotalKotor() * tentukanPersenDiskon() / 100;
    }

    public long hitungTotalAkhir() {
        return hitungTotalKotor() - hitungDiskon();
    }

    // Function: membuat teks nota yang siap ditampilkan / dicetak
    public String buatTeks() {
        final int LEBAR = 44;
        String garis = "=".repeat(LEBAR) + "\n";
        String garisPutus = "-".repeat(LEBAR) + "\n";
        StringBuilder sb = new StringBuilder();

        sb.append(garis);
        // Nama usaha bersifat opsional: hanya dicetak jika diisi
        if (!namaUsaha.isEmpty()) {
            sb.append(tengah(namaUsaha.toUpperCase(), LEBAR)).append("\n");
        }
        sb.append(tengah("NOTA PENJUALAN", LEBAR)).append("\n");
        sb.append(garis);
        sb.append("No. Nota : ").append(String.format("%04d", nomor)).append("\n");
        sb.append("Tanggal  : ").append(tanggal.format(
                DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID")))).append("\n");
        sb.append(garisPutus);

        for (int i = 0; i < items.length; i++) {
            ItemTransaksi it = items[i];
            sb.append(it.getBarang().getNama()).append("\n");
            String kiri = "  " + it.getJumlah() + " x " + formatRupiah(it.getBarang().getHarga());
            sb.append(String.format("%-24s%20s", kiri, formatRupiah(it.hitungSubtotal()))).append("\n");
        }

        sb.append(garisPutus);
        sb.append(String.format("%-24s%20s", "Total", formatRupiah(hitungTotalKotor()))).append("\n");

        // Diskon hanya ditampilkan jika ada
        if (tentukanPersenDiskon() > 0) {
            sb.append(String.format("%-24s%20s", "Diskon " + tentukanPersenDiskon() + "%",
                    "-" + formatRupiah(hitungDiskon()))).append("\n");
        }

        sb.append(garis);
        sb.append(String.format("%-24s%20s", "TOTAL BAYAR", formatRupiah(hitungTotalAkhir()))).append("\n");
        sb.append(garis);
        sb.append(tengah("Terima kasih atas kunjungan Anda", LEBAR)).append("\n");
        return sb.toString();
    }

    // Function bantu: menengahkan teks
    private String tengah(String teks, int lebar) {
        int spasi = (lebar - teks.length()) / 2;
        if (spasi < 0) spasi = 0;
        return " ".repeat(spasi) + teks;
    }

    // Function statis: format angka menjadi Rupiah, contoh Rp3.500.000
    public static String formatRupiah(long nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp%,d", nilai);
    }
}

// ---------------------------------------------------------------
// CLASS UTAMA: GUI (Java Swing)
// ---------------------------------------------------------------
public class TokoElektronik extends JFrame {

    // ARRAY: katalog barang toko
    private final Barang[] katalog = {
        new BarangElektronik("E001", "Smartphone Android 6/128GB", 3_500_000, 10, 12),
        new BarangElektronik("E002", "Laptop 14 inci Core i5",     8_500_000,  5, 24),
        new BarangElektronik("E003", "Smart TV LED 32 inci",       2_300_000,  8, 12),
        new BarangElektronik("E004", "Headphone Bluetooth",          350_000, 20,  6),
        new BarangElektronik("E005", "Power Bank 10000mAh",          200_000, 30,  6),
        new BarangElektronik("E006", "Mouse Wireless",               120_000, 25,  3)
    };

    // STACK: keranjang belanja (LIFO) -> barang terakhir ditambah = pertama dibatalkan
    private final Stack<ItemTransaksi> keranjang = new Stack<>();

    // QUEUE: antrian nota menunggu dicetak (FIFO) -> nota pertama dicetak lebih dulu
    private final Queue<Nota> antrianNota = new LinkedList<>();

    private int nomorNota = 1;

    // Komponen GUI
    private JTextField txtUsaha;
    private JComboBox<String> cmbBarang;
    private JLabel lblStok, lblTotal, lblAntrian;
    private JSpinner spnJumlah;
    private DefaultTableModel modelTabel;
    private JTextArea areaNota;

    public TokoElektronik() {
        setTitle("Nota Penjualan Toko Elektronik");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        buatPanelInput();
        buatPanelTabel();
        buatPanelNota();

        perbaruiInfoStok();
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

        // Baris 2: pilih barang
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cmbBarang = new JComboBox<>();
        for (int i = 0; i < katalog.length; i++) {
            cmbBarang.addItem(katalog[i].getNama() + " - " + Nota.formatRupiah(katalog[i].getHarga()));
        }
        cmbBarang.addActionListener(e -> perbaruiInfoStok());
        lblStok = new JLabel();
        baris2.add(new JLabel("Barang:"));
        baris2.add(cmbBarang);
        baris2.add(lblStok);
        panel.add(baris2);

        // Baris 3: jumlah + tombol tambah
        JPanel baris3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        JButton btnTambah = new JButton("Tambah ke Nota");
        btnTambah.addActionListener(e -> tambahItem());
        baris3.add(new JLabel("Jumlah:"));
        baris3.add(spnJumlah);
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

    private void perbaruiInfoStok() {
        Barang b = katalog[cmbBarang.getSelectedIndex()];
        lblStok.setText("Stok: " + b.getStok());
    }

    private void perbaruiLabelAntrian() {
        lblAntrian.setText("Antrian nota: " + antrianNota.size());
    }

    // Menambah barang ke keranjang (STACK.push) dengan PENGKONDISIAN
    private void tambahItem() {
        Barang b = katalog[cmbBarang.getSelectedIndex()];
        int jumlah = (int) spnJumlah.getValue();

        if (jumlah <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        } else if (jumlah > b.getStok()) {
            JOptionPane.showMessageDialog(this,
                    "Stok tidak cukup! Sisa stok " + b.getNama() + ": " + b.getStok(),
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        } else {
            b.kurangiStok(jumlah);
            keranjang.push(new ItemTransaksi(b, jumlah));   // STACK: push
            spnJumlah.setValue(1);
            segarkanTampilan();
        }
    }

    // Membatalkan item terakhir (STACK.pop) -> stok dikembalikan
    private void batalkanItemTerakhir() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada barang di daftar.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } else {
            ItemTransaksi item = keranjang.pop();           // STACK: pop
            item.getBarang().tambahStok(item.getJumlah());
            segarkanTampilan();
        }
    }

    // Mengosongkan seluruh keranjang dengan perulangan pop
    private void kosongkanKeranjang() {
        while (!keranjang.isEmpty()) {
            ItemTransaksi item = keranjang.pop();
            item.getBarang().tambahStok(item.getJumlah());
        }
        segarkanTampilan();
    }

    // Menyelesaikan transaksi -> nota masuk ke antrian (QUEUE.add)
    private void selesaikanTransaksi() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal satu barang dulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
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

    // Menyegarkan tabel, total, dan stok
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
        perbaruiInfoStok();
    }

    // =========================================================
    //  MAIN
    // =========================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TokoElektronik().setVisible(true));
    }
}
