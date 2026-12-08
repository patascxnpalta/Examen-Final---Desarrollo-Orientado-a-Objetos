package cl.duoc.fotolumen.dao;

import cl.duoc.fotolumen.conexion.ConexionBD;
import cl.duoc.fotolumen.model.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySQLDAO implements ClienteDao {

    private static final String SQL_SELECT_TODO =
            "SELECT codigo, nombre, correo "
            + "FROM cliente "
            + "ORDER BY codigo";

    private static final String SQL_SELECT_POR_CODIGO =
            "SELECT codigo, nombre, correo "
            + "FROM cliente "
            + "WHERE codigo = ?";

    private static final String SQL_INSERT =
            "INSERT INTO cliente (codigo, nombre, correo) VALUES (NULL, ?, ?)";

    private static final String SQL_ACTUALIZAR_CODIGO =
            "UPDATE cliente SET codigo = ? "
            + "WHERE id_cliente = ?";

    private static final String SQL_UPDATE =
            "UPDATE cliente SET nombre = ?, correo = ? WHERE codigo = ?";

    private static final String SQL_DELETE =
            "DELETE FROM cliente WHERE codigo = ?";

    private static final String SQL_CONTAR_RESERVAS =
            "SELECT COUNT(*) "
                    + "FROM reserva_foto r "
                    + "INNER JOIN cliente c ON r.id_cliente = c.id_cliente "
                    + "WHERE c.codigo = ?";

    // Consulta todos los clientes de la Base de Datos,
    // convirtiéndolos en objetos
    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearCliente(rs));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener todos los clientes", e);
        }

        return lista;
    }

    // Consulta entre los clientes de la Base de Datos
    // Busca por codigo
    @Override
    public Cliente obtenerClientes(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_POR_CODIGO)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearCliente(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener cliente" + codigo, e);
        }

    }


    @Override
    public void inserta(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, cliente.getNombre());
                ps.setString(2, cliente.getCorreo());

                ps.executeUpdate();

                String codigo;
                // Obtener ID de MySQL
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("ERROR: No se pudo generar el código del cliente.");
                    }
                    int id = rs.getInt(1);
                    // Generar código
                    codigo = String.format("ENT-%04d", id);

                    // Actualización código
                    try (PreparedStatement psCodigo = con.prepareStatement(SQL_ACTUALIZAR_CODIGO)) {
                        psCodigo.setString(1, codigo);
                        psCodigo.setInt(2, id);
                        if (psCodigo.executeUpdate() == 0) {
                            throw new SQLException("ERROR: No se pudo actualizar el código del cliente.");
                        }
                    }
                }

                con.commit();
                // Guardar código en objeto Cliente
                cliente.setCodigo(codigo);

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            e.printStackTrace();
            throw new PersistenciaException("No se pudo registrar el cliente: ya existe un cliente con esos datos", e);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("Error al insertar el cliente", e);
        }

    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No existe el cliente con código " + cliente.getCodigo());
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {

        String query = "DELETE FROM cliente WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement del = conexion.prepareStatement(query)) {

            del.setString(1, codigo);
            int filas = del.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No existe el cliente con código " + codigo);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            // La FK reserva.id_cliente impide borrar un cliente que tiene reservas
            throw new PersistenciaException(
                    "No se puede eliminar el cliente " + codigo + ": tiene reservas asociadas", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el cliente", e);
        }
    }

    // Verifica si el cliente tiene reservas asociadas
    @Override
    public boolean tieneReservas(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            return contarReservas(con, codigo) > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar las reservas del cliente " + codigo, e);
        }
    }


    private int contarReservas(Connection con, String codigo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_CONTAR_RESERVAS)) {
            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Cliente crearCliente(ResultSet rs) throws SQLException{
        return  new Cliente(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo"));
    }
}
