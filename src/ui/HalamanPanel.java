package ui;

import dao.KasirDAO;
import dao.PelangganDAO;
import dao.ProdukDAO;
import dao.TransaksiDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Kelas induk semua halaman (inheritance + abstract method)
public abstract class HalamanPanel extends JPanel {
    protected final ProdukDAO produkDao = new ProdukDAO();
    protected final PelangganDAO pelangganDao = new PelangganDAO();
    protected final KasirDAO kasirDao = new KasirDAO();
    protected final TransaksiDAO transaksiDao = new TransaksiDAO();

    protected HalamanPanel() {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
    }

    public abstract void refresh();   // dipanggil setiap halaman dibuka

    protected void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    // Model tabel tidak bisa diedit; tipe kolom mengikuti isi (agar angka & rupiah terurut benar)
    protected static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (getRowCount() > 0 && getValueAt(0, c) != null) return getValueAt(0, c).getClass();
                return Object.class;
            }
        };
    }

    // Judul halaman: teks besar + subjudul
    protected static JComponent judul(String teks, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel a = Tema.label(teks, Tema.ui(Font.BOLD, 26), Tema.TEKS);
        JLabel b = Tema.label(sub, Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP);
        b.setBorder(BorderFactory.createEmptyBorder(2, 1, 0, 0));
        p.add(a);
        p.add(b);
        return p;
    }

    // Satu kolom form: label kecil di atas komponen input
    protected static JComponent kolom(String label, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(Tema.label(label, Tema.ui(Font.BOLD, 12), Tema.TEKS_REDUP), BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    protected static JLabel judulKartu(String teks) {
        return Tema.label(teks, Tema.ui(Font.BOLD, 14), Tema.UTAMA_GELAP);
    }

    // Baris judul kartu + kotak cari di kanan
    protected static JPanel barisCari(String judul, JTextField txtCari) {
        txtCari.setPreferredSize(new Dimension(240, 34));
        JPanel barisAtas = new JPanel(new BorderLayout());
        barisAtas.setOpaque(false);
        barisAtas.add(judulKartu(judul), BorderLayout.WEST);
        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        cari.add(Tema.label("Cari:", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP), BorderLayout.WEST);
        cari.add(txtCari, BorderLayout.CENTER);
        barisAtas.add(cari, BorderLayout.EAST);
        return barisAtas;
    }
}
