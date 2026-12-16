package cl.activafit.dao;

import cl.activafit.database.Conexion;
import cl.activafit.model.Socio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOMySQL implements SocioDAO {
    @Override public List<Socio> listar() throws SQLException {
        List<Socio> lista = new ArrayList<>();
        try (Connection c = Conexion.abrir();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM socio ORDER BY nombre");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) lista.add(new Socio(r.getInt("id"), r.getString("nombre"), r.getString("telefono")));
        }
        return lista;
    }

    @Override public boolean insertar(Socio s) throws SQLException {
        return escribir("INSERT INTO socio(nombre, telefono) VALUES(?,?)",
                s.getNombre(), s.getTelefono());
    }

    @Override public boolean actualizar(Socio s) throws SQLException {
        return escribir("UPDATE socio SET nombre=?, telefono=? WHERE id=?",
                s.getNombre(), s.getTelefono(), s.getId());
    }

    @Override public boolean eliminar(int idSocio) throws SQLException {
        return escribir("DELETE FROM socio WHERE id=?", idSocio);
    }

    private boolean escribir(String sql, Object... datos) throws SQLException {
        try (Connection c = Conexion.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < datos.length; i++) ps.setObject(i + 1, datos[i]);
            return ps.executeUpdate() > 0;
        }
    }
}
