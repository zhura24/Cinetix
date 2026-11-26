import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Hierarki Pembayaran (Abstract Class) -> PembayaranTunai, PembayaranEWallet, PembayaranTransfer
// Polimorfisme: method proses() diimplementasikan berbeda untuk setiap jenis pembayaran
public abstract class Pembayaran {
    protected String idPembayaran;
    protected String status;
    protected double jumlah;
    protected String waktuBayar = null;
    protected Pemesanan pemesanan; // Relasi 1 - 1 Pemesanan

    public Pembayaran(Pemesanan pemesanan, String idPembayaran, String status, String waktuBayar) {
        this.idPembayaran = (idPembayaran != null) ? idPembayaran : CineTix.id("BYR");
        this.pemesanan = pemesanan;
        this.jumlah = pemesanan.getTotalHarga();
        this.status = status;
        this.waktuBayar = waktuBayar;
    }

    public Pembayaran(Pemesanan pemesanan) {
        this(pemesanan, null, "MENUNGGU", null);
    }

    // Polimorfisme: setiap kelas turunan wajib mengimplementasikan method proses()
    public abstract boolean proses();

    public String getIdPembayaran() { return idPembayaran; }
    public String getStatus() { return status; }
    public double getJumlah() { return jumlah; }
    public void setJumlah(double jumlah) { this.jumlah = jumlah; }
    public Pemesanan getPemesanan() { return pemesanan; }
    public String getWaktuBayar() { return waktuBayar; }

    protected void setStatus(String status) {
        this.status = status;
        if (status.equals("BERHASIL")) {
            this.waktuBayar = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }
}
