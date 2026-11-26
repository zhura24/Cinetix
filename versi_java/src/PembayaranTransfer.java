import java.util.Random;

public class PembayaranTransfer extends Pembayaran {
    private String namaBank;
    private String noVirtualAccount;

    public PembayaranTransfer(Pemesanan pemesanan, String namaBank, String noVirtualAccount,
                              String idPembayaran, String status, String waktuBayar) {
        super(pemesanan, idPembayaran, status, waktuBayar);
        this.namaBank = namaBank;
        this.noVirtualAccount = (noVirtualAccount != null) ? noVirtualAccount
                : "8808" + (10000000 + new Random().nextInt(90000000));
    }

    public PembayaranTransfer(Pemesanan pemesanan, String namaBank) {
        this(pemesanan, namaBank, null, null, "MENUNGGU", null);
    }

    // Polimorfisme: proses pengecekan transfer mutasi bank
    @Override
    public boolean proses() {
        boolean berhasil = cekMutasi();
        setStatus(berhasil ? "BERHASIL" : "GAGAL");
        return berhasil;
    }

    public boolean cekMutasi() {
        // Simulasi: dana transfer dianggap sudah masuk
        return true;
    }

    public String getNamaBank() { return namaBank; }
    public String getNoVirtualAccount() { return noVirtualAccount; }
}
