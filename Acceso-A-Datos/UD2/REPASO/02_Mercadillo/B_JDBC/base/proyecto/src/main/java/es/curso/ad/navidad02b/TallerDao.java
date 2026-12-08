package es.curso.ad.navidad02b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class TallerDao {
    private Connection abrir() throws SQLException {
        return Conexion.abrir();
    }

    public int crearTaller(String nombre, int plazasLibres) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<Taller> listarTalleres() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Optional<Taller> buscarTaller(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean cambiarNombre(int id, String nombre) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean borrarTaller(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean trasladarReserva(int reservaId, int tallerDestinoId) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Optional<Reserva> buscarReserva(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int contarReservasTaller(int tallerId) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
