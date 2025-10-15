package com.asyste.datos;

import com.asyste.entidad.Alerta;
import com.asyste.entidad.BalanceEconomico;
import com.asyste.entidad.CondicionServicio;
import com.asyste.entidad.CotizacionDetalleDTO;
import com.asyste.entidad.ItemCotizacionDTO;
import com.util.CAD;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.enterprise.context.ApplicationScoped;




/**
 * DAO para consultar cotizaciones desde la base de datos.
 */
@ApplicationScoped
public class CotizacionConsultaDAO {

    /**
     * Obtener listado básico de cotizaciones.
     */
   public List<CotizacionDetalleDTO> obtenerCotizacionesBasico() throws SQLException {
    List<CotizacionDetalleDTO> lista = new ArrayList<>();

    String sql = """
    SELECT 
        c.CotizacionNo,
        c.Fecha,
        c.ValidezDias,
        c.Cantidad,
        c.CostoUnitario,
        c.CostoTotal,
        c.Asesor,
        c.Telefono,
        c.Correo,
        c.FechaInicio,
        c.AspectosConsiderar,
        cl.NombreCliente,
        cl.Empresa,
        cl.NIT,
        cl.Direccion,
        ISNULL(e.Nombre, 'Pendiente') AS Estado,
        s.FechaRegistro AS FechaSeguimiento,
        s.Comentarios
    FROM Cotizacion c
    INNER JOIN Cliente cl ON c.ClienteID = cl.ClienteID
    LEFT JOIN (
        SELECT 
            sc1.CotizacionNo, 
            sc1.FechaRegistro, 
            sc1.Comentarios, 
            sc1.EstadoID
        FROM SeguimientoCotizaciones sc1
        WHERE sc1.FechaRegistro = (
            SELECT MAX(sc2.FechaRegistro)
            FROM SeguimientoCotizaciones sc2
            WHERE sc2.CotizacionNo = sc1.CotizacionNo
        )
    ) s ON c.CotizacionNo = s.CotizacionNo
    LEFT JOIN Estados e ON s.EstadoID = e.EstadoID
    ORDER BY c.Fecha DESC
""";   

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            CotizacionDetalleDTO dto = new CotizacionDetalleDTO();
            dto.setCotizacionNo(rs.getString("CotizacionNo"));
            dto.setFecha(rs.getDate("Fecha") != null ? rs.getDate("Fecha").toLocalDate() : null);
            dto.setValidezDias(rs.getObject("ValidezDias", Integer.class));
            dto.setCantidad(rs.getObject("Cantidad", Integer.class));
            dto.setCostoUnitario(rs.getDouble("CostoUnitario"));
            dto.setCostoTotal(rs.getDouble("CostoTotal"));
            dto.setAsesor(rs.getString("Asesor"));
            dto.setTelefono(rs.getString("Telefono"));
            dto.setCorreo(rs.getString("Correo"));
            dto.setFechaInicio(rs.getDate("FechaInicio") != null ? rs.getDate("FechaInicio").toLocalDate() : null);
            dto.setAspectosConsiderar(rs.getString("AspectosConsiderar"));
            dto.setNombreCliente(rs.getString("NombreCliente"));
            dto.setEmpresa(rs.getString("Empresa"));
            dto.setNit(rs.getString("NIT"));
            dto.setDireccion(rs.getString("Direccion"));
            dto.setEstado(rs.getString("Estado"));
            dto.setFechaSeguimiento(rs.getDate("FechaSeguimiento") != null ? rs.getDate("FechaSeguimiento").toLocalDate() : null);
            dto.setComentarios(rs.getString("Comentarios"));

            dto.setItems(obtenerItemsPorCotizacion(dto.getCotizacionNo(), conn));
            dto.setAlertas(obtenerAlertasPorCotizacion(dto.getCotizacionNo(), conn));

            lista.add(dto);
        }
    }

    return lista;
}


// Método para obtener items de una cotización
public List<ItemCotizacionDTO> obtenerItemsPorCotizacion(String cotizacionNo, Connection conn) throws SQLException {
    List<ItemCotizacionDTO> items = new ArrayList<>();

    String sql = """
        SELECT i.ServicioID,
               i.NombreServicio,
               i.Cantidad,
               i.Descripcion,
               i.PrecioUnitario,
               (i.Cantidad * i.PrecioUnitario) AS TotalItem
        FROM ItemCotizacion i
        WHERE i.CotizacionNo = ?
    """;

    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, cotizacionNo);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ItemCotizacionDTO item = new ItemCotizacionDTO();
                item.setServicioID(rs.getObject("ServicioID", Integer.class));
                item.setNombreServicio(rs.getString("NombreServicio"));
                item.setDescripcion(rs.getString("Descripcion"));
                item.setCantidad(rs.getObject("Cantidad", Integer.class));
                item.setPrecioUnitario(rs.getBigDecimal("PrecioUnitario"));
                item.setTotalItem(rs.getBigDecimal("TotalItem"));
                items.add(item);
            }
        }
    }
    return items;
}


    // 1. Obtener alertas de una cotización y marcar vencidas si superan 5 días (con conexión)
    public List<Alerta> obtenerAlertasPorCotizacion(String cotizacionNo, Connection conn) throws SQLException {
    List<Alerta> alertas = new ArrayList<>();

    String sql = """
        SELECT AlertaID, CotizacionNo, Mensaje, FechaAlerta, Vencido
        FROM Alertas
        WHERE CotizacionNo = ?
        ORDER BY FechaAlerta ASC
    """;

    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, cotizacionNo);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Alerta alerta = new Alerta();
                alerta.setAlertaID(rs.getInt("AlertaID"));
                alerta.setCotizacionNo(rs.getString("CotizacionNo"));
                alerta.setMensaje(rs.getString("Mensaje"));
                alerta.setFechaAlerta(rs.getDate("FechaAlerta").toLocalDate());
                boolean vencido = alerta.getFechaAlerta().plusDays(5).isBefore(LocalDate.now());
                alerta.setVencido(vencido);
                alertas.add(alerta);
            }
        }
    }
    return alertas;
}


    // Sobrecarga que abre la conexión internamente
    public List<Alerta> obtenerAlertasPorCotizacion(String cotizacionNo) throws SQLException {
        try (Connection conn = CAD.getConnection()) {
            return obtenerAlertasPorCotizacion(cotizacionNo, conn);
        }
    }

    // 2. Obtener alertas por rango de fechas (con conexión)
    public List<Alerta> obtenerAlertasPorRango(LocalDate inicio, LocalDate fin, Connection conn) throws SQLException {
        List<Alerta> alertas = new ArrayList<>();

        String sql = """
            SELECT AlertaID, CotizacionNo, Mensaje, FechaAlerta, Vencido
            FROM Alertas
            WHERE FechaAlerta BETWEEN ? AND ?
            ORDER BY FechaAlerta ASC
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Alerta alerta = new Alerta();
                    alerta.setAlertaID(rs.getInt("AlertaID"));
                    alerta.setCotizacionNo(rs.getString("CotizacionNo"));
                    alerta.setMensaje(rs.getString("Mensaje"));
                    alerta.setFechaAlerta(rs.getDate("FechaAlerta").toLocalDate());

                    // Mantener la columna Vencido tal como está en la DB
                    boolean vencido = alerta.getFechaAlerta().plusDays(5).isBefore(LocalDate.now());
                    alerta.setVencido(vencido);

                    alertas.add(alerta);
                }
            }
        }

        return alertas;
    }

    // Sobrecarga que abre la conexión internamente
    public List<Alerta> obtenerAlertasPorRango(LocalDate inicio, LocalDate fin) throws SQLException {
        try (Connection conn = CAD.getConnection()) {
            return obtenerAlertasPorRango(inicio, fin, conn);
        }
    }
// Obtener alertas separadas por estado
// Método que requiere conexión
    public List<Alerta> obtenerAlertasProximasAVencer(Connection conn) throws SQLException {
        List<Alerta> alertas = new ArrayList<>();
        String sql = "SELECT AlertaID, CotizacionNo, Mensaje, FechaAlerta, Vencido "
                   + "FROM Alertas WHERE Vencido = 0 ORDER BY FechaAlerta ASC";
        
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Alerta alerta = new Alerta();
                alerta.setAlertaID(rs.getInt("AlertaID"));
                alerta.setCotizacionNo(rs.getString("CotizacionNo"));
                alerta.setMensaje(rs.getString("Mensaje"));
                alerta.setFechaAlerta(rs.getDate("FechaAlerta").toLocalDate());
                alerta.setVencido(false);
                alertas.add(alerta);
            }
        }
        return alertas;
    }

    // Sobrecarga que abre la conexión internamente
    public List<Alerta> obtenerAlertasProximasAVencer() throws SQLException {
        try (Connection conn = CAD.getConnection()) {
            return obtenerAlertasProximasAVencer(conn);
        }
    }

    // Para alertas vencidas
    public List<Alerta> obtenerAlertasVencidas(Connection conn) throws SQLException {
        List<Alerta> alertas = new ArrayList<>();
        String sql = "SELECT AlertaID, CotizacionNo, Mensaje, FechaAlerta, Vencido "
                   + "FROM Alertas WHERE Vencido = 1 ORDER BY FechaAlerta ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Alerta alerta = new Alerta();
                alerta.setAlertaID(rs.getInt("AlertaID"));
                alerta.setCotizacionNo(rs.getString("CotizacionNo"));
                alerta.setMensaje(rs.getString("Mensaje"));
                alerta.setFechaAlerta(rs.getDate("FechaAlerta").toLocalDate());
                alerta.setVencido(true);
                alertas.add(alerta);
            }
        }
        return alertas;
    }

    public List<Alerta> obtenerAlertasVencidas() throws SQLException {
        try (Connection conn = CAD.getConnection()) {
            return obtenerAlertasVencidas(conn);
        }
    }

    /**
     * Obtener cotizaciones junto con el seguimiento.
     */
    public List<CotizacionDetalleDTO> obtenerCotizacionesConSeguimiento() throws SQLException {
    List<CotizacionDetalleDTO> lista = new ArrayList<>();
    String sql = """
        SELECT 
            c.CotizacionNo,
            c.Fecha,
            c.ValidezDias,
            cl.NombreCliente,
            cl.Empresa,
            cl.NIT,
            cl.Direccion,
            e.Nombre AS Estado,
            s.FechaRegistro AS FechaSeguimiento,
            s.Comentarios
        FROM Cotizacion c
        JOIN Cliente cl ON c.ClienteID = cl.ClienteID
        LEFT JOIN (
            SELECT sc1.CotizacionNo, sc1.FechaRegistro, sc1.Comentarios, est.Nombre
            FROM SeguimientoCotizaciones sc1
            JOIN Estados est ON sc1.EstadoID = est.EstadoID
            WHERE sc1.FechaRegistro = (
                SELECT MAX(sc2.FechaRegistro)
                FROM SeguimientoCotizaciones sc2
                WHERE sc2.CotizacionNo = sc1.CotizacionNo
            )
        ) s ON c.CotizacionNo = s.CotizacionNo
        LEFT JOIN Estados e ON s.Nombre = e.Nombre
    """;

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            CotizacionDetalleDTO dto = new CotizacionDetalleDTO();
            dto.setCotizacionNo(rs.getString("CotizacionNo"));
            dto.setFecha(rs.getDate("Fecha") != null ? rs.getDate("Fecha").toLocalDate() : null);
            dto.setValidezDias(rs.getObject("ValidezDias", Integer.class));
            dto.setNombreCliente(rs.getString("NombreCliente"));
            dto.setEmpresa(rs.getString("Empresa"));
            dto.setNit(rs.getString("NIT"));
            dto.setDireccion(rs.getString("Direccion"));
            dto.setEstado(rs.getString("Estado"));
            dto.setFechaSeguimiento(rs.getDate("FechaSeguimiento") != null ? rs.getDate("FechaSeguimiento").toLocalDate() : null);
            dto.setComentarios(rs.getString("Comentarios"));
            dto.setItems(obtenerItemsPorCotizacion(dto.getCotizacionNo(), conn));
            dto.setAlertas(obtenerAlertasPorCotizacion(dto.getCotizacionNo(), conn));
            lista.add(dto);
        }
    }
    return lista;
}
    /**
     * Obtener cotizaciones filtradas por cliente.
     */
    public List<CotizacionDetalleDTO> obtenerCotizacionesPorNit(String nit) throws SQLException {
    List<CotizacionDetalleDTO> lista = new ArrayList<>();
    String sql = """
        SELECT c.CotizacionNo,
       c.Fecha,
       c.ValidezDias,
       cl.NombreCliente,
       cl.Empresa,
       cl.NIT,
       cl.Direccion,
       s.Nombre AS Estado,
       s.FechaRegistro AS FechaSeguimiento,
       s.Comentarios
FROM Cotizacion c
JOIN Cliente cl ON c.ClienteID = cl.ClienteID
LEFT JOIN (
    SELECT sc1.CotizacionNo, sc1.FechaRegistro, sc1.Comentarios, est.Nombre
    FROM SeguimientoCotizaciones sc1
    JOIN Estados est ON sc1.EstadoID = est.EstadoID
    WHERE sc1.FechaRegistro = (
        SELECT MAX(sc2.FechaRegistro)
        FROM SeguimientoCotizaciones sc2
        WHERE sc2.CotizacionNo = sc1.CotizacionNo
    )
) s ON c.CotizacionNo = s.CotizacionNo
WHERE cl.NIT = ?

    """;

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, nit); // buscar por NIT exacto

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CotizacionDetalleDTO dto = new CotizacionDetalleDTO();
                dto.setCotizacionNo(rs.getString("CotizacionNo"));
                dto.setFecha(rs.getDate("Fecha") != null ? rs.getDate("Fecha").toLocalDate() : null);
                dto.setValidezDias(rs.getObject("ValidezDias", Integer.class));
                dto.setNombreCliente(rs.getString("NombreCliente"));
                dto.setEmpresa(rs.getString("Empresa"));
                dto.setNit(rs.getString("NIT"));
                dto.setDireccion(rs.getString("Direccion"));
                dto.setEstado(rs.getString("Estado"));
                dto.setFechaSeguimiento(rs.getDate("FechaSeguimiento") != null ? rs.getDate("FechaSeguimiento").toLocalDate() : null);
                dto.setComentarios(rs.getString("Comentarios"));

                // Traer items y alertas
                dto.setItems(obtenerItemsPorCotizacion(dto.getCotizacionNo(), conn));
                dto.setAlertas(obtenerAlertasPorCotizacion(dto.getCotizacionNo(), conn));

                lista.add(dto);
            }
        }
    }
    return lista;
}

    /**
     * Obtener cotizaciones en un rango de fechas.
     */
   public List<CotizacionDetalleDTO> obtenerCotizacionesPorRango(String inicio, String fin) throws SQLException {
    List<CotizacionDetalleDTO> lista = new ArrayList<>();
    String sql = """
       SELECT c.CotizacionNo,
              c.Fecha,
              c.ValidezDias,
              c.Cantidad,
              c.CostoUnitario,
              c.CostoTotal,
              c.Asesor,
              c.Telefono,
              c.Correo,
              c.FechaInicio,
              c.AspectosConsiderar,
              cl.NombreCliente,
              cl.Empresa,
              cl.NIT,
              cl.Direccion,
              s.FechaRegistro AS FechaSeguimiento,
              e.Nombre AS Estado,
              s.Comentarios
       FROM Cotizacion c
       JOIN Cliente cl ON c.ClienteID = cl.ClienteID
       LEFT JOIN (
           SELECT sc1.CotizacionNo, sc1.FechaRegistro, sc1.Comentarios, sc1.EstadoID
           FROM SeguimientoCotizaciones sc1
           WHERE sc1.FechaRegistro = (
               SELECT MAX(sc2.FechaRegistro)
               FROM SeguimientoCotizaciones sc2
               WHERE sc2.CotizacionNo = sc1.CotizacionNo
           )
       ) s ON c.CotizacionNo = s.CotizacionNo
       LEFT JOIN Estados e ON s.EstadoID = e.EstadoID
       WHERE c.Fecha BETWEEN ? AND ?
       ORDER BY c.Fecha ASC
    """;

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        LocalDate fechaInicio = LocalDate.parse(inicio); // yyyy-MM-dd
        LocalDate fechaFin = LocalDate.parse(fin);

        ps.setDate(1, java.sql.Date.valueOf(fechaInicio));
        ps.setDate(2, java.sql.Date.valueOf(fechaFin));

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CotizacionDetalleDTO dto = new CotizacionDetalleDTO();
                dto.setCotizacionNo(rs.getString("CotizacionNo"));
                dto.setFecha(rs.getDate("Fecha") != null ? rs.getDate("Fecha").toLocalDate() : null);
                dto.setValidezDias(rs.getObject("ValidezDias", Integer.class));
                dto.setNombreCliente(rs.getString("NombreCliente"));
                dto.setEmpresa(rs.getString("Empresa"));
                dto.setNit(rs.getString("NIT"));
                dto.setDireccion(rs.getString("Direccion"));
                dto.setEstado(rs.getString("Estado"));
                dto.setFechaSeguimiento(rs.getDate("FechaSeguimiento") != null ? rs.getDate("FechaSeguimiento").toLocalDate() : null);
                dto.setComentarios(rs.getString("Comentarios"));
                dto.setAsesor(rs.getString("Asesor"));
                dto.setTelefono(rs.getString("Telefono"));
                dto.setCorreo(rs.getString("Correo"));
                dto.setFechaInicio(rs.getDate("FechaInicio") != null ? rs.getDate("FechaInicio").toLocalDate() : null);
                dto.setAspectosConsiderar(rs.getString("AspectosConsiderar"));

                // Traer items y alertas
                List<ItemCotizacionDTO> items = obtenerItemsPorCotizacion(dto.getCotizacionNo(), conn);
                dto.setItems(items);
                dto.setAlertas(obtenerAlertasPorCotizacion(dto.getCotizacionNo(), conn));

                //  Cantidad, Costo Unitario y Costo Total
                if (items != null && !items.isEmpty()) {
                    dto.setCantidad(items.stream()
                        .mapToInt(i -> i.getCantidad())
                        .sum());
                    dto.setCostoUnitario(items.stream()
                        .map(i -> i.getPrecioUnitario() != null ? i.getPrecioUnitario() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .doubleValue());
                    dto.setCostoTotal(items.stream()
                        .map(i -> i.getTotalItem() != null ? i.getTotalItem() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .doubleValue());
                } else {
                    // Si no hay items, usar los valores de la cotización
                    dto.setCantidad(rs.getObject("Cantidad", Integer.class));
                    dto.setCostoUnitario(rs.getDouble("CostoUnitario"));
                    dto.setCostoTotal(rs.getDouble("CostoTotal"));
                }

                lista.add(dto);
            }
        }
    }

    return lista;
}



    /**
     * Obtener cotizaciones filtradas por estado.
     */
    public List<CotizacionDetalleDTO> obtenerCotizacionesPorEstado(String estado) throws SQLException {
        List<CotizacionDetalleDTO> lista = new ArrayList<>();
        String sql = """
            SELECT c.CotizacionNo,
            c.Fecha,
            c.ValidezDias,
            cl.NombreCliente,
            cl.Empresa,
            cl.NIT,
            cl.Direccion,
            e.Nombre AS Estado,
            s.FechaRegistro AS FechaSeguimiento,
            s.Comentarios
            FROM Cotizacion c
            JOIN Cliente cl ON c.ClienteID = cl.ClienteID
            LEFT JOIN (
                SELECT sc1.CotizacionNo, sc1.FechaRegistro, sc1.Comentarios, est.Nombre
                FROM SeguimientoCotizaciones sc1
                JOIN Estados est ON sc1.EstadoID = est.EstadoID
                WHERE sc1.FechaRegistro = (
                    SELECT MAX(sc2.FechaRegistro)
                    FROM SeguimientoCotizaciones sc2
                    WHERE sc2.CotizacionNo = sc1.CotizacionNo
                )
            ) s ON c.CotizacionNo = s.CotizacionNo
            LEFT JOIN Estados e ON s.Nombre = e.Nombre
            WHERE e.Nombre = ?

        """;

        try (Connection conn = CAD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CotizacionDetalleDTO dto = new CotizacionDetalleDTO();
                    dto.setCotizacionNo(rs.getString("CotizacionNo"));
                    dto.setFecha(rs.getDate("Fecha") != null ? rs.getDate("Fecha").toLocalDate() : null);
                    dto.setValidezDias(rs.getObject("ValidezDias", Integer.class));
                    dto.setNombreCliente(rs.getString("NombreCliente"));
                    dto.setEmpresa(rs.getString("Empresa"));
                    dto.setNit(rs.getString("NIT"));
                    dto.setDireccion(rs.getString("Direccion"));
                    dto.setEstado(rs.getString("Estado"));
                    dto.setFechaSeguimiento(rs.getDate("FechaSeguimiento") != null ? rs.getDate("FechaSeguimiento").toLocalDate() : null);
                    dto.setComentarios(rs.getString("Comentarios"));

        // Traer items y alertas (listas vacías si no hay registros)
        dto.setItems(obtenerItemsPorCotizacion(dto.getCotizacionNo(), conn));
        dto.setAlertas(obtenerAlertasPorCotizacion(dto.getCotizacionNo(), conn));

                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    /**
     * Obtener detalle de una cotización específica por número.
     */
  public CotizacionDetalleDTO obtenerDetalleCotizacion(String cotizacionNo) throws SQLException {
    String sql = """
        SELECT c.CotizacionNo,
               cl.NombreCliente,
               cl.Empresa,
               cl.NIT,
               cl.Direccion,
               c.Fecha,
               c.ValidezDias,
               c.Asesor,
               c.Telefono,
               c.Correo,
               c.FechaInicio,
               c.AspectosConsiderar,
               c.CostoTotal,
               c.Cantidad,
               c.CostoUnitario,
               c.Descripcion,
               c.Anticipo,
               e.Nombre AS Estado,
               s.FechaRegistro AS FechaSeguimiento,
               s.Comentarios
        FROM Cotizacion c
        INNER JOIN Cliente cl ON c.ClienteID = cl.ClienteID
        LEFT JOIN SeguimientoCotizaciones s ON c.CotizacionNo = s.CotizacionNo
        LEFT JOIN Estados e ON s.EstadoID = e.EstadoID
        WHERE c.CotizacionNo = ?
    """;

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, cotizacionNo);

        try (ResultSet rs = ps.executeQuery()) {
            CotizacionDetalleDTO dto = null;

            if (rs.next()) {
                dto = new CotizacionDetalleDTO();
                dto.setCotizacionNo(rs.getString("CotizacionNo"));
                dto.setNombreCliente(rs.getString("NombreCliente"));
                dto.setEmpresa(rs.getString("Empresa"));
                dto.setNit(rs.getString("NIT"));
                dto.setDireccion(rs.getString("Direccion"));
                dto.setFecha(rs.getDate("Fecha").toLocalDate());
                dto.setValidezDias(rs.getInt("ValidezDias"));
                dto.setAsesor(rs.getString("Asesor"));
                dto.setTelefono(rs.getString("Telefono"));
                dto.setCorreo(rs.getString("Correo"));
                dto.setFechaInicio(rs.getDate("FechaInicio") != null
                        ? rs.getDate("FechaInicio").toLocalDate()
                        : null);
                dto.setAspectosConsiderar(rs.getString("AspectosConsiderar"));
                dto.setCostoTotal(rs.getDouble("CostoTotal"));
                dto.setCantidad(rs.getInt("Cantidad"));
                dto.setCostoUnitario(rs.getDouble("CostoUnitario"));
                 dto.setAnticipo(rs.getDouble("Anticipo"));
                dto.setEstado(rs.getString("Estado"));
                dto.setFechaSeguimiento(rs.getDate("FechaSeguimiento") != null
                        ? rs.getDate("FechaSeguimiento").toLocalDate()
                        : null);
                dto.setComentarios(rs.getString("Comentarios"));
                dto.setDescripcion(rs.getString("Descripcion"));
              
                // --- Cargar Items ---
                dto.setItems(obtenerItemsPorCotizacion(dto.getCotizacionNo(), conn));
                if (dto.getItems() == null) dto.setItems(new ArrayList<>());

                // --- Cargar Condiciones ---
                List<CondicionServicio> condiciones = obtenerCondicionesPorCotizacion(dto.getCotizacionNo(), conn);
                dto.setCondiciones(condiciones);

                // --- Asignar PlantillaID ---
                dto.setPlantillaID(!condiciones.isEmpty() ? condiciones.get(0).getPlantillaID() : 1);
            }

            return dto;
        }
    }
}



private List<CondicionServicio> obtenerCondicionesPorCotizacion(String cotizacionNo, Connection conn) throws SQLException {
    String sql = """
        SELECT co.CondicionID, co.PlantillaID, co.Numero, co.Descripcion
        FROM CotizacionCondiciones cc
        INNER JOIN Condiciones co ON cc.CondicionID = co.CondicionID
        WHERE cc.CotizacionNo = ?
    """;

    List<CondicionServicio> condiciones = new ArrayList<>();
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, cotizacionNo);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CondicionServicio cond = new CondicionServicio();
                cond.setCondicionID(rs.getInt("CondicionID"));
                cond.setPlantillaID(rs.getInt("PlantillaID"));
                cond.setNumero(rs.getInt("Numero"));
                cond.setDescripcion(rs.getString("Descripcion"));
                condiciones.add(cond);
            }
        }
    }
    return condiciones;
}





    // Actualizar el estado de una cotización y registrar en BalanceEconomico si es Pagada
/*public boolean actualizarEstado(String cotizacionNo, int estadoId, String comentarios) throws SQLException {
    String sqlUpdate = """
        UPDATE SeguimientoCotizaciones
        SET EstadoID = ?, Comentarios = ?, FechaRegistro = GETDATE()
        WHERE CotizacionNo = ?
    """;

    String sqlCheckPagada = """
        SELECT EstadoID
        FROM SeguimientoCotizaciones
        WHERE CotizacionNo = ?
    """;

    String sqlCheckBalance = """
        SELECT COUNT(*)
        FROM BalanceEconomico
        WHERE CotizacionNo = ?
    """;

    try (Connection conn = CAD.getConnection()) {
        conn.setAutoCommit(false);

        try {
            // 1️⃣ Verificar si la cotización ya está pagada
           try (PreparedStatement psCheck = conn.prepareStatement(
     "SELECT CotizacionNo, EstadoID FROM SeguimientoCotizaciones WHERE CotizacionNo = ?")) {
    psCheck.setString(1, cotizacionNo);
    try (ResultSet rs = psCheck.executeQuery()) {
        if (!rs.next()) {
            System.out.println("No existe la cotización: " + cotizacionNo);
        } else {
            System.out.println("Cotizacion encontrada. Estado actual: " + rs.getInt("EstadoID"));
        }
    }
}


            // 2️⃣ Actualizar el estado de la cotización
            int filasActualizadas;
            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                psUpdate.setInt(1, estadoId);
                psUpdate.setString(2, comentarios);
                psUpdate.setString(3, cotizacionNo);
                filasActualizadas = psUpdate.executeUpdate();
            }

            if (filasActualizadas == 0) {
                System.out.println("No se actualizó ninguna fila.");
                conn.rollback();
                return false;
            }
            System.out.println("Filas afectadas: " + filasActualizadas);

            // 3️⃣ Si el nuevo estado es Pagada, insertar en BalanceEconomico
            if (estadoId == 5) {
                // 3a️⃣ Validar si ya existe en Balance
                try (PreparedStatement psCheckBalance = conn.prepareStatement(sqlCheckBalance)) {
                    psCheckBalance.setString(1, cotizacionNo);
                    try (ResultSet rs = psCheckBalance.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            System.out.println("La cotización ya existe en Balance. No se inserta nuevamente.");
                            conn.commit();
                            return true; // ya está en balance
                        }
                    }
                }

                // 3b️⃣ Obtener el total de la cotización
                BigDecimal total = new CotizacionConsultaDAO().obtenerMontoTotal(cotizacionNo, conn);
                if (total == null) total = BigDecimal.ZERO;

                // 3c️⃣ Insertar en BalanceEconomico
                BalanceEconomico balance = new BalanceEconomico();
                balance.setCotizacionNo(cotizacionNo);
                balance.setMontoTotal(total);
                balance.setFechaRegistro(LocalDate.now());

                boolean insertado = new CotizacionDAO().insertarBalance(conn, balance);
                if (insertado) {
                    System.out.println("Total de la cotización insertado en BalanceEconomico.");
                } else {
                    System.out.println("Error al insertar en BalanceEconomico.");
                }
            }

            conn.commit();
            return true;

        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
*/
public boolean actualizarEstadoSeguro(String cotizacionNo, int estadoId, String comentarios) throws SQLException {
    String sqlUpdate = """
        UPDATE SeguimientoCotizaciones
        SET EstadoID = ?, Comentarios = ?, FechaRegistro = GETDATE()
        WHERE CotizacionNo = ?
    """;

    try (Connection conn = CAD.getConnection()) {
        conn.setAutoCommit(false);

        try {
            //  Obtener estado actual
            int estadoActual = 0;
            String sqlCheck = "SELECT EstadoID FROM SeguimientoCotizaciones WHERE CotizacionNo = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, cotizacionNo);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        estadoActual = rs.getInt("EstadoID");
                    } else {
                        conn.rollback();
                        return false; // cotización no encontrada
                    }
                }
            }

            //  Validar que el estadoId exista en la tabla Estados
            String sqlCheckEstado = "SELECT COUNT(*) FROM Estados WHERE EstadoID = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCheckEstado)) {
                ps.setInt(1, estadoId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        throw new SQLException("EstadoID inválido: " + estadoId);
                    }
                }
            }

            //  Bloquear si la cotización ya está pagada y se intenta cambiar a otro estado
            if (estadoActual == 5 && estadoId != 5) {
                System.out.println("La cotización ya fue pagada. No se permite actualizar a otro estado.");
                return false;
            }

            //  Actualizar estado
            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                psUpdate.setInt(1, estadoId);
                psUpdate.setString(2, comentarios);
                psUpdate.setString(3, cotizacionNo);

                int filas = psUpdate.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }
                System.out.println("Filas afectadas: " + filas);
            }

//  Si el nuevo estado es Pagada, insertar en BalanceEconomico
if (estadoId == 5) {
    BigDecimal total = new CotizacionConsultaDAO().obtenerMontoTotal(cotizacionNo, conn);
    if (total == null) total = BigDecimal.ZERO;

    BalanceEconomico balance = new BalanceEconomico();
    balance.setCotizacionNo(cotizacionNo);
    balance.setMontoTotal(total);
    balance.setFechaRegistro(LocalDate.now());

    new CotizacionDAO().insertarBalance(conn, balance); 
}


            conn.commit();
            return true;

        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}


public BigDecimal obtenerMontoTotal(String cotizacionNo, Connection conn) throws SQLException {
    String sqlItems = "SELECT Cantidad, PrecioUnitario FROM ItemCotizacion WHERE CotizacionNo = ?";
    try (PreparedStatement ps = conn.prepareStatement(sqlItems)) {
        ps.setString(1, cotizacionNo);
        try (ResultSet rs = ps.executeQuery()) {
            BigDecimal total = BigDecimal.ZERO;
            boolean hayItems = false;
            while (rs.next()) {
                hayItems = true;
                BigDecimal precio = rs.getBigDecimal("PrecioUnitario");
                int cantidad = rs.getInt("Cantidad");
                total = total.add(precio.multiply(new BigDecimal(cantidad)));
            }
            if (!hayItems) {
                // Tomar cantidad y costo unitario de la cotización
                String sqlCot = "SELECT Cantidad, CostoUnitario FROM Cotizacion WHERE CotizacionNo = ?";
                try (PreparedStatement psCot = conn.prepareStatement(sqlCot)) {
                    psCot.setString(1, cotizacionNo);
                    try (ResultSet rsCot = psCot.executeQuery()) {
                        if (rsCot.next()) {
                            BigDecimal precio = rsCot.getBigDecimal("CostoUnitario");
                            int cantidad = rsCot.getInt("Cantidad");
                            total = precio.multiply(new BigDecimal(cantidad));
                        }
                    }
                }
            }
            return total;
        }
    }
}

 public List<BalanceEconomico> obtenerBalancesPorCotizacion(String cotizacionNo) throws SQLException {
        List<BalanceEconomico> lista = new ArrayList<>();
        String sql = "SELECT BalanceID, CotizacionNo, MontoTotal, FechaRegistro FROM BalanceEconomico WHERE CotizacionNo = ?";

        try (Connection conn = CAD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cotizacionNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BalanceEconomico b = new BalanceEconomico();
                    b.setBalanceID(rs.getInt("BalanceID"));
                    b.setCotizacionNo(rs.getString("CotizacionNo"));
                    b.setMontoTotal(rs.getBigDecimal("MontoTotal"));
                    b.setFechaRegistro(rs.getDate("FechaRegistro").toLocalDate());
                    lista.add(b);
                }
            }
        }
        return lista;
    }

    public List<BalanceEconomico> obtenerBalancesPorRango(LocalDate inicio, LocalDate fin) throws SQLException {
        List<BalanceEconomico> lista = new ArrayList<>();
        String sql = """
            SELECT BalanceID, CotizacionNo, MontoTotal, FechaRegistro
            FROM BalanceEconomico
            WHERE FechaRegistro BETWEEN ? AND ?
        """;

        try (Connection conn = CAD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(inicio));
            ps.setDate(2, java.sql.Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BalanceEconomico b = new BalanceEconomico();
                    b.setBalanceID(rs.getInt("BalanceID"));
                    b.setCotizacionNo(rs.getString("CotizacionNo"));
                    b.setMontoTotal(rs.getBigDecimal("MontoTotal"));
                    b.setFechaRegistro(rs.getDate("FechaRegistro").toLocalDate());
                    lista.add(b);
                }
            }
        }
        return lista;
    }
    public List<BalanceEconomico> obtenerBalanceDiario(LocalDate inicio, LocalDate fin) throws SQLException {
    List<BalanceEconomico> lista = new ArrayList<>();
    String sql = """
        SELECT CAST(FechaRegistro AS DATE) AS Fecha, SUM(MontoTotal) AS TotalDia
        FROM BalanceEconomico
        WHERE FechaRegistro BETWEEN ? AND ?
        GROUP BY CAST(FechaRegistro AS DATE)
        ORDER BY Fecha ASC
    """;

    try (Connection conn = CAD.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setDate(1, java.sql.Date.valueOf(inicio));



        ps.setDate(2, java.sql.Date.valueOf(fin));
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BalanceEconomico b = new BalanceEconomico();
                b.setFechaRegistro(rs.getDate("Fecha").toLocalDate());
                b.setMontoTotal(rs.getBigDecimal("TotalDia"));
                lista.add(b);
            }
        }
    }
    return lista;
}

}
