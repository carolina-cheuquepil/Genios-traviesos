package cl.geniostraviesos.casino.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Transaccion {

    private int id;
    private int estudianteId;
    private LocalDateTime fecha;
    private TipoPago tipoPago;
    private int total;
    private List<DetalleTransaccion> detalles = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEstudianteId() { return estudianteId; }
    public void setEstudianteId(int estudianteId) { this.estudianteId = estudianteId; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public TipoPago getTipoPago() { return tipoPago; }
    public void setTipoPago(TipoPago tipoPago) { this.tipoPago = tipoPago; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public List<DetalleTransaccion> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleTransaccion> detalles) { this.detalles = detalles; }
}
