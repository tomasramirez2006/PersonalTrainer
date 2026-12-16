package cl.duoc.personaltrainer;

import cl.duoc.personaltrainer.controller.MainController;
import cl.duoc.personaltrainer.dao.ContratoDAOImpl;
import cl.duoc.personaltrainer.repository.ContratoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ContratoRepository repository = new ContratoRepository(new ContratoDAOImpl());
        FXMLLoader loader = crearCargadorPrincipal(repository);
        Scene scene = new Scene(loader.load(), 1100, 600);
        stage.setTitle("Personal Trainer - Gestion de Contratos");
        stage.setScene(scene);
        stage.setMinWidth(850);
        stage.setMinHeight(480);
        stage.show();
    }

    // App es el punto donde se conectan las capas; el controlador no crea el DAO.
    static FXMLLoader crearCargadorPrincipal(ContratoRepository repository) {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/personaltrainer/view/main-view.fxml"));
        loader.setControllerFactory(tipo -> {
            if (tipo == MainController.class) {
                return new MainController(repository);
            }
            throw new IllegalArgumentException("Controlador no previsto: " + tipo.getName());
        });
        return loader;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
