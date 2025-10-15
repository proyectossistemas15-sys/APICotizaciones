package com.asyste.datos;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;

import com.asyste.entidad.CondicionServicio;
import com.util.CAD;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CondicionServicioDAO {

    // Condiciones vinculadas a una cotización
    public List<CondicionServicio> obtenerPorCotizacion(String cotizacionNo) {
    List<CondicionServicio> condiciones = new ArrayList<>();

    String sql = "SELECT cc.CotizacionNo, c.CondicionID, c.Nombre, c.Descripcion " +
                 "FROM CotizacionCondiciones cc " +
                 "INNER JOIN Condiciones c ON cc.CondicionID = c.CondicionID " +
                 "WHERE cc.CotizacionNo = ?";

    try (Connection con = CAD.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, cotizacionNo);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CondicionServicio condicion = new CondicionServicio();
                condicion.setCondicionID(rs.getInt("CondicionID"));
                condicion.setNombre(rs.getString("Nombre"));
                condicion.setDescripcion(rs.getString("Descripcion"));
                // puedes mapear el número si lo manejas en CotizacionCondiciones
                condiciones.add(condicion);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return condiciones;
}

    // Condiciones de una plantilla
    public List<CondicionServicio> obtenerPorPlantilla(int plantillaID) {
        List<CondicionServicio> lista = new ArrayList<>();
        String sql = "SELECT CondicionID, PlantillaID, Numero, Nombre, Descripcion " +
                     "FROM CondicionesServicio " +
                     "WHERE PlantillaID = ? " +
                     "ORDER BY Numero";

        try (Connection conn = CAD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, plantillaID);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CondicionServicio c = new CondicionServicio();
                    c.setCondicionID(rs.getInt("CondicionID"));
                    c.setPlantillaID(rs.getInt("PlantillaID"));
                    c.setNumero(rs.getInt("Numero"));
                    c.setNombre(rs.getString("Nombre"));   
                    c.setDescripcion(rs.getString("Descripcion"));
                    lista.add(c);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Guardar condición en CotizacionCondiciones
    public void guardarCondicion(String cotizacionNo, CondicionServicio c) throws SQLException {
        String sql = "INSERT INTO CotizacionCondiciones (CotizacionNo, CondicionID, Numero, Nombre, Descripcion) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = CAD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cotizacionNo);
            stmt.setInt(2, c.getCondicionID());
            stmt.setInt(3, c.getNumero());
            stmt.setString(4, c.getNombre());        
            stmt.setString(5, c.getDescripcion());

            stmt.executeUpdate();
        }
    }
    
}
