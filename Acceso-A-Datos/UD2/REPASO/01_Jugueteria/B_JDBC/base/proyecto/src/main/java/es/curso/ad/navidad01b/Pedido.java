package es.curso.ad.navidad01b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public record Pedido(int id, int clienteId, int productoId, int cantidad, BigDecimal importe) {}
