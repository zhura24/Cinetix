import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Relasi:
// - Pelanggan 1 - * Pemesanan (melakukan)
// - Jadwal 1 - * Pemesanan (dipesan lewat)
// - Pemesanan 1 - 1 Pembayaran (dibayar dengan)
// - Komposisi: Pemesanan menghasilkan 1..* Tiket
public class Pemesanan {
    private String idPemesanan;
    private String waktuPesan; // format yyyy-MM-dd HH:mm:ss
    private StatusPesanan status;
    private double totalHarga = 0;
    private Pelanggan pelanggan;
    private Jadwal jadwal;
    private Pembayaran pembayaran = null;
    private List<Tiket> tiket = new ArrayList<>(); // Komposisi

    public Pemesanan(Pelanggan pelanggan, Jadwal jadwal, String idPemesanan, String waktuPesan,
                     StatusPesanan status, double totalHarga) {
        this.idPemesanan = (idPemesanan != null) ? idPemesanan : CineTix.id("P");
        this.waktuPesan = (waktuPesan != null) ? waktuPesan : LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.status = status;
        this.pelanggan = pelanggan;
        this.jadwal = jadwal;
        this.totalHarga = totalHarga;
    }

    public Pemesanan(Pelanggan pelanggan, Jadwal jadwal) {
        this(pelanggan, jadwal, null, null, StatusPesanan.MENUNGGU_PEMBAYARAN, 0);
    }

    /** Menghitung total harga tiket berdasarkan jenis studio (Polimorfisme) */
    public double hitungTotal() {
        double hargaPerTiket = jadwal.getStudio().hitungHarga(jadwal.getHargaDasar());
        this.totalHarga = tiket.size() * hargaPerTiket;
        return this.totalHarga;
    }

    /** Tiap kursi menjadi satu Tiket (Tiket * - 1 Kursi); kursi ditahan sementara */
    public void tambahKursi(Kursi kursi) {
        kursi.tahan();
        this.tiket.add(new Tiket(this, kursi));
    }

    /** Konfirmasi pesanan setelah pembayaran berhasil: kursi terpesan + kode tiket unik */
    public void konfirmasi() {
        this.status = StatusPesanan.DIKONFIRMASI;
        for (Tiket t : tiket) {
            t.getKursi().pesan();
            if (t.getKodeTiket().equals("-") || t.getKodeTiket().isEmpty()) {
                t.generateKode();
            }
        }
        CineTix.updatePesanan(this);
    }

    /** Membatalkan pesanan dan melepaskan kembali kursi yang ditahan */
    public void batalkan() {
        this.status = StatusPesanan.DIBATALKAN;
        for (Tiket t : tiket) {
            t.getKursi().lepas();
        }
        CineTix.updatePesanan(this);
    }

    /** Cek apakah waktu pembayaran telah kadaluarsa (15 menit) */
    public boolean isExpired() {
        if (status != StatusPesanan.MENUNGGU_PEMBAYARAN) return false;
        LocalDateTime batasWaktu = LocalDateTime.parse(waktuPesan, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                .plusMinutes(CineTix.BATAS_BAYAR_MENIT);
        return LocalDateTime.now().isAfter(batasWaktu);
    }

    public int getSisaWaktuDetik() {
        if (status != StatusPesanan.MENUNGGU_PEMBAYARAN) return 0;
        LocalDateTime batasWaktu = LocalDateTime.parse(waktuPesan, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                .plusMinutes(CineTix.BATAS_BAYAR_MENIT);
        long sisa = Duration.between(LocalDateTime.now(), batasWaktu).getSeconds();
        return (int) Math.max(0, sisa);
    }

    public String getIdPemesanan() { return idPemesanan; }
    public String getWaktuPesan() { return waktuPesan; }
    public StatusPesanan getStatus() { return status; }
    public void setStatus(StatusPesanan status) { this.status = status; }
    public double getTotalHarga() { return totalHarga; }
    public void setTotalHarga(double total) { this.totalHarga = total; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public Jadwal getJadwal() { return jadwal; }
    public Pembayaran getPembayaran() { return pembayaran; }
    public void setPembayaran(Pembayaran pembayaran) { this.pembayaran = pembayaran; }
    public List<Tiket> getTiket() { return tiket; }
    public void setTiket(List<Tiket> tiket) { this.tiket = tiket; }
}
