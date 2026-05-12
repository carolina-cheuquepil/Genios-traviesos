package cl.geniostraviesos.casino.model;

public enum TipoPago {
    SALDO("Saldo general"),
    PREPAGO_ALMUERZO("Almuerzo prepagado");

    private final String etiqueta;

    TipoPago(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
