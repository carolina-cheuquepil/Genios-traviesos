package cl.geniostraviesos.casino.util;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formato {

    private static final NumberFormat MONEDA;
    static {
        MONEDA = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
        MONEDA.setMaximumFractionDigits(0);
    }

    public static final DateTimeFormatter FECHA_HORA =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private Formato() {}

    public static String pesos(int monto) {
        return MONEDA.format(monto);
    }
}
