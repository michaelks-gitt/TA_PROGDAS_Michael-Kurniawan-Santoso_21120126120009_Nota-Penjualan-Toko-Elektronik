// ---------------------------------------------------------------
// CLASS ItemTransaksi - satu baris barang pada nota
// ---------------------------------------------------------------
public class ItemTransaksi {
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
