package cl.activafit.model;

public interface Beneficios {
    int MINIMO_MEMBRESIAS = 3;
    int PORCENTAJE = 10;

    default int aplicarBeneficio(int costoBase, int cantidadMembresias) {
        return cantidadMembresias >= MINIMO_MEMBRESIAS
                ? costoBase * (100 - PORCENTAJE) / 100 : costoBase;
    }
}
