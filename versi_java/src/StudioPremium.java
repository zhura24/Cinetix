public class StudioPremium extends Studio {
    private double biayaTambahan;

    public StudioPremium(String namaStudio, int kapasitas, double biayaTambahan, String idStudio) {
        super(namaStudio, kapasitas, idStudio);
        this.biayaTambahan = biayaTambahan;
    }

    public StudioPremium(String namaStudio, int kapasitas, double biayaTambahan) {
        this(namaStudio, kapasitas, biayaTambahan, null);
    }

    public double getBiayaTambahan() { return biayaTambahan; }
    public void setBiayaTambahan(double biayaTambahan) { this.biayaTambahan = biayaTambahan; }

    // Polimorfisme: studio premium menambahkan biaya fasilitas premium ke harga dasar
    @Override
    public double hitungHarga(double hargaDasar) {
        return hargaDasar + this.biayaTambahan;
    }
}
