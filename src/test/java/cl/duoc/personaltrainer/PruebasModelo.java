package cl.duoc.personaltrainer;

import cl.duoc.personaltrainer.model.*;
import cl.duoc.personaltrainer.dao.*;
import cl.duoc.personaltrainer.repository.ContratoRepository;
import java.util.ArrayList;
import java.util.List;

public class PruebasModelo {

    private static int pruebas = 0;

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
        pruebas++;
        System.out.println("OK: " + mensaje);
    }

    private static void debeRechazar(Runnable accion, String mensaje) {
        try {
            accion.run();
            throw new AssertionError(mensaje);
        } catch (ReglaNegocioException e) {
            comprobar(true, mensaje);
        }
    }

    public static void main(String[] args) throws PersistenciaException {

        PlanEntrenamiento plan = new PlanEntrenamiento(
                1, "Plan prueba", "Prueba", 50000);

        Cliente regular = Cliente.crear(
                "11111111-1", "Cliente regular", 10, "912345678");

        Cliente mayor = Cliente.crear(
                "22222222-2", "Cliente mayor", 60, "912345679");

        comprobar(regular instanceof ClienteRegular,
                "Edad mínima 10 permitida");

        comprobar(mayor instanceof ClienteAdultoMayor,
                "Desde 60 es adulto mayor");

        comprobar(Cliente.crear("33333333-3", "Cliente normal", 59, "912345679")
                instanceof ClienteRegular, "59 años es regular");

        debeRechazar(
                () -> Cliente.crear("11111111-1", "Cliente menor", 9, "912345678"),
                "Menor de 10 años rechazado");

        debeRechazar(
                () -> Cliente.crear("11111111-1", "Cliente mayor", 111, "912345678"),
                "Edad superior a 110 rechazada");

        debeRechazar(
                () -> Cliente.crear("11111111-9", "Cliente regular", 20, "912345678"),
                "RUT con dígito incorrecto rechazado");

        // Validacion de telefono
        debeRechazar(
                () -> Cliente.crear("11111111-1", "Cliente prueba", 20, "123"),
                "Telefono con menos de 8 digitos rechazado");

        Contrato normal = new Contrato(1, regular, plan, 2, 1);
        Contrato adulto = new Contrato(2, mayor, plan, 2, 1);

        comprobar(normal.getMontoTotal() == 50000,
                "Tarifa regular");

        comprobar(adulto.getMontoTotal() == 40000,
                "Descuento del 20%");

        comprobar(new Contrato(3, regular, plan, 3, 2).getMontoTotal() == 120000,
                "Recargo de sesiones y duración");

        comprobar(new Contrato(4, mayor, plan, 3, 2).getMontoTotal() == 96000,
                "Descuento aplicado después del recargo");

        comprobar(normal.calcularTotalContrato(0.10) == 45000,
                "Sobrecarga de cálculo");

        debeRechazar(
                () -> new Contrato(3, regular, plan, 8, 1),
                "Sesiones fuera de rango");

        debeRechazar(
                () -> new Contrato(3, regular, plan, 2, 25),
                "Duración fuera de rango");

        debeRechazar(
                () -> normal.setEstado("INVÁLIDO"),
                "Estado desconocido rechazado");

        ReporteContratos reporte = new ReporteContratos(List.of(normal, adulto));

        comprobar(reporte.calcularIngresosTotales() == 90000,
                "Suma de contratos");

        comprobar(reporte.contarClientesAdultoMayor() == 1,
                "Conteo adulto mayor");

        // DAO de prueba en memoria
        ContratoRepository repo = new ContratoRepository(new DAOPrueba());

        comprobar(repo.guardarContrato(normal),
                "Repositorio registra");

        comprobar(repo.obtenerTodosLosContratos().size() == 1,
                "Repositorio consulta");

        normal.setMesesDuracion(2);

        comprobar(repo.modificarContrato(normal)
                        && normal.getMontoTotal() == 100000,
                "Repositorio recalcula y modifica");

        comprobar(repo.eliminarContrato(1)
                        && repo.obtenerTodosLosContratos().isEmpty(),
                "Repositorio elimina");

        System.out.println("Pruebas superadas: " + pruebas);
    }

    private static class DAOPrueba implements ContratoDAO {

        private final List<Contrato> datos = new ArrayList<>();

        public List<Contrato> listarTodos() {
            return new ArrayList<>(datos);
        }

        public List<PlanEntrenamiento> listarPlanes() {
            return new ArrayList<>();
        }

        public boolean insertar(Contrato contrato) {
            return datos.add(contrato);
        }

        public boolean actualizar(Contrato contrato) {

            for (int i = 0; i < datos.size(); i++) {

                if (datos.get(i).getIdContrato() == contrato.getIdContrato()) {

                    datos.set(i, contrato);
                    return true;
                }
            }

            return false;
        }

        public boolean eliminar(int id) {
            return datos.removeIf(c -> c.getIdContrato() == id);
        }
    }
}