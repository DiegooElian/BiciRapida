package cl.bicirapida;

import cl.bicirapida.controller.PrincipalController;
import cl.bicirapida.persistence.EquipoDaoImpl;
import cl.bicirapida.persistence.EquipoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            var fxmlUrl = getClass().getResource("/cl/bicirapida/view/PrincipalView.fxml");
            if (fxmlUrl == null) {
                throw new RuntimeException("No se encontró /cl/bicirapida/view/PrincipalView.fxml en resources.");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            PrincipalController controller = loader.getController();
            controller.setRepository(new EquipoRepository(new EquipoDaoImpl()));

            Scene scene = new Scene(root, 1080, 650);
            var cssUrl = getClass().getResource("/cl/bicirapida/css/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            primaryStage.setTitle("BiciRapida");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Throwable t) {
            t.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error al iniciar BiciRapida");
            alert.setHeaderText(t.getClass().getSimpleName());
            alert.setContentText(t.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}