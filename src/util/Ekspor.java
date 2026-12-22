package util;

import java.io.File;
import java.io.IOException;

// INTERFACE 1: halaman yang bisa mengekspor datanya ke file
public interface Ekspor {
    void eksporCsv(File tujuan) throws IOException;
}
