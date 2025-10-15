package com.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class CAD {
   private static final String URL = "jdbc:sqlserver://DESKTOP-REGL8D7\\SQLEXPRESS:1433;databaseName=CotizacionesAsyste;encrypt=false;";
    private static final String USER = "sa";
    private static final String PASSWORD = "@dmin2025"; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
/*SistemaCotizaciones */
