package cl.activafit.model;

public final class Validador {
    private Validador() { }

    public static String codigo(String texto) {
        String c = texto.trim().toUpperCase();
        if (!c.matches("GYM-\\d{4}"))
            throw new IllegalArgumentException("El código debe tener el formato GYM-0001.");
        return c;
    }

    public static int entero(String texto, int min, int max, String mensaje) {
        try {
            int n = Integer.parseInt(texto.trim());
            if (n >= min && n <= max) return n;
        } catch (NumberFormatException e) {
        }
        throw new IllegalArgumentException(mensaje);
    }

    public static String nombre(String texto) {
        String n = obligatorio(texto, "nombre");
        if (n.length() < 3 || n.length() > 80)
            throw new IllegalArgumentException("El nombre debe tener entre 3 y 80 caracteres.");
        return n;
    }

    public static String telefono(String texto) {
        if (!texto.trim().matches("\\d{9}"))
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos.");
        return texto.trim();
    }

    public static String obligatorio(String texto, String campo) {
        if (texto == null || texto.isBlank())
            throw new IllegalArgumentException("Falta completar el campo: " + campo + ".");
        return texto.trim();
    }
}
