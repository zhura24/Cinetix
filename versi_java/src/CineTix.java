import java.sql.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Controller & Service Utama
// Menangani integrasi objek, database, sesi, timeout, dan format
// (method dan isinya sama dengan classes/CineTix.php di versi PHP)
public class CineTix {
    public static final int BATAS_BAYAR_MENIT = 15;

    public static void init() {
        Database.getConnection();
        // Auto-cek pesanan kadaluarsa setiap kali ada aksi pengguna
        cekWaktuHabis();
    }

    public static String id(String prefix) {
        return Database.nextId(prefix);
    }

    public static String rp(double angka) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        return "Rp " + new DecimalFormat("#,##0", simbol).format(angka);
    }

    /**
     * Membatalkan pesanan yang belum dibayar jika melewati batas waktu (15 menit)
     * dan otomatis melepaskan kursi yang ditahan
     */
    public static void cekWaktuHabis() {
        try {
            Connection db = Database.getConnection();
            List<String[]> pesananList = new ArrayList<>();
            try (Statement st = db.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id_pemesanan, waktu_pesan FROM pemesanan WHERE status = 'MENUNGGU_PEMBAYARAN'")) {
                while (rs.next()) pesananList.add(new String[]{rs.getString("id_pemesanan"), rs.getString("waktu_pesan")});
            }

            LocalDateTime now = LocalDateTime.now();
            for (String[] row : pesananList) {
                LocalDateTime waktuPesan = LocalDateTime.parse(row[1], DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                if (now.isAfter(waktuPesan.plusMinutes(BATAS_BAYAR_MENIT))) {
                    Pemesanan ps = cariPesanan(row[0]);
                    if (ps != null) ps.batalkan();
                }
            }
        } catch (Exception e) {
            // Abaikan error jika database sedang diinisialisasi
        }
    }

    public static void setFlash(String pesan, String tipe) {
        Map<String, String> flash = new HashMap<>();
        flash.put("pesan", pesan);
        flash.put("tipe", tipe);
        Main.SESSION.put("flash_message", flash);
    }

    @SuppressWarnings("unchecked")
    public static Map<String, String> getFlash() {
        if (Main.SESSION.containsKey("flash_message")) {
            return (Map<String, String>) Main.SESSION.remove("flash_message");
        }
        return null;
    }

    // =================== PENGGUNA & AUTH ===================

    public static Pengguna getCurrentUser() {
        init();
        if (!Main.SESSION.containsKey("user_id")) return null;
        return getPenggunaById((String) Main.SESSION.get("user_id"));
    }

    public static Pengguna getPenggunaById(String id) {
        try (PreparedStatement st = Database.getConnection().prepareStatement("SELECT * FROM pengguna WHERE id_pengguna = ?")) {
            st.setString(1, id);
            ResultSet row = st.executeQuery();
            if (!row.next()) return null;
            return mapRowToPengguna(row);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static Pengguna login(String email, String password) {
        try (PreparedStatement st = Database.getConnection().prepareStatement("SELECT * FROM pengguna WHERE email = ?")) {
            st.setString(1, email);
            ResultSet row = st.executeQuery();
            if (row.next() && row.getString("password").equals(password)) {
                Pengguna user = mapRowToPengguna(row);
                Main.SESSION.put("user_id", user.getIdPengguna());
                Main.SESSION.put("user_role", row.getString("role"));
                Main.SESSION.put("user_nama", user.getNama());
                return user;
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static Pelanggan registerPelanggan(String nama, String email, String password, String noTelepon) {
        String id = id("U");
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "INSERT INTO pengguna (id_pengguna, role, nama, email, password, no_telepon, saldo)"
                + " VALUES (?, 'pelanggan', ?, ?, ?, ?, 200000)")) {
            st.setString(1, id);
            st.setString(2, nama);
            st.setString(3, email);
            st.setString(4, password);
            st.setString(5, noTelepon);
            st.executeUpdate();
            return new Pelanggan(nama, email, password, noTelepon, 200000, id);
        } catch (SQLException e) {
            return null; // misalnya email sudah terdaftar
        }
    }

    private static Pengguna mapRowToPengguna(ResultSet row) throws SQLException {
        String role = row.getString("role");
        if (role.equals("admin")) {
            String kode = row.getString("kode_admin");
            return new Admin(row.getString("nama"), row.getString("email"), row.getString("password"),
                    kode != null ? kode : "ADM01", row.getString("id_pengguna"));
        } else if (role.equals("kasir")) {
            String shift = row.getString("id_shift");
            return new Kasir(row.getString("nama"), row.getString("email"), row.getString("password"),
                    shift != null ? shift : "PAGI", row.getString("id_pengguna"));
        } else {
            String telp = row.getString("no_telepon");
            return new Pelanggan(row.getString("nama"), row.getString("email"), row.getString("password"),
                    telp != null ? telp : "", row.getDouble("saldo"), row.getString("id_pengguna"));
        }
    }

    public static void simpanSaldoPelanggan(String idPengguna, double saldo) {
        try (PreparedStatement st = Database.getConnection().prepareStatement("UPDATE pengguna SET saldo = ? WHERE id_pengguna = ?")) {
            st.setDouble(1, saldo);
            st.setString(2, idPengguna);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // =================== FILM ===================

    public static List<Film> getAllFilm() {
        List<Film> films = new ArrayList<>();
        try (Statement st = Database.getConnection().createStatement();
             ResultSet row = st.executeQuery("SELECT * FROM film ORDER BY judul ASC")) {
            while (row.next()) {
                films.add(new Film(row.getString("judul"), row.getString("genre"), row.getInt("durasi"),
                        row.getString("rating_usia"), row.getString("id_film"),
                        row.getString("poster"), row.getString("sinopsis")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return films;
    }

    public static Film getFilmById(String id) {
        try (PreparedStatement st = Database.getConnection().prepareStatement("SELECT * FROM film WHERE id_film = ?")) {
            st.setString(1, id);
            ResultSet row = st.executeQuery();
            if (!row.next()) return null;
            return new Film(row.getString("judul"), row.getString("genre"), row.getInt("durasi"),
                    row.getString("rating_usia"), row.getString("id_film"),
                    row.getString("poster"), row.getString("sinopsis"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static Film tambahFilm(String judul, String genre, int durasi, String ratingUsia, String poster, String sinopsis) {
        String id = id("F");
        Film film = new Film(judul, genre, durasi, ratingUsia, id, poster, sinopsis);
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "INSERT INTO film (id_film, judul, genre, durasi, rating_usia, poster, sinopsis) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            st.setString(1, id);
            st.setString(2, judul);
            st.setString(3, genre);
            st.setInt(4, durasi);
            st.setString(5, ratingUsia);
            st.setString(6, film.getPoster());
            st.setString(7, film.getSinopsis());
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return film;
    }

    public static void updateFilm(Film film) {
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "UPDATE film SET judul = ?, genre = ?, durasi = ?, rating_usia = ?, poster = ?, sinopsis = ? WHERE id_film = ?")) {
            st.setString(1, film.getJudul());
            st.setString(2, film.getGenre());
            st.setInt(3, film.getDurasi());
            st.setString(4, film.getRatingUsia());
            st.setString(5, film.getPoster());
            st.setString(6, film.getSinopsis());
            st.setString(7, film.getIdFilm());
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void hapusFilm(String idFilm) {
        try (PreparedStatement st = Database.getConnection().prepareStatement("DELETE FROM film WHERE id_film = ?")) {
            st.setString(1, idFilm);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // =================== STUDIO ===================

    public static List<Studio> getAllStudio() {
        List<Studio> studios = new ArrayList<>();
        try (Statement st = Database.getConnection().createStatement();
             ResultSet row = st.executeQuery("SELECT * FROM studio ORDER BY id_studio ASC")) {
            while (row.next()) {
                if (row.getString("tipe").equals("premium")) {
                    studios.add(new StudioPremium(row.getString("nama_studio"), row.getInt("kapasitas"),
                            row.getDouble("biaya_tambahan"), row.getString("id_studio")));
                } else {
                    studios.add(new StudioReguler(row.getString("nama_studio"), row.getInt("kapasitas"), row.getString("id_studio")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return studios;
    }

    public static Studio getStudioById(String id) {
        try (PreparedStatement st = Database.getConnection().prepareStatement("SELECT * FROM studio WHERE id_studio = ?")) {
            st.setString(1, id);
            ResultSet row = st.executeQuery();
            if (!row.next()) return null;
            if (row.getString("tipe").equals("premium")) {
                return new StudioPremium(row.getString("nama_studio"), row.getInt("kapasitas"),
                        row.getDouble("biaya_tambahan"), row.getString("id_studio"));
            } else {
                return new StudioReguler(row.getString("nama_studio"), row.getInt("kapasitas"), row.getString("id_studio"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // =================== JADWAL ===================

    public static List<Jadwal> getAllJadwal() {
        List<Jadwal> list = new ArrayList<>();
        List<String[]> rows = new ArrayList<>();
        try (Statement st = Database.getConnection().createStatement();
             ResultSet row = st.executeQuery("SELECT * FROM jadwal ORDER BY tanggal ASC, jam_mulai ASC")) {
            while (row.next()) {
                rows.add(new String[]{row.getString("id_film"), row.getString("id_studio"), row.getString("tanggal"),
                        row.getString("jam_mulai"), row.getString("harga_dasar"), row.getString("id_jadwal")});
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        for (String[] r : rows) {
            Film film = getFilmById(r[0]);
            Studio studio = getStudioById(r[1]);
            if (film != null && studio != null) {
                list.add(new Jadwal(film, studio, r[2], r[3], Double.parseDouble(r[4]), r[5]));
            }
        }
        return list;
    }

    public static Jadwal getJadwalById(String id) {
        String[] r;
        try (PreparedStatement st = Database.getConnection().prepareStatement("SELECT * FROM jadwal WHERE id_jadwal = ?")) {
            st.setString(1, id);
            ResultSet row = st.executeQuery();
            if (!row.next()) return null;
            r = new String[]{row.getString("id_film"), row.getString("id_studio"), row.getString("tanggal"),
                    row.getString("jam_mulai"), row.getString("harga_dasar"), row.getString("id_jadwal")};
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        Film film = getFilmById(r[0]);
        Studio studio = getStudioById(r[1]);
        if (film == null || studio == null) return null;
        return new Jadwal(film, studio, r[2], r[3], Double.parseDouble(r[4]), r[5]);
    }

    public static List<Jadwal> getJadwalByFilm(String idFilm) {
        List<Jadwal> list = new ArrayList<>();
        List<String[]> rows = new ArrayList<>();
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "SELECT * FROM jadwal WHERE id_film = ? ORDER BY tanggal ASC, jam_mulai ASC")) {
            st.setString(1, idFilm);
            ResultSet row = st.executeQuery();
            while (row.next()) {
                rows.add(new String[]{row.getString("id_film"), row.getString("id_studio"), row.getString("tanggal"),
                        row.getString("jam_mulai"), row.getString("harga_dasar"), row.getString("id_jadwal")});
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        for (String[] r : rows) {
            Film film = getFilmById(r[0]);
            Studio studio = getStudioById(r[1]);
            if (film != null && studio != null) {
                list.add(new Jadwal(film, studio, r[2], r[3], Double.parseDouble(r[4]), r[5]));
            }
        }
        return list;
    }

    public static Jadwal tambahJadwal(Film film, Studio studio, String tanggal, String jamMulai, double hargaDasar) {
        String id = id("J");
        Jadwal jadwal = new Jadwal(film, studio, tanggal, jamMulai, hargaDasar, id);
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "INSERT INTO jadwal (id_jadwal, id_film, id_studio, tanggal, jam_mulai, harga_dasar) VALUES (?, ?, ?, ?, ?, ?)")) {
            st.setString(1, id);
            st.setString(2, film.getIdFilm());
            st.setString(3, studio.getIdStudio());
            st.setString(4, tanggal);
            st.setString(5, jamMulai);
            st.setDouble(6, hargaDasar);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return jadwal;
    }

    public static void updateJadwal(Jadwal jadwal) {
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "UPDATE jadwal SET id_film = ?, id_studio = ?, tanggal = ?, jam_mulai = ?, harga_dasar = ? WHERE id_jadwal = ?")) {
            st.setString(1, jadwal.getFilm().getIdFilm());
            st.setString(2, jadwal.getStudio().getIdStudio());
            st.setString(3, jadwal.getTanggal());
            st.setString(4, jadwal.getJamMulai());
            st.setDouble(5, jadwal.getHargaDasar());
            st.setString(6, jadwal.getIdJadwal());
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void hapusJadwal(String idJadwal) {
        try (PreparedStatement st = Database.getConnection().prepareStatement("DELETE FROM jadwal WHERE id_jadwal = ?")) {
            st.setString(1, idJadwal);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // =================== KURSI STATUS PER JADWAL ===================

    /** Mengambil daftar kursi studio beserta status terkininya untuk suatu jadwal */
    public static List<Kursi> getKursiForJadwal(Jadwal jadwal) {
        List<Kursi> kursiList = jadwal.getStudio().getKursi(); // kursi default dari komposisi studio

        // Ambil tiket dari pesanan yang tidak dibatalkan pada jadwal ini
        Map<String, String> occupied = new HashMap<>();
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "SELECT t.nomor_kursi, p.status as status_pesanan FROM tiket t"
                + " JOIN pemesanan p ON t.id_pemesanan = p.id_pemesanan"
                + " WHERE p.id_jadwal = ? AND p.status != 'DIBATALKAN'")) {
            st.setString(1, jadwal.getIdJadwal());
            ResultSet r = st.executeQuery();
            while (r.next()) occupied.put(r.getString("nomor_kursi").toUpperCase(), r.getString("status_pesanan"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        List<Kursi> result = new ArrayList<>();
        for (Kursi k : kursiList) {
            String nomor = k.getNomorKursi().toUpperCase();
            Kursi kursiBaru = new Kursi(k.getNomorKursi(), k.getBaris());
            if (occupied.containsKey(nomor)) {
                if (occupied.get(nomor).equals(StatusPesanan.DIKONFIRMASI.name())) {
                    kursiBaru.setStatus(StatusKursi.TERPESAN);
                } else if (occupied.get(nomor).equals(StatusPesanan.MENUNGGU_PEMBAYARAN.name())) {
                    kursiBaru.setStatus(StatusKursi.DITAHAN);
                }
            }
            result.add(kursiBaru);
        }
        return result;
    }

    // =================== PEMESANAN & TIKET ===================

    public static void tambahPesanan(Pemesanan ps) {
        Connection db = Database.getConnection();
        try {
            db.setAutoCommit(false);

            // 1. Insert pemesanan
            try (PreparedStatement st = db.prepareStatement(
                    "INSERT INTO pemesanan (id_pemesanan, id_pelanggan, id_jadwal, waktu_pesan, status, total_harga) VALUES (?, ?, ?, ?, ?, ?)")) {
                st.setString(1, ps.getIdPemesanan());
                st.setString(2, ps.getPelanggan().getIdPengguna());
                st.setString(3, ps.getJadwal().getIdJadwal());
                st.setString(4, ps.getWaktuPesan());
                st.setString(5, ps.getStatus().name());
                st.setDouble(6, ps.getTotalHarga());
                st.executeUpdate();
            }

            // 2. Insert tiket
            try (PreparedStatement st = db.prepareStatement(
                    "INSERT INTO tiket (id_pemesanan, nomor_kursi, baris, kode_tiket, status_pakai) VALUES (?, ?, ?, ?, ?)")) {
                for (Tiket t : ps.getTiket()) {
                    st.setString(1, ps.getIdPemesanan());
                    st.setString(2, t.getKursi().getNomorKursi());
                    st.setString(3, t.getKursi().getBaris());
                    st.setString(4, t.getKodeTiket());
                    st.setInt(5, t.isStatusPakai() ? 1 : 0);
                    st.executeUpdate();
                }
            }

            // 3. Insert pembayaran
            Pembayaran bayar = ps.getPembayaran();
            if (bayar != null) {
                String metode = "tunai", provider = null, noAkun = null, bank = null, va = null;
                double uangDiterima = 0;

                if (bayar instanceof PembayaranEWallet) {
                    metode = "ewallet";
                    provider = ((PembayaranEWallet) bayar).getProviderWallet();
                    noAkun = ((PembayaranEWallet) bayar).getNoAkun();
                } else if (bayar instanceof PembayaranTransfer) {
                    metode = "transfer";
                    bank = ((PembayaranTransfer) bayar).getNamaBank();
                    va = ((PembayaranTransfer) bayar).getNoVirtualAccount();
                } else if (bayar instanceof PembayaranTunai) {
                    uangDiterima = ((PembayaranTunai) bayar).getUangDiterima();
                }

                try (PreparedStatement st = db.prepareStatement(
                        "INSERT INTO pembayaran (id_pembayaran, id_pemesanan, metode, status, jumlah, waktu_bayar,"
                        + " uang_diterima, provider_wallet, no_akun, nama_bank, no_va) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    st.setString(1, bayar.getIdPembayaran());
                    st.setString(2, ps.getIdPemesanan());
                    st.setString(3, metode);
                    st.setString(4, bayar.getStatus());
                    st.setDouble(5, bayar.getJumlah());
                    st.setString(6, bayar.getWaktuBayar());
                    st.setDouble(7, uangDiterima);
                    st.setString(8, provider);
                    st.setString(9, noAkun);
                    st.setString(10, bank);
                    st.setString(11, va);
                    st.executeUpdate();
                }
            }

            db.commit();
            db.setAutoCommit(true);
        } catch (SQLException e) {
            try { db.rollback(); db.setAutoCommit(true); } catch (SQLException ignored) { }
            throw new RuntimeException(e);
        }
    }

    public static void updatePesanan(Pemesanan ps) {
        Connection db = Database.getConnection();
        try {
            db.setAutoCommit(false);

            try (PreparedStatement st = db.prepareStatement(
                    "UPDATE pemesanan SET status = ?, total_harga = ? WHERE id_pemesanan = ?")) {
                st.setString(1, ps.getStatus().name());
                st.setDouble(2, ps.getTotalHarga());
                st.setString(3, ps.getIdPemesanan());
                st.executeUpdate();
            }

            // Update tiket
            try (PreparedStatement st = db.prepareStatement(
                    "UPDATE tiket SET kode_tiket = ?, status_pakai = ? WHERE id_pemesanan = ? AND nomor_kursi = ?")) {
                for (Tiket t : ps.getTiket()) {
                    st.setString(1, t.getKodeTiket());
                    st.setInt(2, t.isStatusPakai() ? 1 : 0);
                    st.setString(3, ps.getIdPemesanan());
                    st.setString(4, t.getKursi().getNomorKursi());
                    st.executeUpdate();
                }
            }

            // Update pembayaran
            Pembayaran bayar = ps.getPembayaran();
            if (bayar != null) {
                double uangDiterima = (bayar instanceof PembayaranTunai) ? ((PembayaranTunai) bayar).getUangDiterima() : 0;
                try (PreparedStatement st = db.prepareStatement(
                        "UPDATE pembayaran SET status = ?, waktu_bayar = ?, uang_diterima = ? WHERE id_pembayaran = ?")) {
                    st.setString(1, bayar.getStatus());
                    st.setString(2, bayar.getWaktuBayar());
                    st.setDouble(3, uangDiterima);
                    st.setString(4, bayar.getIdPembayaran());
                    st.executeUpdate();
                }
            }

            db.commit();
            db.setAutoCommit(true);
        } catch (SQLException e) {
            try { db.rollback(); db.setAutoCommit(true); } catch (SQLException ignored) { }
            throw new RuntimeException(e);
        }
    }

    public static Pemesanan cariPesanan(String id) {
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "SELECT * FROM pemesanan WHERE UPPER(id_pemesanan) = UPPER(?)")) {
            st.setString(1, id);
            ResultSet row = st.executeQuery();
            if (!row.next()) return null;
            return mapRowToPemesanan(row);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static Tiket cariTiket(String kode) {
        String idPemesanan, nomorKursi, baris, kodeTiket;
        boolean statusPakai;
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "SELECT * FROM tiket WHERE UPPER(kode_tiket) = UPPER(?)")) {
            st.setString(1, kode);
            ResultSet row = st.executeQuery();
            if (!row.next()) return null;
            idPemesanan = row.getString("id_pemesanan");
            nomorKursi = row.getString("nomor_kursi");
            baris = row.getString("baris");
            kodeTiket = row.getString("kode_tiket");
            statusPakai = row.getInt("status_pakai") == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        Pemesanan ps = cariPesanan(idPemesanan);
        Kursi kursi = new Kursi(nomorKursi, baris);
        return new Tiket(ps, kursi, kodeTiket, statusPakai);
    }

    public static void updateTiketStatusPakai(String kodeTiket, boolean statusPakai) {
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "UPDATE tiket SET status_pakai = ? WHERE UPPER(kode_tiket) = UPPER(?)")) {
            st.setInt(1, statusPakai ? 1 : 0);
            st.setString(2, kodeTiket);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Pemesanan> getRiwayatPelanggan(String idPelanggan) {
        List<Pemesanan> list = new ArrayList<>();
        try (PreparedStatement st = Database.getConnection().prepareStatement(
                "SELECT * FROM pemesanan WHERE id_pelanggan = ? ORDER BY waktu_pesan DESC")) {
            st.setString(1, idPelanggan);
            ResultSet row = st.executeQuery();
            while (row.next()) {
                Pemesanan ps = mapRowToPemesanan(row);
                if (ps != null) list.add(ps);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public static List<Pemesanan> getAllPesanan() {
        List<Pemesanan> list = new ArrayList<>();
        try (Statement st = Database.getConnection().createStatement();
             ResultSet row = st.executeQuery("SELECT * FROM pemesanan ORDER BY waktu_pesan DESC")) {
            while (row.next()) {
                Pemesanan ps = mapRowToPemesanan(row);
                if (ps != null) list.add(ps);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    private static Pemesanan mapRowToPemesanan(ResultSet row) throws SQLException {
        Pengguna pelanggan = getPenggunaById(row.getString("id_pelanggan"));
        Jadwal jadwal = getJadwalById(row.getString("id_jadwal"));

        if (!(pelanggan instanceof Pelanggan) || jadwal == null) return null;

        StatusPesanan status = StatusPesanan.valueOf(row.getString("status"));
        Pemesanan ps = new Pemesanan((Pelanggan) pelanggan, jadwal, row.getString("id_pemesanan"),
                row.getString("waktu_pesan"), status, row.getDouble("total_harga"));

        Connection db = Database.getConnection();

        // Ambil tiket
        List<Tiket> tiketList = new ArrayList<>();
        try (PreparedStatement st = db.prepareStatement("SELECT * FROM tiket WHERE id_pemesanan = ?")) {
            st.setString(1, ps.getIdPemesanan());
            ResultSet tRow = st.executeQuery();
            while (tRow.next()) {
                Kursi kursi = new Kursi(tRow.getString("nomor_kursi"), tRow.getString("baris"));
                if (status == StatusPesanan.DIKONFIRMASI) {
                    kursi.setStatus(StatusKursi.TERPESAN);
                } else if (status == StatusPesanan.MENUNGGU_PEMBAYARAN) {
                    kursi.setStatus(StatusKursi.DITAHAN);
                }
                tiketList.add(new Tiket(ps, kursi, tRow.getString("kode_tiket"), tRow.getInt("status_pakai") == 1));
            }
        }
        ps.setTiket(tiketList);

        // Ambil pembayaran
        try (PreparedStatement st = db.prepareStatement("SELECT * FROM pembayaran WHERE id_pemesanan = ?")) {
            st.setString(1, ps.getIdPemesanan());
            ResultSet bRow = st.executeQuery();
            if (bRow.next()) {
                Pembayaran bayar;
                String metode = bRow.getString("metode");
                if (metode.equals("ewallet")) {
                    String provider = bRow.getString("provider_wallet");
                    String akun = bRow.getString("no_akun");
                    bayar = new PembayaranEWallet(ps, provider != null ? provider : "DANA", akun != null ? akun : "",
                            bRow.getString("id_pembayaran"), bRow.getString("status"), bRow.getString("waktu_bayar"));
                } else if (metode.equals("transfer")) {
                    String bank = bRow.getString("nama_bank");
                    String va = bRow.getString("no_va");
                    bayar = new PembayaranTransfer(ps, bank != null ? bank : "BCA", va != null ? va : "",
                            bRow.getString("id_pembayaran"), bRow.getString("status"), bRow.getString("waktu_bayar"));
                } else {
                    bayar = new PembayaranTunai(ps, bRow.getString("id_pembayaran"), bRow.getString("status"),
                            bRow.getDouble("uang_diterima"), bRow.getString("waktu_bayar"));
                }
                ps.setPembayaran(bayar);
            }
        }

        return ps;
    }
}
