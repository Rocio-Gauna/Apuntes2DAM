package es.curso.ad.navidad02b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class TallerDao {
    private Connection abrir() throws SQLException {
        return Conexion.abrir();
    }

    public int crearTaller(String nombre, int plazasLibres) throws SQLException {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Nombre obligatorio");
        if (plazasLibres < 0) throw new IllegalArgumentException("Plazas negativas");
        String sql = "INSERT INTO taller(nombre, plazas_libres) VALUES (?, ?)";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, nombre.trim());
            st.setInt(2, plazasLibres);
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            throw new SQLException("No se ha generado el ID");
        }
    }

    public List<Taller> listarTalleres() throws SQLException {
        String sql = "SELECT id, nombre, plazas_libres FROM taller ORDER BY id";
        List<Taller> resultado = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new Taller(rs.getInt("id"), rs.getString("nombre"), rs.getInt("plazas_libres")));
                }
            }
        }
        return resultado;
    }

    public Optional<Taller> buscarTaller(int id) throws SQLException {
        String sql = "SELECT id, nombre, plazas_libres FROM taller WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return Optional.of(new Taller(rs.getInt("id"), rs.getString("nombre"), rs.getInt("plazas_libres")));
                return Optional.empty();
            }
        }
    }

    public boolean cambiarNombre(int id, String nombre) throws SQLException {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Nombre obligatorio");
        String sql = "UPDATE taller SET nombre = ? WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, nombre.trim());
            st.setInt(2, id);
            return st.executeUpdate() == 1;
        }
    }

    public boolean borrarTaller(int id) throws SQLException {
        String sql = "DELETE FROM taller WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate() == 1;
        }
    }

    public boolean trasladarReserva(int reservaId, int tallerDestinoId) throws SQLException {
        try (Connection con = abrir()) {
            con.setAutoCommit(false);
            try {
                int origen;
                try (PreparedStatement st = con.prepareStatement("SELECT taller_id FROM reserva WHERE id = ?")) {
                    st.setInt(1, reservaId);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next() || rs.getInt("taller_id") == tallerDestinoId) {
                            con.commit();
                            return false;
                        }
                        origen = rs.getInt("taller_id");
                    }
                }
                try (PreparedStatement st = con.prepareStatement("UPDATE taller SET plazas_libres = plazas_libres - 1 WHERE id = ? AND plazas_libres >= 1")) {
                    st.setInt(1, tallerDestinoId);
                    if (st.executeUpdate() != 1) throw new SQLException("Destino sin plazas o inexistente");
                }
                try (PreparedStatement st = con.prepareStatement("UPDATE taller SET plazas_libres = plazas_libres + 1 WHERE id = ?")) {
                    st.setInt(1, origen);
                    if (st.executeUpdate() != 1) throw new SQLException("No existe el taller de origen");
                }
                try (PreparedStatement st = con.prepareStatement("UPDATE reserva SET taller_id = ? WHERE id = ?")) {
                    st.setInt(1, tallerDestinoId);
                    st.setInt(2, reservaId);
                    if (st.executeUpdate() != 1) throw new SQLException("No se cambió la reserva");
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public Optional<Reserva> buscarReserva(int id) throws SQLException {
        String sql = "SELECT id, taller_id, participante_id FROM reserva WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return Optional.of(new Reserva(rs.getInt("id"), rs.getInt("taller_id"), rs.getInt("participante_id")));
                return Optional.empty();
            }
        }
    }

    public int contarReservasTaller(int tallerId) throws SQLException {
        try (Connection con = abrir(); CallableStatement st = con.prepareCall("{call contar_reservas_taller(?, ?)}")) {
            st.setInt(1, tallerId);
            st.registerOutParameter(2, Types.INTEGER);
            st.execute();
            return st.getInt(2);
        }
    }
}
