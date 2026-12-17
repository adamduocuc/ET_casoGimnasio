package cl.activafit.dao;

import cl.activafit.model.Membresia;
import java.sql.SQLException;
import java.util.List;

public interface MembresiaDAO {
    List<Membresia> listar() throws SQLException;

    boolean existe(String codigo) throws SQLException;

    boolean insertar(Membresia membresia) throws SQLException;

    boolean actualizar(Membresia membresia) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;

    boolean insertarConSocioNuevo(Membresia membresia)
            throws SQLException;
}
