import java.util.*;

/*
 * CineTix - Sistem Pemesanan Tiket Bioskop (Text UI)
 * Sesuai Laporan Tahap 1 PBO Kelompok 8.
 *
 * Main adalah lapisan TAMPILAN (setara halaman .php di versi web: login.php, index.php,
 * pesan.php, riwayat.php, admin/*.php, kasir/*.php). Main bukan bagian dari class diagram;
 * seluruh logika ada di class-class model dan service (CineTix, Database).
 *
 * Akun: admin@cinetix.com/admin123 | kasir@cinetix.com/kasir123 | budi@mail.com/budi123
 */
public class Main {
    // Pengganti $_SESSION pada PHP (menyimpan user yang login dan pesan flash)
    static final Map<String, Object> SESSION = new HashMap<>();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        CineTix.init();
        while (true) {
            int p = angka("\n========== CINETIX ==========\n1. Login\n2. Registrasi Pelanggan\n0. Keluar\nPilih: ");
            if (p == 0) break;
            if (p == 1) halamanLogin();
            if (p == 2) halamanRegister();
        }
        System.out.println("Terima kasih telah menggunakan CineTix.");
    }

    // ===================== LOGIN & REGISTER (login.php, register.php) =====================

    static void halamanLogin() {
        String email = input("Email    : ");
        String password = input("Password : ");
        Pengguna user = CineTix.login(email, password);
        if (user == null) {
            System.out.println("Email atau password salah.");
            return;
        }
        System.out.println("Selamat datang, " + user.getNama() + "!");

        // Polimorfisme: tampilkanMenu() menentukan menu sesuai peran
        String menu = user.tampilkanMenu();
        if (menu.equals("MENU_PELANGGAN")) menuPelanggan();
        else if (menu.equals("MENU_ADMIN")) menuAdmin();
        else if (menu.equals("MENU_KASIR")) menuKasir();

        // logout.php
        user.logout();
        Map<String, String> flash = CineTix.getFlash();
        SESSION.clear();
        if (flash != null) System.out.println(flash.get("pesan"));
    }

    static void halamanRegister() {
        String nama = input("Nama       : ");
        String email = input("Email      : ");
        String password = input("Password   : ");
        String telp = input("No telepon : ");
        if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("Nama, email, dan password wajib diisi.");
            return;
        }
        Pelanggan p = CineTix.registerPelanggan(nama, email, password, telp);
        System.out.println(p != null
                ? "Registrasi berhasil! Saldo awal e-wallet " + CineTix.rp(p.getSaldo()) + ". Silakan login."
                : "Registrasi gagal, email sudah terdaftar.");
    }

    // ===================== PELANGGAN (index.php, pesan.php, bayar.php, riwayat.php, tiket.php, topup.php) =====================

    static void menuPelanggan() {
        while (true) {
            Pelanggan user = (Pelanggan) CineTix.getCurrentUser();
            tampilFlash();
            int p = angka("\n[PELANGGAN: " + user.getNama() + "] Saldo e-wallet: " + CineTix.rp(user.getSaldo())
                    + "\n1. Daftar Film & Jadwal\n2. Pesan Tiket\n3. Riwayat Pesanan\n4. Batalkan Pesanan"
                    + "\n5. Lihat E-Tiket\n6. Top Up E-Wallet\n0. Logout\nPilih: ");
            if (p == 0) return;
            if (p == 1) tampilFilmDanJadwal();
            if (p == 2) halamanPesan(user);
            if (p == 3) halamanRiwayat(user);
            if (p == 4) {
                String id = input("Kode pesanan yang dibatalkan: ");
                System.out.println(user.batalkanPesanan(id)
                        ? "Pesanan " + id.toUpperCase() + " berhasil dibatalkan. Kursi dilepas kembali."
                        : "Pesanan tidak ditemukan atau sudah dibayar.");
            }
            if (p == 5) halamanTiket(user);
            if (p == 6) {
                double nominal = angka("Nominal top up: ");
                if (nominal > 0) {
                    user.setSaldo(user.getSaldo() + nominal);
                    System.out.println("Top up berhasil! Saldo sekarang: " + CineTix.rp(user.getSaldo()));
                } else System.out.println("Nominal top up tidak valid!");
            }
        }
    }

    static List<Jadwal> tampilFilmDanJadwal() {
        System.out.println("\n--- DAFTAR FILM ---");
        for (Film f : CineTix.getAllFilm()) {
            System.out.println("- " + f.getJudul() + " | " + f.getGenre() + " | " + f.getDurasi() + " menit | " + f.getRatingUsia());
        }
        List<Jadwal> jadwal = CineTix.getAllJadwal();
        System.out.println("--- JADWAL TAYANG ---");
        for (int i = 0; i < jadwal.size(); i++) {
            Jadwal j = jadwal.get(i);
            System.out.println((i + 1) + ". [" + j.getIdJadwal() + "] " + j.getFilm().getJudul() + " | " + j.getTanggal() + " "
                    + j.getJamMulai() + " | " + j.getStudio().getNamaStudio() + " | " + CineTix.rp(j.hitungHargaTiket())
                    + " | " + (j.cekKetersediaan() ? "Tersedia" : "Penuh"));
        }
        return jadwal;
    }

    static void halamanPesan(Pelanggan user) {
        List<Jadwal> daftar = tampilFilmDanJadwal();
        int no = angka("Nomor jadwal: ");
        if (no < 1 || no > daftar.size()) {
            System.out.println("Jadwal tidak valid.");
            return;
        }
        Jadwal jadwal = daftar.get(no - 1);
        if (!jadwal.cekKetersediaan()) {
            System.out.println("Kursi untuk jadwal ini sudah penuh.");
            return;
        }

        // Denah kursi (pesan.php)
        List<Kursi> semuaKursi = jadwal.getKursiJadwal();
        System.out.print("\n---------- LAYAR ----------");
        String baris = "";
        for (Kursi k : semuaKursi) {
            if (!k.getBaris().equals(baris)) {
                System.out.println();
                baris = k.getBaris();
            }
            System.out.print(k.isTersedia() ? "[" + k.getNomorKursi() + "] "
                    : k.getStatus() == StatusKursi.DITAHAN ? "[TH] " : "[XX] ");
        }
        System.out.println("\n[TH] = ditahan, [XX] = terpesan | Harga per kursi: " + CineTix.rp(jadwal.hitungHargaTiket()));

        List<Kursi> dipilih = new ArrayList<>();
        for (String nomor : input("Pilih kursi (contoh: A1 A2): ").trim().split("\\s+")) {
            for (Kursi k : semuaKursi) {
                if (k.getNomorKursi().equalsIgnoreCase(nomor)) {
                    if (!k.isTersedia()) {
                        System.out.println("Kursi " + nomor.toUpperCase() + " sudah tidak tersedia.");
                        return;
                    }
                    if (!dipilih.contains(k)) dipilih.add(k);
                }
            }
        }
        if (dipilih.isEmpty()) {
            System.out.println("Pilih minimal 1 kursi yang valid!");
            return;
        }
        System.out.println("Total: " + dipilih.size() + " x " + CineTix.rp(jadwal.hitungHargaTiket())
                + " = " + CineTix.rp(dipilih.size() * jadwal.hitungHargaTiket()));

        // Pemilihan metode bayar (bayar.php)
        int m = angka("Metode bayar: 1. Tunai (di kasir)  2. E-Wallet  3. Transfer Bank\nPilih: ");
        String metode = (m == 2) ? "ewallet" : (m == 3) ? "transfer" : "tunai";
        Map<String, String> dataBayar = new HashMap<>();
        if (metode.equals("ewallet")) {
            dataBayar.put("provider", inputDefault("Provider (GoPay/OVO/DANA) [DANA]: ", "DANA"));
            dataBayar.put("no_akun", inputDefault("No akun [" + user.getNoTelepon() + "]: ", user.getNoTelepon()));
        } else if (metode.equals("transfer")) {
            dataBayar.put("bank", inputDefault("Nama bank [BCA]: ", "BCA"));
        }

        Pemesanan ps = user.pesanTiket(jadwal, dipilih, metode, dataBayar);
        tampilFlash();
        if (ps.getPembayaran() instanceof PembayaranTransfer && ps.getStatus() == StatusPesanan.DIKONFIRMASI) {
            System.out.println("Nomor Virtual Account: " + ((PembayaranTransfer) ps.getPembayaran()).getNoVirtualAccount());
        }
        if (ps.getStatus() == StatusPesanan.DIKONFIRMASI) {
            for (Tiket t : ps.getTiket()) t.cetak();
        }
    }

    static void halamanRiwayat(Pelanggan user) {
        List<Pemesanan> riwayat = user.lihatRiwayat();
        System.out.println("\n--- RIWAYAT PESANAN ---");
        if (riwayat.isEmpty()) System.out.println("Belum ada pesanan.");
        for (Pemesanan ps : riwayat) tampilPesanan(ps);
    }

    static void halamanTiket(Pelanggan user) {
        Pemesanan ps = CineTix.cariPesanan(input("Kode pesanan: "));
        if (ps == null || !ps.getPelanggan().getIdPengguna().equals(user.getIdPengguna())
                || ps.getStatus() != StatusPesanan.DIKONFIRMASI) {
            System.out.println("Tiket tidak ditemukan atau pesanan belum dikonfirmasi.");
            return;
        }
        for (Tiket t : ps.getTiket()) t.cetak();
    }

    // ===================== ADMIN (admin/index.php, admin/film.php, admin/jadwal.php) =====================

    static void menuAdmin() {
        while (true) {
            Admin user = (Admin) CineTix.getCurrentUser();
            int p = angka("\n[ADMIN " + user.getKodeAdmin() + "]\n1. Laporan Penjualan\n2. Kelola Film\n3. Kelola Jadwal\n0. Logout\nPilih: ");
            if (p == 0) return;
            if (p == 1) {
                Map<String, Object> laporan = user.lihatLaporan();
                @SuppressWarnings("unchecked")
                List<Pemesanan> daftar = (List<Pemesanan>) laporan.get("daftar");
                int tiketTerjual = 0;
                System.out.println("\n--- LAPORAN PENJUALAN ---");
                for (Pemesanan ps : daftar) {
                    tampilPesanan(ps);
                    tiketTerjual += ps.getTiket().size();
                }
                System.out.println("Tiket terjual    : " + tiketTerjual);
                System.out.println("Total pendapatan : " + CineTix.rp((Double) laporan.get("total")));
            }
            if (p == 2) kelolaFilm(user);
            if (p == 3) kelolaJadwal(user);
        }
    }

    static void kelolaFilm(Admin user) {
        List<Film> films = user.kelolaFilm();
        System.out.println("\n--- DAFTAR FILM ---");
        for (int i = 0; i < films.size(); i++) {
            Film f = films.get(i);
            System.out.println((i + 1) + ". [" + f.getIdFilm() + "] " + f.getJudul() + " | " + f.getGenre() + " | "
                    + f.getDurasi() + " menit | " + f.getRatingUsia());
        }
        int p = angka("1. Tambah  2. Ubah  3. Hapus  0. Kembali\nPilih: ");
        if (p == 1) {
            String judul = input("Judul: ");
            String genre = input("Genre: ");
            int durasi = angka("Durasi (menit): ");
            String rating = input("Rating usia (SU/13+/17+/21+): ");
            String sinopsis = input("Sinopsis (boleh kosong): ");
            if (judul.isEmpty() || durasi <= 0) {
                System.out.println("Data film tidak valid.");
                return;
            }
            Film f = CineTix.tambahFilm(judul, genre, durasi, rating, "", sinopsis);
            System.out.println("Film " + f.getJudul() + " (" + f.getIdFilm() + ") berhasil ditambahkan.");
        } else if (p == 2 || p == 3) {
            int no = angka("Nomor film: ");
            if (no < 1 || no > films.size()) {
                System.out.println("Nomor film tidak valid.");
                return;
            }
            Film f = films.get(no - 1);
            if (p == 2) {
                f.setJudul(inputDefault("Judul [" + f.getJudul() + "]: ", f.getJudul()));
                f.setGenre(inputDefault("Genre [" + f.getGenre() + "]: ", f.getGenre()));
                int durasi = angka("Durasi [" + f.getDurasi() + "]: ");
                if (durasi > 0) f.setDurasi(durasi);
                f.setRatingUsia(inputDefault("Rating usia [" + f.getRatingUsia() + "]: ", f.getRatingUsia()));
                CineTix.updateFilm(f);
                System.out.println("Film berhasil diperbarui.");
            } else {
                CineTix.hapusFilm(f.getIdFilm());
                System.out.println("Film " + f.getJudul() + " berhasil dihapus.");
            }
        }
    }

    static void kelolaJadwal(Admin user) {
        List<Jadwal> daftar = user.kelolaJadwal();
        System.out.println("\n--- DAFTAR JADWAL ---");
        for (int i = 0; i < daftar.size(); i++) {
            Jadwal j = daftar.get(i);
            System.out.println((i + 1) + ". [" + j.getIdJadwal() + "] " + j.getFilm().getJudul() + " | " + j.getTanggal() + " "
                    + j.getJamMulai() + " | " + j.getStudio().getNamaStudio() + " | dasar " + CineTix.rp(j.getHargaDasar())
                    + " -> tiket " + CineTix.rp(j.hitungHargaTiket()));
        }
        int p = angka("1. Tambah  2. Ubah  3. Hapus  0. Kembali\nPilih: ");
        try {
            if (p == 1) {
                List<Film> films = CineTix.getAllFilm();
                for (int i = 0; i < films.size(); i++) System.out.println((i + 1) + ". " + films.get(i).getJudul());
                int nf = angka("Nomor film: ");
                List<Studio> studios = CineTix.getAllStudio();
                for (int i = 0; i < studios.size(); i++) System.out.println((i + 1) + ". " + studios.get(i).getNamaStudio());
                int ns = angka("Nomor studio: ");
                if (nf < 1 || nf > films.size() || ns < 1 || ns > studios.size()) {
                    System.out.println("Film / studio tidak valid.");
                    return;
                }
                String tanggal = java.time.LocalDate.parse(input("Tanggal (yyyy-mm-dd): ")).toString();
                String jam = java.time.LocalTime.parse(input("Jam mulai (hh:mm): ")).toString();
                int harga = angka("Harga dasar: ");
                Jadwal j = CineTix.tambahJadwal(films.get(nf - 1), studios.get(ns - 1), tanggal, jam, harga);
                System.out.println("Jadwal " + j.getIdJadwal() + " berhasil ditambahkan.");
            } else if (p == 2 || p == 3) {
                int no = angka("Nomor jadwal: ");
                if (no < 1 || no > daftar.size()) {
                    System.out.println("Nomor jadwal tidak valid.");
                    return;
                }
                Jadwal j = daftar.get(no - 1);
                if (p == 2) {
                    j.setTanggal(java.time.LocalDate.parse(inputDefault("Tanggal [" + j.getTanggal() + "]: ", j.getTanggal())).toString());
                    j.setJamMulai(java.time.LocalTime.parse(inputDefault("Jam mulai [" + j.getJamMulai() + "]: ", j.getJamMulai())).toString());
                    int harga = angka("Harga dasar [" + (int) j.getHargaDasar() + "]: ");
                    if (harga > 0) j.setHargaDasar(harga);
                    CineTix.updateJadwal(j);
                    System.out.println("Jadwal berhasil diperbarui.");
                } else {
                    CineTix.hapusJadwal(j.getIdJadwal());
                    System.out.println("Jadwal " + j.getIdJadwal() + " berhasil dihapus.");
                }
            }
        } catch (java.time.DateTimeException e) {
            System.out.println("Format tanggal/jam salah.");
        }
    }

    // ===================== KASIR (kasir/index.php, kasir/validasi.php) =====================

    static void menuKasir() {
        while (true) {
            Kasir user = (Kasir) CineTix.getCurrentUser();
            int p = angka("\n[KASIR shift " + user.getIdShift() + "]\n1. Verifikasi Pembayaran Tunai\n2. Validasi Tiket (Gate Check-in)"
                    + "\n3. Cetak Tiket\n0. Logout\nPilih: ");
            if (p == 0) return;
            if (p == 1) {
                System.out.println("\n--- PESANAN MENUNGGU PEMBAYARAN ---");
                boolean ada = false;
                for (Pemesanan ps : CineTix.getAllPesanan()) {
                    if (ps.getStatus() == StatusPesanan.MENUNGGU_PEMBAYARAN) {
                        tampilPesanan(ps);
                        System.out.println("   sisa waktu: " + ps.getSisaWaktuDetik() / 60 + " menit " + ps.getSisaWaktuDetik() % 60 + " detik");
                        ada = true;
                    }
                }
                if (!ada) {
                    System.out.println("Tidak ada pesanan yang menunggu pembayaran.");
                    continue;
                }
                String id = input("Kode pesanan: ");
                double uang = angka("Uang diterima: ");
                Map<String, Object> hasil = user.verifikasiPembayaran(id, uang);
                System.out.println(hasil.get("pesan"));
                if ((Boolean) hasil.get("sukses")) {
                    for (Tiket t : ((Pemesanan) hasil.get("pesanan")).getTiket()) user.cetakTiket(t);
                }
            }
            if (p == 2) {
                Tiket t = CineTix.cariTiket(input("Kode tiket: "));
                if (t == null) System.out.println("Tiket tidak ditemukan.");
                else if (t.getPemesanan() == null || t.getPemesanan().getStatus() != StatusPesanan.DIKONFIRMASI)
                    System.out.println("Tiket belum aktif (pesanan belum dikonfirmasi).");
                else System.out.println(t.validasi() ? "TIKET VALID - silakan masuk studio." : "TIKET SUDAH DIPAKAI!");
            }
            if (p == 3) {
                Pemesanan ps = CineTix.cariPesanan(input("Kode pesanan: "));
                if (ps == null || ps.getStatus() != StatusPesanan.DIKONFIRMASI) {
                    System.out.println("Pesanan tidak ditemukan atau belum berstatus DIKONFIRMASI.");
                } else {
                    for (Tiket t : ps.getTiket()) user.cetakTiket(t);
                }
            }
        }
    }

    // ===================== UTILITAS TAMPILAN =====================

    static void tampilPesanan(Pemesanan ps) {
        StringBuilder kursi = new StringBuilder();
        for (Tiket t : ps.getTiket()) kursi.append(t.getKursi().getNomorKursi()).append(" ");
        Jadwal j = ps.getJadwal();
        Pembayaran b = ps.getPembayaran();
        String metode = b == null ? "-" : b instanceof PembayaranEWallet ? "E-Wallet"
                : b instanceof PembayaranTransfer ? "Transfer" : "Tunai";
        System.out.println(ps.getIdPemesanan() + " | " + ps.getPelanggan().getNama() + " | " + j.getFilm().getJudul() + " | "
                + j.getTanggal() + " " + j.getJamMulai() + " | Kursi " + kursi + "| " + CineTix.rp(ps.getTotalHarga()) + " | "
                + ps.getStatus() + " | Bayar: " + metode + " (" + (b == null ? "-" : b.getStatus()) + ")");
    }

    static void tampilFlash() {
        Map<String, String> flash = CineTix.getFlash();
        if (flash != null) System.out.println(">> " + flash.get("pesan"));
    }

    static String input(String pesan) {
        System.out.print(pesan);
        if (!sc.hasNextLine()) System.exit(0);
        String s = sc.nextLine().trim();
        CineTix.cekWaktuHabis(); // dicek setiap kali ada input
        return s;
    }

    static String inputDefault(String pesan, String bawaan) {
        String s = input(pesan);
        return s.isEmpty() ? bawaan : s;
    }

    static int angka(String pesan) {
        try {
            return Integer.parseInt(input(pesan));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
