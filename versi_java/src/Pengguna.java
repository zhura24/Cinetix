// Hierarki Pengguna (Abstract Class) -> Pelanggan, Admin, Kasir
public abstract class Pengguna {
    protected String idPengguna;
    protected String nama;
    protected String email;
    protected String password;

    public Pengguna(String nama, String email, String password, String idPengguna) {
        this.idPengguna = (idPengguna != null) ? idPengguna : CineTix.id("U");
        this.nama = nama;
        this.email = email;
        this.password = password;
    }

    public Pengguna(String nama, String email, String password) {
        this(nama, email, password, null);
    }

    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }

    public void logout() {
        CineTix.setFlash("Logout. Sampai jumpa, " + this.nama + "!", "info");
    }

    public String getIdPengguna() { return idPengguna; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // Abstract method: wajib diimplementasikan oleh subclass (Polimorfisme)
    // Mengembalikan menu tujuan sesuai peran (versi PHP: halaman tujuan)
    public abstract String tampilkanMenu();
}
