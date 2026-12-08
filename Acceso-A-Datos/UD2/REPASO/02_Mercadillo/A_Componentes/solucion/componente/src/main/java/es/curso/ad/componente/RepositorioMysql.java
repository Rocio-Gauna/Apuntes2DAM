package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RepositorioMysql implements RepositorioMercadillo {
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

    public List<Oferta> ofertasPorZona(String zona, BigDecimal precioMaximo) throws SQLException {
        if (zona == null || zona.isBlank() || precioMaximo == null || precioMaximo.signum() <= 0) throw new IllegalArgumentException("Zona o precio inválido");
        String sql = "SELECT a.id, a.nombre AS articulo, a.precio, p.nombre AS puesto, p.zona FROM articulo a JOIN puesto p ON a.puesto_id = p.id WHERE p.zona = ? AND a.disponible = TRUE AND a.precio <= ? ORDER BY a.precio, a.nombre";
        List<Oferta> resultado = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, zona);
            st.setBigDecimal(2, precioMaximo);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new Oferta(rs.getInt("id"), rs.getString("articulo"), rs.getBigDecimal("precio"), rs.getString("puesto"), rs.getString("zona")));
                }
            }
        }
        return resultado;
    }

    public boolean retirarArticulo(int articuloId) throws SQLException {
        String sql = "UPDATE articulo SET disponible = FALSE WHERE id = ? AND disponible = TRUE";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, articuloId);
            return st.executeUpdate() == 1;
        }
    }
}
