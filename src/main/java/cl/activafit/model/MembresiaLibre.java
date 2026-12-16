package cl.activafit.model;

import java.time.LocalDate;

public class MembresiaLibre extends Membresia {
    public static final int CASILLERO = 3000;
    private final Jornada jornada;
    private final boolean incluyeLocker;

    public MembresiaLibre(String codigo, Socio socio, LocalDate inicio, int meses, Estado estado,
                          Jornada jornada, boolean incluyeLocker) {
        super(codigo, socio, inicio, meses, estado);
        this.jornada = jornada;
        this.incluyeLocker = incluyeLocker;
    }

    @Override public int calcularCostoBase() {
        return (jornada.getPrecio() + (incluyeLocker ? CASILLERO : 0)) * getDuracionMeses();
    }
    @Override public String getTipo() { return "Libre"; }
    @Override public int getIdTipo() { return 1; }
    @Override public String getDetalle() {
        return jornada + (incluyeLocker ? " con casillero" : "");
    }
    public Jornada getJornada() { return jornada; }
    public boolean isIncluyeLocker() { return incluyeLocker; }
}
