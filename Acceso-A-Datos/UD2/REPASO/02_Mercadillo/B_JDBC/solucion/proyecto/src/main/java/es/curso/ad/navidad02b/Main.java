package es.curso.ad.navidad02b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;


public class Main {
    public static void main(String[] args) throws SQLException {
        TallerDao dao = new TallerDao();
        int temporal = dao.crearTaller("Taller de prueba", 5);
        System.out.println("Creado: " + dao.buscarTaller(temporal));
        if (!dao.cambiarNombre(temporal, "Taller renombrado") || !dao.buscarTaller(temporal).orElseThrow().nombre().equals("Taller renombrado")) throw new AssertionError("Nombre incorrecto");
        if (!dao.borrarTaller(temporal) || dao.buscarTaller(temporal).isPresent()) throw new AssertionError("No se borró");
        System.out.println("Talleres: " + dao.listarTalleres());
        int cuenta1 = dao.contarReservasTaller(1);
        int cuenta2 = dao.contarReservasTaller(2);
        System.out.println("Reservas antes: " + cuenta1 + ", " + cuenta2);
        if (!dao.trasladarReserva(3, 2)) throw new AssertionError("Traslado fallido");
        int origen = dao.buscarTaller(1).orElseThrow().plazasLibres();
        int destino = dao.buscarTaller(2).orElseThrow().plazasLibres();
        if (origen != 4 || destino != 3 || dao.buscarReserva(3).orElseThrow().tallerId() != 2) throw new AssertionError("Traslado incorrecto");
        try {
            dao.trasladarReserva(1, 2);
            throw new AssertionError("Se esperaba SQLException");
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        if (!(dao.buscarTaller(1).orElseThrow().plazasLibres() == origen && dao.buscarTaller(2).orElseThrow().plazasLibres() == destino && dao.buscarReserva(1).orElseThrow().tallerId() == 1)) throw new AssertionError("Rollback incorrecto");
        try {
            dao.trasladarReserva(1, 3);
            throw new AssertionError("Se esperaba SQLException");
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        if (!(!dao.trasladarReserva(-1, 2) && !dao.trasladarReserva(1, 1))) throw new AssertionError("Reserva inexistente o mismo destino");
        if (!(dao.contarReservasTaller(1) == cuenta1 - 1 && dao.contarReservasTaller(2) == cuenta2 + 1)) throw new AssertionError("Recuento incorrecto");
        System.out.println("Reservas después: " + dao.contarReservasTaller(1) + ", " + dao.contarReservasTaller(2));
        System.out.println("Talleres finales: " + dao.listarTalleres());
    }
}
