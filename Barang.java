// ---------------------------------------------------------------
// CLASS Barang (induk) - contoh enkapsulasi (atribut private)
// ---------------------------------------------------------------
public class Barang {
    private String kode;
    private String nama;
    private long harga;   // long supaya aman untuk nilai jutaan

    public Barang(String kode, String nama, long harga) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public long getHarga()  { return harga; }

    // Method yang akan di-override oleh class turunan
    public String info() {
        return nama;
    }
}
