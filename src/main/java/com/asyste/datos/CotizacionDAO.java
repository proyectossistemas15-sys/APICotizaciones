package com.asyste.datos;

import com.asyste.entidad.BalanceEconomico;
import com.asyste.entidad.Cliente;
import com.asyste.entidad.CondicionServicio;
import com.asyste.entidad.Cotizacion;

import com.asyste.entidad.ItemCotizacionDTO;


import com.util.CAD;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.Date;        
import java.util.List;
import java.math.RoundingMode;


import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CotizacionDAO {
     private Clientes clientesDAO = new Clientes();
      CotizacionConsultaDAO consultaDAO = new CotizacionConsultaDAO();

      public Cliente obtenerCliente(String nit) {
        return clientesDAO.obtenerPorNit(nit);
    }

   public String crearCotizacion(Cotizacion cotizacion) throws SQLException {
    String sqlCotizacion = """
       INSERT INTO Cotizacion (
        CotizacionNo, ClienteID, Fecha, ValidezDias, UsuarioID,
        Asesor, Telefono, Correo, FechaInicio, AspectosConsiderar,
        CostoTotal, Cantidad, CostoUnitario, Descripcion, Anticipo
    )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

    String sqlSeguimiento = """
        INSERT INTO SeguimientoCotizaciones (CotizacionNo, EstadoID, FechaRegistro, Comentarios)
        VALUES (?, ?, GETDATE(), ?)
    """;

    String sqlItem = """
    INSERT INTO ItemCotizacion 
    (CotizacionNo, ServicioID, NombreServicio, Cantidad, PrecioUnitario, Descripcion, DescripcionServicio, Incluye, Clausula)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
""";

    String sqlAlerta = """
        INSERT INTO Alertas (CotizacionNo, Mensaje, FechaAlerta)
        VALUES (?, ?, dbo.AddBusinessDays(?, CASE WHEN ? > 5 THEN ? - 5 WHEN ? > 1 THEN ? - 1 ELSE 0 END))
    """;

    try (Connection conn = CAD.getConnection()) {
        conn.setAutoCommit(false);

        try (
            PreparedStatement psCot = conn.prepareStatement(sqlCotizacion);
            PreparedStatement psSeg = conn.prepareStatement(sqlSeguimiento);
            PreparedStatement psItem = conn.prepareStatement(sqlItem);
            PreparedStatement psAlerta = conn.prepareStatement(sqlAlerta)
        ) {

            // 1. GENERAR NÚMERO DE COTIZACIÓN
            String cotizacionNo = generarCotizacionNo(cotizacion.getFechaInicio());
            cotizacion.setCotizacionNo(cotizacionNo);

            // 2. CALCULAR COSTOS
            BigDecimal cantidad = BigDecimal.valueOf(cotizacion.getCantidad());
            BigDecimal costoUnitario = BigDecimal.valueOf(cotizacion.getCostoUnitario());
            BigDecimal costoTotal = (cotizacion.getItems() != null && !cotizacion.getItems().isEmpty()) ?
                cotizacion.getItems().stream()
                    .map(i -> i.getPrecioUnitario().multiply(BigDecimal.valueOf(i.getCantidad())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                : cantidad.multiply(costoUnitario);

            // *** CALCULAR EL 70% (anticipo) ***
            BigDecimal anticipo = costoTotal.multiply(BigDecimal.valueOf(0.70))
                                            .setScale(2, RoundingMode.HALF_UP);

            // 3. INSERTAR COTIZACIÓN
            psCot.setString(1, cotizacionNo);
            psCot.setInt(2, cotizacion.getClienteID());
            psCot.setDate(3, cotizacion.getFechaInicio() != null ? Date.valueOf(cotizacion.getFechaInicio()) : null);
            psCot.setInt(4, cotizacion.getValidezDias());
            psCot.setInt(5, cotizacion.getUsuarioID());
            psCot.setString(6, cotizacion.getAsesor());
            psCot.setString(7, cotizacion.getTelefono());
            psCot.setString(8, cotizacion.getCorreo());
            psCot.setDate(9, cotizacion.getFechaInicio() != null ? Date.valueOf(cotizacion.getFechaInicio()) : null);
            psCot.setString(10, cotizacion.getAspectosConsiderar());
            psCot.setBigDecimal(11, costoTotal);
            psCot.setInt(12, cotizacion.getCantidad());
            psCot.setBigDecimal(13, costoUnitario);
            psCot.setString(14, cotizacion.getDescripcion());
            psCot.setBigDecimal(15, anticipo);

           /* // ImagenAntes (Base64 → byte[])
            if (cotizacion.getImagenAntes() != null && !cotizacion.getImagenAntes().isEmpty()) {
                byte[] bytesAntes = Base64.getDecoder().decode(
                    cotizacion.getImagenAntes().contains(",") ?
                        cotizacion.getImagenAntes().substring(cotizacion.getImagenAntes().indexOf(",") + 1)
                        : cotizacion.getImagenAntes()
                );
                psCot.setBytes(16, bytesAntes);
            } else {
                psCot.setNull(16, java.sql.Types.VARBINARY);
            }

            // ImagenDespues (Base64 → byte[])
            if (cotizacion.getImagenDespues() != null && !cotizacion.getImagenDespues().isEmpty()) {
                byte[] bytesDespues = Base64.getDecoder().decode(
                    cotizacion.getImagenDespues().contains(",") ?
                        cotizacion.getImagenDespues().substring(cotizacion.getImagenDespues().indexOf(",") + 1)
                        : cotizacion.getImagenDespues()
                );
                psCot.setBytes(17, bytesDespues);
            } else {
                psCot.setNull(17, java.sql.Types.VARBINARY);
            }*/

            psCot.executeUpdate();

            // --- CONDICIONES ---
            if (cotizacion.getCondiciones() != null && !cotizacion.getCondiciones().isEmpty()) {
                String sqlCondicion = "INSERT INTO CotizacionCondiciones (CotizacionNo, CondicionID) VALUES (?, ?)";
                try (PreparedStatement psCond = conn.prepareStatement(sqlCondicion)) {
                    for (CondicionServicio condicion : cotizacion.getCondiciones()) {
                        psCond.setString(1, cotizacionNo);
                        psCond.setInt(2, condicion.getCondicionID());
                        psCond.addBatch();
                    }
                    psCond.executeBatch();
                }
            }

            // --- SEGUIMIENTO ---
            psSeg.setString(1, cotizacionNo);
            psSeg.setInt(2, 1); // Estado inicial: Pendiente
            psSeg.setString(3, "Cotización creada");
            psSeg.executeUpdate();

            // --- ITEMS ---
            if (cotizacion.getItems() != null && !cotizacion.getItems().isEmpty()) {
                for (ItemCotizacionDTO item : cotizacion.getItems()) {
                    psItem.setString(1, cotizacionNo);
                    if (item.getServicioID() != null) {
                        psItem.setInt(2, item.getServicioID());
                        psItem.setString(3, item.getNombreServicio());
                    } else {
                        psItem.setNull(2, java.sql.Types.INTEGER);
                        psItem.setString(3, item.getNombreServicio());
                    }
                    psItem.setInt(4, item.getCantidad());
                    psItem.setBigDecimal(5, item.getPrecioUnitario());
                    psItem.setString(6, item.getDescripcion());
                    psItem.setString(7, item.getDescripcionServicio());
                    psItem.setString(8, item.getIncluye());
                    psItem.setString(9, item.getClausula());

                    /*// ImagenAntes del Item
                    if (item.getImagenAntes() != null && !item.getImagenAntes().isEmpty()) {
                        byte[] bytesItemAntes = Base64.getDecoder().decode(
                            item.getImagenAntes().contains(",") ?
                                item.getImagenAntes().substring(item.getImagenAntes().indexOf(",") + 1)
                                : item.getImagenAntes()
                        );
                        psItem.setBytes(10, bytesItemAntes);
                    } else {
                        psItem.setNull(10, java.sql.Types.VARBINARY);
                    }

                    // ImagenDespues del Item
                    if (item.getImagenDespues() != null && !item.getImagenDespues().isEmpty()) {
                        byte[] bytesItemDespues = Base64.getDecoder().decode(
                            item.getImagenDespues().contains(",") ?
                                item.getImagenDespues().substring(item.getImagenDespues().indexOf(",") + 1)
                                : item.getImagenDespues()
                        );
                        psItem.setBytes(11, bytesItemDespues);
                    } else {
                        psItem.setNull(11, java.sql.Types.VARBINARY);
                    }*/

                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            // --- ALERTA ---
            if (cotizacion.getFechaInicio() != null) {
                int validez = cotizacion.getValidezDias() != null ? cotizacion.getValidezDias() : 5;
                psAlerta.setString(1, cotizacionNo);
                psAlerta.setString(2, "La cotización vencerá pronto");
                psAlerta.setDate(3, java.sql.Date.valueOf(cotizacion.getFechaInicio()));
                psAlerta.setInt(4, validez);
                psAlerta.setInt(5, validez);
                psAlerta.setInt(6, validez);
                psAlerta.setInt(7, validez);
                psAlerta.executeUpdate();
            }

            conn.commit();
            return cotizacionNo;

        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}



  
    // ELIMINAR (Items, Seguimiento, Alertas, Cotización)
  
    public boolean eliminar(String cotizacionNo) throws SQLException {
        String sqlItems = "DELETE FROM ItemCotizacion WHERE CotizacionNo = ?";
        String sqlSeguimiento = "DELETE FROM SeguimientoCotizaciones WHERE CotizacionNo = ?";
        String sqlAlertas = "DELETE FROM Alertas WHERE CotizacionNo = ?";
        String sqlCotizacion = "DELETE FROM Cotizacion WHERE CotizacionNo = ?";

        try (Connection con = CAD.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psItems = con.prepareStatement(sqlItems);
                 PreparedStatement psSeg = con.prepareStatement(sqlSeguimiento);
                 PreparedStatement psAlertas = con.prepareStatement(sqlAlertas);
                 PreparedStatement psCot = con.prepareStatement(sqlCotizacion)) {

                psItems.setString(1, cotizacionNo);
                psItems.executeUpdate();

                psSeg.setString(1, cotizacionNo);
                psSeg.executeUpdate();

                psAlertas.setString(1, cotizacionNo);
                psAlertas.executeUpdate();

                psCot.setString(1, cotizacionNo);
                int filas = psCot.executeUpdate();

                con.commit();
                return filas > 0;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

  
    // BUSCAR POR ID
  
    public Cotizacion buscarPorNo(String cotizacionNo) throws SQLException {
        String sql = "SELECT * FROM Cotizacion WHERE CotizacionNo = ?";
        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cotizacionNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cotizacion c = new Cotizacion();
                    c.setCotizacionNo(rs.getString("CotizacionNo"));
                    c.setClienteID(rs.getInt("ClienteID"));
                    c.setFechaInicio(rs.getDate("Fecha").toLocalDate());
                    c.setValidezDias(rs.getObject("ValidezDias", Integer.class));
                    c.setUsuarioID(rs.getInt("UsuarioID"));
                    c.setAsesor(rs.getString("Asesor"));
                    c.setTelefono(rs.getString("Telefono"));
                    c.setCorreo(rs.getString("Correo"));
                    Date fechaInicio = rs.getDate("FechaInicio");
                    if (fechaInicio != null) {
                        c.setFechaInicio(fechaInicio.toLocalDate());
                    }
                    c.setAspectosConsiderar(rs.getString("AspectosConsiderar"));

                    return c;
                }
            }
        }
        return null;
    }

  
    // EXISTE
  
    public boolean existe(String cotizacionNo) throws SQLException {
        String sql = "SELECT 1 FROM Cotizacion WHERE CotizacionNo = ?";
        try (Connection con = CAD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cotizacionNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    

    //  Eliminar una cotización por su número
    public boolean eliminarCotizacion(String cotizacionNo) throws SQLException {
        String sql = "DELETE FROM Cotizacion WHERE CotizacionNo = ?";

        try (Connection conn = CAD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cotizacionNo);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    // Balance Económico
public boolean insertarBalance(Connection conn, BalanceEconomico balance) throws SQLException {
    String sql = """
        INSERT INTO BalanceEconomico (CotizacionNo, MontoTotal, FechaRegistro)
        VALUES (?, ?, ?)
    """;

    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, balance.getCotizacionNo());
        ps.setBigDecimal(2, balance.getMontoTotal());
        ps.setDate(3, java.sql.Date.valueOf(balance.getFechaRegistro()));
        return ps.executeUpdate() > 0;
    }
}

// Método para generar el número de cotización basado solo en la fecha (sin importar cliente)
public String generarCotizacionNo(LocalDate fecha) throws SQLException {
    String mes = String.format("%02d", fecha.getMonthValue());
    String dia = String.format("%02d", fecha.getDayOfMonth());
    String anio = String.format("%02d", fecha.getYear() % 100);

    String baseCotizacion = "ACT-P" + mes + anio + "-" + dia;

    // Buscar el último código existente para esa fecha
    String sql = "SELECT MAX(CotizacionNo) AS Ultimo FROM Cotizacion WHERE CotizacionNo LIKE ?";

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, baseCotizacion + "%");

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String ultimo = rs.getString("Ultimo");
                if (ultimo != null) {
                    // Extraer el correlativo después del último guion
                    String[] partes = ultimo.split("-");
                    int correlativo = Integer.parseInt(partes[partes.length - 1]);
                    correlativo++;
                    return baseCotizacion + "-" + String.format("%02d", correlativo);
                }
            }
        }
    }

    // Si no hay registros aún → empieza con 01
    return baseCotizacion + "-01";
}

// Método para obtener todos los códigos existentes que empiecen con un prefijo
public List<String> obtenerCodigosExistentes(String prefijo) throws SQLException {
    String sql = "SELECT CotizacionNo FROM Cotizacion WHERE CotizacionNo LIKE ? ORDER BY CotizacionNo";

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, prefijo + "%");

        try (ResultSet rs = ps.executeQuery()) {
            List<String> resultados = new ArrayList<>();
            while (rs.next()) {
                resultados.add(rs.getString("CotizacionNo"));
            }
            return resultados;
        }
    }
}
//Método que guarda las cotizaciones vencidas 
public boolean moverAlertaAVencidas(int alertaId) throws SQLException {
    String sqlInsertVencidas = """
        INSERT INTO CotizacionesVencidas (CotizacionNo, FechaAlerta, FechaVencimiento)
        SELECT CotizacionNo, FechaAlerta, GETDATE()
        FROM Alertas
        WHERE AlertaID = ?
    """;

    String sqlDeleteAlerta = "DELETE FROM Alertas WHERE AlertaID = ?";

    try (Connection conn = CAD.getConnection()) {
        conn.setAutoCommit(false); // iniciar transacción

        try (
            PreparedStatement psInsert = conn.prepareStatement(sqlInsertVencidas);
            PreparedStatement psDelete = conn.prepareStatement(sqlDeleteAlerta)
        ) {
            // Insert en CotizacionesVencidas
            psInsert.setInt(1, alertaId);
            int insertCount = psInsert.executeUpdate();

            if (insertCount > 0) {
                // Delete de la alerta original
                psDelete.setInt(1, alertaId);
                psDelete.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            conn.rollback();
            ex.printStackTrace();
            return false;
        }
    }
}

}
