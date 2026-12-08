package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RepositorioMysql implements RepositorioJuguetes {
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

    public List<Juguete> juguetesDisponibles(int stockMinimo, BigDecimal precioMaximo) throws SQLException {
        if (stockMinimo < 1 || precioMaximo == null || precioMaximo.signum() <= 0) throw new IllegalArgumentException("Stock mínimo o precio inválido");
        String sql = "SELECT id, nombre, precio, stock, categoria_id FROM producto WHERE stock >= ? AND precio <= ? ORDER BY precio, nombre";
        List<Juguete> resultado = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, stockMinimo);
            st.setBigDecimal(2, precioMaximo);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new Juguete(rs.getInt("id"), rs.getString("nombre"), rs.getBigDecimal("precio"), rs.getInt("stock"), rs.getInt("categoria_id")));
                }
            }
        }
        return resultado;
    }

    public List<ResumenCategoria> resumenCategorias() throws SQLException {
        String sql = "SELECT c.id, c.nombre, COUNT(j.id) AS total FROM categoria c LEFT JOIN producto j ON j.categoria_id = c.id GROUP BY c.id, c.nombre ORDER BY c.nombre";
        List<ResumenCategoria> resultado = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new ResumenCategoria(rs.getInt("id"), rs.getString("nombre"), rs.getLong("total")));
                }
            }
        }
        return resultado;
    }
}
