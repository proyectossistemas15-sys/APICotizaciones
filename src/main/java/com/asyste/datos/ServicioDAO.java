package com.asyste.datos;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;

import com.asyste.entidad.Servicio;
import com.util.CAD;
import java.sql.*;
import java.util.List;

public class ServicioDAO {
    public List<Servicio> listar() throws SQLException {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT ServicioID, NombreServicio, Descripcion FROM Servicios";

        try (Connection con = CAD.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Servicio s = new Servicio();
                s.setServicioID(rs.getInt("ServicioID"));
                s.setNombreServicio(rs.getString("NombreServicio"));
                s.setDescripcion(rs.getString("Descripcion"));
                lista.add(s);
            }
        }
        return lista;
    }

    public Servicio obtener(int id) throws SQLException {
        String sql = "SELECT ServicioID, NombreServicio, Descripcion FROM Servicios WHERE ServicioID = ?";
        try (Connection con = CAD.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Servicio s = new Servicio();
                s.setServicioID(rs.getInt("ServicioID"));
                s.setNombreServicio(rs.getString("NombreServicio"));
                s.setDescripcion(rs.getString("Descripcion"));
                return s;
            }
        }
        return null;
    }

    public void crear(Servicio servicio) throws SQLException {
        String sql = "INSERT INTO Servicios (NombreServicio, Descripcion, ) VALUES (?, ?, ?)";
        try (Connection con = CAD.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, servicio.getNombreServicio());
            stmt.setString(2, servicio.getDescripcion());
            stmt.executeUpdate();
        }
    }

    public void actualizar(Servicio servicio) throws SQLException {
        String sql = "UPDATE Servicios SET NombreServicio=?, Descripcion=?, Costo=? WHERE ServicioID=?";
        try (Connection con = CAD.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, servicio.getNombreServicio());
            stmt.setString(2, servicio.getDescripcion());
            stmt.setInt(4, servicio.getServicioID());
            stmt.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Servicios WHERE ServicioID=?";
        try (Connection con = CAD.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
