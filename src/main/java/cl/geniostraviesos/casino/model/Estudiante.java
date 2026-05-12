package cl.geniostraviesos.casino.model;

public class Estudiante {

    private int id;
    private String rut;
    private String qrToken;
    private String nombre;
    private String apellido;
    private String curso;
    private int saldoGeneral;
    private int saldoAlmuerzos;
    private boolean activo;

    public Estudiante() {}

    public Estudiante(int id, String rut, String qrToken, String nombre, String apellido,
                      String curso, int saldoGeneral, int saldoAlmuerzos, boolean activo) {
        this.id = id;
        this.rut = rut;
        this.qrToken = qrToken;
        this.nombre = nombre;
        this.apellido = apellido;
        this.curso = curso;
        this.saldoGeneral = saldoGeneral;
        this.saldoAlmuerzos = saldoAlmuerzos;
        this.activo = activo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getNombreCompleto() { return nombre + " " + apellido; }

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }

    public int getSaldoGeneral() { return saldoGeneral; }
    public void setSaldoGeneral(int saldoGeneral) { this.saldoGeneral = saldoGeneral; }

    public int getSaldoAlmuerzos() { return saldoAlmuerzos; }
    public void setSaldoAlmuerzos(int saldoAlmuerzos) { this.saldoAlmuerzos = saldoAlmuerzos; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
