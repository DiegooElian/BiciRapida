package cl.bicirapida.model;

public class ConstantesNegocio {
    public static final String TIPO_BICICLETA = "Bicicleta";
    public static final String TIPO_SCOOTER = "Scooter";

    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_ARRENDADO = "Arrendado";
    public static final String ESTADO_MANTENCION = "En mantencion";
    public static final String ESTADO_CERRADO = "Cerrado";

    public static final int MAX_EQUIPOS_POR_CLIENTE = 3;
    public static final int CAPACIDAD_MAX_POR_TIPO = 10;

    public static final double PESO_MIN_KG = 5.0;
    public static final double PESO_MAX_KG = 40.0;

    public static final double TARIFA_MIN = 1000.0;
    public static final double TARIFA_MAX = 50000.0;

    public static final int CAMBIOS_MIN = 1;
    public static final int CAMBIOS_MAX = 24;

    public static final int AUTONOMIA_MIN_KM = 10;
    public static final int AUTONOMIA_MAX_KM = 80;

    public static final int POTENCIA_MIN_W = 250;
    public static final int POTENCIA_MAX_W = 1500;
}