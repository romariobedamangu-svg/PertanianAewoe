package util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

// Format angka ke rupiah: 1250000 -> "Rp 1.250.000"
public final class Rupiah {
    private Rupiah() {}

    private static final DecimalFormatSymbols SIMBOL = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
    static { SIMBOL.setGroupingSeparator('.'); }

    public static String format(long nilai) { return "Rp " + angka(nilai); }

    public static String angka(long nilai) { return new DecimalFormat("#,##0", SIMBOL).format(nilai); }

    // "Rp 12.500" / "12.500" / "12500" -> 12500 (0 jika kosong); angka terlalu besar -> NumberFormatException
    public static long baca(String teks) {
        if (teks == null) return 0;
        String digit = teks.replaceAll("[^0-9]", "");
        return digit.isEmpty() ? 0 : Long.parseLong(digit);
    }
}
