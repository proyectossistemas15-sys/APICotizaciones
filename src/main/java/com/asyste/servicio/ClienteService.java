package com.asyste.servicio;

import com.asyste.datos.Clientes;
import com.asyste.entidad.Cliente;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class ClienteService {

    @Inject
    Clientes clientesRepo;

    public List<Cliente> listarClientes() {
        return clientesRepo.listarTodos();
    }

    public Cliente obtenerCliente(String nit) {
        return clientesRepo.obtenerPorNit(nit);
    }

    public boolean crearCliente(Cliente cliente) {
        return clientesRepo.agregar(cliente);
    }

    public boolean actualizarCliente(Cliente cliente) {
        return clientesRepo.actualizar(cliente);
    }

    public boolean eliminarCliente(String nit) {
        return clientesRepo.eliminar(nit);
    }
}
