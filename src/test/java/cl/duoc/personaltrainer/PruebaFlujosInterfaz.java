package cl.duoc.personaltrainer;

import cl.duoc.personaltrainer.dao.ContratoDAOImpl;
import cl.duoc.personaltrainer.dao.PersistenciaException;
import cl.duoc.personaltrainer.model.Contrato;
import cl.duoc.personaltrainer.model.PlanEntrenamiento;
import cl.duoc.personaltrainer.repository.ContratoRepository;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Flujos de usuario reales con botones, ventanas modales, alertas y MySQL aislado. */
public class PruebaFlujosInterfaz {
    private static int pruebas;

    private static void comprobar(boolean cumple, String mensaje) {
        if (!cumple) throw new AssertionError(mensaje);
        pruebas++;
        System.out.println("OK FLUJO: " + mensaje);
    }

    @FunctionalInterface
    private interface AccionModal {
        void ejecutar(Stage ventana) throws Exception;
    }

    private record Modal(String titulo, AccionModal accion) { }

    // showAndWait abre un bucle de eventos anidado. runLater permite actuar sobre
    // la ventana real cuando aparece, igual que pulsar un botón siendo usuario.
    private static void pulsar(Button boton, Modal... modales) throws Exception {
        List<Window> anteriores = List.copyOf(Window.getWindows());
        AtomicReference<Throwable> fallo = new AtomicReference<>();
        int[] atendidos = {0};
        boolean[] activo = {true};
        Runnable responder = new Runnable() {
            @Override
            public void run() {
                if (!activo[0]) return;
                try {
                    Modal esperado = modales[atendidos[0]];
                    Stage ventana = Window.getWindows().stream()
                            .filter(w -> w.isShowing() && !anteriores.contains(w))
                            .filter(w -> w instanceof Stage)
                            .map(w -> (Stage) w)
                            .filter(w -> esperado.titulo().equals(w.getTitle()))
                            .findFirst().orElseThrow(() -> new AssertionError(
                                    "No apareció la ventana: " + esperado.titulo()));
                    esperado.accion().ejecutar(ventana);
                    if (ventana.isShowing()) {
                        throw new AssertionError("La ventana no se cerró: " + esperado.titulo());
                    }
                    atendidos[0]++;
                    if (atendidos[0] < modales.length) Platform.runLater(this);
                } catch (Throwable e) {
                    fallo.set(e);
                    // Sólo cerrar las ventanas creadas por esta acción si falla la prueba.
                    for (Window w : List.copyOf(Window.getWindows())) {
                        if (w.isShowing() && !anteriores.contains(w)) w.hide();
                    }
                }
            }
        };
        if (modales.length > 0) Platform.runLater(responder);
        try {
            boton.fire();
        } finally {
            activo[0] = false;
        }
        if (fallo.get() != null) throw new AssertionError("Flujo de botón falló", fallo.get());
        if (atendidos[0] != modales.length) {
            throw new AssertionError("No se atendieron todas las ventanas esperadas");
        }
    }

    private static Modal alerta(String titulo, String contenido, ButtonType respuesta) {
        return new Modal(titulo, ventana -> {
            if (!(ventana.getScene().getRoot() instanceof DialogPane pane)) {
                throw new AssertionError("No es una alerta: " + titulo);
            }
            if (contenido != null && !pane.getContentText().contains(contenido)) {
                throw new AssertionError("Mensaje inesperado en " + titulo + ": " + pane.getContentText());
            }
            Button boton = (Button) pane.lookupButton(respuesta);
            if (boton == null) throw new AssertionError("La alerta no tiene el botón esperado");
            boton.fire();
        });
    }

    private static Button boton(Scene escena, String id) {
        return (Button) escena.lookup("#" + id);
    }

    private static TextField texto(Scene escena, String id) {
        return (TextField) escena.lookup("#" + id);
    }

    @SuppressWarnings("unchecked")
    private static ComboBox<PlanEntrenamiento> planes(Scene escena) {
        return (ComboBox<PlanEntrenamiento>) escena.lookup("#cmbPlan");
    }

    @SuppressWarnings("unchecked")
    private static Spinner<Integer> spinner(Scene escena, String id) {
        return (Spinner<Integer>) escena.lookup("#" + id);
    }

    @SuppressWarnings("unchecked")
    private static TableView<Contrato> tabla(Scene escena) {
        return (TableView<Contrato>) escena.lookup("#tblContratos");
    }

    private static List<Contrato> porRut(ContratoRepository repo, String rut) throws PersistenciaException {
        return repo.obtenerTodosLosContratos().stream().filter(c -> rut.equals(c.getRutCliente())).toList();
    }

    private static Contrato unico(ContratoRepository repo, String rut) throws PersistenciaException {
        List<Contrato> resultados = porRut(repo, rut);
        if (resultados.size() != 1) throw new AssertionError("Se esperaba exactamente un contrato de prueba");
        return resultados.get(0);
    }

    private static void llenar(Scene f, String rut, String nombre, String edad, String telefono) {
        texto(f, "txtRut").setText(rut);
        texto(f, "txtNombre").setText(nombre);
        texto(f, "txtEdad").setText(edad);
        texto(f, "txtTelefono").setText(telefono);
        spinner(f, "spnSesiones").getValueFactory().setValue(2);
        spinner(f, "spnMeses").getValueFactory().setValue(2);
    }

    private static void rechazo(Stage formulario, ContratoRepository repo, String rut,
                                String titulo, String mensaje, String prueba) throws Exception {
        pulsar(boton(formulario.getScene(), "btnGuardar"), alerta(titulo, mensaje, ButtonType.OK));
        comprobar(formulario.isShowing() && porRut(repo, rut).isEmpty()
                && !PruebaIntegracionBD.existeCliente(rut), prueba);
    }

    public static void ejecutar(Stage principal, ContratoRepository repo, int cantidad) throws Exception {
        PruebaIntegracionBD.verificarBasePruebas();
        Scene escena = principal.getScene();
        TableView<Contrato> tabla = tabla(escena);
        Button nuevo = boton(escena, "btnNuevo");
        Button editar = boton(escena, "btnEditar");
        Button eliminar = boton(escena, "btnEliminar");
        final String rut = PruebaIntegracionBD.generarRut();
        final String nombre = "Cliente flujo de prueba";
        final String telefono = "912345678";

        try {
            pulsar(nuevo, new Modal("Nuevo Contrato", formulario -> {
                llenar(formulario.getScene(), rut, nombre, "60", telefono);
                boton(formulario.getScene(), "btnCancelar").fire();
            }));
            comprobar(porRut(repo, rut).isEmpty() && !PruebaIntegracionBD.existeCliente(rut)
                    && tabla.getItems().size() == cantidad, "Nuevo -> Cancelar no registra datos");

            int[] totalEsperado = {0};
            pulsar(nuevo, new Modal("Nuevo Contrato", formulario -> {
                Scene f = formulario.getScene();
                llenar(f, rut, nombre, "9", telefono);
                rechazo(formulario, repo, rut, "Datos inválidos", "menores de 10",
                        "Guardar menor de 10 muestra error y no persiste");
                texto(f, "txtEdad").setText("abc");
                rechazo(formulario, repo, rut, "Edad inválida", "número entero",
                        "Guardar edad no numérica muestra error");
                texto(f, "txtEdad").setText("60");
                texto(f, "txtRut").setText("123");
                rechazo(formulario, repo, rut, "Datos inválidos", "RUT válido",
                        "Guardar RUT inválido muestra error");
                texto(f, "txtRut").setText(rut);
                texto(f, "txtTelefono").setText("123");
                rechazo(formulario, repo, rut, "Datos inválidos", "teléfono",
                        "Guardar teléfono inválido muestra error");
                texto(f, "txtTelefono").setText(telefono);
                PlanEntrenamiento plan = planes(f).getValue();
                totalEsperado[0] = (int) Math.round(plan.getValorBaseMensual() * 0.8) * 2;
                pulsar(boton(f, "btnGuardar"), alerta("Contrato guardado", "guardó correctamente", ButtonType.OK));
            }));
            Contrato creado = unico(repo, rut);
            comprobar(creado.getIdContrato() > 0 && creado.getMontoTotal() == totalEsperado[0]
                    && "ADULTO_MAYOR".equals(creado.getTipoCliente())
                    && tabla.getItems().size() == cantidad + 1
                    && tabla.getItems().stream().anyMatch(c -> c.getIdContrato() == creado.getIdContrato()),
                    "Nuevo -> Guardar persiste el descuento y actualiza la tabla");

            pulsar(nuevo, new Modal("Nuevo Contrato", formulario -> {
                Scene f = formulario.getScene();
                llenar(f, rut, "Nombre incompatible", "60", telefono);
                pulsar(boton(f, "btnGuardar"), alerta("Error de persistencia", "RUT ya está registrado", ButtonType.OK));
                comprobar(formulario.isShowing() && unico(repo, rut).getNombreCliente().equals(nombre),
                        "RUT existente con datos distintos API/UI no sobrescribe al cliente");
                boton(f, "btnCancelar").fire();
            }));

            texto(escena, "txtBuscar").setText(rut);
            comprobar(tabla.getItems().size() == 1 && tabla.getItems().get(0).getIdContrato() == creado.getIdContrato(),
                    "Buscar el contrato recién guardado");
            tabla.getSelectionModel().selectFirst();

            int[] nuevoTotal = {0};
            int[] nuevoPlan = {0};
            pulsar(editar, new Modal("Editar Contrato #" + creado.getIdContrato(), formulario -> {
                Scene f = formulario.getScene();
                comprobar(texto(f, "txtRut").isDisabled() && texto(f, "txtNombre").isDisabled()
                        && texto(f, "txtEdad").isDisabled() && texto(f, "txtTelefono").isDisabled()
                        && texto(f, "txtRut").getText().equals(rut),
                        "Editar bloquea los datos del cliente original");
                planes(f).getSelectionModel().select(1);
                PlanEntrenamiento plan = planes(f).getValue();
                nuevoPlan[0] = plan.getIdPlan();
                spinner(f, "spnSesiones").getValueFactory().setValue(4);
                spinner(f, "spnMeses").getValueFactory().setValue(3);
                @SuppressWarnings("unchecked")
                ComboBox<String> estado = (ComboBox<String>) f.lookup("#cmbEstado");
                estado.setValue("PAUSADO");
                nuevoTotal[0] = (int) Math.round((plan.getValorBaseMensual() + 20000) * 0.8) * 3;
                pulsar(boton(f, "btnGuardar"), alerta("Contrato guardado", "guardó correctamente", ButtonType.OK));
            }));
            Contrato modificado = unico(repo, rut);
            comprobar(modificado.getIdContrato() == creado.getIdContrato()
                    && modificado.getPlan().getIdPlan() == nuevoPlan[0]
                    && modificado.getSesionesSemanales() == 4 && modificado.getMesesDuracion() == 3
                    && modificado.getMontoTotal() == nuevoTotal[0] && "PAUSADO".equals(modificado.getEstado())
                    && tabla.getItems().size() == 1 && tabla.getItems().get(0).getMontoTotal() == nuevoTotal[0],
                    "Editar -> Guardar actualiza plan, sesiones, meses, total y estado en MySQL y tabla");

            tabla.getSelectionModel().selectFirst();
            pulsar(editar, new Modal("Editar Contrato #" + creado.getIdContrato(), formulario -> {
                spinner(formulario.getScene(), "spnMeses").getValueFactory().setValue(5);
                boton(formulario.getScene(), "btnCancelar").fire();
            }));
            comprobar(unico(repo, rut).getMesesDuracion() == 3, "Editar -> Cancelar conserva los datos");

            boton(escena, "btnActualizar").fire();
            comprobar(tabla.getItems().size() == 1 && tabla.getItems().get(0).getIdContrato() == creado.getIdContrato(),
                    "Actualizar consulta MySQL y conserva el filtro activo");
            Stage nuevaSesion = new Stage();
            try {
                new App().start(nuevaSesion);
                comprobar(tabla(nuevaSesion.getScene()).getItems().stream()
                        .anyMatch(c -> c.getIdContrato() == creado.getIdContrato() && c.getMontoTotal() == nuevoTotal[0]),
                        "Abrir otra sesión de la aplicación conserva el contrato");
            } finally {
                nuevaSesion.close();
            }

            tabla.getSelectionModel().selectFirst();
            pulsar(eliminar, alerta("Confirmar Eliminacion", "¿Esta seguro", ButtonType.CANCEL));
            comprobar(unico(repo, rut).getIdContrato() == creado.getIdContrato() && tabla.getItems().size() == 1,
                    "Eliminar -> Cancelar conserva el contrato");
            tabla.getSelectionModel().selectFirst();
            pulsar(eliminar, alerta("Confirmar Eliminacion", "¿Esta seguro", ButtonType.OK),
                    alerta("Eliminado", "eliminado correctamente", ButtonType.OK));
            comprobar(porRut(repo, rut).isEmpty() && tabla.getItems().isEmpty(), "Eliminar -> Confirmar borra de MySQL y tabla");
            boton(escena, "btnLimpiar").fire();
            comprobar(tabla.getItems().size() == cantidad, "El ciclo CRUD no altera los contratos de ejemplo");
        } finally {
            // Limpiar únicamente el RUT aleatorio generado por esta prueba.
            for (Contrato c : porRut(repo, rut)) repo.eliminarContrato(c.getIdContrato());
            PruebaIntegracionBD.eliminarClientePrueba(rut);
        }
        probarRecuperacion(cantidad);
        System.out.println("Pruebas de flujos JavaFX superadas: " + pruebas);
    }

    // El servidor real se usa antes y después; se inyecta un fallo JDBC controlado
    // para verificar la ruta de error sin parar ni modificar la base de datos.
    private static void probarRecuperacion(int cantidad) throws Exception {
        class DAOConFallo extends ContratoDAOImpl {
            boolean fallar;
            @Override
            public List<Contrato> listarTodos() throws PersistenciaException {
                if (fallar) throw new PersistenciaException("Conexión de prueba interrumpida.",
                        new SQLException("Fallo JDBC simulado", "08006"));
                return super.listarTodos();
            }
        }
        DAOConFallo dao = new DAOConFallo();
        FXMLLoader loader = App.crearCargadorPrincipal(new ContratoRepository(dao));
        Stage ventana = new Stage();
        try {
            ventana.setScene(new Scene(loader.load(), 1100, 600));
            ventana.show();
            Scene escena = ventana.getScene();
            tabla(escena).getSelectionModel().selectFirst();
            dao.fallar = true;
            pulsar(boton(escena, "btnActualizar"),
                    alerta("Error de Base de Datos", "Pulse Actualizar", ButtonType.OK));
            Label resumen = (Label) escena.lookup("#lblResumen");
            comprobar(resumen.getText().contains("Datos sin actualizar")
                    && boton(escena, "btnNuevo").isDisabled() && boton(escena, "btnEditar").isDisabled()
                    && boton(escena, "btnEliminar").isDisabled()
                    && tabla(escena).getItems().size() == cantidad, "Fallo JDBC simulado muestra alerta y protege datos obsoletos");
            dao.fallar = false;
            boton(escena, "btnActualizar").fire();
            tabla(escena).getSelectionModel().selectFirst();
            comprobar(!resumen.getText().contains("Datos sin actualizar")
                    && !boton(escena, "btnNuevo").isDisabled() && !boton(escena, "btnEditar").isDisabled()
                    && !boton(escena, "btnEliminar").isDisabled() && tabla(escena).getItems().size() == cantidad,
                    "Recuperar conexión y Actualizar vuelve a consultar MySQL");
        } finally {
            ventana.close();
        }
    }
}
