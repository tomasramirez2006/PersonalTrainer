package cl.duoc.personaltrainer;

import cl.duoc.personaltrainer.controller.ContratoController;
import cl.duoc.personaltrainer.dao.ContratoDAOImpl;
import cl.duoc.personaltrainer.model.Contrato;
import cl.duoc.personaltrainer.model.PlanEntrenamiento;
import cl.duoc.personaltrainer.repository.ContratoRepository;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/** Comprueba carga de FXML, arranque, filtros y validación con MySQL y JavaFX. */
public class PruebaInterfaz {
    private static int pruebas;

    private static void comprobar(boolean cumple, String mensaje) {
        if (!cumple) throw new AssertionError(mensaje);
        pruebas++;
        System.out.println("OK: " + mensaje);
    }

    public static void main(String[] args) throws Exception {
        PruebaIntegracionBD.verificarBasePruebas();
        ContratoRepository repo = new ContratoRepository(new ContratoDAOImpl());
        int cantidad = repo.obtenerTodosLosContratos().size();
        comprobar(cantidad >= 2, "Datos de ejemplo disponibles para la interfaz");
        Platform.startup(() -> Platform.setImplicitExit(false));
        FutureTask<Void> tarea = new FutureTask<>(() -> {
            Stage principal = new Stage();
            Stage formulario = new Stage();
            try {
                new App().start(principal);
                comprobar(principal.isShowing(), "Arranque y vista principal JavaFX");
                Scene escena = principal.getScene();
                @SuppressWarnings("unchecked")
                TableView<Contrato> tabla = (TableView<Contrato>) escena.lookup("#tblContratos");
                TextField buscador = (TextField) escena.lookup("#txtBuscar");
                Button editar = (Button) escena.lookup("#btnEditar");
                Button eliminar = (Button) escena.lookup("#btnEliminar");
                comprobar(tabla.getItems().size() == cantidad, "TableView carga contratos JDBC");
                comprobar(editar.isDisabled() && eliminar.isDisabled(), "Acciones protegidas sin selección");
                Contrato primero = tabla.getItems().get(0);
                buscador.setText(primero.getRutCliente());
                comprobar(!tabla.getItems().isEmpty() && tabla.getItems().stream()
                        .allMatch(c -> c.getRutCliente().equals(primero.getRutCliente())), "Filtro dinámico por RUT");
                buscador.setText(primero.getEstado());
                comprobar(!tabla.getItems().isEmpty() && tabla.getItems().stream()
                        .allMatch(c -> primero.getEstado().equals(c.getEstado())), "Filtro dinámico por estado");
                buscador.setText("SIN_COINCIDENCIA_PRUEBA");
                comprobar(tabla.getItems().isEmpty(), "Filtro sin coincidencias");
                ((Button) escena.lookup("#btnLimpiar")).fire();
                comprobar(tabla.getItems().size() == cantidad, "Limpiar filtro restaura los datos");
                tabla.getSelectionModel().selectFirst();
                comprobar(!editar.isDisabled() && !eliminar.isDisabled(), "Acciones habilitadas al seleccionar");

                FXMLLoader loader = new FXMLLoader(App.class.getResource(
                        "/cl/duoc/personaltrainer/view/contrato-view.fxml"));
                Parent vista = loader.load();
                ContratoController controller = loader.getController();
                controller.setRepository(repo);
                formulario.setScene(new Scene(vista));
                formulario.show();
                TextField rut = (TextField) vista.lookup("#txtRut");
                TextField nombre = (TextField) vista.lookup("#txtNombre");
                TextField edad = (TextField) vista.lookup("#txtEdad");
                TextField telefono = (TextField) vista.lookup("#txtTelefono");
                @SuppressWarnings("unchecked")
                ComboBox<PlanEntrenamiento> planes = (ComboBox<PlanEntrenamiento>) vista.lookup("#cmbPlan");
                @SuppressWarnings("unchecked")
                Spinner<Integer> sesiones = (Spinner<Integer>) vista.lookup("#spnSesiones");
                Label resumen = (Label) vista.lookup("#lblTotalCalculado");
                rut.setText("11111111-1");
                nombre.setText("Cliente de prueba");
                telefono.setText("912345678");
                sesiones.getValueFactory().setValue(2);
                edad.setText("9");
                comprobar(resumen.getText().contains("datos válidos"), "Vista previa rechaza la edad inválida");
                edad.setText("60");
                int monto = (int) Math.round(planes.getValue().getValorBaseMensual() * 0.8);
                String esperado = String.format(Locale.forLanguageTag("es-CL"), "%,d", monto);
                comprobar(resumen.getText().contains(esperado) && resumen.getText().contains("20%"),
                        "Vista previa con descuento y monto correcto");

                controller.setContratoEditar(primero);
                comprobar(rut.isDisabled() && edad.isDisabled() && nombre.isDisabled()
                        && rut.getText().equals(primero.getRutCliente())
                        && planes.getValue().getIdPlan() == primero.getPlan().getIdPlan(),
                        "Formulario de edición conserva los datos del cliente y plan");
                ((Button) vista.lookup("#btnCancelar")).fire();
                comprobar(!formulario.isShowing(), "Cancelar cierra el formulario");
                PruebaFlujosInterfaz.ejecutar(principal, repo, cantidad);
            } finally {
                formulario.close();
                principal.close();
            }
            return null;
        });
        Platform.runLater(tarea);
        try {
            tarea.get(90, TimeUnit.SECONDS);
            System.out.println("Pruebas JavaFX superadas: " + pruebas);
        } catch (Exception e) {
            e.printStackTrace();
            // Impide que una alerta modal bloqueada deje el proceso de prueba abierto.
            System.exit(1);
        } finally {
            Platform.exit();
        }
    }
}
