import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// ---------------------------------------------------------------
// CLASS Nota - satu transaksi lengkap
// ---------------------------------------------------------------
public class Nota {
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
            sb.append(it.getBarang().info()).append("\n");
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
