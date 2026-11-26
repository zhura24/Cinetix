import java.util.*;

public class Admin extends Pengguna {
    private String kodeAdmin;

    public Admin(String nama, String email, String password, String kodeAdmin, String idPengguna) {
        super(nama, email, password, idPengguna);
        this.kodeAdmin = kodeAdmin;
    }

    public Admin(String nama, String email, String password, String kodeAdmin) {
        this(nama, email, password, kodeAdmin, null);
    }

    public String getKodeAdmin() { return kodeAdmin; }
    public void setKodeAdmin(String kodeAdmin) { this.kodeAdmin = kodeAdmin; }

    @Override
    public String tampilkanMenu() {
        return "MENU_ADMIN"; // dashboard admin
    }

    public List<Film> kelolaFilm() {
        return CineTix.getAllFilm();
    }

    public List<Jadwal> kelolaJadwal() {
        return CineTix.getAllJadwal();
    }

    public Map<String, Object> lihatLaporan() {
        List<Pemesanan> pesananList = CineTix.getAllPesanan();
        double totalPenjualan = 0;
        List<Pemesanan> laporan = new ArrayList<>();

        for (Pemesanan ps : pesananList) {
            if (ps.getStatus() == StatusPesanan.DIKONFIRMASI) {
                laporan.add(ps);
                totalPenjualan += ps.getTotalHarga();
            }
        }

        Map<String, Object> hasil = new HashMap<>();
        hasil.put("daftar", laporan);
        hasil.put("total", totalPenjualan);
        return hasil;
    }
}
