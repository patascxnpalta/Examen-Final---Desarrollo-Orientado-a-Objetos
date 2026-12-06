package cl.duoc.fotolumen.model;

public class Cliente {

    // crear atributos
    private String codigo;
    private String nombre;
    private String correo;

    public Cliente() {
    }

    // Constructor

    // Para recuperar clientes desde la BD
    public Cliente(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }
    // Para registrar clientes nuevos
    public Cliente(String nombre, String correo) {
        setNombre(nombre);
        setCorreo(correo);
    }

    //Getter & Setter : reglas de negocio
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("ERROR: El código del cliente no puede quedar vacío, es obligatorio.");
        }


        if (!codigo.trim().matches("ENT-\\d{4}")){
            throw new IllegalArgumentException("ERROR: El código de cliente debe tener el formato ENT-0001"+
                    "(ENT- acompañado de un número de 4 dígitos).");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("ERROR: El nombre del cliente no puede quedar vacío, es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()){
            throw new IllegalArgumentException ("ERROR: El correo del cliente no puede quedar vacío, es obligatorio.");
        }

        if(!correo.trim().matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("ERROR: Correo del cliente con formato inválido.");
        }
        this.correo = correo.trim();
    }


    @Override
    public String toString() {
        return "Cliente{" +
                "Código='" + codigo + '\'' +
                ", Nombre='" + nombre + '\'' +
                ", Correo='" + correo + '\'' +
                '}';
    }
}
