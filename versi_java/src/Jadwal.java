import java.util.*;

// Asosiasi: Film 1 - * Jadwal, Studio 1 - * Jadwal
public class Jadwal {
    private String idJadwal;
    private String tanggal;    // yyyy-MM-dd
    private String jamMulai;   // HH:mm
    private double hargaDasar;
    private Film film;         // Film 1 - * Jadwal (ditayangkan pada)
    private Studio studio;     // Studio 1 - * Jadwal (dipakai untuk)

    public Jadwal(Film film, Studio studio, String tanggal, String jamMulai, double hargaDasar, String idJadwal) {
        this.idJadwal = (idJadwal != null) ? idJadwal : CineTix.id("J");
        this.film = film;
        this.studio = studio;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.hargaDasar = hargaDasar;
    }

    public Jadwal(Film film, Studio studio, String tanggal, String jamMulai, double hargaDasar) {
        this(film, studio, tanggal, jamMulai, hargaDasar, null);
    }

    public boolean cekKetersediaan() {
        for (Kursi k : getKursiJadwal()) {
            if (k.isTersedia()) return true;
        }
        return false;
    }

    /** Daftar kursi dengan status aktual sesuai pesanan untuk jadwal ini */
    public List<Kursi> getKursiJadwal() {
        return CineTix.getKursiForJadwal(this);
    }

    public double hitungHargaTiket() {
        // Polimorfisme: memanggil hitungHarga() sesuai subclass Studio (Reguler atau Premium)
        return this.studio.hitungHarga(this.hargaDasar);
    }

    public String getIdJadwal() { return idJadwal; }
    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
    public String getJamMulai() { return jamMulai; }
    public void setJamMulai(String jamMulai) { this.jamMulai = jamMulai; }
    public double getHargaDasar() { return hargaDasar; }
    public void setHargaDasar(double hargaDasar) { this.hargaDasar = hargaDasar; }
    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }
    public Studio getStudio() { return studio; }
    public void setStudio(Studio studio) { this.studio = studio; }
}
