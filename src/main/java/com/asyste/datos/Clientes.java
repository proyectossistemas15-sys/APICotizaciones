package com.asyste.datos;

import com.asyste.entidad.Cliente;
import com.util.CAD;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class Clientes {

    public List<Cliente> listarTodos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT NIT, NombreCliente, Empresa, Direccion FROM Cliente";

        try (Connection conn = CAD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cliente c = new Cliente();
                c.setNit(rs.getString("NIT"));
                c.setNombreCliente(rs.getString("NombreCliente"));
                c.setEmpresa(rs.getString("Empresa"));
                c.setDireccion(rs.getString("Direccion"));
                clientes.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clientes;
    }

   public Cliente obtenerPorNit(String nit) {
    Cliente c = null;
    String sql = "SELECT ClienteID, NIT, NombreCliente, Empresa, Direccion FROM Cliente WHERE NIT = ?";

    try (Connection conn = CAD.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, nit);

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                c = new Cliente();
                c.setClienteID(rs.getInt("ClienteID"));   // importante
                c.setNit(rs.getString("NIT"));
                c.setNombreCliente(rs.getString("NombreCliente"));
                c.setEmpresa(rs.getString("Empresa"));
                c.setDireccion(rs.getString("Direccion"));
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return c;
}


    public boolean agregar(Cliente cliente) {
        String sql = "INSERT INTO Cliente (NIT, NombreCliente, Empresa, Direccion) VALUES (?, ?, ?, ?)";

        try (Connection conn = CAD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNit());
            stmt.setString(2, cliente.getNombreCliente());
            stmt.setString(3, cliente.getEmpresa());
            stmt.setString(4, cliente.getDireccion());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE Cliente SET NombreCliente = ?, Empresa = ?, Direccion = ? WHERE NIT = ?";

        try (Connection conn = CAD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNombreCliente());
            stmt.setString(2, cliente.getEmpresa());
            stmt.setString(3, cliente.getDireccion());
            stmt.setString(4, cliente.getNit());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(String nit) {
        String sql = "DELETE FROM Cliente WHERE NIT = ?";

        try (Connection conn = CAD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nit);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
