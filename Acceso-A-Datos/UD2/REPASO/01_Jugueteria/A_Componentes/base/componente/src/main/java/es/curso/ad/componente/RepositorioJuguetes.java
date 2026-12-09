package es.curso.ad.componente;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

//Interfaz es el contrado: dice que operaciones existen, pero no Como se hacen (no tiene el codigo dentro)
public interface RepositorioJuguetes {
    //Devuelve los juguetes con stock >= minimoUnidades y precio <= precioMaximo (ambos incluidos)
    //Si no hay ninguno devuelve una lista vacia.
    List<Juguete> juguetesDisponibles(int stockMinimo, BigDecimal precioMaximo) throws SQLException;
    //Devuelve todas las categorias con su numero de juguetes(0 si no tienen) , ordenada por nombre
    List<ResumenCategoria> resumenCategorias() throws SQLException;
}
