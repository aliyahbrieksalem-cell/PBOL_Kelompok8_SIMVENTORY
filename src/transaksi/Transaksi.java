package transaksi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Model induk abstrak untuk transaksi barang masuk dan barang keluar
public abstract class Transaksi {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private int idTransaksi;
    private int idBarang;
    private String namaBarang;
    private int idGudang;
    private String namaGudang;
    private int idUser;
    private String namaUser;
    private int jumlah;
    private LocalDateTime tanggal;
    private String keterangan;

    public Transaksi() {
        this.tanggal = LocalDateTime.now();
    }

    public Transaksi(int idTransaksi, int idBarang, int idGudang, int idUser,
                     int jumlah, LocalDateTime tanggal, String keterangan) {
        this.idTransaksi = idTransaksi;
        this.idBarang = idBarang;
        this.idGudang = idGudang;
        this.idUser = idUser;
        this.jumlah = validateJumlah(jumlah);
        this.tanggal = (tanggal != null) ? tanggal : LocalDateTime.now();
        this.keterangan = keterangan;
    }

    public Transaksi(int idBarang, int idGudang, int idUser,
                     int jumlah, LocalDateTime tanggal, String keterangan) {
        this(0, idBarang, idGudang, idUser, jumlah,
             (tanggal != null) ? tanggal : LocalDateTime.now(), keterangan);
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public int getIdGudang() {
        return idGudang;
    }

    public void setIdGudang(int idGudang) {
        this.idGudang = idGudang;
    }

    public String getNamaGudang() {
        return namaGudang;
    }

    public void setNamaGudang(String namaGudang) {
        this.namaGudang = namaGudang;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNamaUser() {
        return namaUser;
    }

    public void setNamaUser(String namaUser) {
        this.namaUser = namaUser;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = validateJumlah(jumlah);
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    // Kontrak abstract: kembalikan "MASUK" atau "KELUAR" sesuai jenis transaksi
    public abstract String getJenisTransaksi();

    // Kontrak abstract: kembalikan +jumlah untuk masuk atau -jumlah untuk keluar
    public abstract int hitungPerubahanStok();

    // Validasi jumlah barang agar selalu bernilai positif (> 0)
    private static int validateJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah transaksi harus lebih dari 0.");
        }
        return jumlah;
    }

    private static String formatLabel(String nama, int id) {
        if (nama != null && !nama.isBlank()) {
            return nama + " (ID: " + id + ")";
        }
        return "ID: " + id;
    }

    @Override
    public String toString() {
        String tglStr = (tanggal != null) ? tanggal.format(FORMAT_TANGGAL) : "-";
        String ketStr = (keterangan != null && !keterangan.isBlank()) ? keterangan : "-";
        String jenis = getJenisTransaksi();
        return String.format(
                "Transaksi[%s | ID=%d | Barang=%s | Gudang=%s | Petugas=%s | Jumlah=%d (Perubahan=%+d) | Tanggal=%s | Ket=%s]",
                jenis != null ? jenis : "-",
                idTransaksi,
                formatLabel(namaBarang, idBarang),
                formatLabel(namaGudang, idGudang),
                formatLabel(namaUser, idUser),
                jumlah,
                hitungPerubahanStok(),
                tglStr,
                ketStr
        );
    }
}
