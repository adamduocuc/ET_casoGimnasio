package cl.activafit.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class MembresiaTest {
    private final Socio socio = new Socio("Camila Rojas Fuentes", "987412563");
    private final LocalDate hoy = LocalDate.of(2026, 12, 1);

    @Test void calculaCostosDelEjemplo() {
        List<Membresia> lista = List.of(
                new MembresiaLibre("GYM-0001", socio, hoy, 2, Estado.REGISTRADA, Jornada.TARDE, true),
                new MembresiaClases("GYM-0002", socio, hoy, 1, Estado.REGISTRADA, 8, "PILATES"),
                new MembresiaPersonalizada("GYM-0003", socio, hoy, 1, Estado.REGISTRADA, 4, 60));
        assertEquals(157000, lista.stream().mapToInt(m -> m.calcularCostoFinal()).sum());
        assertEquals(141300, lista.stream().mapToInt(m -> m.calcularCostoFinal(3)).sum());
    }

    @Test void rechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> Validador.codigo("GYM-12A4"));
        assertThrows(IllegalArgumentException.class, () -> Validador.telefono("12345678"));
        assertThrows(IllegalArgumentException.class, () -> Validador.entero("0", 1, 12, "error"));
    }
}
