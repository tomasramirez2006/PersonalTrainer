package cl.duoc.personaltrainer.dao;

import cl.duoc.personaltrainer.conexion.ConexionBD;
import cl.duoc.personaltrainer.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContratoDAOImpl implements ContratoDAO {

    @Override
    public List<Contrato> listarTodos() throws PersistenciaException {
        List<Contrato> lista = new ArrayList<>();
        String sql = "SELECT c.id_contrato, c.sesiones_semanales, c.meses_duracion, c.monto_total, c.estado, " +
                     "cl.rut, cl.nombre_completo, cl.edad, cl.telefono, " +
                     "p.id_plan, p.nombre_plan, p.descripcion, p.valor_base_mensual " +
                     "FROM contratos c " +
                     "INNER JOIN clientes cl ON c.rut_cliente = cl.rut " +
                     "INNER JOIN planes_entrenamiento p ON c.id_plan = p.id_plan " +
                     "ORDER BY c.id_contrato DESC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = Cliente.crear(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getInt("edad"),
                        rs.getString("telefono")
                );

                PlanEntrenamiento plan = new PlanEntrenamiento(
                        rs.getInt("id_plan"),
                        rs.getString("nombre_plan"),
                        rs.getString("descripcion"),
                        rs.getInt("valor_base_mensual")
                );

                Contrato contrato = new Contrato(
                        rs.getInt("id_contrato"),
                        cliente,
                        plan,
                        rs.getInt("sesiones_semanales"),
                        rs.getInt("meses_duracion")
                );
                contrato.setMontoTotal(rs.getInt("monto_total"));
                contrato.setEstado(rs.getString("estado"));
                lista.add(contrato);
            }
        } catch (SQLException | ReglaNegocioException | ArithmeticException e) {
            throw new PersistenciaException("Error al consultar los contratos en la base de datos.", e);
        }
        return lista;
    }

    @Override
    public List<PlanEntrenamiento> listarPlanes() throws PersistenciaException {
        List<PlanEntrenamiento> planes = new ArrayList<>();
        String sql = "SELECT id_plan, nombre_plan, descripcion, valor_base_mensual FROM planes_entrenamiento ORDER BY id_plan";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                planes.add(new PlanEntrenamiento(
                        rs.getInt("id_plan"),
                        rs.getString("nombre_plan"),
                        rs.getString("descripcion"),
                        rs.getInt("valor_base_mensual")
                ));
            }
        } catch (SQLException | ReglaNegocioException e) {
            throw new PersistenciaException("Error al cargar planes de entrenamiento.", e);
        }
        return planes;
    }

    @Override
    public boolean insertar(Contrato contrato) throws PersistenciaException {
        String sqlCliente = "INSERT INTO clientes (rut, nombre_completo, edad, telefono) " +
                            "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE rut = rut";
        String sqlVerificarCliente = "SELECT nombre_completo, edad, telefono FROM clientes WHERE rut = ?";
        String sqlContrato = "INSERT INTO contratos (rut_cliente, id_plan, sesiones_semanales, meses_duracion, monto_total, estado) " +
                             "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psCliente = conn.prepareStatement(sqlCliente)) {
                Cliente cl = contrato.getCliente();
                psCliente.setString(1, cl.getRut());
                psCliente.setString(2, cl.getNombreCompleto());
                psCliente.setInt(3, cl.getEdad());
                psCliente.setString(4, cl.getTelefono());
                psCliente.executeUpdate();
            }

            // No cambiar los datos de un cliente existente al contratar otro plan.
            try (PreparedStatement ps = conn.prepareStatement(sqlVerificarCliente)) {
                Cliente cl = contrato.getCliente();
                ps.setString(1, cl.getRut());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !cl.getNombreCompleto().equals(rs.getString("nombre_completo")) ||
                            cl.getEdad() != rs.getInt("edad") || !cl.getTelefono().equals(rs.getString("telefono"))) {
                        throw new PersistenciaException("El RUT ya está registrado con otros datos. Use los datos existentes.");
                    }
                }
            }

            int idGenerado;
            try (PreparedStatement psContrato = conn.prepareStatement(sqlContrato, Statement.RETURN_GENERATED_KEYS)) {
                psContrato.setString(1, contrato.getCliente().getRut());
                psContrato.setInt(2, contrato.getPlan().getIdPlan());
                psContrato.setInt(3, contrato.getSesionesSemanales());
                psContrato.setInt(4, contrato.getMesesDuracion());
                psContrato.setInt(5, contrato.getMontoTotal());
                psContrato.setString(6, contrato.getEstado());
                if (psContrato.executeUpdate() != 1) {
                    throw new PersistenciaException("No se insertó exactamente un contrato.");
                }
                try (ResultSet claves = psContrato.getGeneratedKeys()) {
                    if (!claves.next()) {
                        throw new PersistenciaException("MySQL no devolvió el ID del contrato.");
                    }
                    idGenerado = claves.getInt(1);
                }
            }

            conn.commit();
            contrato.setIdContrato(idGenerado);
            return true;
        } catch (SQLException | PersistenciaException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
            }
            if (e instanceof PersistenciaException) {
                throw (PersistenciaException) e;
            }
            throw new PersistenciaException("Error al registrar el contrato en la base de datos.", e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean actualizar(Contrato contrato) throws PersistenciaException {
        String sql = "UPDATE contratos SET id_plan = ?, sesiones_semanales = ?, meses_duracion = ?, monto_total = ?, estado = ? " +
                     "WHERE id_contrato = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, contrato.getPlan().getIdPlan());
            ps.setInt(2, contrato.getSesionesSemanales());
            ps.setInt(3, contrato.getMesesDuracion());
            ps.setInt(4, contrato.getMontoTotal());
            ps.setString(5, contrato.getEstado());
            ps.setInt(6, contrato.getIdContrato());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el contrato ID " + contrato.getIdContrato(), e);
        }
    }

    @Override
    public boolean eliminar(int idContrato) throws PersistenciaException {
        String sql = "DELETE FROM contratos WHERE id_contrato = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idContrato);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el contrato ID " + idContrato, e);
        }
    }
}
