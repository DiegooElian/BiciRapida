package cl.bicirapida.persistence;

import cl.bicirapida.model.*;
import java.util.List;

public class EquipoRepository {
    private final EquipoDao dao;

    public EquipoRepository(EquipoDao dao) {
        this.dao = dao;
    }

    public String registrar(Equipo equipo, Cliente cliente) {
        if (equipo == null || cliente == null) {
            return "Faltan datos del equipo o del cliente.";
        }

        String error = (equipo instanceof Bicicleta b) ? b.validar()
                : (equipo instanceof Scooter s) ? s.validar()
                : equipo.validarBase();
        if (!error.isEmpty()) {
            return error;
        }

        List<Equipo> lista = dao.listarTodos();

        boolean repetido = lista.stream()
                .anyMatch(e -> e.getCodigo().equalsIgnoreCase(equipo.getCodigo()));
        if (repetido) {
            return "El código ya existe.";
        }

        long porCliente = lista.stream()
                .filter(e -> e.getCliente() != null && e.getCliente().getRut().equalsIgnoreCase(cliente.getRut()))
                .count();
        if (porCliente >= ConstantesNegocio.MAX_EQUIPOS_POR_CLIENTE) {
            return "El cliente ya alcanzó el máximo de 3 equipos (Regla R2).";
        }

        long activosTipo = lista.stream()
                .filter(e -> e.getTipoNombre().equalsIgnoreCase(equipo.getTipoNombre()))
                .filter(e -> !ConstantesNegocio.ESTADO_CERRADO.equalsIgnoreCase(e.getEstado()))
                .count();
        if (activosTipo >= ConstantesNegocio.CAPACIDAD_MAX_POR_TIPO) {
            return "Capacidad máxima de 10 alcanzada para " + equipo.getTipoNombre() + " (Regla R3).";
        }

        int idCliente = dao.buscarOcrearCliente(cliente);
        if (idCliente <= 0) {
            return "No se pudo guardar o ubicar al cliente.";
        }
        cliente.setId(idCliente);
        equipo.setCliente(cliente);
        equipo.setEstado(ConstantesNegocio.ESTADO_DISPONIBLE);
        return dao.insertar(equipo);
    }

    public String actualizar(Equipo equipo) {
        if (equipo == null) return "Equipo inválido.";
        if (equipo.getCliente() != null) {
            int idCliente = dao.buscarOcrearCliente(equipo.getCliente());
            if (idCliente > 0) {
                equipo.getCliente().setId(idCliente);
            }
        }
        return dao.actualizar(equipo);
    }

    public boolean eliminar(String codigo) {
        return dao.eliminarPorCodigo(codigo);
    }

    public List<Equipo> listarTodos() {
        return dao.listarTodos();
    }

    public List<Cliente> listarClientes() {
        return dao.listarClientes();
    }
}