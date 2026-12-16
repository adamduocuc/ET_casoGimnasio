package cl.activafit.dao;

import cl.activafit.model.Socio;
import java.sql.SQLException;
import java.util.List;

public interface SocioDAO {
    List<Socio> listar() throws SQLException;
    boolean insertar(Socio socio) throws SQLException;
    boolean actualizar(Socio socio) throws SQLException;
    boolean eliminar(int idSocio) throws SQLException;
}
