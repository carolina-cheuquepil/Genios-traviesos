package cl.geniostraviesos.casino.model;

public class Producto {

    public static final String CAT_ALMUERZO = "ALMUERZO";
    public static final String CAT_COLACION = "COLACION";
    public static final String CAT_BEBIDA = "BEBIDA";
    public static final String CAT_GOLOSINA = "GOLOSINA";

    private int id;
    private String codigo;
    private String nombre;
    private String categoria;
    private int precio;
    private int stock;
    private boolean activo;

    public Producto() {}

    public Producto(int id, String codigo, String nombre, String categoria,
                    int precio, int stock, boolean activo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.activo = activo;
    }

    public boolean esAlmuerzo() {
        return CAT_ALMUERZO.equalsIgnoreCase(categoria);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { this.precio = precio; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return nombre;
    }
}
