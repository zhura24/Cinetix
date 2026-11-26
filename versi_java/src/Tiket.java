import java.security.SecureRandom;

// Komposisi: Pemesanan menghasilkan 1..* Tiket
// Relasi: Tiket * - 1 Kursi (menempati)
public class Tiket {
    private String kodeTiket = "-";
    private boolean statusPakai = false;
    private Pemesanan pemesanan = null; // Komposisi dari Pemesanan
    private Kursi kursi;                // Tiket * - 1 Kursi

    public Tiket(Pemesanan pemesanan, Kursi kursi, String kodeTiket, boolean statusPakai) {
        this.pemesanan = pemesanan;
        this.kursi = kursi;
        this.kodeTiket = kodeTiket;
        this.statusPakai = statusPakai;
    }

    public Tiket(Pemesanan pemesanan, Kursi kursi) {
        this(pemesanan, kursi, "-", false);
    }

    public void generateKode() {
        byte[] acak = new byte[3];
        new SecureRandom().nextBytes(acak); // 6 karakter heksadesimal acak
        this.kodeTiket = String.format("TKT-%02X%02X%02X", acak[0], acak[1], acak[2]);
    }

    public void cetak() {
        if (this.pemesanan == null) return;
        Jadwal j = this.pemesanan.getJadwal();
        System.out.println("+------------------------------------------+");
        System.out.println("  E-TIKET CINETIX        " + kodeTiket);
        System.out.println("  Film   : " + j.getFilm().getJudul() + " (" + j.getFilm().getRatingUsia() + ")");
        System.out.println("  Jadwal : " + j.getTanggal() + " " + j.getJamMulai());
        System.out.println("  Studio : " + j.getStudio().getNamaStudio());
        System.out.println("  Kursi  : " + kursi.getNomorKursi());
        System.out.println("  Status : " + (statusPakai ? "SUDAH DIPAKAI" : "BELUM DIPAKAI"));
        System.out.println("+------------------------------------------+");
    }

    /**
     * Memvalidasi tiket saat check-in di pintu masuk studio.
     * true jika tiket belum pernah dipakai, false jika sudah pernah digunakan.
     */
    public boolean validasi() {
        if (this.statusPakai) return false;
        this.statusPakai = true;
        CineTix.updateTiketStatusPakai(this.kodeTiket, true);
        return true;
    }

    public String getKodeTiket() { return kodeTiket; }
    public void setKodeTiket(String kode) { this.kodeTiket = kode; }
    public Kursi getKursi() { return kursi; }
    public boolean isStatusPakai() { return statusPakai; }
    public void setStatusPakai(boolean statusPakai) { this.statusPakai = statusPakai; }
    public Pemesanan getPemesanan() { return pemesanan; }
    public void setPemesanan(Pemesanan pemesanan) { this.pemesanan = pemesanan; }
}
