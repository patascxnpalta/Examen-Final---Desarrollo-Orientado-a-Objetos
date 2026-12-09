
package cl.duoc.fotolumen.repository;

import cl.duoc.fotolumen.dao.ReservaDAO;
import cl.duoc.fotolumen.dao.ReservaMySQLDAO;
import cl.duoc.fotolumen.dao.PersistenciaException;
import cl.duoc.fotolumen.model.ReservaFoto;

import java.util.List;
import java.util.Objects;

public class ReservaRepository {

    // ReservaRepository
    private final ReservaDAO reservaDAO;

    public ReservaRepository() {
        this.reservaDAO = new ReservaMySQLDAO();
    }

    public ReservaRepository(ReservaDAO reservaDAO) {
        this.reservaDAO = Objects.requireNonNull(reservaDAO);
    }

    public List<ReservaFoto> obtenerTodos() throws PersistenciaException {
        return reservaDAO.obtenerTodos();
    }

    public ReservaFoto obtenerReserva(String codigo) throws PersistenciaException {
        return reservaDAO.obtenerReserva(codigo);
    }

    public void inserta(ReservaFoto reserva) throws PersistenciaException {
        validarLimiteReservas(reserva, null);
        reservaDAO.inserta(reserva);
    }

    public void actualizar(ReservaFoto reserva) throws PersistenciaException {
        validarAvanceEstado(reserva);

        validarLimiteReservas(reserva, reserva.getCodigo());

        reservaDAO.actualizar(reserva);

    }

    public void eliminar(String codigo) throws PersistenciaException {
        reservaDAO.eliminar(codigo);
    }

    private void validarLimiteReservas(
            ReservaFoto reserva,
            String codigoExcluir
    ) throws PersistenciaException {

        String codigoCliente = reserva.getCliente().getCodigo();
        int cantidadReservas = 0;

        for (ReservaFoto existente : reservaDAO.obtenerTodos()) {
            boolean mismoCliente = existente.getCliente().getCodigo()
                    .equals(codigoCliente);
            boolean esOtraReserva = codigoExcluir == null
                    || !existente.getCodigo().equals(codigoExcluir);
            if (mismoCliente && esOtraReserva) {
                cantidadReservas++;
            }
        }
        if (cantidadReservas >= 5) {
            throw new IllegalArgumentException(
                    "El cliente ya tiene el máximo de 5 reservas registradas."
            );
        }
    }

    // Método para ayudar a inicializar en "Pendiente" y que se avance al siguiente estado
    // y que nos e pueda retroceder al anterior estado
    private void validarAvanceEstado(ReservaFoto reserva) throws PersistenciaException {

        ReservaFoto reservaActual = null;

        // Buscar la reserva que se quiere modificar
        for (ReservaFoto actual : reservaDAO.obtenerTodos()) {
            if (actual.getCodigo().equals(reserva.getCodigo())) {
                reservaActual = actual;
                break;
            }
        }

        if (reservaActual == null) {
            throw new IllegalArgumentException("No se encontró la reserva que desea modificar.");
        }
        String estadoActual = reservaActual.getEstado();
        String nuevoEstado = reserva.getEstado();

        // Permitir conservar el estado actual
        if (nuevoEstado.equals(estadoActual)) {return;}

        // Determinar cuál es el único estado al que puede avanzar
        String siguienteEstado = null;

        switch (estadoActual) {
            case "Pendiente":
                siguienteEstado = "En proceso";
                break;
            case "En proceso":
                siguienteEstado = "Finalizada";
                break;
            case "Finalizada":
                siguienteEstado = null;
                break;
        }

        // Rechazar cualquier cambio que no sea al siguiente estado
        if (siguienteEstado == null || !nuevoEstado.equals(siguienteEstado)) {
            throw new IllegalArgumentException(
                    "No puede retroceder ni saltarse estados. "
                            + "Solo puede avanzar al siguiente estado."
            );
        }
    }

}

