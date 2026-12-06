package cl.duoc.fotolumen;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


// Cargar ventana principal de main-view.fxml
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        primaryStage.setTitle("FotoLumen - Registro de clientes y reservas");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
