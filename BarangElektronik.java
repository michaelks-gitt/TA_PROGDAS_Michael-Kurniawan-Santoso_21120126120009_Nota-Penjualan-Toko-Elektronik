// ---------------------------------------------------------------
// CLASS BarangElektronik (turunan Barang) - contoh inheritance
// ---------------------------------------------------------------
public class BarangElektronik extends Barang {
    private int garansiBulan;

    public BarangElektronik(String kode, String nama, long harga, int garansiBulan) {
        super(kode, nama, harga);   // memanggil constructor induk
        this.garansiBulan = garansiBulan;
    }

    public int getGaransiBulan() { return garansiBulan; }

    @Override
    public String info() {            // contoh polymorphism (override)
        return getNama() + " (garansi " + garansiBulan + " bln)";
    }
}
