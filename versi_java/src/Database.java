import java.io.File;
import java.sql.*;
import java.time.LocalDate;

// SQLite Database Manager dengan auto-migration dan auto-seeding
// Skema dan data awal sama persis dengan versi PHP (classes/Database.php)
public class Database {
    private static Connection pdo = null;
    private static String dbFile = "cinetix.sqlite";

    public static Connection getConnection() {
        if (pdo == null) {
            try {
                boolean isNew = !new File(dbFile).exists();
                pdo = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
                if (isNew) {
                    initSchema();
                    seedInitialData();
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal membuka database: " + e.getMessage(), e);
            }
        }
        return pdo;
    }

    public static void initSchema() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS pengguna ("
                + " id_pengguna TEXT PRIMARY KEY, role TEXT NOT NULL, nama TEXT NOT NULL,"
                + " email TEXT UNIQUE NOT NULL, password TEXT NOT NULL, no_telepon TEXT,"
                + " saldo REAL DEFAULT 0, kode_admin TEXT, id_shift TEXT)",
            "CREATE TABLE IF NOT EXISTS film ("
                + " id_film TEXT PRIMARY KEY, judul TEXT NOT NULL, genre TEXT NOT NULL,"
                + " durasi INTEGER NOT NULL, rating_usia TEXT NOT NULL, poster TEXT, sinopsis TEXT)",
            "CREATE TABLE IF NOT EXISTS studio ("
                + " id_studio TEXT PRIMARY KEY, tipe TEXT NOT NULL, nama_studio TEXT NOT NULL,"
                + " kapasitas INTEGER NOT NULL, biaya_tambahan REAL DEFAULT 0)",
            "CREATE TABLE IF NOT EXISTS jadwal ("
                + " id_jadwal TEXT PRIMARY KEY, id_film TEXT NOT NULL, id_studio TEXT NOT NULL,"
                + " tanggal TEXT NOT NULL, jam_mulai TEXT NOT NULL, harga_dasar REAL NOT NULL,"
                + " FOREIGN KEY (id_film) REFERENCES film(id_film) ON DELETE CASCADE,"
                + " FOREIGN KEY (id_studio) REFERENCES studio(id_studio) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS pemesanan ("
                + " id_pemesanan TEXT PRIMARY KEY, id_pelanggan TEXT NOT NULL, id_jadwal TEXT NOT NULL,"
                + " waktu_pesan TEXT NOT NULL, status TEXT NOT NULL, total_harga REAL NOT NULL,"
                + " FOREIGN KEY (id_pelanggan) REFERENCES pengguna(id_pengguna),"
                + " FOREIGN KEY (id_jadwal) REFERENCES jadwal(id_jadwal))",
            "CREATE TABLE IF NOT EXISTS tiket ("
                + " id INTEGER PRIMARY KEY AUTOINCREMENT, id_pemesanan TEXT NOT NULL,"
                + " nomor_kursi TEXT NOT NULL, baris TEXT NOT NULL, kode_tiket TEXT NOT NULL,"
                + " status_pakai INTEGER DEFAULT 0,"
                + " FOREIGN KEY (id_pemesanan) REFERENCES pemesanan(id_pemesanan) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS pembayaran ("
                + " id_pembayaran TEXT PRIMARY KEY, id_pemesanan TEXT NOT NULL, metode TEXT NOT NULL,"
                + " status TEXT NOT NULL, jumlah REAL NOT NULL, waktu_bayar TEXT, uang_diterima REAL DEFAULT 0,"
                + " provider_wallet TEXT, no_akun TEXT, nama_bank TEXT, no_va TEXT,"
                + " FOREIGN KEY (id_pemesanan) REFERENCES pemesanan(id_pemesanan) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS counters (prefix TEXT PRIMARY KEY, last_number INTEGER NOT NULL)"
        };
        try (Statement st = pdo.createStatement()) {
            for (String sql : ddl) st.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void seedInitialData() {
        try {
            // 1. Data Pengguna Default
            try (PreparedStatement ps = pdo.prepareStatement(
                    "INSERT INTO pengguna (id_pengguna, role, nama, email, password, no_telepon, saldo, kode_admin, id_shift)"
                    + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                Object[][] rows = {
                    {"U1", "admin", "Admin CineTix", "admin@cinetix.com", "admin123", null, 0, "ADM01", null},
                    {"U2", "kasir", "Kasir Bioskop", "kasir@cinetix.com", "kasir123", null, 0, null, "PAGI"},
                    {"U3", "pelanggan", "Budi", "budi@mail.com", "budi123", "08123456789", 200000, null, null}
                };
                for (Object[] r : rows) {
                    for (int i = 0; i < r.length; i++) ps.setObject(i + 1, r[i]);
                    ps.executeUpdate();
                }
            }

            // 2. Data Film Default
            try (PreparedStatement ps = pdo.prepareStatement(
                    "INSERT INTO film (id_film, judul, genre, durasi, rating_usia, poster, sinopsis) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                Object[][] rows = {
                    {"F1", "Laskar Pelangi 2", "Drama", 120, "SU",
                        "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=600&q=80",
                        "Kisah inspiratif perjuangan pemuda pulau Belitung menggapai impian di tengah keterbatasan dengan semangat persahabatan yang abadi."},
                    {"F2", "Galaxy Wars", "Sci-Fi", 135, "13+",
                        "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=600&q=80",
                        "Pertempuran dahsyat antargalaksi untuk memperebutkan kristal energi terakhir demi kelangsungan alam semesta."},
                    {"F3", "Misteri Rumah Tua", "Horror", 105, "17+",
                        "https://images.unsplash.com/photo-1509281373149-e957c6296406?auto=format&fit=crop&w=600&q=80",
                        "Sekelompok mahasiswa mengungkap rahasia kelam keluarga bangsawan yang terkubur selama setengah abad di sebuah rumah tua terpencil."}
                };
                for (Object[] r : rows) {
                    for (int i = 0; i < r.length; i++) ps.setObject(i + 1, r[i]);
                    ps.executeUpdate();
                }
            }

            // 3. Data Studio Default
            try (PreparedStatement ps = pdo.prepareStatement(
                    "INSERT INTO studio (id_studio, tipe, nama_studio, kapasitas, biaya_tambahan) VALUES (?, ?, ?, ?, ?)")) {
                Object[][] rows = {
                    {"S1", "reguler", "Studio 1 (Reguler)", 10, 0},
                    {"S2", "premium", "Studio 2 (Premium)", 10, 20000}
                };
                for (Object[] r : rows) {
                    for (int i = 0; i < r.length; i++) ps.setObject(i + 1, r[i]);
                    ps.executeUpdate();
                }
            }

            // 4. Data Jadwal Default
            String today = LocalDate.now().toString();
            String tomorrow = LocalDate.now().plusDays(1).toString();
            try (PreparedStatement ps = pdo.prepareStatement(
                    "INSERT INTO jadwal (id_jadwal, id_film, id_studio, tanggal, jam_mulai, harga_dasar) VALUES (?, ?, ?, ?, ?, ?)")) {
                Object[][] rows = {
                    {"J1", "F1", "S1", today, "10:00", 40000},
                    {"J2", "F2", "S2", today, "13:00", 45000},
                    {"J3", "F3", "S1", today, "16:30", 40000},
                    {"J4", "F2", "S2", tomorrow, "19:00", 50000}
                };
                for (Object[] r : rows) {
                    for (int i = 0; i < r.length; i++) ps.setObject(i + 1, r[i]);
                    ps.executeUpdate();
                }
            }

            // 5. Counters
            try (PreparedStatement ps = pdo.prepareStatement("INSERT INTO counters (prefix, last_number) VALUES (?, ?)")) {
                Object[][] rows = {{"U", 3}, {"F", 3}, {"S", 2}, {"J", 4}, {"P", 0}, {"BYR", 0}};
                for (Object[] r : rows) {
                    ps.setObject(1, r[0]);
                    ps.setObject(2, r[1]);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static String nextId(String prefix) {
        Connection db = getConnection();
        try {
            db.setAutoCommit(false);
            int newNum;
            try (PreparedStatement sel = db.prepareStatement("SELECT last_number FROM counters WHERE prefix = ?")) {
                sel.setString(1, prefix);
                ResultSet row = sel.executeQuery();
                if (row.next()) {
                    newNum = row.getInt("last_number") + 1;
                    try (PreparedStatement upd = db.prepareStatement("UPDATE counters SET last_number = ? WHERE prefix = ?")) {
                        upd.setInt(1, newNum);
                        upd.setString(2, prefix);
                        upd.executeUpdate();
                    }
                } else {
                    newNum = 1;
                    try (PreparedStatement ins = db.prepareStatement("INSERT INTO counters (prefix, last_number) VALUES (?, ?)")) {
                        ins.setString(1, prefix);
                        ins.setInt(2, newNum);
                        ins.executeUpdate();
                    }
                }
            }
            db.commit();
            db.setAutoCommit(true);
            return prefix + newNum;
        } catch (SQLException e) {
            try { db.rollback(); db.setAutoCommit(true); } catch (SQLException ignored) { }
            return prefix + (100 + (int) (Math.random() * 9900));
        }
    }
}
