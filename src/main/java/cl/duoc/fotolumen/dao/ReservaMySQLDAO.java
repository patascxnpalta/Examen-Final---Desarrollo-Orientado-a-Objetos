package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.conexion.ConexionBD;
import cl.duoc.fotolumen.model.Cliente;
import cl.duoc.fotolumen.model.Producto;
import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.dao.ReservaDAO;
import cl.duoc.fotolumen.dao.PersistenciaException;
import cl.duoc.fotolumen.model.Retrato;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

// Se implementa ReservaDao para base de datos
public class ReservaMySQLDAO implements ReservaDAO {
    private static final int ID_TIPO_PRODUCTO = 1;
    private static final int ID_TIPO_RETRATO = 2;

    private static final String SQL_SELECT_BASE =
            "SELECT r.id, r.codigo, r.descripcion, r.cant_sesiones, r.estado, r.id_tipo, "
                    + "r.personas, r.fondo, r.escala, r.edicion, "
                    + "c.codigo AS cliente_codigo, c.nombre AS cliente_nombre, c.correo AS cliente_correo "
                    + "FROM reserva r "
                    + "INNER JOIN cliente c ON r.id_cliente = c.id ";


    private static final String SQL_SELECT_TODO =
            SQL_SELECT_BASE + "ORDER BY r.id";

    private static final String SQL_SELECT_POR_CODIGO =
            SQL_SELECT_BASE + "WHERE r.codigo = ?";

    private static final String SQL_INSERT =
            "INSERT INTO reserva (codigo, descripcion, cant_sesiones, estado, id_cliente, id_tipo, "
                    + "personas, fondo, escala, edicion) "
                    + "VALUES (?, ?, ?, ?, (SELECT id FROM cliente WHERE codigo = ?), ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE reserva SET descripcion = ?, cant_sesiones = ?, estado = ?, "
                    + "id_cliente = (SELECT id FROM cliente WHERE codigo = ?), "
                    + "personas = ?, fondo = ?, escala = ?, edicion = ? "
                    + "WHERE codigo = ?";

    private static final String SQL_DELETE =
            "DELETE FROM reserva WHERE id = ?";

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
            throw new PersistenciaException("Error al obtener todas las reservas", e);
        }

        return lista;
    }
    // Consulta entre las reservas de la Base de Datos
    // Busca por codigo
    @Override
    public ReservaFoto obtenerReserva(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_POR_CODIGO)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearReserva(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener la reserva " + codigo, e);
        }
    }

    // Inserta nueva reserva 'Retrato' o 'Producto'
    @Override
    public void inserta(ReservaFoto reservaFoto) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, reservaFoto.getCodigo());
            ps.setString(2, reservaFoto.getDescripcion());
            ps.setInt(3, reservaFoto.getCantSesiones());
            ps.setString(4, reservaFoto.getEstado());
            ps.setString(5, reservaFoto.getCliente().getCodigo());
            ps.setInt(6, obtenerIdTipo(reservaFoto));
            asignarCamposEspecificos(ps, reservaFoto, 7);

            ps.executeUpdate();

            // Recupera el id autogenerado y se lo asigna al objeto
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    reservaFoto.setId(keys.getInt(1));
                }
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            // código repetido o cliente inexistente (id_cliente NULL / FK)
            throw new PersistenciaException(
                    "No se pudo guardar la reserva " + reservaFoto.getCodigo()
                            + ": el código ya existe o el cliente no está registrado", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la reserva", e);
        }
    }


    // Actualiza los datos de una reserva existente a través
    // de su código
    @Override
    public void actualizar(ReservaFoto reservaFoto) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, reservaFoto.getDescripcion());
            ps.setInt(2, reservaFoto.getCantSesiones());
            ps.setString(3, reservaFoto.getEstado());
            ps.setString(4, reservaFoto.getCliente().getCodigo());
            asignarCamposEspecificos(ps, reservaFoto, 5);   // usa los parámetros 5 al 8
            ps.setString(9, reservaFoto.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No existe la reserva con código " + reservaFoto.getCodigo());
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar la reserva: el cliente no está registrado", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la reserva", e);
        }
    }

    // Elimina la reserva asociada al código indicado de la Base de Datos
    @Override
    public void eliminar(String codigo) throws PersistenciaException {

        String query = "DELETE FROM reserva WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement del = conexion.prepareStatement(query)) {

            del.setString(1, codigo);
            int filas = del.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No existe la reserva con código " + codigo);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la reserva", e);
        }
    }

    private ReservaFoto crearReserva(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("cliente_codigo"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_correo"));

        int idTipo = rs.getInt("id_tipo");
        ReservaFoto reserva;
        if (idTipo == ID_TIPO_RETRATO) {
            reserva = new Retrato(
                    rs.getString("codigo"),
                    rs.getString("descripcion"),
                    rs.getInt("cant_sesiones"),
                    rs.getString("estado"),
                    cliente,
                    rs.getInt("personas"),
                    rs.getString("fondo"));
        } else if (idTipo == ID_TIPO_PRODUCTO) {
            reserva = new Producto(
                    rs.getString("codigo"),
                    rs.getString("descripcion"),
                    rs.getInt("cant_sesiones"),
                    rs.getString("estado"),
                    cliente,
                    rs.getString("escala"),
                    rs.getString("edicion"));
        } else {
            throw new SQLException("Tipo de reserva desconocido: " + idTipo);
        }

        reserva.setId(rs.getInt("id"));
        reserva.setEstado(rs.getString("estado"));   // el constructor siempre deja "Pendiente"
        return reserva;
    }

    private void asignarCamposEspecificos(PreparedStatement ps, ReservaFoto reserva, int inicio)
            throws SQLException {

        if (reserva instanceof Retrato retrato) {
            ps.setInt(inicio, retrato.getPersonas());
            ps.setString(inicio + 1, retrato.getFondo());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
        } else if (reserva instanceof Producto producto) {
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, producto.getEscala());
            ps.setString(inicio + 3, producto.getEdicion());
        } else {
            throw new SQLException("Subtipo de reserva no soportado");
        }
    }

    private int obtenerIdTipo(ReservaFoto reserva) {
        if (reserva instanceof Retrato) {
            return ID_TIPO_RETRATO;
        }
        return ID_TIPO_PRODUCTO;
    }

}
