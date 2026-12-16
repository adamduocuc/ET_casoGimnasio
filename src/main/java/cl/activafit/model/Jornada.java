package cl.activafit.model;

public enum Jornada {
    MANANA(20000), TARDE(25000), COMPLETA(30000);
    private final int precio;
    Jornada(int precio) { this.precio = precio; }
    public int getPrecio() { return precio; }
}
