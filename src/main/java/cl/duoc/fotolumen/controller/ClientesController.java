package cl.duoc.fotolumen.controller;

import cl.duoc.fotolumen.repository.ClienteRepository;
import cl.duoc.fotolumen.dao.PersistenciaException;
import cl.duoc.fotolumen.model.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.collections.transformation.FilteredList;


import java.io.IOException;

public class ClientesController {
    // Conexión con operaciones de la tabla Cliente
    private final ClienteRepository clienteRepository =
            new ClienteRepository();

    private static final String COLOR_ERROR = "#B83232";
    private static final String COLOR_EXITO = "#287A46";
    private static final String COLOR_INFO = "#3b6a81";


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

    @FXML
    private TableView<Cliente> tablaClientes;

    @FXML
    private TableColumn<Cliente,String> colCodigoCliente;

    @FXML
    private TableColumn<Cliente,String> colNombre;

    @FXML
    private TableColumn<Cliente,String> colCorreo;

    @FXML
    private TextField txtBuscarCliente;
    @FXML
    private ComboBox <String> cbxCampoBusqueda;

    @FXML
    private TextField txtCodigoCliente;

    @FXML
    private Button btnEditarCliente;

    @FXML
    private Button btnCancelarEdicion;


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
            clienteRepository.inserta(cliente);
            cargarClientes();       //---> carga inmediatamente los nuevos registros, actualiza la tabla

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

    // Método para enlistar datos en la tabla
    // Lista para almacenar los clientes mostrados en la tabla
    private ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private FilteredList <Cliente> clientesFiltrados;
    // Se ejecuta automáticamente
    @FXML
    public void initialize (){
        colCodigoCliente.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        // Aplicar opciones del ComboBox
        cbxCampoBusqueda.getItems().setAll("","Código", "Nombre", "Correo");    // "" -> buscar los tres campos simultáneamente
        cbxCampoBusqueda.getSelectionModel().selectFirst();

        // Filtrar lista
        clientesFiltrados = new FilteredList<>(listaClientes, p-> true);
        // Mostrar lista filtrada
        SortedList<Cliente> clientesOrdenados = new SortedList<>(clientesFiltrados);
        clientesOrdenados.comparatorProperty().bind(tablaClientes.comparatorProperty());
        tablaClientes.setItems(clientesOrdenados);
        // Detectar cambios en txtBuscarCliente
        txtBuscarCliente.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            filtrarClientes();
        });
        // Detectar cambios según campo seleccionado
        cbxCampoBusqueda.valueProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            filtrarClientes();
        });

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((observable, anterior, cliente) -> {
            if (cliente != null && !confirmacionEdicionPendiente) {
                txtCodigoCliente.setText(cliente.getCodigo());
                txtNombreCliente.setText(cliente.getNombre());
                txtCorreoCliente.setText(cliente.getCorreo());

                txtCodigoCliente.setEditable(false);
            }
        });

        // Cargar registros
        cargarClientes();
    }

    private void filtrarClientes() {

        String texto = txtBuscarCliente.getText().trim().toLowerCase();
        String campo = cbxCampoBusqueda.getValue();
        clientesFiltrados.setPredicate(cliente -> {
            // Mortrar clientes si el buscador está vacío
            if (texto.isEmpty()) {
                return true;
            }
            // Si no hay selección, se buscará en todos los campos
            if (campo == null || campo.isEmpty()) {
                return cliente.getCodigo().toLowerCase().contains(texto)
                        || cliente.getNombre().toLowerCase().contains(texto)
                        || cliente.getCorreo().toLowerCase().contains(texto);
            }
            // Buscar por campo seleccionado en cbxCampoBusqueda
            switch (campo) {
                case "Código":
                    return cliente.getCodigo().toLowerCase().contains(texto);

                case "Nombre":
                    return cliente.getNombre().toLowerCase().contains(texto);

                case "Correo":
                    return cliente.getCorreo().toLowerCase().contains(texto);

                default:
                    return false;
            }
        });
    }


    // obtener desde la BD los clientes
    /** Se le agrega al metodo que al cargar un nuevo dato,
     * la búsqueda no se reinicia a la lista original
     */
    private void cargarClientes(){
        try {
            listaClientes.setAll(clienteRepository.obtenerTodos());
        } catch (PersistenciaException e) {
            lblMensajeError.setText((e.getMessage()));
            lblMensajeError.setTextFill(javafx.scene.paint.Color.web("B83232"));
        }
    }

    // Método para editar cliente y confirmar la operación

    // Controla espera de confirmación de la edición
    private boolean confirmacionEdicionPendiente = false;

    @FXML
    private void editarCliente() {
        // Solicitar confirmación
        if (!confirmacionEdicionPendiente) {

            String codigo = txtCodigoCliente.getText().trim();
            String nombre = txtNombreCliente.getText().trim();
            String correo = txtCorreoCliente.getText().trim();

            // Validar campos no vacíos
            if (codigo.isEmpty() || nombre.isEmpty() || correo.isEmpty()) {
                lblMensajeError.setText("ERROR: Debe completar los campos solicitados para editar. No dejarlos vacíos.");
                lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#B83232"));
                return;
            }
            // Mostrar confirmación
            lblMensajeError.setText("¿Está seguro de que desea modificar al cliente " + codigo + " ?");
            lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#031926"));

            confirmacionEdicionPendiente = true;
            btnRegistrarCliente.setDisable(true);

            btnEditarCliente.setText("Confirmar edición");
            btnCancelarEdicion.setVisible(true);
            btnCancelarEdicion.setManaged(true);

        } else {
            // Confirmar y actualizar
            try {
                Cliente cliente = new Cliente(
                        txtCodigoCliente.getText().trim(),
                        txtNombreCliente.getText().trim(),
                        txtCorreoCliente.getText().trim()
                );
                clienteRepository.actualizar(cliente);
                lblMensajeError.setText("Validación exitosa: Cliente actualizado correctamente");
                lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#287A46"));
                // Actualizar tabla
                cargarClientes();
                // Limpiar campos
                txtCodigoCliente.clear();
                txtNombreCliente.clear();
                txtCorreoCliente.clear();
                // Restablecer edición
                restablecerEdicion();
            } catch (IllegalArgumentException | PersistenciaException e) {
                lblMensajeError.setText(e.getMessage());
                lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#B83232"));
            }
        }
    }

    // Cancelar Edición
    @FXML
    private void cancelarEdicion() {
        restablecerEdicion();
        lblMensajeError.setText("Edición cancelada");
        lblMensajeError.setTextFill(javafx.scene.paint.Color.web(COLOR_INFO));
    }

    // metodo auxiliar restablecer edición
    private void restablecerEdicion() {
        confirmacionEdicionPendiente = false;
        btnEditarCliente.setText("Editar Cliente");

        btnCancelarEdicion.setVisible(false);
        btnCancelarEdicion.setManaged(false);

        btnRegistrarCliente.setDisable(false);
        txtCodigoCliente.setEditable(true);
    }

    @FXML
    private void buscarClienteParaEditar() {
        String codigo = txtCodigoCliente.getText().trim();
        if(codigo.isEmpty()) {
            txtNombreCliente.clear();
            txtCorreoCliente.clear();
            return;
        } try {
            Cliente cliente = clienteRepository.obtenerClientes(codigo);
            if (cliente != null) {
                txtNombreCliente.setText(cliente.getNombre());
                txtCorreoCliente.setText(cliente.getCorreo());
                txtCodigoCliente.setEditable(false);
                lblMensajeError.setText("Validación exitosa: Cliente encontrado correctamente.");
                lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#287A46"));
            }else {
                txtNombreCliente.clear();
                txtCorreoCliente.clear();lblMensajeError.setText("Error: Código inválido. No existe cliente con este código ");
                lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#B83232"));
                
            }
        } catch (PersistenciaException e) {
            lblMensajeError.setText(e.getMessage());
            lblMensajeError.setTextFill(javafx.scene.paint.Color.web("#B83232"));
        }
    }

    @FXML
    private void eliminarCliente() {
        // No se puede eliminar mientras hay una edición esperando confirmación
        if (confirmacionEdicionPendiente) {
            mostrarMensaje("Confirme o cancele la edición pendiente antes de eliminar un cliente.", COLOR_ERROR);
            return;
        }

        String codigo = txtCodigoCliente.getText().trim();

        if (codigo.isEmpty()) {
            mostrarMensaje("ERROR: Ingrese o seleccione el código del cliente que desea eliminar.", COLOR_ERROR);
            return;
        }

        try {
            if (clienteRepository.obtenerClientes(codigo) == null) {
                mostrarMensaje("ERROR: No existe un cliente con el código " + codigo + ".", COLOR_ERROR);
                return;
            }

            // Verificar antes de pedir confirmación
            if (clienteRepository.tieneReservas(codigo)) {
                mostrarMensaje("ERROR: No se puede eliminar el cliente " + codigo
                        + " porque tiene reservas asociadas.", COLOR_ERROR);
                return;
            }

            // Pedir confirmación antes de borrar
            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Está seguro de que desea eliminar al cliente " + codigo
                            + "?\nEsta acción no se puede deshacer.",
                    ButtonType.YES, ButtonType.NO);
            alerta.setTitle("Confirmar eliminación");
            alerta.setHeaderText(null);
            alerta.initOwner(tablaClientes.getScene().getWindow());

            if (alerta.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
                mostrarMensaje("Eliminación cancelada.", COLOR_INFO);
                return;
            }

            // El DAO vuelve a verificar la regla dentro de una transacción
            clienteRepository.eliminar(codigo);

            cargarClientes();
            txtCodigoCliente.clear();
            txtNombreCliente.clear();
            txtCorreoCliente.clear();
            tablaClientes.getSelectionModel().clearSelection();

            mostrarMensaje("Validación exitosa: Cliente " + codigo + " eliminado correctamente.", COLOR_EXITO);

        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), COLOR_ERROR);
        }
    }
    private void mostrarMensaje(String mensaje, String color) {
        lblMensajeError.setText(mensaje);
        lblMensajeError.setTextFill(javafx.scene.paint.Color.web(color));
    }


}
