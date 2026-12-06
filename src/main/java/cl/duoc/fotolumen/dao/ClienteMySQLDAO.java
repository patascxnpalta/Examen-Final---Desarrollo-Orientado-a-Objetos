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
            "INSERT INTO cliente (codigo, nombre, correo) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE cliente SET nombre = ?, correo = ?, WHERE codigo = ?";

    private static final String SQL_DELETE =
            "DELETE FROM cliente WHERE codigo = ?";

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        return List.of();
    }

    @Override
    public Cliente obtenerClientes(String codigo) throws PersistenciaException {
        return null;
    }

    @Override
    public void inserta(Cliente cliente) throws PersistenciaException {

    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {

    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {

    }
}
