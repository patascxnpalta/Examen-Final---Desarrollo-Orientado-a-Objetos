package cl.duoc.fotolumen.model;


public class Retrato extends ReservaFoto implements Resumible{
    // atributos
    private int personas;
    private String fondo;

    // Constructor

    public Retrato(String codigo, int cantSesiones, String estado,
                   Cliente cliente, int personas, String fondo) {
        super(codigo, cantSesiones, estado, cliente);
        setPersonas(personas);
        setFondo(fondo);
    }

    // Para reservas nuevas sin código
    public Retrato(int cantSesiones, String estado, Cliente cliente,
                   int personas, String fondo) {
        super(cantSesiones,estado,cliente);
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
    public String obtenerDatos() {
        return   "Tipo: " + getTipo() + ", "
                + "Sesiones: " + getCantSesiones() + ", "
                + "Personas: " + getPersonas() + ", "
                + "Fondo: " + capitalizar(fondo) + ", "
                + "Estado: " + getEstado();
    }

    @Override
    public String obtenerResumen() {
        return   "Código: " + getCodigo() + ", "
                + "Cliente: " + getCliente().getNombre() + ", "
                + obtenerDatos() + ", "
                + "Valor total: " + calcularValor();
    }

    // Deja en mayúscula la primera letra
    private String capitalizar(String texto) {
        return texto.substring(0,1).toUpperCase() + texto.substring(1);
    }

}
