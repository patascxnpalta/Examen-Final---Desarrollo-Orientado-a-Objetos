package cl.duoc.fotolumen.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.awt.*;
import java.io.IOException;

public class ReservasController {

    // Importar elementos de la ventana reservas-view.fxml
    @FXML
    private Button bntMenuprincipal;

    @FXML
    private Button bntClientes;

    @FXML
    private Button bntReservas;

    @FXML
    private HBox barraNavegacion;

    // Métodos de la ventana reservas-view.fxml
    private void cambiarVentana (String archivoFXML, String titulo)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource(archivoFXML));
        Parent root = loader.load();
        Stage stage = (Stage) barraNavegacion.getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setTitle(titulo);
    }


    @FXML
    private void irMenuPrincipal()throws IOException {
        cambiarVentana("/main-view.fxml", "FotoLumen - Inicio");
    }

    @FXML
    private void irClientes() throws IOException {
        cambiarVentana("/clientes-view.fxml", "FotoLumen - Gestión de clientes");
    }

    @FXML
    private void irReservas() {

    }

}

