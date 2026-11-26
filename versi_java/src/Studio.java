import java.util.*;

// Hierarki Studio (Abstract Class) -> StudioReguler, StudioPremium
// Komposisi: Studio memiliki 1..* Kursi
public abstract class Studio {
    protected String idStudio;
    protected String namaStudio;
    protected int kapasitas;
    protected List<Kursi> kursi = new ArrayList<>();

    public Studio(String namaStudio, int kapasitas, String idStudio) {
        this.idStudio = (idStudio != null) ? idStudio : CineTix.id("S");
        this.namaStudio = namaStudio;
        this.kapasitas = kapasitas;

        // 5 kursi per baris: A1..A5, B1..B5, dst.
        for (int i = 0; i < kapasitas; i++) {
            String barisHuruf = String.valueOf((char) ('A' + i / 5));
            int nomorKolom = (i % 5) + 1;
            this.kursi.add(new Kursi(barisHuruf + nomorKolom, barisHuruf));
        }
    }

    public String getIdStudio() { return idStudio; }
    public String getNamaStudio() { return namaStudio; }
    public int getKapasitas() { return kapasitas; }
    public List<Kursi> getKursi() { return kursi; }

    public Kursi cariKursi(String nomorKursi) {
        for (Kursi k : kursi) {
            if (k.getNomorKursi().equalsIgnoreCase(nomorKursi)) return k;
        }
        return null;
    }

    // Polimorfisme: setiap jenis studio punya perhitungan harga berbeda
    public abstract double hitungHarga(double hargaDasar);
}
