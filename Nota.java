import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

class Nota {
   private int nomor;
   private LocalDate tanggal;
   private String namaUsaha;
   private ItemTransaksi[] items;

   public Nota(int var1, LocalDate var2, String var3, ItemTransaksi[] var4) {
      this.nomor = var1;
      this.tanggal = var2;
      this.namaUsaha = var3;
      this.items = var4;
   }

   public int getNomor() {
      return this.nomor;
   }

   public long hitungTotalKotor() {
      long var1 = 0L;

      for(int var3 = 0; var3 < this.items.length; ++var3) {
         var1 += this.items[var3].hitungSubtotal();
      }

      return var1;
   }

   public int tentukanPersenDiskon() {
      long var1 = this.hitungTotalKotor();
      if (var1 >= 10000000L) {
         return 5;
      } else {
         return var1 >= 5000000L ? 2 : 0;
      }
   }

   public long hitungDiskon() {
      return this.hitungTotalKotor() * (long)this.tentukanPersenDiskon() / 100L;
   }

   public long hitungTotalAkhir() {
      return this.hitungTotalKotor() - this.hitungDiskon();
   }

   public String buatTeks() {
      String var1 = "=".repeat(44) + "\n";
      String var2 = "-".repeat(44) + "\n";
      StringBuilder var3 = new StringBuilder();
      var3.append(var1);
      if (!this.namaUsaha.isEmpty()) {
         var3.append(this.tengah(this.namaUsaha.toUpperCase(), 44)).append("\n");
      }

      var3.append(this.tengah("NOTA PENJUALAN", 44)).append("\n");
      var3.append(var1);
      var3.append("No. Nota : ").append(String.format("%04d", this.nomor)).append("\n");
      var3.append("Tanggal  : ").append(this.tanggal.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID")))).append("\n");
      var3.append(var2);

      for(int var4 = 0; var4 < this.items.length; ++var4) {
         ItemTransaksi var5 = this.items[var4];
         var3.append(var5.getBarang().getNama()).append("\n");
         int var10000 = var5.getJumlah();
         String var6 = "  " + var10000 + " x " + formatRupiah(var5.getBarang().getHarga());
         var3.append(String.format("%-24s%20s", var6, formatRupiah(var5.hitungSubtotal()))).append("\n");
      }

      var3.append(var2);
      var3.append(String.format("%-24s%20s", "Total", formatRupiah(this.hitungTotalKotor()))).append("\n");
      if (this.tentukanPersenDiskon() > 0) {
         var3.append(String.format("%-24s%20s", "Diskon " + this.tentukanPersenDiskon() + "%", "-" + formatRupiah(this.hitungDiskon()))).append("\n");
      }

      var3.append(var1);
      var3.append(String.format("%-24s%20s", "TOTAL BAYAR", formatRupiah(this.hitungTotalAkhir()))).append("\n");
      var3.append(var1);
      var3.append(this.tengah("Terima kasih atas kunjungan Anda", 44)).append("\n");
      return var3.toString();
   }

   private String tengah(String var1, int var2) {
      int var3 = (var2 - var1.length()) / 2;
      if (var3 < 0) {
         var3 = 0;
      }

      String var10000 = " ".repeat(var3);
      return var10000 + var1;
   }

   public static String formatRupiah(long var0) {
      return String.format(Locale.forLanguageTag("id-ID"), "Rp%,d", var0);
   }
}
