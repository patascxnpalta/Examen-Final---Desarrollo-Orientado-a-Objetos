package main.java.cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.model.Cliente;
import cl.duoc.fotolumen.model.Producto;
import cl.duoc.fotolumen.model.Retrato;
//import cl.duoc.fotolumen.conexion.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDaoMySQL implements ReservaDao {

    @Override
    public List<ReservaFoto> obtenerTodos() throws PersistenciaException {
        return List.of();
    }

    @Override
    public void inserta(ReservaFoto reservaFoto) throws PersistenciaException {

    }

    @Override
    public void actualizar(ReservaFoto reservaFoto) throws PersistenciaException {

    }

    @Override
    public void eliminar(int codigo) throws PersistenciaException {

    }
}
