public class StudioReguler extends Studio {
    public StudioReguler(String namaStudio, int kapasitas, String idStudio) {
        super(namaStudio, kapasitas, idStudio);
    }

    public StudioReguler(String namaStudio, int kapasitas) {
        this(namaStudio, kapasitas, null);
    }

    // Polimorfisme: studio reguler memakai harga dasar tanpa biaya tambahan
    @Override
    public double hitungHarga(double hargaDasar) {
        return hargaDasar;
    }
}
