package cl.activafit.repository;

import cl.activafit.dao.*;
import cl.activafit.model.Socio;
import java.sql.SQLException;
import java.util.List;

public class SocioRepository {
    private final SocioDAO dao = new SocioDAOMySQL();
    private final MembresiaRepository membresias = new MembresiaRepository();

    public List<Socio> listar() {
        try {
            return dao.listar();
        } catch (SQLException e) {
            throw new RepositoryException("No se pudieron consultar los socios. Revisa MySQL.", e);
        }
    }

    public void guardar(Socio s) {
        try {
            boolean ok = s.getId() == 0 ? dao.insertar(s) : dao.actualizar(s);
            if (!ok) throw new RepositoryException("No se guardó ningún socio.");
        } catch (SQLException e) {
            throw new RepositoryException("No se pudo guardar el socio.", e);
        }
    }

    public void eliminar(Socio s) {
        if (membresias.contar(membresias.listar(), s) > 0)
            throw new IllegalArgumentException("El socio tiene membresías. Elimínalas primero.");
        try {
            if (!dao.eliminar(s.getId())) throw new RepositoryException("El socio ya no existe.");
        } catch (SQLException e) {
            throw new RepositoryException("No se pudo eliminar el socio.", e);
        }
    }
}
