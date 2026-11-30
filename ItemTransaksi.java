class ItemTransaksi {
   private Barang barang;
   private int jumlah;

   public ItemTransaksi(Barang var1, int var2) {
      this.barang = var1;
      this.jumlah = var2;
   }

   public Barang getBarang() {
      return this.barang;
   }

   public int getJumlah() {
      return this.jumlah;
   }

   public long hitungSubtotal() {
      return this.barang.getHarga() * (long)this.jumlah;
   }
}
