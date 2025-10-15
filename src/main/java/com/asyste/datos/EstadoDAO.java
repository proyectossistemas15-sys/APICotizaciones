package com.asyste.datos;

import com.asyste.entidad.Estado;
import com.util.CAD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EstadoDAO {
    public List<Estado> obtenerEstados() throws SQLException {
        List<Estado> lista = new ArrayList<>();
        String sql = "SELECT EstadoID, Nombre FROM Estados";

        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Estado(rs.getInt("EstadoID"), rs.getString("Nombre")));
            }
        }

        return lista;
    }
}
