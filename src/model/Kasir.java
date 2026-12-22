package model;

// MODEL: petugas kasir (inheritance dari Orang)
public class Kasir extends Orang {
    private String shift;

    public Kasir(int id, String nama, String alamat, String noHp, String shift) {
        super(id, nama, alamat, noHp);
        this.shift = shift == null ? "" : shift;
    }

    public Kasir(String nama, String alamat, String noHp, String shift) {
        this(0, nama, alamat, noHp, shift);
    }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    @Override
    public String getPeran() { return "Kasir"; }
}
