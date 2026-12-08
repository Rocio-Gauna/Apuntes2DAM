package es.curso.ad.navidad01b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;


public class Main {
    public static void main(String[] args) throws SQLException {
        ProductoDao dao = new ProductoDao();
        int temporal = dao.crearProducto("Producto de prueba", new BigDecimal("9.99"), 4, 1);
        System.out.println("Creado: " + dao.buscarProducto(temporal));
        if (!dao.cambiarPrecio(temporal, new BigDecimal("8.50"))) throw new AssertionError("No se modificó");
        if (dao.buscarProducto(temporal).orElseThrow().precio().compareTo(new BigDecimal("8.50")) != 0) throw new AssertionError("Precio incorrecto");
        if (!dao.borrarProducto(temporal) || dao.buscarProducto(temporal).isPresent()) throw new AssertionError("No se borró");
        System.out.println("Productos: " + dao.listarProductos());
        int previos = dao.contarPedidosCliente(1);
        int stock = dao.buscarProducto(1).orElseThrow().stock();
        int pedido = dao.registrarPedido(1, 1, 2);
        System.out.println("Pedido: " + dao.buscarPedido(pedido));
        if (dao.buscarPedido(pedido).orElseThrow().importe().compareTo(new BigDecimal("50")) != 0 || dao.buscarProducto(1).orElseThrow().stock() != stock - 2) throw new AssertionError("Pedido incorrecto");
        int antes = dao.buscarProducto(1).orElseThrow().stock();
        try {
            dao.registrarPedido(-1, 1, 1);
            throw new AssertionError("Se esperaba SQLException");
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        if (!(dao.buscarProducto(1).orElseThrow().stock() == antes)) throw new AssertionError("Rollback incorrecto");
        try {
            dao.registrarPedido(1, 1, antes + 1);
            throw new AssertionError("Se esperaba SQLException");
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        try {
            dao.registrarPedido(1, -1, 1);
            throw new AssertionError("Se esperaba SQLException");
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        if (!(dao.contarPedidosCliente(1) == previos + 1 && dao.contarPedidosCliente(-1) == 0)) throw new AssertionError("Recuento incorrecto");
        System.out.println("Stock final: " + dao.buscarProducto(1).orElseThrow().stock() + "; pedidos cliente 1: " + dao.contarPedidosCliente(1));
    }
}
