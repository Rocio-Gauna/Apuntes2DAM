package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

import com.sun.jdi.connect.IllegalConnectorArgumentsException;

public class RepositorioMysql implements RepositorioJuguetes {
    private final String url;
    private final String usuario;
    private final String clave;

    public RepositorioMysql(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    private Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    public List<Juguete> juguetesDisponibles(int stockMinimo, BigDecimal precioMaximo) throws SQLException {
        //throw new UnsupportedOperationException("Pendiente de implementar");

        // si el stock es menor que 1, el argumento no vale: el enunciado exige al menos 1
        if(stockMinimo <1){
            throw new IllegalArgumentException("El stock minimo debe ser al menos 1");
        }

        //Primero miramos si el precio es null (Se comprueba antes que lo demas para evitar NullPointerException)
        if(precioMaximo == null){
            throw new IllegalArgumentException("El precio maximo no puede ser nulo");
        }

        //compareTo devuelve 0 o negativo si precioMaximo es menor o igual que cero (no es positivo)
        if(precioMaximo.compareTo(BigDecimal.ZERO)<=0){
            //lanzamos el error
            throw new IllegalArgumentException("El precio maximo debe ser positivo");
        }
        // continuar aca...
    }

    public List<ResumenCategoria> resumenCategorias() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
