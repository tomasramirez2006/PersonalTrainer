package cl.duoc.personaltrainer.controller;

import cl.duoc.personaltrainer.dao.PersistenciaException;
import cl.duoc.personaltrainer.model.*;
import cl.duoc.personaltrainer.repository.ContratoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Locale;

public class ContratoController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<PlanEntrenamiento> cmbPlan;
    @FXML private Spinner<Integer> spnSesiones;
    @FXML private Spinner<Integer> spnMeses;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private Label lblTotalCalculado;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private MainController mainController;
    private ContratoRepository repository;
    private Contrato contratoEditar;

    @FXML
    public void initialize() {
        spnSesiones.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 7, 3));
        spnMeses.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 24, 1));
        cmbEstado.setItems(FXCollections.observableArrayList("ACTIVO", "PAUSADO", "FINALIZADO"));
        cmbEstado.setValue("ACTIVO");

        txtRut.textProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        txtNombre.textProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        txtTelefono.textProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        txtEdad.textProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        cmbPlan.valueProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        spnSesiones.valueProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
        spnMeses.valueProperty().addListener((obs, o, n) -> recalcularVistaPrevia());
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public void setRepository(ContratoRepository repository) {
        this.repository = repository;
        btnGuardar.setDisable(true);
        try {
            cmbPlan.setItems(FXCollections.observableArrayList(repository.obtenerPlanesDisponibles()));
            if (!cmbPlan.getItems().isEmpty()) {
                cmbPlan.getSelectionModel().selectFirst();
                btnGuardar.setDisable(false);
            } else {
                mostrarError("Planes no disponibles", "No hay planes de entrenamiento registrados.");
            }
        } catch (PersistenciaException e) {
            btnGuardar.setDisable(true);
            mostrarError("Error de carga", e.getMessage());
        }
    }

    public void setContratoEditar(Contrato contrato) {
        this.contratoEditar = contrato;
        if (contrato != null) {
            txtRut.setText(contrato.getCliente().getRut());
            txtRut.setDisable(true);
            txtNombre.setText(contrato.getCliente().getNombreCompleto());
            txtNombre.setDisable(true);
            txtEdad.setText(String.valueOf(contrato.getCliente().getEdad()));
            txtEdad.setDisable(true);
            txtTelefono.setText(contrato.getCliente().getTelefono());
            txtTelefono.setDisable(true);

            cmbPlan.getSelectionModel().clearSelection();
            cmbPlan.setValue(null);
            for (PlanEntrenamiento p : cmbPlan.getItems()) {
                if (p.getIdPlan() == contrato.getPlan().getIdPlan()) {
                    cmbPlan.setValue(p);
                    break;
                }
            }
            spnSesiones.getValueFactory().setValue(contrato.getSesionesSemanales());
            spnMeses.getValueFactory().setValue(contrato.getMesesDuracion());
            cmbEstado.setValue(contrato.getEstado());
            recalcularVistaPrevia();
        }
    }

    private Cliente obtenerCliente() {
        int edad = Integer.parseInt(txtEdad.getText().trim());
        return Cliente.crear(txtRut.getText(), txtNombre.getText(), edad, txtTelefono.getText());
    }

    private void recalcularVistaPrevia() {
        try {
            Cliente cliente = obtenerCliente();
            Contrato c = new Contrato(0, cliente, cmbPlan.getValue(),
                    spnSesiones.getValue(), spnMeses.getValue());
            String nota = cliente instanceof ClienteAdultoMayor ? " (20% de descuento)" : "";
            lblTotalCalculado.setText(String.format(Locale.forLanguageTag("es-CL"), "Total estimado: $%,d%s", c.getMontoTotal(), nota));
        } catch (NumberFormatException | ReglaNegocioException | ArithmeticException e) {
            lblTotalCalculado.setText("Total estimado: complete los datos válidos.");
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            Cliente cliente = obtenerCliente();
            int id = contratoEditar == null ? 0 : contratoEditar.getIdContrato();
            Contrato contrato = new Contrato(id, cliente, cmbPlan.getValue(),
                    spnSesiones.getValue(), spnMeses.getValue());
            contrato.setEstado(cmbEstado.getValue());

            // Se crea otro objeto al editar para no cambiar la tabla si falla MySQL.
            boolean guardado;
            if (contratoEditar == null) {
                guardado = repository.guardarContrato(contrato);
            } else {
                guardado = repository.modificarContrato(contrato);
            }
            if (!guardado) {
                mostrarError("No guardado", "No se pudo guardar el contrato. Actualice la lista.");
                return;
            }

            boolean tablaActualizada = mainController == null || mainController.cargarDatosDesdeBD();
            Alert aviso = new Alert(tablaActualizada ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING);
            aviso.setTitle("Contrato guardado");
            aviso.setHeaderText(null);
            aviso.setContentText(tablaActualizada ? "El contrato se guardó correctamente."
                    : "El contrato se guardó, pero no se pudo actualizar la tabla. Pulse Actualizar.");
            aviso.showAndWait();
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarError("Edad inválida", "Ingrese la edad como número entero.");
        } catch (ReglaNegocioException e) {
            mostrarError("Datos inválidos", e.getMessage());
        } catch (ArithmeticException e) {
            mostrarError("Monto inválido", "El monto excede el máximo permitido.");
        } catch (PersistenciaException e) {
            mostrarError("Error de persistencia", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
