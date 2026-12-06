package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.dao.PersistenciaException;
import java.util.List;

public interface ReservaDAO {

    // Obtiene TODAS las reservas registradas, lanza PersinciaException si el acceso a datos falla
    List<ReservaFoto> obtenerTodos() throws PersistenciaException;

    // Obtiene las reservas registradas que coincidan con el codigo
    ReservaFoto obtenerReserva(String codigo) throws PersistenciaException;

    // Guarda en la fuente de datos la reserva nueva
    void inserta(ReservaFoto reservaFoto) throws PersistenciaException;

    // Actualiza los datos de una reserva ya existente
    void actualizar(ReservaFoto reservaFoto) throws PersistenciaException;

    // Elimina la reserva asociada al código que se indique
    void eliminar(String codigo) throws PersistenciaException;
}
