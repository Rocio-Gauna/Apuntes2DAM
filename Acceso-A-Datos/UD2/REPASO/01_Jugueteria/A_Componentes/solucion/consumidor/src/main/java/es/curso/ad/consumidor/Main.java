package es.curso.ad.consumidor;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

import es.curso.ad.componente.*;
public class Main {
    public static void main(String[] args) throws SQLException {
        RepositorioJuguetes repo = new RepositorioMysql("jdbc:mysql://localhost:3307/navidad_modelo_01", "ad_user", "ad_pass");
        List<Juguete> juguetes = repo.juguetesDisponibles(5, new BigDecimal("25"));
        System.out.println("Juguetes disponibles: " + juguetes);
        if (!juguetes.stream().map(Juguete::id).toList().equals(List.of(18, 12, 24, 23, 10, 14, 20, 8, 3, 19, 5, 17, 11, 1))) throw new AssertionError("Filtro incorrecto");
        System.out.println("Stock mínimo 100: " + repo.juguetesDisponibles(100, new BigDecimal("25")));
        if (!repo.juguetesDisponibles(100, new BigDecimal("25")).isEmpty()) throw new AssertionError("Lista no vacía");
        List<ResumenCategoria> resumen = repo.resumenCategorias();
        System.out.println("Resumen: " + resumen);
        if (resumen.size() != 7 || resumen.stream().mapToLong(ResumenCategoria::totalJuguetes).sum() != 24 || resumen.stream().noneMatch(r -> r.id() == 3 && r.totalJuguetes() == 0)) throw new AssertionError("Resumen incorrecto");
        try {
            repo.juguetesDisponibles(5, new BigDecimal("-1"));
            throw new AssertionError("Se esperaba IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
    }
}
