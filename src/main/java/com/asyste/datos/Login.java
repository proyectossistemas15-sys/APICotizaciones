package com.asyste.datos;

import com.asyste.entidad.Respuesta;
import com.asyste.entidad.Usuario;
import com.util.CAD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;

public class Login {

    public List<Respuesta> obtenerRoles() {
        List<Respuesta> lista = new ArrayList<>();
        String sql = "SELECT CAST(RolID AS VARCHAR) AS codigo, NombreRol AS descripcion FROM Roles";

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Respuesta(
                        rs.getString("codigo"),
                        rs.getString("descripcion")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Respuesta> obtenerUsuariosConRol() {
        List<Respuesta> lista = new ArrayList<>();
        String sql = """
            SELECT L.Usuario AS codigo, 
                   L.Password AS descripcion, 
                   R.NombreRol AS rol
            FROM Login L
            INNER JOIN Roles R ON L.RolID = R.RolID
        """;

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Respuesta(
                        rs.getString("codigo"),
                        rs.getString("descripcion")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Respuesta> obtenerMensajesLogeo() {
        List<Respuesta> lista = new ArrayList<>();
        String sql = "SELECT Codigo AS codigo, Descripcion AS descripcion FROM Logeo";

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Respuesta(
                        rs.getString("codigo"),
                        rs.getString("descripcion")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public String login(String username, String password) {
        Respuesta response = new Respuesta();
        response.setCodigo("N");
        response.setDescripcion("Usuario o contraseña incorrectos");

        String sql = """
            SELECT L.UsuarioID, L.Nombre, L.Telefono, L.Correo, L.RolID, L.Puesto,
                   L.Usuario, L.Password, R.NombreRol
            FROM Login L
            INNER JOIN Roles R ON L.RolID = R.RolID
            WHERE L.Usuario = ? AND L.Password = ?
        """;

        System.out.println("🟡 Iniciando login para usuario: " + username);

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    response.setCodigo("S");
                    response.setDescripcion("Login exitoso");
                    response.setRol(rs.getString("NombreRol"));

                    Usuario u = new Usuario();
                    u.setUsuarioID(rs.getInt("UsuarioID"));
                    u.setNombre(rs.getString("Nombre"));
                    u.setTelefono(rs.getString("Telefono"));
                    u.setCorreo(rs.getString("Correo"));
                    u.setRolID(rs.getInt("RolID"));
                    u.setPuesto(rs.getString("Puesto"));
                    u.setUsuario(rs.getString("Usuario"));
                    u.setPassword(null); // nunca devolvemos la contraseña real
                    u.setRolNombre(rs.getString("NombreRol"));

                    // Aquí asumimos que la tabla Usuario o una relación contiene los permisos reales
                    u.setPermisos(obtenerPermisosUsuario(u.getUsuarioID()));

                    response.setUsuario(u);
                } else {
                    System.out.println(" Usuario o contraseña incorrectos.");
                }
            }

        } catch (SQLException e) {
            System.err.println(" Error en login:");
            e.printStackTrace();
        }

        String json = new Gson().toJson(response);
        System.out.println("🔵 Resultado final del login: " + json);
        return json;
    }

    // Obtener permisos reales desde la base de datos
    private List<String> obtenerPermisosUsuario(int usuarioID) {
        List<String> permisos = new ArrayList<>();
        String sql = "SELECT Permiso FROM UsuarioPermisos WHERE UsuarioID = ?";

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, usuarioID);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    permisos.add(rs.getString("Permiso"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return permisos;
    }
}
