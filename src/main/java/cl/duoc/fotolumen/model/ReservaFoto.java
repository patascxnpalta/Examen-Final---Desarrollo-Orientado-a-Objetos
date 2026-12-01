package main.java.cl.duoc.fotolumen.model;

import main.java.cl.duoc.fotolumen.model.Cliente;

public abstract class ReservaFoto {

    //atributos
    private int id;
    private final String codigo;
    private String descripcion;
    private int cantSesiones;
    private String estado;
    private Cliente cliente;

    // Constructor

    public int getId() {
        return id;
    }
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public ReservaFoto(String codigo, String descripcion, int cantSesiones,
                       String estado, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        setDescripcion (descripcion);
        setCantSesiones (cantSesiones);
        this.estado = "Pendiente";
        setCliente (cliente);
    }

    //Getter & Setter : reglas de negocio
    public String validarCodigo(String codigo) {
        if (codigo == null){
            throw new IllegalArgumentException("ERROR: El código de la reserva no puede quedar vacío, es obligatorio.");
        }
        String limpio = codigo.trim();
        if(!limpio.startsWith("FOT-") || limpio.length() !=8) {
            throw new IllegalArgumentException("ERROR: El código de reserva debe de tener formato FOT-001"+
                    "(DEBE INICIAR con FOT- acompañado de un número de 4 dígitos");
        }
        String numeros = limpio.substring(4);
        for (int i = 0; i < numeros.length(); i++){
            if(Character.isDigit(numeros.charAt(i))) {
                throw new IllegalArgumentException("ERROR: El código de reserva debe de tener formato FOT-001"+
                        "(FOT- DEBE de ir ACOMPAÑADO de un número de 4 dígitos");
            }
        }
        return limpio;
    }

    public String getCodigo(){
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if(descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("ERROR: la descripción de la reserva no puede ser vacía, es obligatoria");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantSesiones() {
        return cantSesiones;
    }

    public void setCantSesiones(int cantSesiones) {
        if (cantSesiones < 1 || cantSesiones > 100) {
            throw new IllegalArgumentException("ERROR: la cantidad de sesiones debe estar entre 1 y 100.");
        }
        this.cantSesiones = cantSesiones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado== null) {
            throw new IllegalArgumentException("ERROR: El estado no puede ser vacío, es obligatorio");
        }
        String limpio = estado.trim();
        if (!limpio.equalsIgnoreCase("Pendiente")
                && !limpio.equalsIgnoreCase("En proceso")
                && !limpio.equalsIgnoreCase("Finalizada")) {
            throw new IllegalArgumentException("ERROR: el estado debe ser Pendiente, En proceso o Finalizada.");
        }
        if (limpio.equalsIgnoreCase("Pendiente")){
            this.estado="Pendiente";
        }else if (limpio.equalsIgnoreCase("En proceso")) {
            this.estado="En proceso";
        } else {
            this.estado="Finalizada";
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("ERROR:la reserva debe de estar asociada a un cliente.");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();
    public abstract double calcularValor();

    @Override
    public String toString() {
        return "ReservaFoto{" +
                "codigo='" + codigo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", cantSesiones=" + cantSesiones +
                ", estado='" + estado + '\'' +
                ", cliente=" + cliente +
                '}';
    }
}
