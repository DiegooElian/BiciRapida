package cl.bicirapida.model;

public class Bicicleta extends Equipo implements IRequeribleRevision {
    private int cantidadCambios;
    private String tipoFreno;

    public Bicicleta() {
    }

    public Bicicleta(String codigo, String modelo, double pesoKg, double tarifaBaseJornada,
                     String estado, Cliente cliente, int cantidadCambios, String tipoFreno) {
        super(codigo, modelo, pesoKg, tarifaBaseJornada, estado, cliente);
        this.cantidadCambios = cantidadCambios;
        this.tipoFreno = tipoFreno;
    }

    public String validar() {
        String baseError = validarBase();
        if (!baseError.isEmpty()) {
            return baseError;
        }
        if (cantidadCambios < ConstantesNegocio.CAMBIOS_MIN || cantidadCambios > ConstantesNegocio.CAMBIOS_MAX) {
            return "La cantidad de cambios debe estar entre 1 y 24.";
        }
        if (tipoFreno == null || tipoFreno.trim().isEmpty()) {
            return "El tipo de freno es obligatorio.";
        }
        return "";
    }

    @Override
    public String getTipoNombre() {
        return ConstantesNegocio.TIPO_BICICLETA;
    }

    @Override
    public double calcularCostoJornada() {
        double recargoCambios = (cantidadCambios > 12) ? 1500.0 : 0.0;
        return getTarifaBaseJornada() + recargoCambios;
    }

    @Override
    public boolean requiereRevision() {
        return ConstantesNegocio.ESTADO_MANTENCION.equalsIgnoreCase(getEstado()) || cantidadCambios >= 18;
    }

    @Override
    public String obtenerDetalleRevision() {
        String estadoRev = requiereRevision() ? "Requiere revisión preventiva" : "Al día";
        return "Bicicleta " + getCodigo() + " (" + getModelo() + ")\n"
                + "Cambios: " + cantidadCambios + " | Freno: " + tipoFreno + "\n"
                + "Estado revisión: " + estadoRev;
    }

    public int getCantidadCambios() {
        return cantidadCambios;
    }

    public void setCantidadCambios(int cantidadCambios) {
        this.cantidadCambios = cantidadCambios;
    }

    public String getTipoFreno() {
        return tipoFreno;
    }

    public void setTipoFreno(String tipoFreno) {
        this.tipoFreno = tipoFreno;
    }
}