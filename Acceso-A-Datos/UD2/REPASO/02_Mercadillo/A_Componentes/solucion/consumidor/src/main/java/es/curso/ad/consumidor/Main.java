package es.curso.ad.consumidor;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

import es.curso.ad.componente.*;
public class Main {
    public static void main(String[] args) throws SQLException {
        RepositorioMercadillo repo = new RepositorioMysql("jdbc:mysql://localhost:3307/navidad_modelo_02", "ad_user", "ad_pass");
        List<Oferta> ofertas = repo.ofertasPorZona("Centro", new BigDecimal("10"));
        System.out.println("Ofertas iniciales: " + ofertas);
        if (!ofertas.stream().map(Oferta::id).toList().equals(List.of(12, 13, 2, 6, 7, 1, 21))) throw new AssertionError("Filtro incorrecto");
        boolean retirada = repo.retirarArticulo(1);
        System.out.println("Retirada: " + retirada);
        if (!retirada) throw new AssertionError("No se retiró el artículo");
        ofertas = repo.ofertasPorZona("Centro", new BigDecimal("10"));
        System.out.println("Ofertas restantes: " + ofertas);
        if (!ofertas.stream().map(Oferta::id).toList().equals(List.of(12, 13, 2, 6, 7, 21))) throw new AssertionError("Retirada incorrecta");
        if (repo.retirarArticulo(1) || repo.retirarArticulo(-1)) throw new AssertionError("Retirada repetida o inexistente");
        if (!repo.ofertasPorZona("Inexistente", new BigDecimal("10")).isEmpty()) throw new AssertionError("Zona inexistente");
        System.out.println("Comprobaciones correctas");
    }
}
