package cl.activafit.model;

import java.time.LocalDate;

public class MembresiaClases extends Membresia {
    private final int clasesMensuales;
    private final String tipoClase;

    public MembresiaClases(String codigo, Socio socio, LocalDate inicio, int meses, Estado estado,
                           int clasesMensuales, String tipoClase) {
        super(codigo, socio, inicio, meses, estado);
        this.clasesMensuales = clasesMensuales;
        this.tipoClase = tipoClase;
    }

    @Override public int calcularCostoBase() {
        int recargo = tipoClase.equalsIgnoreCase("pilates") ? 5000 : 0;
        return (15000 + 2000 * clasesMensuales + recargo) * getDuracionMeses();
    }
    @Override public String getTipo() { return "Clases"; }
    @Override public int getIdTipo() { return 2; }
    @Override public String getDetalle() { return clasesMensuales + " clases de " + tipoClase; }
    public int getClasesMensuales() { return clasesMensuales; }
    public String getTipoClase() { return tipoClase; }
}
