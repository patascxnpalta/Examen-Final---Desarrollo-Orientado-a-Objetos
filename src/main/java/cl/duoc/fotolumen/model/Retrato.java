package main.java.cl.duoc.fotolumen.model;
import main.java.cl.duoc.fotolumen.model.ReservaFoto;
import main.java.cl.duoc.fotolumen.model.Resumible;
import main.java.cl.duoc.fotolumen.model.Cliente;

public class Retrato extends ReservaFoto implements Resumible{
    // atributos
    private int personas;
    private String fondo;

    // Constructor


    public Retrato(String codigo, String descripcion, int cantSesiones, String estado,
                   Cliente cliente, int personas, String fondo) {
        super(codigo, descripcion, cantSesiones, estado, cliente);
        setPersonas(personas);
        setFondo(fondo);
    }

    // Getter & Setter : reglas de negocio
    public int getPersonas() {
        return personas;
    }

    public void setPersonas(int personas) {
        if (personas < 1 || personas >500)
            throw new IllegalArgumentException("ERROR: La cantidad de personas debe estar entre mínimo 1 y máximo 500.");
        this.personas = personas;
    }

    public String getFondo() {
        return fondo;
    }

    public void setFondo(String fondo) {
        if (fondo == null) {
            throw new IllegalArgumentException("ERROR: El fondo no puede ser nulo.");
        } String normalizado = fondo.trim().toLowerCase();
        if (!normalizado.equals("simple") && !normalizado.equals("especial")) {
            throw new IllegalArgumentException("ERROR: Tipo de fondo no válido,  debe ser simple o especial");
        }
        this.fondo = normalizado;
    }

    private int obtenerTarifaFondo(){
        return "especial".equals(fondo) ? 150:50;       // hace un if else, si es especial -> $150, sino $50
    }

    // Métodos heredados


    @Override
    public String getTipo() {
        return "Retrato";
    }

    @Override
    public double calcularValor() {
        return getCantSesiones() * (double) personas * obtenerTarifaFondo();
    }

    @Override
    public String obtenerResumen() {
        return "Código : " + getCodigo() +"\n"
                + "Tipo: " + getTipo()+"\n"
                + "Cliente: " + getCliente().getNombre()+"\n"
                + "Cantidad de personas: " + personas+"\n"
                + "Fondo: " + fondo+"\n"
                + "Sesiones: " + getCantSesiones()+"\n"
                + "Estado: " + getEstado()+"\n"
                + "Valor total: $" + calcularValor();
    }

}
