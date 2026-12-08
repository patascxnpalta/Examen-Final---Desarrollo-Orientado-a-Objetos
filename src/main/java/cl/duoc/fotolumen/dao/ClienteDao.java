package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.model.Cliente;
import cl.duoc.fotolumen.dao.PersistenciaException;
import java.util.List;

public interface ClienteDao {

    // Obtiene TODOS los Clientes registradas, lanza PersinciaException si el acceso a datos falla
    List<Cliente> obtenerTodos() throws PersistenciaException;

    // Obtiene los Clientes que coincidan con el codigo
    static Cliente obtenerClientes(String codigo) throws PersistenciaException {
        return null;
    }

    // Guarda en la fuente de datos los clientes nuevos
    void inserta(Cliente cliente) throws PersistenciaException;

    // Actualiza tanto nombre como correo del cliente
    void actualizar(Cliente cliente) throws PersistenciaException;

    // Indica si el cliente tiene al menos una reserva asociada (sin importar su estado)
    static boolean tieneReservas(String codigo) throws PersistenciaException {
        return false;
    }

    // Elimina el cliente que coincida con el codigo indicado
    static void eliminar(String codigo) throws PersistenciaException {
    }
}
