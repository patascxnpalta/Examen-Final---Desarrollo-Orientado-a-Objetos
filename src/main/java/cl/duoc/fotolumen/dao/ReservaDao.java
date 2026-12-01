package main.java.cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.model.ReservaFoto;
import java.util.List;

public interface ReservaDao {

    List<cl.duoc.fotolumen.model.ReservaFoto> obtenerTodos() throws PersistenciaException;

    void inserta(ReservaFoto reservaFoto) throws PersistenciaException;

    void actualizar(ReservaFoto reservaFoto) throws PersistenciaException;

    void eliminar(int codigo) throws PersistenciaException;
}
