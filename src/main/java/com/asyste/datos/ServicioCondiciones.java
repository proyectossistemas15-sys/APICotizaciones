package com.asyste.datos;

import com.asyste.entidad.CondicionServicio;
import com.util.CAD;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ServicioCondiciones {

    //  Obtener condiciones por plantilla
    public List<CondicionServicio> obtenerPorPlantilla(int plantillaID) {
    List<CondicionServicio> lista = new ArrayList<>();
    String sql = "SELECT CondicionID, PlantillaID, Numero, Nombre, Descripcion, Mostrar " +
                 "FROM Condiciones WHERE PlantillaID = ? AND Activo = 1 ORDER BY Numero";

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, plantillaID);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            CondicionServicio condicion = new CondicionServicio(
                rs.getInt("CondicionID"),
                rs.getInt("PlantillaID"),
                rs.getInt("Numero"),
                rs.getString("Descripcion"),
                rs.getBoolean("Mostrar"),
                rs.getString("Nombre")
            );

            lista.add(condicion);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return lista;
}


    // Crear nueva condición
public boolean agregar(CondicionServicio condicion) {
    // Obtener el siguiente número
    String sqlNum = "SELECT ISNULL(MAX(Numero), 0) + 1 FROM Condiciones WHERE PlantillaID = ?";
    try (Connection conn = CAD.getConnection();
         PreparedStatement psNum = conn.prepareStatement(sqlNum)) {
        psNum.setInt(1, condicion.getPlantillaID());
        ResultSet rs = psNum.executeQuery();
        if (rs.next()) {
            condicion.setNumero(rs.getInt(1)); // asigna el siguiente número
        }
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }

    // Asignar nombre por defecto si está vacío
    if (condicion.getNombre() == null || condicion.getNombre().isEmpty()) {
        switch (condicion.getPlantillaID()) {
            case 1: condicion.setNombre("Condición Ventas"); break;
            case 2: condicion.setNombre("Condición Repuestos"); break;
            case 3: condicion.setNombre("Condición Proyecto"); break;
            case 4: condicion.setNombre("Condición Diagnóstico"); break;
            case 6: condicion.setNombre("Condición Visita Técnico"); break;
            default: condicion.setNombre("Condición"); break;
        }
    }

    // Insertar en la base de datos
    String sql = "INSERT INTO Condiciones (PlantillaID, Numero, Nombre, Descripcion, Mostrar, Activo) " +
                 "VALUES (?, ?, ?, ?, ?, 1)";
    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, condicion.getPlantillaID());
        ps.setInt(2, condicion.getNumero());
        ps.setString(3, condicion.getNombre());
        ps.setString(4, condicion.getDescripcion());
        ps.setBoolean(5, condicion.isMostrar());

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

    // Actualizar condición
public boolean actualizar(CondicionServicio condicion) {
    // Asignar nombre por defecto si está vacío
    if (condicion.getNombre() == null || condicion.getNombre().isEmpty()) {
        switch (condicion.getPlantillaID()) {
            case 1: condicion.setNombre("Condición Ventas"); break;
            case 2: condicion.setNombre("Condición Repuestos"); break;
            case 3: condicion.setNombre("Condición Proyecto"); break;
            case 4: condicion.setNombre("Condición Diagnóstico"); break;
            case 6: condicion.setNombre("Condición Visita Técnico"); break;
            default: condicion.setNombre("Condición"); break;
        }
    }

    String sql = "UPDATE Condiciones SET Numero = ?, Nombre = ?, Descripcion = ?, Mostrar = ? " +
                 "WHERE CondicionID = ?";
    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, condicion.getNumero());
        ps.setString(2, condicion.getNombre());
        ps.setString(3, condicion.getDescripcion());
        ps.setBoolean(4, condicion.isMostrar());
        ps.setInt(5, condicion.getCondicionID());

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

    // Eliminar condición (hard delete)
public boolean eliminar(int condicionID) {
    String sql = "DELETE FROM Condiciones WHERE CondicionID = ?";
    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, condicionID);
        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

}
