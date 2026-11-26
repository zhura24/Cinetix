import java.util.*;

public class Pelanggan extends Pengguna {
    private String noTelepon;
    private double saldo; // saldo e-wallet awal (simulasi Rp 200.000)

    public Pelanggan(String nama, String email, String password, String noTelepon, double saldo, String idPengguna) {
        super(nama, email, password, idPengguna);
        this.noTelepon = noTelepon;
        this.saldo = saldo;
    }

    public Pelanggan(String nama, String email, String password, String noTelepon) {
        this(nama, email, password, noTelepon, 200000, null);
    }

    public double getSaldo() { return saldo; }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
        CineTix.simpanSaldoPelanggan(this.idPengguna, saldo);
    }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    @Override
    public String tampilkanMenu() {
        return "MENU_PELANGGAN"; // menu utama pemesanan tiket
    }

    /**
     * Membuat pesanan tiket dan menentukan metode pembayaran
     */
    public Pemesanan pesanTiket(Jadwal jadwal, List<Kursi> kursi, String metodeBayar, Map<String, String> dataBayar) {
        Pemesanan ps = new Pemesanan(this, jadwal);
        for (Kursi k : kursi) {
            ps.tambahKursi(k);
        }
        ps.hitungTotal();

        // Inisialisasi Polimorfisme Pembayaran
        Pembayaran bayar;
        if (metodeBayar.equals("ewallet")) {
            String provider = dataBayar.getOrDefault("provider", "DANA");
            String noAkun = dataBayar.getOrDefault("no_akun", this.noTelepon);
            bayar = new PembayaranEWallet(ps, provider, noAkun);
        } else if (metodeBayar.equals("transfer")) {
            String bank = dataBayar.getOrDefault("bank", "BCA");
            bayar = new PembayaranTransfer(ps, bank);
        } else {
            // Default tunai
            bayar = new PembayaranTunai(ps);
        }

        ps.setPembayaran(bayar);
        CineTix.tambahPesanan(ps);

        if (bayar instanceof PembayaranTunai) {
            // Bayar tunai di kasir (menunggu pembayaran)
            CineTix.setFlash("Pesanan " + ps.getIdPemesanan() + " dibuat! Silakan bayar tunai di kasir (batas "
                    + CineTix.BATAS_BAYAR_MENIT + " menit).", "warning");
        } else if (bayar.proses()) {
            // Polimorfisme: proses() sesuai jenis pembayaran
            ps.konfirmasi();
            CineTix.setFlash("Pembayaran berhasil! Tiket Anda telah diterbitkan.", "success");
        } else {
            ps.batalkan();
            CineTix.setFlash("Pembayaran gagal! Saldo tidak mencukupi atau transaksi dibatalkan.", "danger");
        }

        return ps;
    }

    public boolean batalkanPesanan(String id) {
        Pemesanan ps = CineTix.cariPesanan(id);
        if (ps != null && ps.getPelanggan().getIdPengguna().equals(this.idPengguna)
                && ps.getStatus() == StatusPesanan.MENUNGGU_PEMBAYARAN) {
            ps.batalkan();
            CineTix.updatePesanan(ps);
            return true;
        }
        return false;
    }

    public List<Pemesanan> lihatRiwayat() {
        return CineTix.getRiwayatPelanggan(this.idPengguna);
    }
}
