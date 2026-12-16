package cl.bicirapida.model;

public class Scooter extends Equipo implements IRequeribleRevision {
    private int autonomiaKm;
    private int potenciaWatts;

    public Scooter() {
    }

    public Scooter(String codigo, String modelo, double pesoKg, double tarifaBaseJornada,
                   String estado, Cliente cliente, int autonomiaKm, int potenciaWatts) {
        super(codigo, modelo, pesoKg, tarifaBaseJornada, estado, cliente);
        this.autonomiaKm = autonomiaKm;
        this.potenciaWatts = potenciaWatts;
    }

    public String validar() {
        String baseError = validarBase();
        if (!baseError.isEmpty()) {
            return baseError;
        }
        if (autonomiaKm < ConstantesNegocio.AUTONOMIA_MIN_KM || autonomiaKm > ConstantesNegocio.AUTONOMIA_MAX_KM) {
            return "La autonomía debe estar entre 10 y 80 km.";
        }
        if (potenciaWatts < ConstantesNegocio.POTENCIA_MIN_W || potenciaWatts > ConstantesNegocio.POTENCIA_MAX_W) {
            return "La potencia debe estar entre 250 y 1500 W.";
        }
        return "";
    }

    @Override
    public String getTipoNombre() {
        return ConstantesNegocio.TIPO_SCOOTER;
    }

    @Override
    public double calcularCostoJornada() {
        double recargoPotencia = (potenciaWatts >= 800) ? 2500.0 : 1000.0;
        return getTarifaBaseJornada() + recargoPotencia;
    }

    @Override
    public boolean requiereRevision() {
        return ConstantesNegocio.ESTADO_MANTENCION.equalsIgnoreCase(getEstado()) || autonomiaKm <= 20;
    }

    @Override
    public String obtenerDetalleRevision() {
        String estadoRev = requiereRevision() ? "Requiere revisión eléctrica/batería" : "Al día";
        return "Scooter " + getCodigo() + " (" + getModelo() + ")\n"
                + "Autonomía: " + autonomiaKm + " km | Potencia: " + potenciaWatts + " W\n"
                + "Estado revisión: " + estadoRev;
    }

    public int getAutonomiaKm() {
        return autonomiaKm;
    }

    public void setAutonomiaKm(int autonomiaKm) {
        this.autonomiaKm = autonomiaKm;
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        this.potenciaWatts = potenciaWatts;
    }
}