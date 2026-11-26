public class PembayaranTunai extends Pembayaran {
    private double uangDiterima = 0;

    public PembayaranTunai(Pemesanan pemesanan, String idPembayaran, String status, double uangDiterima, String waktuBayar) {
        super(pemesanan, idPembayaran, status, waktuBayar);
        this.uangDiterima = uangDiterima;
    }

    public PembayaranTunai(Pemesanan pemesanan) {
        this(pemesanan, null, "MENUNGGU", 0, null);
    }

    // Polimorfisme: validasi apakah uang tunai yang diserahkan ke kasir mencukupi
    @Override
    public boolean proses() {
        boolean berhasil = this.uangDiterima >= getJumlah();
        setStatus(berhasil ? "BERHASIL" : "GAGAL");
        return berhasil;
    }

    public double hitungKembalian() {
        return Math.max(0, this.uangDiterima - getJumlah());
    }

    public double getUangDiterima() { return uangDiterima; }
    public void setUangDiterima(double uangDiterima) { this.uangDiterima = uangDiterima; }
}
