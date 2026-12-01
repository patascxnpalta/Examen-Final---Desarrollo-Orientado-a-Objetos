package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.conexion.ConexionBD;
import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.dao.ReservaDAO;
import cl.duoc.fotolumen.dao.PersistenciaException;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.sql.PreparedStatement;

// Se implementa ReservaDao para base de datos
public class ReservaMySQLDAO implements ReservaDAO {

    private static final int ID_TIPO_PRODUCTO = 1;
    private static final int ID_TIPO_RETRATO = 2;


    private static final String SQL_SELECT_TODO =
            "SELECT c.id, t.descripcion AS tipo"
            + "FROM reserva r"
            + "INNER JOIN tipo_Reserva"
            + "ON c.id_tipo = t.id_tipo"
            + "ORDER BY m.id";

    // Consulta todas las reservas de la Base de Datos,
    // convirtiéndolas en objetos (de los subtipos
    // 'Retrato' o 'Producto')
    @Override
    public List<ReservaFoto> obtenerTodos() throws PersistenciaException {
        List<ReservaFoto> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearReserva(rs));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener todos los cursos", e);
        }

        return lista;
    }

    //Lo creare post ventana
    private ReservaFoto crearReserva(ResultSet rs) {
        return null;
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
