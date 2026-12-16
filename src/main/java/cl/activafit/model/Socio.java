package cl.activafit.model;

public class Socio {
    private final int id;
    private final String nombre;
    private final String telefono;

    public Socio(int id, String nombre, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public Socio(String nombre, String telefono) {
        this(0, nombre, telefono);
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }

    @Override public String toString() { return nombre + " (" + telefono + ")"; }
}
