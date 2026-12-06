package cl.duoc.fotolumen.controller;


import cl.duoc.fotolumen.dao.ReservaDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;


import java.io.IOException;
import java.util.Locale;

public class MainController {
    private final ReservaDAO dao = new
            cl.duoc.fotolumen.dao.ReservaMySQLDAO();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // Importar elementos de las capas visuales fxml de main-view.fxml
    @FXML
    private Button btnGestionCliente;

    @FXML
    private Button btnGestionReserva;


    // Crear métodos para los botones de main-view.fxml
    @FXML
    private void abrirClientes() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/clientes-view.fxml")
        );
        Parent root = loader.load();
        Stage stage = (Stage) btnGestionCliente.getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setTitle ("Fotolumen - Gestión de clientes");

    }

    @FXML
    private void abrirReservas()throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/reservas-view.fxml")
        );
        Parent root = loader.load();
        Stage stage = (Stage) btnGestionReserva.getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setTitle ("Fotolumen - Gestión de reservas");
    }

}
