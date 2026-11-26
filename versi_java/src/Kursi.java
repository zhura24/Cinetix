public class Kursi {
    private String nomorKursi;
    private String baris;
    private StatusKursi status;

    public Kursi(String nomorKursi, String baris, StatusKursi status) {
        this.nomorKursi = nomorKursi;
        this.baris = baris;
        this.status = status;
    }

    public Kursi(String nomorKursi, String baris) {
        this(nomorKursi, baris, StatusKursi.TERSEDIA);
    }

    public boolean isTersedia() { return status == StatusKursi.TERSEDIA; }
    public void tahan() { status = StatusKursi.DITAHAN; }
    public void pesan() { status = StatusKursi.TERPESAN; }
    public void lepas() { status = StatusKursi.TERSEDIA; }

    public String getNomorKursi() { return nomorKursi; }
    public String getBaris() { return baris; }
    public StatusKursi getStatus() { return status; }
    public void setStatus(StatusKursi status) { this.status = status; }
}
