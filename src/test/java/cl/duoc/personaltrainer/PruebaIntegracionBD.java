package cl.duoc.personaltrainer;

import cl.duoc.personaltrainer.conexion.ConexionBD;
import cl.duoc.personaltrainer.dao.ContratoDAOImpl;
import cl.duoc.personaltrainer.dao.PersistenciaException;
import cl.duoc.personaltrainer.model.Cliente;
import cl.duoc.personaltrainer.model.ClienteAdultoMayor;
import cl.duoc.personaltrainer.model.Contrato;
import cl.duoc.personaltrainer.model.PlanEntrenamiento;
import cl.duoc.personaltrainer.repository.ContratoRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ThreadLocalRandom;

/** Prueba real JDBC. Sólo escribe en personaltrainer_db_pruebas. */
public class PruebaIntegracionBD {
    private static int pruebas;

    public static void verificarBasePruebas() throws Exception {
        if (System.getenv("PERSONALTRAINER_DB_URL") == null) {
            throw new IllegalStateException("Configure PERSONALTRAINER_DB_URL para una base aislada.");
        }
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement("SELECT DATABASE()");
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next() || !"personaltrainer_db_pruebas".equals(rs.getString(1))) {
                throw new IllegalStateException("La integración sólo está autorizada en personaltrainer_db_pruebas.");
            }
        }
    }

    private static void comprobar(boolean cumple, String mensaje) {
        if (!cumple) throw new AssertionError(mensaje);
        pruebas++;
        System.out.println("OK: " + mensaje);
    }

    private static ContratoRepository repositorio() {
        return new ContratoRepository(new ContratoDAOImpl());
    }

    private static Contrato buscar(int id) throws PersistenciaException {
        return repositorio().obtenerTodosLosContratos().stream()
                .filter(c -> c.getIdContrato() == id).findFirst().orElse(null);
    }

    private static boolean existeCliente(String rut) throws Exception {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement("SELECT rut FROM clientes WHERE rut = ?")) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static String generarRut() throws Exception {
        while (true) {
            String numero = String.valueOf(ThreadLocalRandom.current().nextInt(70000000, 80000000));
            int suma = 0;
            for (int i = numero.length() - 1, factor = 2; i >= 0; i--) {
                suma += Character.getNumericValue(numero.charAt(i)) * factor;
                factor = factor == 7 ? 2 : factor + 1;
            }
            int dv = 11 - suma % 11;
            String rut = numero + "-" + (dv == 11 ? "0" : dv == 10 ? "K" : String.valueOf(dv));
            if (!existeCliente(rut)) return rut;
        }
    }

    private static void eliminarClientePrueba(String rut) throws Exception {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM clientes WHERE rut = ? AND NOT EXISTS " +
                             "(SELECT 1 FROM contratos WHERE rut_cliente = ?)")) {
            ps.setString(1, rut);
            ps.setString(2, rut);
            ps.executeUpdate();
        }
    }

    public static void main(String[] args) throws Exception {
        verificarBasePruebas();
        ContratoRepository repo = repositorio();
        var planes = repo.obtenerPlanesDisponibles();
        comprobar(planes.size() >= 3, "Consulta JDBC de planes");
        PlanEntrenamiento plan = planes.get(0);
        String rut = generarRut();
        String rutRollback = generarRut();
        while (rut.equals(rutRollback)) rutRollback = generarRut();
        Contrato contrato = new Contrato(0, Cliente.crear(rut, "Cliente de prueba", 60, "912345678"),
                plan, 3, 2);

        try {
            comprobar(repo.guardarContrato(contrato) && contrato.getIdContrato() > 0,
                    "INSERT JDBC y recuperación de clave generada");
            int id = contrato.getIdContrato();
            Contrato guardado = buscar(id);
            int total = (int) Math.round((plan.getValorBaseMensual() + 10000) * 0.8) * 2;
            comprobar(guardado != null && guardado.getCliente() instanceof ClienteAdultoMayor
                    && guardado.getMontoTotal() == total && guardado.getPlan().getIdPlan() == plan.getIdPlan()
                    && guardado.getRutCliente().equals(rut), "SELECT y mapeo completo con descuento");

            contrato.setMesesDuracion(4);
            contrato.setEstado("PAUSADO");
            comprobar(repo.modificarContrato(contrato), "UPDATE JDBC");
            guardado = buscar(id);
            comprobar(guardado != null && guardado.getMesesDuracion() == 4
                    && "PAUSADO".equals(guardado.getEstado()) && guardado.getMontoTotal() == total * 2,
                    "Cambios persistentes en una conexión nueva");

            Contrato duplicado = new Contrato(0, Cliente.crear(rut, "Otro nombre", 60, "912345678"),
                    plan, 2, 1);
            try {
                repo.guardarContrato(duplicado);
                throw new AssertionError("Se permitió modificar los datos de un RUT existente");
            } catch (PersistenciaException esperado) {
                var coincidencias = repositorio().obtenerTodosLosContratos().stream()
                        .filter(c -> rut.equals(c.getRutCliente())).toList();
                comprobar(coincidencias.size() == 1
                        && "Cliente de prueba".equals(coincidencias.get(0).getNombreCliente()),
                        "RUT duplicado incompatible rechazado sin modificar datos");
            }

            int planInexistente = Integer.MAX_VALUE;
            PlanEntrenamiento invalido = new PlanEntrenamiento(planInexistente, "Plan inexistente", "Prueba", 50000);
            Contrato sinPlan = new Contrato(0, Cliente.crear(rutRollback, "Cliente rollback", 30, "912345679"),
                    invalido, 2, 1);
            try {
                repo.guardarContrato(sinPlan);
                throw new AssertionError("Se permitió una clave foránea inválida");
            } catch (PersistenciaException esperado) {
                comprobar(!existeCliente(rutRollback), "Rollback de cliente al fallar la inserción de contrato");
            }

            comprobar(repo.eliminarContrato(id), "DELETE JDBC");
            comprobar(buscar(id) == null && !repo.eliminarContrato(id), "Eliminación persistente y filas afectadas");
        } finally {
            // Limpiar exclusivamente registros generados para esta prueba.
            for (Contrato c : repo.obtenerTodosLosContratos()) {
                if (rut.equals(c.getRutCliente()) || rutRollback.equals(c.getRutCliente())) {
                    repo.eliminarContrato(c.getIdContrato());
                }
            }
            eliminarClientePrueba(rut);
            eliminarClientePrueba(rutRollback);
        }
        System.out.println("Pruebas JDBC superadas: " + pruebas);
    }
}
