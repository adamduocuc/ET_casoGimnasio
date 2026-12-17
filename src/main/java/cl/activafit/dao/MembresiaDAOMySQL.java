package cl.activafit.dao;

import cl.activafit.database.Conexion;
import cl.activafit.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MembresiaDAOMySQL implements MembresiaDAO {
    @Override public List<Membresia> listar() throws SQLException {
        String sql = "SELECT m.*, s.nombre, s.telefono FROM membresia m "
                + "JOIN socio s ON s.id = m.id_socio ORDER BY m.codigo";
        List<Membresia> lista = new ArrayList<>();
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) lista.add(convertir(r));
        }
        return lista;
    }

    private Membresia convertir(ResultSet r) throws SQLException {
        String cod = r.getString("codigo");
        Socio s = new Socio(r.getInt("id_socio"), r.getString("nombre"), r.getString("telefono"));
        LocalDate ini = LocalDate.parse(r.getString("fecha_inicio"));
        int meses = r.getInt("duracion_meses");
        Estado e = Estado.valueOf(r.getString("estado"));
        return switch (r.getInt("id_tipo")) {
            case 1 -> new MembresiaLibre(cod, s, ini, meses, e,
                    Jornada.valueOf(r.getString("jornada")), r.getInt("incluye_casillero") == 1);
            case 2 -> new MembresiaClases(cod, s, ini, meses, e,
                    r.getInt("clases_mensuales"), r.getString("disciplina"));
            case 3 -> new MembresiaPersonalizada(cod, s, ini, meses, e,
                    r.getInt("sesiones_mensuales"), r.getInt("duracion_sesion"));
            default -> throw new SQLException("Tipo de membresía desconocido.");
        };
    }

    @Override public boolean existe(String codigo) throws SQLException {
        try (Connection c = Conexion.abrir();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM membresia WHERE codigo=?")) {
            ps.setString(1, codigo);
            try (ResultSet r = ps.executeQuery()) { return r.next(); }
        }
    }

    @Override public boolean insertar(Membresia m) throws SQLException {
        String sql = "INSERT INTO membresia(id_tipo, id_socio, fecha_inicio, duracion_meses, estado, jornada, "
                + "incluye_casillero, clases_mensuales, disciplina, sesiones_mensuales, duracion_sesion, codigo) "
                + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Conexion.abrir()) {
            return escribir(c, sql, datos(m)) > 0;
        }
    }

    @Override public boolean actualizar(Membresia m) throws SQLException {
        String sql = "UPDATE membresia SET id_tipo=?, id_socio=?, fecha_inicio=?, duracion_meses=?, estado=?, "
                + "jornada=?, incluye_casillero=?, clases_mensuales=?, disciplina=?, sesiones_mensuales=?, "
                + "duracion_sesion=? WHERE codigo=?";
        try (Connection c = Conexion.abrir()) {
            return escribir(c, sql, datos(m)) > 0;
        }
    }

    private Object[] datos(Membresia m) {
        Object[] d = new Object[12];
        d[0] = m.getIdTipo();
        d[1] = m.getSocio().getId();
        d[2] = m.getFechaInicio().toString();
        d[3] = m.getDuracionMeses();
        d[4] = m.getEstadoMembresia().name();
        if (m instanceof MembresiaLibre l) {
            d[5] = l.getJornada().name();
            d[6] = l.isIncluyeLocker() ? 1 : 0;
        } else if (m instanceof MembresiaClases k) {
            d[7] = k.getClasesMensuales();
            d[8] = k.getTipoClase();
        } else if (m instanceof MembresiaPersonalizada p) {
            d[9] = p.getSesionesMensuales();
            d[10] = p.getDuracionSesion();
        }
        d[11] = m.getCodigo();
        return d;
    }

    @Override public boolean eliminar(String codigo) throws SQLException {
        try (Connection c = Conexion.abrir()) {
            return escribir(c, "DELETE FROM membresia WHERE codigo=?", codigo) > 0;
        }
    }

    @Override
    public boolean insertarConSocioNuevo(Membresia m)
            throws SQLException {

        String sqlMembresia =
                "INSERT INTO membresia(" +
                        "id_tipo, id_socio, fecha_inicio, duracion_meses, " +
                        "estado, jornada, incluye_casillero, " +
                        "clases_mensuales, disciplina, " +
                        "sesiones_mensuales, duracion_sesion, codigo) " +
                        "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conexion = Conexion.abrir()) {

            conexion.setAutoCommit(false);

            try {
                int idSocioNuevo;

                String sqlSocio =
                        "INSERT INTO socio(nombre, telefono) VALUES(?,?)";

                try (PreparedStatement ps =
                             conexion.prepareStatement(
                                     sqlSocio,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, m.getSocio().getNombre());
                    ps.setString(2, m.getSocio().getTelefono());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se guardó el socio.");
                    }

                    try (ResultSet claves = ps.getGeneratedKeys()) {

                        if (!claves.next()) {
                            throw new SQLException(
                                    "No se obtuvo el ID del socio.");
                        }

                        idSocioNuevo = claves.getInt(1);
                    }
                }


                Object[] valores = datos(m);
                valores[1] = idSocioNuevo;

                if (escribir(conexion, sqlMembresia, valores) != 1) {
                    throw new SQLException(
                            "No se guardó la membresía.");
                }

                conexion.commit();

                return true;

            } catch (SQLException | RuntimeException e) {


                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }
        }
    }
    private int escribir(Connection c, String sql, Object... datos) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < datos.length; i++) ps.setObject(i + 1, datos[i]);
            return ps.executeUpdate();
        }
    }
}
