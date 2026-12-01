class Barang {
   private String kode;
   private String nama;
   private long harga;
   private int stok;

   public Barang(String var1, String var2, long var3, int var5) {
      this.kode = var1;
      this.nama = var2;
      this.harga = var3;
      this.stok = var5;
   }

   public String getKode() {
      return this.kode;
   }

   public String getNama() {
      return this.nama;
   }

   public long getHarga() {
      return this.harga;
   }

   public int getStok() {
      return this.stok;
   }

   public void kurangiStok(int var1) {
      this.stok -= var1;
   }

   public void tambahStok(int var1) {
      this.stok += var1;
   }

   public String info() {
      return this.nama;
   }
}
