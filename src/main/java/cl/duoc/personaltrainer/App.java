package cl.duoc.personaltrainer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/personaltrainer/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 600);
        stage.setTitle("Personal Trainer - Gestion de Contratos");
        stage.setScene(scene);
        stage.setMinWidth(850);
        stage.setMinHeight(480);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
