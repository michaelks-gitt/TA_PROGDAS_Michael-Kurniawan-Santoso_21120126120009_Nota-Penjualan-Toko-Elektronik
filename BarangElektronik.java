class BarangElektronik extends Barang {
   private int garansiBulan;

   public BarangElektronik(String var1, String var2, long var3, int var5, int var6) {
      super(var1, var2, var3, var5);
      this.garansiBulan = var6;
   }

   public int getGaransiBulan() {
      return this.garansiBulan;
   }

   public String info() {
      String var10000 = this.getNama();
      return var10000 + " (garansi " + this.garansiBulan + " bln)";
   }
}
