package model;

// MODEL (abstract class): induk dari Pelanggan dan Kasir, karena keduanya punya nama, alamat, dan no HP
public abstract class Orang {
    private final int id;
    private String nama;
    private String alamat;
    private String noHp;

    protected Orang(int id, String nama, String alamat, String noHp) {
        this.id = id;
        setNama(nama);
        this.alamat = alamat == null ? "" : alamat;
        this.noHp = noHp == null ? "" : noHp;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getAlamat() { return alamat; }
    public String getNoHp() { return noHp; }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong");
        this.nama = nama.trim();
    }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    // method abstract: tiap turunan menjelaskan perannya sendiri (polymorphism)
    public abstract String getPeran();

    @Override
    public String toString() { return nama; }
}
