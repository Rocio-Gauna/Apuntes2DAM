package es.curso.ad.navidad01b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class ProductoDao {
    private Connection abrir() throws SQLException {
        return Conexion.abrir();
    }

    public int crearProducto(String nombre, BigDecimal precio, int stock, int categoriaId) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<Producto> listarProductos() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Optional<Producto> buscarProducto(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean cambiarPrecio(int id, BigDecimal precio) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean borrarProducto(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int registrarPedido(int clienteId, int productoId, int cantidad) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Optional<Pedido> buscarPedido(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int contarPedidosCliente(int clienteId) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
