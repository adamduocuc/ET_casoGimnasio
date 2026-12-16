package cl.activafit.model;

import java.time.LocalDate;

public abstract class Membresia implements Beneficios {
    private final String codigo;
    private Socio socio;
    private LocalDate fechaInicio;
    private int duracionMeses;
    private Estado estadoMembresia;

    protected Membresia(String codigo, Socio socio, LocalDate fechaInicio,
                        int duracionMeses, Estado estadoMembresia) {
        this.codigo = codigo;
        this.socio = socio;
        this.fechaInicio = fechaInicio;
        this.duracionMeses = duracionMeses;
        this.estadoMembresia = estadoMembresia;
    }

    public abstract int calcularCostoBase();
    public abstract String getTipo();
    public abstract int getIdTipo();
    public abstract String getDetalle();

    public int calcularCostoFinal() {
        return calcularCostoBase();
    }

    public int calcularCostoFinal(int cantidadMembresias) {
        return aplicarBeneficio(calcularCostoBase(), cantidadMembresias);
    }

    public String getCodigo() { return codigo; }
    public Socio getSocio() { return socio; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public int getDuracionMeses() { return duracionMeses; }
    public Estado getEstadoMembresia() { return estadoMembresia; }
}
