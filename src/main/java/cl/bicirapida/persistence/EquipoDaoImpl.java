package cl.bicirapida.persistence;

import cl.bicirapida.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipoDaoImpl implements EquipoDao {

    @Override
    public String insertar(Equipo equipo) {
        String sql = "INSERT INTO equipo (codigo, tipo_equipo, modelo, peso_kg, tarifa_base_jornada, "
                + "estado, id_cliente, cantidad_cambios, tipo_freno, autonomia_km, potencia_watts) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = ConexionBD.obtenerConexion();
        if (conn == null) return "No hay conexión a la base de datos.";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipo.getCodigo());
            ps.setString(2, equipo.getTipoNombre());
            ps.setString(3, equipo.getModelo());
            ps.setDouble(4, equipo.getPesoKg());
            ps.setDouble(5, equipo.getTarifaBaseJornada());
            ps.setString(6, equipo.getEstado());
            ps.setInt(7, equipo.getCliente().getId());

            if (equipo instanceof Bicicleta bici) {
                ps.setInt(8, bici.getCantidadCambios());
                ps.setString(9, bici.getTipoFreno());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.INTEGER);
            } else if (equipo instanceof Scooter scooter) {
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, scooter.getAutonomiaKm());
                ps.setInt(11, scooter.getPotenciaWatts());
            } else {
                return "Tipo de equipo no válido.";
            }

            int filas = ps.executeUpdate();
            return (filas > 0) ? "" : "No se pudo insertar el equipo.";
        } catch (Exception e) {
            return "Error al insertar: " + e.getMessage();
        } finally {
            try { conn.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public String actualizar(Equipo equipo) {
        String sql = "UPDATE equipo SET modelo = ?, peso_kg = ?, tarifa_base_jornada = ?, estado = ?, "
                + "id_cliente = ?, cantidad_cambios = ?, tipo_freno = ?, autonomia_km = ?, potencia_watts = ? "
                + "WHERE codigo = ?";

        Connection conn = ConexionBD.obtenerConexion();
        if (conn == null) return "No hay conexión a la base de datos.";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipo.getModelo());
            ps.setDouble(2, equipo.getPesoKg());
            ps.setDouble(3, equipo.getTarifaBaseJornada());
            ps.setString(4, equipo.getEstado());
            ps.setInt(5, equipo.getCliente().getId());

            if (equipo instanceof Bicicleta bici) {
                ps.setInt(6, bici.getCantidadCambios());
                ps.setString(7, bici.getTipoFreno());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.INTEGER);
            } else if (equipo instanceof Scooter scooter) {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setInt(8, scooter.getAutonomiaKm());
                ps.setInt(9, scooter.getPotenciaWatts());
            } else {
                return "Tipo de equipo no válido.";
            }

            ps.setString(10, equipo.getCodigo());
            int filas = ps.executeUpdate();
            return (filas > 0) ? "" : "No se encontró el equipo para actualizar.";
        } catch (Exception e) {
            return "Error al actualizar: " + e.getMessage();
        } finally {
            try { conn.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public boolean eliminarPorCodigo(String codigo) {
        String sql = "DELETE FROM equipo WHERE codigo = ?";
        Connection conn = ConexionBD.obtenerConexion();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        } finally {
            try { conn.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public List<Equipo> listarTodos() {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT e.codigo, e.tipo_equipo, e.modelo, e.peso_kg, e.tarifa_base_jornada, "
                + "e.estado, e.cantidad_cambios, e.tipo_freno, e.autonomia_km, e.potencia_watts, "
                + "c.id_cliente, c.rut, c.nombre, c.telefono "
                + "FROM equipo e INNER JOIN cliente c ON e.id_cliente = c.id_cliente ORDER BY e.codigo ASC";

        Connection conn = ConexionBD.obtenerConexion();
        if (conn == null) return lista;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cli = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo_equipo");
                String modelo = rs.getString("modelo");
                double peso = rs.getDouble("peso_kg");
                double tarifa = rs.getDouble("tarifa_base_jornada");
                String estado = rs.getString("estado");

                if ("Bicicleta".equalsIgnoreCase(tipo)) {
                    lista.add(new Bicicleta(codigo, modelo, peso, tarifa, estado, cli,
                            rs.getInt("cantidad_cambios"), rs.getString("tipo_freno")));
                } else if ("Scooter".equalsIgnoreCase(tipo)) {
                    lista.add(new Scooter(codigo, modelo, peso, tarifa, estado, cli,
                            rs.getInt("autonomia_km"), rs.getInt("potencia_watts")));
                }
            }
        } catch (Exception ignored) {
        } finally {
            try { conn.close(); } catch (Exception ignored) {}
        }
        return lista;
    }

    @Override
    public List<Cliente> listarClientes() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, rut, nombre, telefono FROM cliente ORDER BY nombre ASC";
        Connection conn = ConexionBD.obtenerConexion();
        if (conn == null) return lista;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }
        } catch (Exception ignored) {
        } finally {
            try { conn.close(); } catch (Exception ignored) {}
        }
        return lista;
    }

    @Override
    public int buscarOcrearCliente(Cliente cliente) {
        Connection conn = ConexionBD.obtenerConexion();
        if (conn == null) return 0;

        try {
            String buscarSql = "SELECT id_cliente FROM cliente WHERE rut = ?";
            try (PreparedStatement psBuscar = conn.prepareStatement(buscarSql)) {
                psBuscar.setString(1, cliente.getRut());
                try (ResultSet rs = psBuscar.executeQuery()) {
                    if (rs.next()) {
                        int id = rs.getInt("id_cliente");
                        String updSql = "UPDATE cliente SET nombre = ?, telefono = ? WHERE id_cliente = ?";
                        try (PreparedStatement psUpd = conn.prepareStatement(updSql)) {
                            psUpd.setString(1, cliente.getNombre());
                            psUpd.setString(2, cliente.getTelefono());
                            psUpd.setInt(3, id);
                            psUpd.executeUpdate();
                        }
                        return id;
                    }
                }
            }

            String insSql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";
            try (PreparedStatement psIns = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                psIns.setString(1, cliente.getRut());
                psIns.setString(2, cliente.getNombre());
                psIns.setString(3, cliente.getTelefono());
                psIns.executeUpdate();
                try (ResultSet keys = psIns.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                }
            }
        } catch (Exception ignored) {
        } finally {
            try { conn.close(); } catch (Exception ignored) {}
        }
        return 0;
    }
}