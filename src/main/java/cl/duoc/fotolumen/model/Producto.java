package main.java.cl.duoc.fotolumen.model;
import main.java.cl.duoc.fotolumen.model.Resumible;
import main.java.cl.duoc.fotolumen.model.ReservaFoto;
import main.java.cl.duoc.fotolumen.model.Cliente;

public class Producto extends ReservaFoto implements Resumible{

    // Atributos
    private String escala;
    private String edicion;

    // Constructor

    public Producto(String codigo, String descripcion, int cantSesiones, String estado,
                    Cliente cliente, String escala, String edicion) {
        super(codigo, descripcion, cantSesiones, estado, cliente);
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
        this.escala = escala;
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
        this.edicion = edicion;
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
    public String obtenerResumen() {
        return "Código: " + getCodigo() +"\n"
                + "Tipo: " + getTipo()+"\n"
                + "Cliente: " + getCliente().getNombre()+"\n"
                + "Escala: " + escala+"\n"
                + "Edición: " + edicion+"\n"
                + "Sesiones: " + getCantSesiones()+"\n"
                + "Estado: " + getEstado()+"\n"
                + "Valor total: $" + calcularValor();
    }



}
