package es.curso.ad.componente;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

//Interfaz es el contrado: dice que operaciones existen, pero no Como se hacen (no tiene el codigo dentro)
public interface RepositorioJuguetes {
    List<Juguete> juguetesDisponibles(int stockMinimo, BigDecimal precioMaximo) throws SQLException;
    List<ResumenCategoria> resumenCategorias() throws SQLException;
}
