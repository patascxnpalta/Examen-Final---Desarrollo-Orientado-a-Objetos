
package cl.duoc.fotolumen.repository;

import cl.duoc.fotolumen.dao.ClienteDao;
import cl.duoc.fotolumen.dao.ClienteMySQLDAO;
import cl.duoc.fotolumen.dao.PersistenciaException;
import cl.duoc.fotolumen.model.Cliente;

import java.util.List;

public class ClienteRepository {

    private final ClienteDao clienteDao;

    public ClienteRepository() {
        this.clienteDao = new ClienteMySQLDAO();
    }

    public List<Cliente> obtenerTodos() throws PersistenciaException {
        return clienteDao.obtenerTodos();
    }

    public Cliente obtenerClientes(String codigo) throws PersistenciaException {
        return clienteDao.obtenerClientes(codigo);
    }

    public void inserta(Cliente cliente) throws PersistenciaException {
        clienteDao.inserta(cliente);
    }

    public void actualizar(Cliente cliente) throws PersistenciaException {
        clienteDao.actualizar(cliente);
    }

    public boolean tieneReservas(String codigo) throws PersistenciaException {
        return clienteDao.tieneReservas(codigo);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        clienteDao.eliminar(codigo);
    }
}

