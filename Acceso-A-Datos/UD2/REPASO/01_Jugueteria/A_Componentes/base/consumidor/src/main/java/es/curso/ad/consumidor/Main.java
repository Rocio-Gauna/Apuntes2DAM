package es.curso.ad.consumidor;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import es.curso.ad.componente.Juguete;
import es.curso.ad.componente.RepositorioJuguetes;
import es.curso.ad.componente.RepositorioMysql;
import es.curso.ad.componente.ResumenCategoria;

public class Main {

    public static void main(String[] args) throws SQLException {
                // Dirección de la base de datos: protocolo, ordenador, puerto 3307, base de datos y zona horaria
        String url = "jdbc:mysql://localhost:3307/navidad_modelo_01?connectionTimeZone=UTC";
        // Usuario de MySQL que tiene permiso sobre navidad_modelo_01 (lo dio el GRANT del script)
        String usuario = "ad_user";
        // Contraseña de ese usuario
        String clave = "ad_pass";

        // Variable de tipo interfaz: el consumidor solo conoce el contrato, no el SQL
        // new RepositorioMysql(...) crea el objeto real, que guarda url, usuario y clave
        RepositorioJuguetes repositorio = new RepositorioMysql(url, usuario, clave);

        // try para capturar los errores de base de datos de todas las pruebas
        try {
            // PRUEBA 1: stock mínimo 5 y precio máximo 25; el enunciado dice que deben salir 14
            System.out.println("=== Prueba 1: stock >= 5 y precio <= 25 ===");
            // Llamada al componente; devuelve la lista de juguetes ya ordenada por precio y nombre
            List<Juguete> disponibles = repositorio.juguetesDisponibles(5, new BigDecimal("25"));
            // size() devuelve cuántos elementos tiene la lista
            System.out.println("Cantidad (debe ser 14): " + disponibles.size());
            // Bucle clásico: recorre la lista y guarda cada elemento en la variable juguete
            for (Juguete juguete : disponibles) {
                // Los records se leen con métodos que se llaman igual que el campo
                System.out.println(juguete.nombre() + " | precio " + juguete.precio()
                        + " | stock " + juguete.stock());
            }

            // PRUEBA 2: stock mínimo 100; no hay ninguno, debe devolver lista vacía
            System.out.println("=== Prueba 2: stock >= 100 ===");
            // Llamada al componente con un stock que ningún juguete alcanza
            List<Juguete> sinResultados = repositorio.juguetesDisponibles(100, new BigDecimal("25"));
            // isEmpty() devuelve true si la lista no tiene elementos
            System.out.println("Lista vacía (debe ser true): " + sinResultados.isEmpty());

            // PRUEBA 3: resumen por categoría; Construcción y Peluches 5, Puzzles 0
            System.out.println("=== Prueba 3: resumen de categorías ===");
            // Llamada al componente; devuelve una fila por categoría
            List<ResumenCategoria> resumen = repositorio.resumenCategorias();
            // Bucle clásico: recorre el resumen y guarda cada fila en la variable categoria
            for (ResumenCategoria categoria : resumen) {
                // Imprime el nombre de la categoría y su número de juguetes
                System.out.println(categoria.nombre() + ": " + categoria.totalJuguetes());
            }
        } catch (SQLException e) {
            // Si MySQL falla (servidor apagado, clave mala...) mostramos el motivo
            System.err.println("Error de base de datos: " + e.getMessage());
        }

        // PRUEBA 4: precio máximo negativo; debe lanzar IllegalArgumentException
        System.out.println("=== Prueba 4: precio máximo negativo ===");
        // try aparte porque este error no es de base de datos, es de argumento incorrecto
        try {
            // Llamada con un precio negativo: el componente lo rechaza antes de abrir la conexión
            repositorio.juguetesDisponibles(5, new BigDecimal("-1"));
            // Si llega aquí, el componente no validó bien
            System.out.println("ERROR: debería haber lanzado una excepción");
        } catch (IllegalArgumentException e) {
            // Este es el resultado esperado: mostramos el mensaje de validación
            System.out.println("Correcto, rechazado: " + e.getMessage());
        } catch (SQLException e) {
            // Obligatorio por el throws del método; aquí no debería ocurrir
            System.err.println("Error de base de datos: " + e.getMessage());
        }
    }
}
