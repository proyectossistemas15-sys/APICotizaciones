package com.asyste.datos;

import com.asyste.entidad.Usuario;
import com.util.CAD;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class UsuarioDAO {

    // Obtener usuario por credenciales
    public Usuario obtenerUsuarioPorCredenciales(String username, String password) {
        Usuario usuario = null;
        String sql = """
            SELECT U.UsuarioID, U.Nombre, U.Puesto, U.Telefono, U.Correo,
                   L.Usuario, L.Password, R.RolID, R.NombreRol
            FROM Login L
            INNER JOIN Usuarios U ON L.UsuarioID = U.UsuarioID
            INNER JOIN Roles R ON L.RolID = R.RolID
            WHERE L.Usuario = ? AND L.Password = ?
        """;

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuario = mapearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return usuario;
    }

    // Listar todos los usuarios
    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        String sql = """
            SELECT U.UsuarioID, U.Nombre, U.Puesto, U.Telefono, U.Correo,
                   L.Usuario, R.RolID, R.NombreRol
            FROM Usuarios U
            INNER JOIN Login L ON U.UsuarioID = L.UsuarioID
            INNER JOIN Roles R ON L.RolID = R.RolID
        """;

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Obtener usuario por ID
    public Usuario obtenerUsuario(int id) {
        String sql = """
            SELECT U.UsuarioID, U.Nombre, U.Puesto, U.Telefono, U.Correo,
                   L.Usuario, R.RolID, R.NombreRol
            FROM Usuarios U
            INNER JOIN Login L ON U.UsuarioID = L.UsuarioID
            INNER JOIN Roles R ON L.RolID = R.RolID
            WHERE U.UsuarioID = ?
        """;

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Crear usuario (Usuarios + Login)
    public boolean crearUsuario(Usuario usuario, String password) {
        String sqlUsuario = "INSERT INTO Usuarios (Nombre, Puesto, Telefono, Correo, RolID) VALUES (?,?,?,?,?)";
        String sqlLogin = "INSERT INTO Login (Usuario, Password, RolID, UsuarioID) VALUES (?,?,?,?)";

        try (Connection con = CAD.getConnection()) {
            con.setAutoCommit(false); // Transaction

            try (PreparedStatement ps1 = con.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS)) {
                ps1.setString(1, usuario.getNombre());
                ps1.setString(2, usuario.getPuesto());
                ps1.setString(3, usuario.getTelefono());
                ps1.setString(4, usuario.getCorreo());
                ps1.setInt(5, usuario.getRolID());

                int filas = ps1.executeUpdate();
                if (filas == 0) {
                    con.rollback();
                    return false;
                }

                // Obtener ID generado
                ResultSet rs = ps1.getGeneratedKeys();
                if (rs.next()) {
                    int usuarioID = rs.getInt(1);

                    try (PreparedStatement ps2 = con.prepareStatement(sqlLogin)) {
                        ps2.setString(1, usuario.getUsuario());
                        ps2.setString(2, password);
                        ps2.setInt(3, usuario.getRolID());
                        ps2.setInt(4, usuarioID);
                        ps2.executeUpdate();
                    }
                }
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Actualizar usuario
    public boolean actualizarUsuario(Usuario usuario) {
        String sqlUsuario = "UPDATE Usuarios SET Nombre=?, Puesto=?, Telefono=?, Correo=?, RolID=? WHERE UsuarioID=?";
        String sqlLogin = "UPDATE Login SET Usuario=?, RolID=? WHERE UsuarioID=?";

        try (Connection con = CAD.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps1 = con.prepareStatement(sqlUsuario)) {
                ps1.setString(1, usuario.getNombre());
                ps1.setString(2, usuario.getPuesto());
                ps1.setString(3, usuario.getTelefono());
                ps1.setString(4, usuario.getCorreo());
                ps1.setInt(5, usuario.getRolID());
                ps1.setInt(6, usuario.getUsuarioID());
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = con.prepareStatement(sqlLogin)) {
                ps2.setString(1, usuario.getUsuario());
                ps2.setInt(2, usuario.getRolID());
                ps2.setInt(3, usuario.getUsuarioID());
                ps2.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Eliminar usuario (Usuarios + Login)
    public boolean eliminarUsuario(int id) {
        String sqlLogin = "DELETE FROM Login WHERE UsuarioID=?";
        String sqlUsuario = "DELETE FROM Usuarios WHERE UsuarioID=?";

        try (Connection con = CAD.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps1 = con.prepareStatement(sqlLogin)) {
                ps1.setInt(1, id);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = con.prepareStatement(sqlUsuario)) {
                ps2.setInt(1, id);
                ps2.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Mapeo del ResultSet a Usuario
    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setUsuarioID(rs.getInt("UsuarioID"));
        u.setNombre(rs.getString("Nombre"));
        u.setPuesto(rs.getString("Puesto"));
        u.setTelefono(rs.getString("Telefono"));
        u.setCorreo(rs.getString("Correo"));
        u.setRolID(rs.getInt("RolID"));
        u.setRolNombre(rs.getString("NombreRol"));
        u.setUsuario(rs.getString("Usuario"));
        return u;
    }
}