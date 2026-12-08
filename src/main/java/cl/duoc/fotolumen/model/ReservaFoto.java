package cl.duoc.fotolumen.model;

public abstract class ReservaFoto {

    //atributos
    private int id;
    private String codigo;
    private int cantSesiones;
    private String estado;
    private Cliente cliente;

    // Constructor
    public ReservaFoto(String codigo, int cantSesiones,
                       String estado, Cliente cliente) {
        // Código no puede estar vacío mientras se registra
        if (codigo != null && !codigo.trim().isEmpty()){
            setCodigo(codigo);
        }

        setCantSesiones (cantSesiones);
        setEstado (estado);
        setCliente (cliente);
    }

    // Crear reserva sin código inical (luego se genera al conectarse con la BD)
    public ReservaFoto(int cantSesiones, String estado, Cliente cliente) {
        this(null,cantSesiones, estado, cliente);
    }


    //Getter & Setter : reglas de negocio
    public int getId(){
        return id;
    }

    public void setId(int id) {
        if(id<0){
            throw new IllegalArgumentException("ERROR: el ID no puede ser negativo.");
        } this.id = id;
    }


    public String getCodigo(){
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = validarCodigo(codigo);
    }

    public String validarCodigo(String codigo) {
        if (codigo == null){
            throw new IllegalArgumentException("ERROR: El código de la reserva no puede quedar vacío, es obligatorio.");
        }
        String limpio = codigo.trim();
        if(!limpio.matches("FOT-\\d{4}")){
            throw new IllegalArgumentException("ERROR: El código de reserva debe de tener formato FOT-001"+
                    "(DEBE INICIAR con FOT- acompañado de un número de 4 dígitos");
        }
        return limpio;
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
            throw new IllegalArgumentException("Error: El estado no puede ser vacío, es obligatorio");
        }
        String limpio = estado.trim().toLowerCase();

        switch (limpio) {
            case "pendiente" -> this.estado = "Pendiente";
            case "en proceso" -> this.estado = "En proceso";
            case "finalizada" -> this.estado = "Finalizada";

            default -> throw new IllegalArgumentException("Error: Estado no válido.");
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

    // Métodos abstractos
    public abstract String getTipo();
    public abstract double calcularValor();
    public abstract String obtenerDatos();



}
