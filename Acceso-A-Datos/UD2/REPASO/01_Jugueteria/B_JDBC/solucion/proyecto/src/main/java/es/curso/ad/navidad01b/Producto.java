package es.curso.ad.navidad01b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public record Producto(int id, String nombre, BigDecimal precio, int stock) {}
