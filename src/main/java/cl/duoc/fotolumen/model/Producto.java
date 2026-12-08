package cl.duoc.fotolumen.model;


public class Producto extends ReservaFoto implements Resumible{

    // Atributos
    private String escala;
    private String edicion;

    // Constructor

    public Producto(String codigo, int cantSesiones, String estado,
                    Cliente cliente, String escala, String edicion) {
        super(codigo, cantSesiones, estado, cliente);
        setEscala(escala);
        setEdicion(edicion);
    }
    // Para reservas nuevas sin código
    public Producto (int cantSesiones, String estado, Cliente cliente,
                     String escala, String edicion) {
        super (cantSesiones, estado,cliente);

        setEscala(escala);
        setEdicion(edicion);
    }

    // Getter & Setter : reglas de negocio

    public String getEscala() {
        return escala;
    }

    public void setEscala(String escala) {
        if (escala == null) {
            throw new IllegalArgumentException("ERROR: La escala no puede ser nula.");
        } String normalizada = escala.trim().toLowerCase();
        if(!normalizada.equals("pequeña") && !normalizada.equals("grande")) {
            throw new IllegalArgumentException("ERROR: Tipo de escala no válida, debe ser pequeña o grande");
        }
        this.escala = normalizada;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        if (edicion == null) {
            throw new IllegalArgumentException("ERROR: La edición no puede ser nula.");
        }String normalizada = edicion.trim().toLowerCase();
        if(!normalizada.equals("básica") && !normalizada.equals("avanzada")) {
            throw new IllegalArgumentException("ERROR: Tipo de edición no válida, debe ser básica o avanzada");
        }
        this.edicion = normalizada;
    }

    private int obtenerTarifaEscala(){
        return "grande".equals(escala) ? 3500:2000;
    }

    private int obtenerRecargoEdicion(){
        return "avanzada".equals(edicion) ? 500:0;
    }


    // Métodos heredados
    @Override
    public String getTipo() {
        return "Producto";
    }

    @Override
    public double calcularValor() {
        int valorPorSesion = obtenerTarifaEscala() + obtenerRecargoEdicion();
        return getCantSesiones() * (double) valorPorSesion;
    }

    @Override
    public String obtenerDatos() {
        return   "Tipo: " + getTipo() + ", "
                + "Sesiones: " + getCantSesiones() + ", "
                + "Escala: " + capitalizar(escala) + ", "
                + "Edición: " + capitalizar(edicion) + ", "
                + "Estado: " + getEstado();
    }

    @Override
    public String obtenerResumen() {
        return   "Código: " + getCodigo() + ", "
                + "Cliente: " + getCliente().getNombre() + ", "
                + obtenerDatos() + ", "
                + "Valor total:" + calcularValor();
    }

    // Deja en mayúscula la primera letra
    private String capitalizar(String texto) {
        return texto.substring(0,1).toUpperCase() + texto.substring(1);
    }




}
