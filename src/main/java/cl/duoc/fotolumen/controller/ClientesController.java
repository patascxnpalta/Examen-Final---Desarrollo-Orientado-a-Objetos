package cl.duoc.fotolumen.controller;

import cl.duoc.fotolumen.dao.ClienteDao;
import cl.duoc.fotolumen.dao.ClienteMySQLDAO;
import cl.duoc.fotolumen.dao.PersistenciaException;
import cl.duoc.fotolumen.model.Cliente;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;


import java.io.IOException;

public class ClientesController {
    // Conexión con operaciones de la tabla Cliente
    private ClienteDao clienteDao = new ClienteMySQLDAO();

    // Importar elementos de la ventana clientes-view.fxml
    @FXML
    private Button bntMenuprincipal;

    @FXML
    private Button bntClientes;

    @FXML
    private Button bntReservas;

    @FXML
    private HBox barraNavegacion;

    @FXML
    private TextField txtNombreCliente;

    @FXML
    private TextField txtCorreoCliente;

    @FXML
    private Label lblMensajeError;

    @FXML
    private Button btnRegistrarCliente;


    // Métodos de la ventana clientes-view.fxml
    private void cambiarVentana (String archivoFXML, String titulo)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource(archivoFXML));
        Parent root = loader.load();
        Stage stage = (Stage) barraNavegacion.getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setTitle(titulo);
    }


    @FXML
    private void irMenuPrincipal() throws IOException {
        cambiarVentana("/main-view.fxml", "FotoLumen - Inicio");
    }

    @FXML
    private void irClientes() {
    }

    @FXML
    private void irReservas()throws IOException {
        cambiarVentana("/reservas-view.fxml", "FotoLumen - Gestión de reservas");
    }

    // Metodo para validar los datos del Cliente (nombre, correo y código)
    @FXML
    private void validarDatosCliente() {
        try{
            // Obtener datos ingresados en los TextField
            String nombre = txtNombreCliente.getText();
            String correo = txtCorreoCliente.getText();

            // Creación objeto cliente sin código
            Cliente cliente = new Cliente (nombre, correo);
            // Registrar cliente en MySQL
            clienteDao.inserta(cliente);
            // Mensaje validación exitosa
            lblMensajeError.setText("Validación exitosa: Cliente registrado correctamente. Código: "+ cliente.getCodigo());
            lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#287A46"));

            // Limpiar campos
            txtNombreCliente.clear();
            txtCorreoCliente.clear();

        } catch (IllegalArgumentException e) {
            // Mensajes validación fallida
            lblMensajeError.setText(e.getMessage());
            lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#B83232"));

        } catch (PersistenciaException e) {
            // Error guardar datos en la BD
            lblMensajeError.setText(e.getMessage());
            lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#B83232"));

        }
    }

}
