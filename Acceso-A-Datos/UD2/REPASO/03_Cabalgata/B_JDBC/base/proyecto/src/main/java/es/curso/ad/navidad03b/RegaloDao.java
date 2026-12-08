package es.curso.ad.navidad03b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RegaloDao {
    private Connection abrir() throws SQLException {
        return Conexion.abrir();
    }

    public int crearRegalo(String nombre, BigDecimal peso) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<Regalo> listarRegalos() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Optional<Regalo> buscarRegalo(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean cambiarPeso(int id, BigDecimal peso) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean borrarRegalo(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int trasladarRegalos(int regaloId, int origenId, int destinoId, int unidades) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Optional<Integer> consultarExistencia(int regaloId, int almacenId) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int contarTraslados() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int totalUnidadesAlmacen(int almacenId) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
