package es.curso.ad.componente;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
        // Texto SQL con dos huecos (?); el primero para el stock minimo y el segundo >= y <= incluye el valor limite; ORDER BY ordena por precio y si empatan
        String sql = " SELECT id, nombre, precio, stock, categoria_id FROM producto "
                + "WHERE stock >= ? AND precio = ? "
                +"ORDER BY precio ASC, nombre ASC";

        //Lista vacia donde iremos guardando cada juguete que leamos
        List<Juguete> juguetes = new ArrayList<>();
        
        //Abrimos la conexion y preparamos la sentencia; las dos se cierran solas.
        try(Connection conexion = abrir();
            PreparedStatement sentencia = conexion.prepareStatement(sql)){
                
                //Rellena el hueco 1 (primer ?) con el stock minimo
                sentencia.setInt(1,stockMinimo);

                //Rellena el hueco 2 (segundo ?) con el precio maximo
                sentencia.setBigDecimal(2, precioMaximo);

                // el resultado va en el try 
                try(ResultSet filas = sentencia.executeQuery()){

                    //next() avanza a la siguiente fila; el bucle acaba cuando ya no quedan filas
                    while(filas.next()){
                        // Crea un juguete con los 5 datos de la fila actual y lo añadimo a la lista
                        juguetes.add(new Juguete(
                                filas.getInt("id"),
                                filas.getString("nombre"),
                                filas.getBigDecimal("precio"),
                                filas.getInt("stock"),
                                filas.getInt("categoria_id")));
                    }
                }
            }
            //devolvemos la lista de juguetes
            return juguetes;
    }

    @Override //viene de la interfaz RepositorioJuguetes

    public List<ResumenCategoria> resumenCategorias() throws SQLException {
        //throw new UnsupportedOperationException("Pendiente de implementar");

        // Texto SQL sin huecos (?) porque este método no recibe argumentos
        // c y p son alias: c = categoria, p = producto (así no hay que repetir los nombres largos)
        // LEFT JOIN conserva todas las categorías aunque no tengan ningún producto
        // COUNT(p.id) cuenta solo productos reales (en las categorías vacías p.id es NULL y da 0)
        // GROUP BY agrupa las filas por categoría para contar una vez por cada una
        // ORDER BY ordena alfabéticamente por el nombre de la categoría

        String sql = "SELECT c.id, c.nombre, COUNT(p.id) AS total "
                + "FROM categoria c "
                + "LEFT JOIN producto p ON p.categoria_id = c.id "
                + "GROUP BY c.id, c.nombre "
                + "ORDER BY c.nombre";

        //Lista vacia donde iremos guardando el resumen de cada categoria
        List <ResumenCategoria> resumen = new ArrayList<>();

        //Abrinmos la conexion, con  la sentencia y ejecutamos el SELECT; los 3 se cierran solos
        try (Connection conexion = abrir();
            PreparedStatement sentencia = conexion.prepareStatement(sql);
             // executeQuery ejecuta el SELECT; "filas" es la tabla de resultados
            ResultSet filas = sentencia.executeQuery()) {
            // next() avanza a la siguiente fila; el bucle acaba cuando ya no quedan filas
            while (filas.next()) {
                // Creamos un ResumenCategoria con los 3 datos de la fila actual y lo añadimos a la lista
                resumen.add(new ResumenCategoria(
                        filas.getInt("id"),          // columna id de la categoría como entero
                        filas.getString("nombre"),   // columna nombre de la categoría como texto
                        filas.getLong("total")));    // alias total (el COUNT) como long
            }
        }
        // Devolvemos la lista con una fila por categoría
        return resumen;
    }
}
