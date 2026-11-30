import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Locale;
import java.util.Queue;
import java.util.Stack;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class TokoElektronik extends JFrame {
   private final Barang[] katalog = new Barang[]{new BarangElektronik("E001", "Smartphone Android 6/128GB", 3500000L, 10, 12), new BarangElektronik("E002", "Laptop 14 inci Core i5", 8500000L, 5, 24), new BarangElektronik("E003", "Smart TV LED 32 inci", 2300000L, 8, 12), new BarangElektronik("E004", "Headphone Bluetooth", 350000L, 20, 6), new BarangElektronik("E005", "Power Bank 10000mAh", 200000L, 30, 6), new BarangElektronik("E006", "Mouse Wireless", 120000L, 25, 3)};
   private final Stack<ItemTransaksi> keranjang = new Stack();
   private final Queue<Nota> antrianNota = new LinkedList();
   private int nomorNota = 1;
   private JTextField txtUsaha;
   private JComboBox<String> cmbBarang;
   private JLabel lblStok;
   private JLabel lblTotal;
   private JLabel lblAntrian;
   private JSpinner spnJumlah;
   private DefaultTableModel modelTabel;
   private JTextArea areaNota;

   public TokoElektronik() {
      this.setTitle("Nota Penjualan Toko Elektronik");
      this.setDefaultCloseOperation(3);
      this.setLayout(new BorderLayout(10, 10));
      this.buatPanelInput();
      this.buatPanelTabel();
      this.buatPanelNota();
      this.perbaruiInfoStok();
      this.pack();
      this.setLocationRelativeTo((Component)null);
   }

   private void buatPanelInput() {
      JPanel var1 = new JPanel(new GridLayout(3, 1, 5, 5));
      var1.setBorder(BorderFactory.createTitledBorder("Input Penjualan"));
      JPanel var2 = new JPanel(new FlowLayout(0));
      this.txtUsaha = new JTextField(16);
      String var3 = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID")));
      var2.add(new JLabel("Nama Usaha (opsional):"));
      var2.add(this.txtUsaha);
      var2.add(new JLabel("   Tanggal: " + var3));
      var1.add(var2);
      JPanel var4 = new JPanel(new FlowLayout(0));
      this.cmbBarang = new JComboBox();

      for(int var5 = 0; var5 < this.katalog.length; ++var5) {
         JComboBox var10000 = this.cmbBarang;
         String var10001 = this.katalog[var5].getNama();
         var10000.addItem(var10001 + " - " + Nota.formatRupiah(this.katalog[var5].getHarga()));
      }

      this.cmbBarang.addActionListener((var1x) -> this.perbaruiInfoStok());
      this.lblStok = new JLabel();
      var4.add(new JLabel("Barang:"));
      var4.add(this.cmbBarang);
      var4.add(this.lblStok);
      var1.add(var4);
      JPanel var7 = new JPanel(new FlowLayout(0));
      this.spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
      JButton var6 = new JButton("Tambah ke Nota");
      var6.addActionListener((var1x) -> this.tambahItem());
      var7.add(new JLabel("Jumlah:"));
      var7.add(this.spnJumlah);
      var7.add(var6);
      var1.add(var7);
      this.add(var1, "North");
   }

   private void buatPanelTabel() {
      String[] var1 = new String[]{"Barang", "Harga", "Jumlah", "Subtotal"};
      this.modelTabel = new DefaultTableModel(var1, 0) {
         public boolean isCellEditable(int var1, int var2) {
            return false;
         }
      };
      JTable var2 = new JTable(this.modelTabel);
      var2.getColumnModel().getColumn(0).setPreferredWidth(220);
      JScrollPane var3 = new JScrollPane(var2);
      var3.setPreferredSize(new Dimension(520, 220));
      this.lblTotal = new JLabel("TOTAL: Rp0");
      this.lblTotal.setFont(new Font("SansSerif", 1, 16));
      JButton var4 = new JButton("Batalkan Item Terakhir");
      JButton var5 = new JButton("Kosongkan");
      JButton var6 = new JButton("Selesaikan Transaksi");
      var4.addActionListener((var1x) -> this.batalkanItemTerakhir());
      var5.addActionListener((var1x) -> this.kosongkanKeranjang());
      var6.addActionListener((var1x) -> this.selesaikanTransaksi());
      JPanel var7 = new JPanel(new FlowLayout(0));
      var7.add(var4);
      var7.add(var5);
      var7.add(var6);
      JPanel var8 = new JPanel(new BorderLayout());
      var8.add(this.lblTotal, "North");
      var8.add(var7, "South");
      JPanel var9 = new JPanel(new BorderLayout(5, 5));
      var9.setBorder(BorderFactory.createTitledBorder("Daftar Barang"));
      var9.add(var3, "Center");
      var9.add(var8, "South");
      this.add(var9, "Center");
   }

   private void buatPanelNota() {
      this.areaNota = new JTextArea(22, 44);
      this.areaNota.setFont(new Font("Monospaced", 0, 12));
      this.areaNota.setEditable(false);
      this.lblAntrian = new JLabel();
      JButton var1 = new JButton("Cetak Nota Berikutnya");
      var1.addActionListener((var1x) -> this.cetakNotaBerikutnya());
      this.perbaruiLabelAntrian();
      JPanel var2 = new JPanel(new FlowLayout(0));
      var2.add(var1);
      var2.add(this.lblAntrian);
      JPanel var3 = new JPanel(new BorderLayout(5, 5));
      var3.setBorder(BorderFactory.createTitledBorder("Nota"));
      var3.add(var2, "North");
      var3.add(new JScrollPane(this.areaNota), "Center");
      this.add(var3, "East");
   }

   private void perbaruiInfoStok() {
      Barang var1 = this.katalog[this.cmbBarang.getSelectedIndex()];
      this.lblStok.setText("Stok: " + var1.getStok());
   }

   private void perbaruiLabelAntrian() {
      this.lblAntrian.setText("Antrian nota: " + this.antrianNota.size());
   }

   private void tambahItem() {
      Barang var1 = this.katalog[this.cmbBarang.getSelectedIndex()];
      int var2 = (Integer)this.spnJumlah.getValue();
      if (var2 <= 0) {
         JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0.", "Peringatan", 2);
      } else if (var2 > var1.getStok()) {
         JOptionPane.showMessageDialog(this, "Stok tidak cukup! Sisa stok " + var1.getNama() + ": " + var1.getStok(), "Peringatan", 2);
      } else {
         var1.kurangiStok(var2);
         this.keranjang.push(new ItemTransaksi(var1, var2));
         this.spnJumlah.setValue(1);
         this.segarkanTampilan();
      }

   }

   private void batalkanItemTerakhir() {
      if (this.keranjang.isEmpty()) {
         JOptionPane.showMessageDialog(this, "Belum ada barang di daftar.", "Info", 1);
      } else {
         ItemTransaksi var1 = (ItemTransaksi)this.keranjang.pop();
         var1.getBarang().tambahStok(var1.getJumlah());
         this.segarkanTampilan();
      }

   }

   private void kosongkanKeranjang() {
      while(!this.keranjang.isEmpty()) {
         ItemTransaksi var1 = (ItemTransaksi)this.keranjang.pop();
         var1.getBarang().tambahStok(var1.getJumlah());
      }

      this.segarkanTampilan();
   }

   private void selesaikanTransaksi() {
      if (this.keranjang.isEmpty()) {
         JOptionPane.showMessageDialog(this, "Tambahkan minimal satu barang dulu.", "Peringatan", 2);
      } else {
         ItemTransaksi[] var1 = (ItemTransaksi[])this.keranjang.toArray(new ItemTransaksi[0]);
         Nota var2 = new Nota(this.nomorNota, LocalDate.now(), this.txtUsaha.getText().trim(), var1);
         ++this.nomorNota;
         this.antrianNota.add(var2);
         this.keranjang.clear();
         this.segarkanTampilan();
         this.perbaruiLabelAntrian();
         JOptionPane.showMessageDialog(this, "Transaksi tersimpan. Nota No. " + var2.getNomor() + " masuk antrian cetak.", "Berhasil", 1);
      }
   }

   private void cetakNotaBerikutnya() {
      Nota var1 = (Nota)this.antrianNota.poll();
      if (var1 == null) {
         JOptionPane.showMessageDialog(this, "Tidak ada nota dalam antrian.", "Info", 1);
      } else {
         this.areaNota.setText(var1.buatTeks());
         this.perbaruiLabelAntrian();
      }

   }

   private void segarkanTampilan() {
      this.modelTabel.setRowCount(0);
      long var1 = 0L;

      for(ItemTransaksi var4 : this.keranjang) {
         this.modelTabel.addRow(new Object[]{var4.getBarang().info(), Nota.formatRupiah(var4.getBarang().getHarga()), var4.getJumlah(), Nota.formatRupiah(var4.hitungSubtotal())});
         var1 += var4.hitungSubtotal();
      }

      this.lblTotal.setText("TOTAL: " + Nota.formatRupiah(var1));
      this.perbaruiInfoStok();
   }

   public static void main(String[] var0) {
      SwingUtilities.invokeLater(() -> (new TokoElektronik()).setVisible(true));
   }
}
