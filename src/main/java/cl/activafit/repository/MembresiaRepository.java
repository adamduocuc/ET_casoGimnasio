package cl.activafit.repository;

import cl.activafit.dao.*;
import cl.activafit.model.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MembresiaRepository {
    private final MembresiaDAO dao = new MembresiaDAOMySQL();

    public List<Membresia> listar() {
        try {
            return dao.listar();
        } catch (SQLException e) {
            throw new RepositoryException("No se pudieron consultar las membresías. Revisa MySQL.", e);
        }
    }

    public void registrar(Membresia m) {
        try {
            if (dao.existe(m.getCodigo()))
                throw new IllegalArgumentException("Ya existe una membresía con ese código.");
            if (!dao.insertar(m)) throw new RepositoryException("No se registró la membresía.");
        } catch (SQLException e) {
            throw new RepositoryException("No se pudo registrar la membresía.", e);
        }
    }
    public void registrarConSocioNuevo(Membresia m) {

        if (m.getSocio().getId() != 0) {
            throw new IllegalArgumentException(
                    "El socio debe ser nuevo para esta operación.");
        }

        try {

            if (dao.existe(m.getCodigo())) {
                throw new IllegalArgumentException(
                        "Ya existe una membresía con ese código.");
            }

            if (!dao.insertarConSocioNuevo(m)) {
                throw new RepositoryException(
                        "No se pudo registrar la membresía.");
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    "No se pudieron guardar el socio y la membresía.", e);
        }
    }

    public void actualizar(Membresia m) {
        try {
            if (!dao.actualizar(m)) throw new RepositoryException("La membresía ya no existe.");
        } catch (SQLException e) {
            throw new RepositoryException("No se pudo actualizar la membresía.", e);
        }
    }

    public void eliminar(String codigo) {
        try {
            if (!dao.eliminar(codigo)) throw new RepositoryException("La membresía ya no existe.");
        } catch (SQLException e) {
            throw new RepositoryException("No se pudo eliminar la membresía.", e);
        }
    }

    public Map<Integer, Integer> contarPorSocio(List<Membresia> lista) {
        Map<Integer, Integer> cantidades = new HashMap<>();
        for (Membresia m : lista)
            cantidades.merge(m.getSocio().getId(), 1, Integer::sum);
        return cantidades;
    }

    public int contar(List<Membresia> lista, Socio socio) {
        int total = 0;
        for (Membresia m : lista)
            if (m.getSocio().getId() == socio.getId()) total++;
        return total;
    }
}
