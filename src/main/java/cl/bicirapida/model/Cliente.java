package cl.bicirapida.model;

public class Cliente {
    private int id;
    private String rut;
    private String nombre;
    private String telefono;

    public Cliente() {
    }

    public Cliente(int id, String rut, String nombre, String telefono) {
        this.id = id;
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public Cliente(String rut, String nombre, String telefono) {
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String validar() {
        if (rut == null || rut.trim().isEmpty()) {
            return "El RUT del cliente es obligatorio.";
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            return "El nombre del cliente es obligatorio.";
        }
        String telLimpio = (telefono == null) ? "" : telefono.trim();
        if (!telLimpio.matches("\\d{9}")) {
            return "El teléfono del cliente debe tener exactamente 9 dígitos.";
        }
        return "";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        String nom = (nombre == null) ? "" : nombre;
        String r = (rut == null) ? "" : rut;
        return nom.isEmpty() ? r : nom + " (" + r + ")";
    }
}