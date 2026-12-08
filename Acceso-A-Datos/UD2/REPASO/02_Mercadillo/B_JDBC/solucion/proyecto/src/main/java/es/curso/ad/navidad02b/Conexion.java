package es.curso.ad.navidad02b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class Conexion {
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3307/navidad_modelo_02", "ad_user", "ad_pass");
    }
}
