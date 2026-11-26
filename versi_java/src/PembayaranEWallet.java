public class PembayaranEWallet extends Pembayaran {
    private String providerWallet;
    private String noAkun;

    public PembayaranEWallet(Pemesanan pemesanan, String providerWallet, String noAkun,
                             String idPembayaran, String status, String waktuBayar) {
        super(pemesanan, idPembayaran, status, waktuBayar);
        this.providerWallet = providerWallet;
        this.noAkun = noAkun;
    }

    public PembayaranEWallet(Pemesanan pemesanan, String providerWallet, String noAkun) {
        this(pemesanan, providerWallet, noAkun, null, "MENUNGGU", null);
    }

    // Polimorfisme: proses potong saldo e-wallet pelanggan
    @Override
    public boolean proses() {
        Pelanggan pelanggan = getPemesanan().getPelanggan();
        boolean berhasil = pelanggan.getSaldo() >= getJumlah();

        if (berhasil) {
            double saldoBaru = pelanggan.getSaldo() - getJumlah();
            pelanggan.setSaldo(saldoBaru);
            setStatus("BERHASIL");
        } else {
            setStatus("GAGAL");
        }
        return berhasil;
    }

    public String getProviderWallet() { return providerWallet; }
    public String getNoAkun() { return noAkun; }
}
