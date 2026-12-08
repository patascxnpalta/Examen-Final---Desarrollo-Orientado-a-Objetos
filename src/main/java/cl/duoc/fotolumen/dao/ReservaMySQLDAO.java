package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.conexion.ConexionBD;
import cl.duoc.fotolumen.model.Cliente;
import cl.duoc.fotolumen.model.Producto;
import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.model.Retrato;


import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

// Se implementa ReservaDao para base de datos
public class ReservaMySQLDAO implements ReservaDAO {

    // Consulta para recuperar reservas y sus clientes asociados
    private static final String SQL_SELECT_BASE =
            "SELECT r.id_reserva, r.codigo, r.tipo_reserva, r.cantidad_sesiones, r.estado, r.cantidad_personas, "
                    + "r.fondo, r.escala, r.edicion, "
                    + "c.codigo AS cliente_codigo, c.nombre AS cliente_nombre, c.correo AS cliente_correo "
                    + "FROM reserva_foto r "
                    + "INNER JOIN cliente c ON r.id_cliente = c.id_cliente ";


    // Obtener todas las reservas
    private static final String SQL_SELECT_TODO =
            SQL_SELECT_BASE + "ORDER BY r.id_reserva";

    // obtener reserva por su código
    private static final String SQL_SELECT_POR_CODIGO =
            SQL_SELECT_BASE + "WHERE r.codigo = ?";

    // Insertar reserva
    private static final String SQL_INSERT =
            "INSERT INTO reserva_foto (codigo, id_cliente, tipo_reserva, cantidad_sesiones, estado, cantidad_personas, "
                    + "fondo, escala, edicion) "
                    + "VALUES (?, (SELECT id_cliente FROM cliente WHERE codigo = ?), ?, ?, ?, ?, ?, ?, ?)";

    // Actualizar reserva
    private static final String SQL_UPDATE =
            "UPDATE reserva_foto SET id_cliente = (SELECT id_cliente FROM cliente WHERE codigo = ?), "
                    +"tipo_reserva = ?, cantidad_sesiones= ?, estado = ?,"
                    + "cantidad_personas = ?, fondo = ?, escala = ?, edicion = ? "
                    + "WHERE codigo = ?";

    // Eliminar reserva
    private static final String SQL_DELETE =
            "DELETE FROM reserva_foto WHERE codigo = ?";

    // Consulta todas las reservas de la Base de Datos,
    // convirtiéndolas en objetos (de los subtipos
    // 'Retrato' o 'Producto')
    @Override
    public List<ReservaFoto> obtenerTodos() throws PersistenciaException {
        List<ReservaFoto> reservas = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reservas.add(crearReserva(rs));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener todas las reservas", e);
        }

        return reservas;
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
        // código temporal para insertar antes de conocer el ID
        String codigoTemporal = UUID.randomUUID().toString().substring(0,8);

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            // código temporal
            ps.setString(1, codigoTemporal);
            // código cliente
            ps.setString(2, reservaFoto.getCliente().getCodigo());
            // datos generales
            ps.setString(3, reservaFoto.getTipo());
            ps.setInt(4, reservaFoto.getCantSesiones());
            ps.setString(5, reservaFoto.getEstado());

            // Atributos específicos de cada subtipo
            asignarCamposEspecificos(ps, reservaFoto, 6);

            ps.executeUpdate();

            // Recupera el id autogenerado y se lo asigna al objeto
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    // Generar código definitivo
                    String codigoFinal = String.format("FOT-%04d", idGenerado);
                    //Actualizar código en la BD
                    String sqlCodigo = "UPDATE reserva_foto SET codigo = ? WHERE id_reserva = ?";

                    try (PreparedStatement psCodigo = con.prepareStatement(sqlCodigo)) {
                        psCodigo.setString(1, codigoFinal);
                        psCodigo.setInt(2, idGenerado);
                        psCodigo.executeUpdate();
                    }
                    // Asignar ID y código definitivo al objeto
                    reservaFoto.setId(idGenerado);
                    reservaFoto.setCodigo(codigoFinal);

                }else {
                    throw new PersistenciaException("ERROR: no se pudo recuperar el ID generado.");
                }
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            // código repetido o cliente inexistente (id_cliente NULL / FK)
            throw new PersistenciaException("ERROR: no se pudo guardar la reserva, verifique que el cliente exista.", e);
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

            // Cliente relacionado
            ps.setString(1, reservaFoto.getCliente().getCodigo());
            // Datos generales
            ps.setString(2, reservaFoto.getTipo());
            ps.setInt(3, reservaFoto.getCantSesiones());
            ps.setString(4, reservaFoto.getEstado());
            // Atributos específicos
            asignarCamposEspecificos(ps,reservaFoto, 5); // usa los parámetros 5 al 8
            // Identificar reserva a actualizar
            ps.setString(9, reservaFoto.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No existe la reserva con código " + reservaFoto.getCodigo());
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar la reserva: el cliente no está registrado", e);
        } catch (PersistenciaException e) {
            throw new PersistenciaException("Error al actualizar la reserva, verifique que el cliente exista", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la reserva.", e);
        }
    }

    // Elimina la reserva asociada al código indicado de la Base de Datos
    @Override
    public void eliminar(String codigo) throws PersistenciaException {

        String query = "DELETE FROM reserva_foto WHERE codigo = ?";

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
        // Recuperar datos de cliente
        Cliente cliente = new Cliente(
                rs.getString("cliente_codigo"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_correo"));

        int id = rs.getInt("id_reserva");
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_reserva");
        int sesiones = rs.getInt("cantidad_sesiones");
        String estado = rs.getString("estado");

        ReservaFoto reservaFoto;
        // Creación objeto según subtipo
        if (tipo.equals("Retrato")) {
            int personas = rs.getInt("cantidad_personas");
            String fondo = rs.getString("fondo");
            reservaFoto = new Retrato(codigo,sesiones, estado, cliente, personas, fondo);

        } else if (tipo.equals("Producto")) {
            String escala = rs.getString("escala");
            String edicion = rs.getString("edicion");
            reservaFoto = new Producto(codigo,sesiones,estado,cliente,escala,edicion);
        }else {
            throw new SQLException("Tipo de reserva desconocido: "+ tipo);
        }
        reservaFoto.setId(id);
        reservaFoto.setEstado(rs.getString("estado"));      // constructor recupera el estado
        return reservaFoto;

    }

    private void asignarCamposEspecificos(PreparedStatement ps, ReservaFoto reservaFoto, int inicio)
            throws SQLException {

        if (reservaFoto instanceof Retrato retrato) {
            ps.setInt(inicio, retrato.getPersonas());
            ps.setString(inicio + 1, retrato.getFondo());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
        } else if (reservaFoto instanceof Producto producto) {
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, producto.getEscala());
            ps.setString(inicio + 3, producto.getEdicion());
        } else {
            throw new SQLException("Subtipo de reserva no soportado");
        }
    }


}
