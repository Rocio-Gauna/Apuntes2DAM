package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RepositorioMysql implements RepositorioCabalgata {
    private final String url;
    private final String usuario;
    private final String clave;

    public RepositorioMysql(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    private Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    public List<VoluntarioTurno> voluntariosPorTurno(String turno) throws SQLException {
        if (!"MANANA".equals(turno) && !"TARDE".equals(turno)) throw new IllegalArgumentException("Turno inválido");
        String sql = "SELECT v.id, v.nombre, v.turno, c.nombre AS carroza FROM voluntario v JOIN carroza c ON v.carroza_id = c.id WHERE v.turno = ? ORDER BY c.nombre, v.nombre";
        List<VoluntarioTurno> resultado = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, turno);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new VoluntarioTurno(rs.getInt("id"), rs.getString("nombre"), rs.getString("turno"), rs.getString("carroza")));
                }
            }
        }
        return resultado;
    }

    public List<Carroza> carrozasSinVoluntarios() throws SQLException {
        String sql = "SELECT c.id, c.nombre FROM carroza c LEFT JOIN voluntario v ON v.carroza_id = c.id WHERE v.id IS NULL ORDER BY c.nombre";
        List<Carroza> resultado = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new Carroza(rs.getInt("id"), rs.getString("nombre")));
                }
            }
        }
        return resultado;
    }
}
