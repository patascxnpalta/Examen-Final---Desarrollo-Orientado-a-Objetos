package main.java.cl.duoc.fotolumen.dao;

import java.io.Serial;

// Excepción checked para errores de acceso o consulta en la capa de persistencia (DAO)
public class PersistenciaException extends Exception {

    // Identificador de versión para la serialización de la excepción
    @Serial
    private static final long serialVersionUID = 1L;

    //Crea la excepción más un mensaje del error
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    //Crea la excepción más un mensaje del error y la causa
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);

    }
}