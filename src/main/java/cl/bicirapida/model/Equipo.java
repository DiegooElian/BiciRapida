package cl.bicirapida.model;

public abstract class Equipo {
    private String codigo;
    private String modelo;
    private double pesoKg;
    private double tarifaBaseJornada;
    private String estado;
    private Cliente cliente;

    public Equipo() {
    }

    public Equipo(String codigo, String modelo, double pesoKg, double tarifaBaseJornada, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.modelo = modelo;
        this.pesoKg = pesoKg;
        this.tarifaBaseJornada = tarifaBaseJornada;
        this.estado = estado;
        this.cliente = cliente;
    }

    public String validarBase() {
        if (codigo == null || !codigo.trim().matches("EQ-\\d{4}")) {
            return "El código debe tener el formato EQ-0000.";
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            return "El modelo es obligatorio.";
        }
        if (pesoKg < ConstantesNegocio.PESO_MIN_KG || pesoKg > ConstantesNegocio.PESO_MAX_KG) {
            return "El peso debe estar entre 5 y 40 kg.";
        }
        if (tarifaBaseJornada < ConstantesNegocio.TARIFA_MIN || tarifaBaseJornada > ConstantesNegocio.TARIFA_MAX) {
            return "La tarifa debe estar entre $1.000 y $50.000.";
        }
        if (estado == null || estado.trim().isEmpty()) {
            return "El estado es obligatorio.";
        }
        if (cliente == null) {
            return "El cliente es obligatorio.";
        }
        return cliente.validar();
    }

    public abstract String getTipoNombre();

    public abstract double calcularCostoJornada();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public double getTarifaBaseJornada() {
        return tarifaBaseJornada;
    }

    public void setTarifaBaseJornada(double tarifaBaseJornada) {
        this.tarifaBaseJornada = tarifaBaseJornada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}