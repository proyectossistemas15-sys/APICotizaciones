package com.asyste.servicio;

import com.asyste.entidad.CondicionServicio;
import com.asyste.entidad.CotizacionDetalleDTO;
import com.asyste.datos.CondicionServicioDAO;
import com.asyste.datos.CotizacionDAO;
import com.asyste.datos.CotizacionConsultaDAO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.sql.SQLException;
import java.util.List;


@ApplicationScoped
public class CotizacionService {

    @Inject
    CondicionServicioDAO condicionDAO;

    @Inject
    CotizacionDAO cotizacionDAO;

    @Inject
    CotizacionConsultaDAO consultaDAO;  

    public CotizacionDetalleDTO obtenerDetalle(String cotizacionNo) throws SQLException {
        return consultaDAO.obtenerDetalleCotizacion(cotizacionNo);  
    }

    public List<CondicionServicio> obtenerCondiciones(String cotizacionNo, int plantillaID) {
    List<CondicionServicio> condiciones = condicionDAO.obtenerPorCotizacion(cotizacionNo);
    
    if (condiciones == null || condiciones.isEmpty()) {
        // Fallback: traer condiciones de plantilla
        condiciones = condicionDAO.obtenerPorPlantilla(plantillaID);
    }
    
    return condiciones;
}


    // Nuevo método que expone el listado básico de cotizaciones
    public List<CotizacionDetalleDTO> obtenerCotizacionesBasico() throws SQLException {
        return consultaDAO.obtenerCotizacionesBasico();
    }

   
    public List<CotizacionDetalleDTO> obtenerCotizacionesPorRango(String fechaInicio, String fechaFin) throws SQLException {
    return consultaDAO.obtenerCotizacionesPorRango(fechaInicio, fechaFin);
}
  
}
