package cl.bicirapida.persistence;

import cl.bicirapida.model.Cliente;
import cl.bicirapida.model.Equipo;
import java.util.List;

public interface EquipoDao {
    String insertar(Equipo equipo);
    String actualizar(Equipo equipo);
    boolean eliminarPorCodigo(String codigo);
    List<Equipo> listarTodos();
    List<Cliente> listarClientes();
    int buscarOcrearCliente(Cliente cliente);
}