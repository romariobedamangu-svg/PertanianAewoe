package model;

// MODEL: inheritance (extends Orang) + constructor overloading
public class Pelanggan extends Orang {
    public static final String UMUM = "Umum";
    public static final String MEMBER = "Member";
    public static final String[] DAFTAR_TIPE = {UMUM, MEMBER};

    private String tipe;

    public Pelanggan(int id, String nama, String alamat, String noHp, String tipe) {
        super(id, nama, alamat, noHp);
        setTipe(tipe);
    }

    public Pelanggan(String nama, String alamat, String noHp, String tipe) {
        this(0, nama, alamat, noHp, tipe);
    }

    public String getTipe() { return tipe; }

    public void setTipe(String tipe) { this.tipe = MEMBER.equals(tipe) ? MEMBER : UMUM; }

    // member mendapat diskon 5%
    public int diskonPersen() { return MEMBER.equals(tipe) ? 5 : 0; }

    @Override
    public String getPeran() { return "Pelanggan"; }

    @Override
    public String toString() { return MEMBER.equals(tipe) ? getNama() + " (Member)" : getNama(); }
}
