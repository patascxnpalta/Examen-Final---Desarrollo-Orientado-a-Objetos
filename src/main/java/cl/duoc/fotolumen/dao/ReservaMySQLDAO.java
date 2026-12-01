package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.conexion.ConexionBD;
import cl.duoc.fotolumen.model.ReservaFoto;

import java.sql.Connection;
import java.util.List;

import java.sql.PreparedStatement;
import javax.swing.*;
import java.sql.*;
import java.util.*;

// Se implementa ReservaDao para base de datos
public class ReservaMySQLDAO implements ReservaDAO {

    // Consulta todas las reservas de la Base de Datos,
    // convirtiéndolas en objetos (de los subtipos
    // 'Retrato' o 'Producto')
    @Override
    public List<ReservaFoto> obtenerTodos() throws PersistenciaException {
        return List.of();
    }

    // Inserta nueva reserva 'Retrato' o 'Producto'
    @Override
    public void inserta(ReservaFoto reservaFoto) throws PersistenciaException {

    }

    // Actualiza los datos de una reserva existente a través
    // de su código
    @Override
    public void actualizar(ReservaFoto reservaFoto) throws PersistenciaException {
    }

    // Elimina la reserva asociada al código indicado de la Base de Datos
    @Override
    public void eliminar(int codigo) throws PersistenciaException {

        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "DELETE FROM reservas WHERE codigo=?";
            PreparedStatement del = conexion.prepareStatement(query);
            del.setInt(1, codigo);
            del.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al eliminar reserva"+ e.getMessage());
        }
    }
}
