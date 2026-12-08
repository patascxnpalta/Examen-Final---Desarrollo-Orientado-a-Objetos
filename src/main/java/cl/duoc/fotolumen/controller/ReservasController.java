package cl.duoc.fotolumen.controller;

import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.dao.ReservaDAO;
import cl.duoc.fotolumen.dao.ReservaMySQLDAO;
import cl.duoc.fotolumen.model.Cliente;
import cl.duoc.fotolumen.model.Retrato;
import cl.duoc.fotolumen.model.Producto;

import cl.duoc.fotolumen.dao.ClienteDao;
import cl.duoc.fotolumen.dao.ClienteMySQLDAO;
import cl.duoc.fotolumen.dao.PersistenciaException;

import javafx.scene.control.Alert;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.collections.ObservableList;

import javafx.scene.control.Button;
import java.io.IOException;


public class ReservasController {

    // Importar elementos de la ventana reservas-view.fxml
    @FXML
    private Button bntMenuPrincipal;

    @FXML
    private Button bntClientes;

    @FXML
    private Button bntReservas;

    @FXML
    private HBox barraNavegacion;

    @FXML
    private TableView<ReservaFoto> tablaReservas;

    @FXML
    private TableColumn<ReservaFoto, String> colSolicitud;

    @FXML
    private TableColumn<ReservaFoto, String> colDatos;

    @FXML
    private TableColumn<ReservaFoto, String> colCostoTotal;

    @FXML
    private TableColumn<ReservaFoto, String> colCliente;

    @FXML
    private TextField txtBuscarReserva;

    @FXML
    private ComboBox<String> cbxCampoBusqueda;

    @FXML
    private ComboBox<String> cbxTipoReserva;

    @FXML
    private ComboBox<String> cbxFondo;

    @FXML
    private ComboBox<String> cbxEscala;

    @FXML
    private ComboBox<String> cbxEdicion;

    @FXML
    private TextField txtCantSesiones;

    @FXML
    private TextField txtCantPersonas;

    @FXML
    private TextField txtCodigoCliente;

    @FXML
    private TextField txtCodigoReserva;

    @FXML
    private Label lblMensajeError;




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

    /* Método para validadr datos de la reserva: solicitud/código,
        datos (atributos comunes: cant. sesiones, cant. sesiones.
        atributos comunes:  cant personas y tipo de fondo o
        tipo de escala y de edición)
     */


    // Importar colecciones (observable y DAO)
    private ObservableList<ReservaFoto> listaReservas = FXCollections.observableArrayList();
    private ReservaDAO dao = new ReservaMySQLDAO();
    private ClienteDao clienteDao = new ClienteMySQLDAO();

    @FXML
    private void initialize() {
        cbxCampoBusqueda.getItems().addAll("Código","Nombre");
        cbxTipoReserva.getItems().addAll("Retrato","Producto");
        cbxFondo.getItems().addAll("Simple","Especial");
        cbxEscala.getItems().addAll("Pequeña","Grande");
        cbxEdicion.getItems().addAll("Básica","Avanzada");
        configurarTabla();

        cbxTipoReserva.setOnAction(event -> configurarCamposPorTipo());
        configurarCamposPorTipo();

    }

    private void configurarTabla() {

        colSolicitud.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCodigo()
                ));

        colDatos.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().obtenerDatos()
                ));

        colCostoTotal.setCellValueFactory(cell ->
                new SimpleStringProperty( "$" + cell.getValue().calcularValor()
                ));

        colCliente.setCellValueFactory(cell ->
                new SimpleStringProperty( cell.getValue().getCliente().getCodigo()
                ));

        tablaReservas.setItems(listaReservas);
    }

    private void configurarCamposPorTipo(){
        String tipo = cbxTipoReserva.getValue();

        boolean esRetrato = "Retrato".equals(tipo);
        boolean esProducto = "Producto".equals(tipo);

        // Habilitar y deshabilitar campos según el subtipo
        txtCantPersonas.setDisable(!esRetrato);
        cbxFondo.setDisable(!esRetrato);
        cbxEscala.setDisable(!esProducto);
        cbxEdicion.setDisable(!esProducto);

        }

    }







