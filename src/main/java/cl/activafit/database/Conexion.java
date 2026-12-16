package cl.activafit.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexion {
    private Conexion() { }

    public static Connection abrir() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = Conexion.class.getResourceAsStream("/db.properties")) {
            if (in == null) throw new SQLException("No se encontró db.properties");
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer db.properties", e);
        }
        return DriverManager.getConnection(p.getProperty("url"), p.getProperty("user"), p.getProperty("password"));
    }
}
