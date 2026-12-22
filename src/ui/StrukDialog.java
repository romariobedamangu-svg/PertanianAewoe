package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

// Jendela kecil untuk menampilkan struk (bisa disalin atau disimpan ke .txt)
public final class StrukDialog {
    private StrukDialog() {}

    public static void tampil(Component induk, String judul, String teks, String namaFile) {
        JTextArea area = new JTextArea(teks);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setForeground(Tema.TEKS);
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JScrollPane sp = Tema.scroll(area);
        sp.setPreferredSize(new Dimension(380, 440));

        JButton btnSalin = Tema.tombol("Salin", Tema.UTAMA, true);
        JButton btnSimpan = Tema.tombol("Simpan .txt", Tema.HIJAU, true);
        JButton btnTutup = Tema.tombol("Tutup", Tema.UTAMA);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnSalin); tombol.add(btnSimpan); tombol.add(btnTutup);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Tema.BG);
        isi.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        isi.add(sp, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);

        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(induk), judul, Dialog.ModalityType.APPLICATION_MODAL);
        d.setContentPane(isi);
        d.pack();
        d.setLocationRelativeTo(induk);

        btnTutup.addActionListener(e -> d.dispose());
        btnSalin.addActionListener(e -> Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(teks), null));
        btnSimpan.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File(namaFile));
            if (fc.showSaveDialog(d) != JFileChooser.APPROVE_OPTION) return;
            try {
                Files.writeString(fc.getSelectedFile().toPath(), teks, StandardCharsets.UTF_8);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(d, "Gagal menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        d.setVisible(true);
    }
}
