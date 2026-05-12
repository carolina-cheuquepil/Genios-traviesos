package cl.geniostraviesos.casino.service;

public class ResultadoVenta {

    private final boolean exito;
    private final String mensaje;
    private final int transaccionId;
    private final int totalCobrado;
    private final int saldoGeneralRestante;
    private final int saldoAlmuerzosRestantes;

    public ResultadoVenta(boolean exito, String mensaje, int transaccionId, int totalCobrado,
                          int saldoGeneralRestante, int saldoAlmuerzosRestantes) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.transaccionId = transaccionId;
        this.totalCobrado = totalCobrado;
        this.saldoGeneralRestante = saldoGeneralRestante;
        this.saldoAlmuerzosRestantes = saldoAlmuerzosRestantes;
    }

    public static ResultadoVenta error(String mensaje) {
        return new ResultadoVenta(false, mensaje, 0, 0, 0, 0);
    }

    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }
    public int getTransaccionId() { return transaccionId; }
    public int getTotalCobrado() { return totalCobrado; }
    public int getSaldoGeneralRestante() { return saldoGeneralRestante; }
    public int getSaldoAlmuerzosRestantes() { return saldoAlmuerzosRestantes; }
}
