package es.curso.ad.consumidor;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

import es.curso.ad.componente.*;
public class Main {
    public static void main(String[] args) throws SQLException {
        RepositorioCabalgata repo = new RepositorioMysql("jdbc:mysql://localhost:3307/navidad_modelo_03", "ad_user", "ad_pass");
        List<VoluntarioTurno> manana = repo.voluntariosPorTurno("MANANA");
        List<VoluntarioTurno> tarde = repo.voluntariosPorTurno("TARDE");
        List<Carroza> libres = repo.carrozasSinVoluntarios();
        System.out.println("Mañana: " + manana);
        System.out.println("Tarde: " + tarde);
        System.out.println("Sin voluntarios: " + libres);
        if (manana.size() != 12 || tarde.size() != 12 || !libres.stream().map(Carroza::id).toList().equals(List.of(3, 8))) throw new AssertionError("Resultados incorrectos");
        try {
            repo.voluntariosPorTurno("NOCHE");
            throw new AssertionError("Se esperaba IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
    }
}
