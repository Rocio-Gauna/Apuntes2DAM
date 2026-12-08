package es.curso.ad.navidad03b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RegaloDao {
    private Connection abrir() throws SQLException {
        return Conexion.abrir();
    }

    public int crearRegalo(String nombre, BigDecimal peso) throws SQLException {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Nombre obligatorio");
        if (peso == null || peso.signum() <= 0 || peso.scale() > 2) throw new IllegalArgumentException("Peso inválido");
        String sql = "INSERT INTO regalo(nombre, peso) VALUES (?, ?)";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, nombre.trim());
            st.setBigDecimal(2, peso);
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            throw new SQLException("No se ha generado el ID");
        }
    }

    public List<Regalo> listarRegalos() throws SQLException {
        String sql = "SELECT id, nombre, peso FROM regalo ORDER BY id";
        List<Regalo> resultado = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new Regalo(rs.getInt("id"), rs.getString("nombre"), rs.getBigDecimal("peso")));
                }
            }
        }
        return resultado;
    }

    public Optional<Regalo> buscarRegalo(int id) throws SQLException {
        String sql = "SELECT id, nombre, peso FROM regalo WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return Optional.of(new Regalo(rs.getInt("id"), rs.getString("nombre"), rs.getBigDecimal("peso")));
                return Optional.empty();
            }
        }
    }

    public boolean cambiarPeso(int id, BigDecimal peso) throws SQLException {
        if (peso == null || peso.signum() <= 0 || peso.scale() > 2) throw new IllegalArgumentException("Peso inválido");
        String sql = "UPDATE regalo SET peso = ? WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setBigDecimal(1, peso);
            st.setInt(2, id);
            return st.executeUpdate() == 1;
        }
    }

    public boolean borrarRegalo(int id) throws SQLException {
        String sql = "DELETE FROM regalo WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate() == 1;
        }
    }

    public int trasladarRegalos(int regaloId, int origenId, int destinoId, int unidades) throws SQLException {
        if (unidades <= 0 || origenId == destinoId) throw new IllegalArgumentException("Unidades inválidas o almacenes iguales");
        try (Connection con = abrir()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement st = con.prepareStatement("UPDATE existencia SET unidades = unidades - ? WHERE regalo_id = ? AND almacen_id = ? AND unidades >= ?")) {
                    st.setInt(1, unidades);
                    st.setInt(2, regaloId);
                    st.setInt(3, origenId);
                    st.setInt(4, unidades);
                    if (st.executeUpdate() != 1) throw new SQLException("Existencias insuficientes o fila de origen inexistente");
                }
                try (PreparedStatement st = con.prepareStatement("UPDATE existencia SET unidades = unidades + ? WHERE regalo_id = ? AND almacen_id = ?")) {
                    st.setInt(1, unidades);
                    st.setInt(2, regaloId);
                    st.setInt(3, destinoId);
                    if (st.executeUpdate() != 1) throw new SQLException("No existe fila de destino");
                }
                int id;
                try (PreparedStatement st = con.prepareStatement("INSERT INTO traslado(regalo_id, origen_id, destino_id, unidades) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    st.setInt(1, regaloId);
                    st.setInt(2, origenId);
                    st.setInt(3, destinoId);
                    st.setInt(4, unidades);
                    st.executeUpdate();
                    try (ResultSet rs = st.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("No se ha generado el ID");
                        id = rs.getInt(1);
                    }
                }
                con.commit();
                return id;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public Optional<Integer> consultarExistencia(int regaloId, int almacenId) throws SQLException {
        String sql = "SELECT unidades FROM existencia WHERE regalo_id = ? AND almacen_id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, regaloId);
            st.setInt(2, almacenId);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return Optional.of(rs.getInt("unidades"));
                return Optional.empty();
            }
        }
    }

    public int contarTraslados() throws SQLException {
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement("SELECT COUNT(*) FROM traslado"); ResultSet rs = st.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int totalUnidadesAlmacen(int almacenId) throws SQLException {
        try (Connection con = abrir(); CallableStatement st = con.prepareCall("{call total_unidades_almacen(?, ?)}")) {
            st.setInt(1, almacenId);
            st.registerOutParameter(2, Types.INTEGER);
            st.execute();
            return st.getInt(2);
        }
    }
}
