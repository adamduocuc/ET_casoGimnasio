package cl.activafit.model;

import java.time.LocalDate;

public class MembresiaPersonalizada extends Membresia {
    private final int sesionesMensuales;
    private final int duracionSesion;

    public MembresiaPersonalizada(String codigo, Socio socio, LocalDate inicio, int meses, Estado estado,
                                  int sesionesMensuales, int duracionSesion) {
        super(codigo, socio, inicio, meses, estado);
        this.sesionesMensuales = sesionesMensuales;
        this.duracionSesion = duracionSesion;
    }

    private int precioSesion() {
        return switch (duracionSesion) {
            case 30 -> 6000;
            case 45 -> 8000;
            case 60 -> 10000;
            default -> throw new IllegalStateException("Duración de sesión no válida");
        };
    }

    @Override public int calcularCostoBase() {
        return (25000 + sesionesMensuales * precioSesion()) * getDuracionMeses();
    }
    @Override public String getTipo() { return "Personalizada"; }
    @Override public int getIdTipo() { return 3; }
    @Override public String getDetalle() {
        return sesionesMensuales + " sesiones de " + duracionSesion + " min";
    }
    public int getSesionesMensuales() { return sesionesMensuales; }
    public int getDuracionSesion() { return duracionSesion; }
}
