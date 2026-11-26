import java.util.*;

public class Kasir extends Pengguna {
    private String idShift;

    public Kasir(String nama, String email, String password, String idShift, String idPengguna) {
        super(nama, email, password, idPengguna);
        this.idShift = idShift;
    }

    public Kasir(String nama, String email, String password, String idShift) {
        this(nama, email, password, idShift, null);
    }

    public String getIdShift() { return idShift; }
    public void setIdShift(String idShift) { this.idShift = idShift; }

    @Override
    public String tampilkanMenu() {
        return "MENU_KASIR"; // dashboard kasir
    }

    public Map<String, Object> verifikasiPembayaran(String idPemesanan, double uangDiterima) {
        Map<String, Object> hasil = new HashMap<>();
        Pemesanan ps = CineTix.cariPesanan(idPemesanan);
        if (ps == null || ps.getStatus() != StatusPesanan.MENUNGGU_PEMBAYARAN) {
            hasil.put("sukses", false);
            hasil.put("pesan", "Pesanan tidak ditemukan atau bukan status menunggu pembayaran.");
            return hasil;
        }

        Pembayaran p = ps.getPembayaran();
        PembayaranTunai pembayaran;
        if (p instanceof PembayaranTunai) {
            pembayaran = (PembayaranTunai) p;
        } else {
            pembayaran = new PembayaranTunai(ps);
            ps.setPembayaran(pembayaran);
        }

        pembayaran.setUangDiterima(uangDiterima);
        if (!pembayaran.proses()) {
            hasil.put("sukses", false);
            hasil.put("pesan", "Uang yang diterima kurang! Total tagihan: " + CineTix.rp(ps.getTotalHarga()));
            return hasil;
        }

        ps.konfirmasi();
        CineTix.updatePesanan(ps);

        hasil.put("sukses", true);
        hasil.put("kembalian", pembayaran.hitungKembalian());
        hasil.put("pesanan", ps);
        hasil.put("pesan", "Pembayaran terverifikasi! Kembalian: " + CineTix.rp(pembayaran.hitungKembalian()));
        return hasil;
    }

    public void cetakTiket(Tiket tiket) {
        tiket.cetak();
    }
}
