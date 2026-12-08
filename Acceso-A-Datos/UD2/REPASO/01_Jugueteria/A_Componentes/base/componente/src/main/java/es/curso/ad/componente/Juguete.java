package es.curso.ad.componente;

import java.math.BigDecimal;
//Logca del paquete  viven los records y la interfaz del componente
//la clase Record solo guarda datos; Java crea solo el constructor y los metodos para leer cada campo
// Se lee asi; Juguete .id(), juguete.nombre(), juguete.precio(), juguete.stock()
public record Juguete(int id, String nombre, BigDecimal precio, int stock, int categoriaId) {}
