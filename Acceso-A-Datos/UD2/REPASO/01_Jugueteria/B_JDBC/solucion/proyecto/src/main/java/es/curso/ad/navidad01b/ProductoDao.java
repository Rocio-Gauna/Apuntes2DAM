package es.curso.ad.navidad01b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class ProductoDao {
    private Connection abrir() throws SQLException {
        return Conexion.abrir();
    }

    public int crearProducto(String nombre, BigDecimal precio, int stock, int categoriaId) throws SQLException {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Nombre obligatorio");
        if (precio == null || precio.signum() <= 0 || precio.scale() > 2) throw new IllegalArgumentException("Precio inválido");
        if (stock < 0) throw new IllegalArgumentException("Stock negativo");
        String sql = "INSERT INTO producto(nombre, precio, stock, categoria_id) VALUES (?, ?, ?, ?)";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, nombre.trim());
            st.setBigDecimal(2, precio);
            st.setInt(3, stock);
            st.setInt(4, categoriaId);
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            throw new SQLException("No se ha generado el ID");
        }
    }

    public List<Producto> listarProductos() throws SQLException {
        String sql = "SELECT id, nombre, precio, stock FROM producto ORDER BY id";
        List<Producto> resultado = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getBigDecimal("precio"), rs.getInt("stock")));
                }
            }
        }
        return resultado;
    }

    public Optional<Producto> buscarProducto(int id) throws SQLException {
        String sql = "SELECT id, nombre, precio, stock FROM producto WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return Optional.of(new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getBigDecimal("precio"), rs.getInt("stock")));
                return Optional.empty();
            }
        }
    }

    public boolean cambiarPrecio(int id, BigDecimal precio) throws SQLException {
        if (precio == null || precio.signum() <= 0 || precio.scale() > 2) throw new IllegalArgumentException("Precio inválido");
        String sql = "UPDATE producto SET precio = ? WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setBigDecimal(1, precio);
            st.setInt(2, id);
            return st.executeUpdate() == 1;
        }
    }

    public boolean borrarProducto(int id) throws SQLException {
        String sql = "DELETE FROM producto WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate() == 1;
        }
    }

    public int registrarPedido(int clienteId, int productoId, int cantidad) throws SQLException {
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad inválida");
        try (Connection con = abrir()) {
            con.setAutoCommit(false);
            try {
                BigDecimal precio;
                try (PreparedStatement st = con.prepareStatement("SELECT precio FROM producto WHERE id = ?")) {
                    st.setInt(1, productoId);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next()) throw new SQLException("El producto no existe");
                        precio = rs.getBigDecimal("precio");
                    }
                }
                BigDecimal importe = precio.multiply(BigDecimal.valueOf(cantidad));
                try (PreparedStatement st = con.prepareStatement("UPDATE producto SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
                    st.setInt(1, cantidad);
                    st.setInt(2, productoId);
                    st.setInt(3, cantidad);
                    if (st.executeUpdate() != 1) throw new SQLException("Stock insuficiente");
                }
                int id;
                try (PreparedStatement st = con.prepareStatement("INSERT INTO pedido(cliente_id, producto_id, cantidad, importe) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    st.setInt(1, clienteId);
                    st.setInt(2, productoId);
                    st.setInt(3, cantidad);
                    st.setBigDecimal(4, importe);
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

    public Optional<Pedido> buscarPedido(int id) throws SQLException {
        String sql = "SELECT id, cliente_id, producto_id, cantidad, importe FROM pedido WHERE id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return Optional.of(new Pedido(rs.getInt("id"), rs.getInt("cliente_id"), rs.getInt("producto_id"), rs.getInt("cantidad"), rs.getBigDecimal("importe")));
                return Optional.empty();
            }
        }
    }

    public int contarPedidosCliente(int clienteId) throws SQLException {
        try (Connection con = abrir(); CallableStatement st = con.prepareCall("{call contar_pedidos_cliente(?, ?)}")) {
            st.setInt(1, clienteId);
            st.registerOutParameter(2, Types.INTEGER);
            st.execute();
            return st.getInt(2);
        }
    }
}
