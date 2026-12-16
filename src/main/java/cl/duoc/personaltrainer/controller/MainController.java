package cl.duoc.personaltrainer.controller;

import cl.duoc.personaltrainer.dao.PersistenciaException;
import cl.duoc.personaltrainer.model.Contrato;
import cl.duoc.personaltrainer.model.ReporteContratos;
import cl.duoc.personaltrainer.repository.ContratoRepository;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Contrato> tblContratos;
    @FXML private TableColumn<Contrato, Integer> colId;
    @FXML private TableColumn<Contrato, String> colRut;
    @FXML private TableColumn<Contrato, String> colCliente;
    @FXML private TableColumn<Contrato, String> colTipo;
    @FXML private TableColumn<Contrato, String> colPlan;
    @FXML private TableColumn<Contrato, Integer> colSesiones;
    @FXML private TableColumn<Contrato, Integer> colMeses;
    @FXML private TableColumn<Contrato, Integer> colTotal;
    @FXML private TableColumn<Contrato, String> colEstado;
    @FXML private Label lblResumen;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnActualizar;

    private final ContratoRepository repository;

    private final ObservableList<Contrato> listaObservable =
            FXCollections.observableArrayList();

    private FilteredList<Contrato> listaFiltrada;
    private final BooleanProperty datosActualizados = new SimpleBooleanProperty(false);

    public MainController(ContratoRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repository requerido");
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltradoDinamico();

        btnNuevo.disableProperty().bind(datosActualizados.not());
        btnEditar.disableProperty().bind(
                tblContratos.getSelectionModel()
                        .selectedItemProperty().isNull().or(datosActualizados.not()));

        btnEliminar.disableProperty().bind(
                tblContratos.getSelectionModel()
                        .selectedItemProperty().isNull().or(datosActualizados.not()));

        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {

        colId.setCellValueFactory(new PropertyValueFactory<>("idContrato"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rutCliente"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoCliente"));
        colPlan.setCellValueFactory(new PropertyValueFactory<>("nombrePlan"));
        colSesiones.setCellValueFactory(new PropertyValueFactory<>("sesionesSemanales"));
        colMeses.setCellValueFactory(new PropertyValueFactory<>("mesesDuracion"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("montoTotal"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
    }

    private void configurarFiltradoDinamico() {

        listaFiltrada = new FilteredList<>(listaObservable, p -> true);

        txtBuscar.textProperty().addListener((obs, valorAnterior, valorNuevo) -> {

            String filtro = (valorNuevo == null)
                    ? "" : valorNuevo.trim().toLowerCase(Locale.ROOT);

            listaFiltrada.setPredicate(contrato -> {

                if (filtro.isEmpty()) return true;

                return contrato.getRutCliente().toLowerCase(Locale.ROOT).contains(filtro)
                        || contrato.getNombreCliente().toLowerCase(Locale.ROOT).contains(filtro)
                        || contrato.getNombrePlan().toLowerCase(Locale.ROOT).contains(filtro)
                        || contrato.getTipoCliente().toLowerCase(Locale.ROOT).contains(filtro)
                        || contrato.getEstado().toLowerCase(Locale.ROOT).contains(filtro);
            });

            actualizarResumen();
        });

        SortedList<Contrato> listaOrdenada = new SortedList<>(listaFiltrada);

        listaOrdenada.comparatorProperty().bind(
                tblContratos.comparatorProperty());

        tblContratos.setItems(listaOrdenada);
    }

    public boolean cargarDatosDesdeBD() {

        try {
            listaObservable.setAll(repository.obtenerTodosLosContratos());
            datosActualizados.set(true);
            actualizarResumen();
            return true;

        } catch (PersistenciaException e) {
            datosActualizados.set(false);
            actualizarResumen();
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de Base de Datos",
                    e.getMessage() + " Pulse Actualizar para volver a conectar."
            );
            return false;
        }
    }

    private void actualizarResumen() {

        ReporteContratos reporte = new ReporteContratos(listaFiltrada);

        lblResumen.setText(String.format(Locale.forLanguageTag("es-CL"),
                "Contratos visibles: %d | Contratos adulto mayor: %d | Ingresos proyectados: $%,d%s",
                listaFiltrada.size(),
                reporte.contarClientesAdultoMayor(),
                reporte.calcularIngresosTotales(),
                datosActualizados.get() ? "" : " | Datos sin actualizar"
        ));
    }

    @FXML
    private void handleNuevoContrato() {
        abrirFormularioContrato(null);
    }

    @FXML
    private void handleEditarContrato() {

        Contrato seleccionado =
                tblContratos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Seleccion requerida",
                    "Seleccione un contrato de la tabla para editar."
            );

            return;
        }

        abrirFormularioContrato(seleccionado);
    }

    @FXML
    private void handleEliminarContrato() {

        Contrato seleccionado =
                tblContratos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Seleccion requerida",
                    "Seleccione un contrato de la tabla para eliminar."
            );

            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Confirmar Eliminacion");
        confirm.setHeaderText("Eliminar contrato #" + seleccionado.getIdContrato());

        confirm.setContentText(
                "¿Esta seguro de eliminar el contrato de "
                        + seleccionado.getNombreCliente() + "?"
        );

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            try {

                if (repository.eliminarContrato(seleccionado.getIdContrato())) {

                    if (cargarDatosDesdeBD()) {
                        mostrarAlerta(
                                Alert.AlertType.INFORMATION,
                                "Eliminado",
                                "Contrato eliminado correctamente."
                        );
                    } else {
                        mostrarAlerta(Alert.AlertType.WARNING, "Eliminado",
                                "El contrato se eliminó, pero no se pudo actualizar la tabla.");
                    }

                } else {

                    cargarDatosDesdeBD();

                    mostrarAlerta(
                            Alert.AlertType.WARNING,
                            "Sin cambios",
                            "El contrato ya no existe."
                    );
                }

            } catch (PersistenciaException e) {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error al eliminar",
                        e.getMessage()
                );
            }
        }
    }

    @FXML
    private void handleActualizar() {
        cargarDatosDesdeBD();
    }

    @FXML
    private void handleLimpiarFiltro() {
        txtBuscar.clear();
    }

    private void abrirFormularioContrato(Contrato contratoEditar) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/personaltrainer/view/contrato-view.fxml"
                    )
            );

            Parent root = loader.load();

            ContratoController controller = loader.getController();

            controller.setMainController(this);
            controller.setRepository(repository);
            controller.setContratoEditar(contratoEditar);

            Stage stage = new Stage();

            stage.setTitle(
                    contratoEditar == null
                            ? "Nuevo Contrato"
                            : "Editar Contrato #" + contratoEditar.getIdContrato()
            );

            stage.initOwner(btnNuevo.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de Navegacion",
                    "No se pudo abrir el formulario: " + e.getMessage()
            );
        }
    }

    private void mostrarAlerta(
            Alert.AlertType tipo, String titulo, String mensaje) {

        Alert alert = new Alert(tipo);

        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
