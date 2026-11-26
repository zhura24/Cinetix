public class Film {
    private String idFilm;
    private String judul;
    private String genre;
    private int durasi;
    private String ratingUsia;
    private String poster;
    private String sinopsis;

    public Film(String judul, String genre, int durasi, String ratingUsia, String idFilm, String poster, String sinopsis) {
        this.idFilm = (idFilm != null) ? idFilm : CineTix.id("F");
        this.judul = judul;
        this.genre = genre;
        this.durasi = durasi;
        this.ratingUsia = ratingUsia;
        this.poster = (poster == null || poster.isEmpty()) ? "assets/img/default-movie.jpg" : poster;
        this.sinopsis = (sinopsis == null || sinopsis.isEmpty())
                ? "Sinopsis untuk film " + judul + ". Saksikan keseruan film ini hanya di CineTix!" : sinopsis;
    }

    public Film(String judul, String genre, int durasi, String ratingUsia) {
        this(judul, genre, durasi, ratingUsia, null, "", "");
    }

    public String getIdFilm() { return idFilm; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public int getDurasi() { return durasi; }
    public void setDurasi(int durasi) { this.durasi = durasi; }
    public String getRatingUsia() { return ratingUsia; }
    public void setRatingUsia(String ratingUsia) { this.ratingUsia = ratingUsia; }
    public String getPoster() { return poster; }
    public void setPoster(String poster) { this.poster = poster; }
    public String getSinopsis() { return sinopsis; }
    public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }
}
