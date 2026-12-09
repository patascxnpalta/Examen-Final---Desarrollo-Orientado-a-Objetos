package cl.duoc.fotolumen.controller;

import cl.duoc.fotolumen.repository.ClienteRepository;
import cl.duoc.fotolumen.repository.ReservaRepository;
import cl.duoc.fotolumen.dao.PersistenciaException;
import cl.duoc.fotolumen.model.Cliente;
import cl.duoc.fotolumen.model.Producto;
import cl.duoc.fotolumen.model.ReservaFoto;
import cl.duoc.fotolumen.model.Retrato;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.layout.Region;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;


public class ReservasController {

    // Colores de los mensajes
    private static final String COLOR_ERROR = "#B83232";
    private static final String COLOR_EXITO = "#287A46";
    private static final String COLOR_INFO = "#3b6a81";

    // Formato de moneda chilena para la columna "Costo total"
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final NumberFormat FORMATO_MONEDA = NumberFormat.getCurrencyInstance(LOCALE_CL);

    // Opciones del filtro de búsqueda
    private static final String CAMPO_TODOS = "Todos";
    private static final String CAMPO_CODIGO = "Código";
    private static final String CAMPO_CODIGO_CLIENTE = "Código cliente";
    private static final String CAMPO_NOMBRE_CLIENTE = "Nombre cliente";
    private static final String CAMPO_TIPO = "Tipo";
    private static final String CAMPO_ESTADO = "Estado";

    // Importar elementos de la ventana reservas-view.fxml
    @FXML
    private HBox barraNavegacion;

    @FXML
    private TableView<ReservaFoto> tablaReservas;

    @FXML
    private TableColumn<ReservaFoto, String> colSolicitud;

    @FXML
    private TableColumn<ReservaFoto, String> colDatos;

    @FXML
    private TableColumn<ReservaFoto, Number> colCostoTotal;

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

    @FXML
    private Button btnIngresarReserva;

    @FXML
    private Button btnEditarReserva;

    @FXML
    private Button btnEliminarReserva;

    @FXML
    private Button btnCancelarEdicion;

    @FXML
    private Button btnAvanzarEstado;


    // Colecciones y acceso a datos mediante Repository
    private final ObservableList<ReservaFoto> listaReservas = FXCollections.observableArrayList();
    private FilteredList<ReservaFoto> reservasFiltradas;
    private final ReservaRepository reservaRepository =
            new ReservaRepository();

    private final ClienteRepository clienteRepository =
            new ClienteRepository();

    // Control de la edición en dos pasos (editar -> confirmar)
    private boolean edicionPendiente = false;
    private String codigoEnEdicion = null;


    // Navegación entre ventanas
    private void cambiarVentana(String archivoFXML, String titulo)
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
    private void irClientes() throws IOException {
        cambiarVentana("/clientes-view.fxml", "FotoLumen - Gestión de clientes");
    }

    @FXML
    private void irReservas() {
        // Ya se está en la ventana de reservas
    }

    // Inicialización (se ejecuta automáticamente al cargar el FXML)
    @FXML
    private void initialize() {
        cbxCampoBusqueda.getItems().setAll(CAMPO_TODOS, CAMPO_CODIGO, CAMPO_CODIGO_CLIENTE,
                CAMPO_NOMBRE_CLIENTE, CAMPO_TIPO, CAMPO_ESTADO);
        cbxCampoBusqueda.getSelectionModel().selectFirst();

        cbxTipoReserva.getItems().setAll("Retrato", "Producto");
        cbxFondo.getItems().setAll("Simple", "Especial");
        cbxEscala.getItems().setAll("Pequeña", "Grande");
        cbxEdicion.getItems().setAll("Básica", "Avanzada");
        btnAvanzarEstado.setVisible(false);
        btnAvanzarEstado.setManaged(false);

        configurarTabla();
        configurarBuscador();

        cbxTipoReserva.setOnAction(event -> configurarCamposPorTipo());
        configurarCamposPorTipo();

        // Al seleccionar una fila, sus datos se cargan en el formulario para editar o eliminar
        tablaReservas.getSelectionModel().selectedItemProperty().addListener((observable, anterior, reserva) -> {
            if (reserva != null && !edicionPendiente) {
                cargarFormulario(reserva);
                btnAvanzarEstado.setVisible(true);
                btnAvanzarEstado.setManaged(true);
                // Reserva finalizada no puede avanzar más
                btnAvanzarEstado.setDisable("Finalizada".equals(reserva.getEstado()));

            }else {
                btnAvanzarEstado.setVisible(false);
                btnAvanzarEstado.setManaged(false);
            }
        });

        // Mostrar las solicitudes guardadas en la BD
        cargarReservas();
    }

    // Define qué muestra cada columna de la tabla
    private void configurarTabla() {
        tablaReservas.setFixedCellSize(-1);

        colSolicitud.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCodigo()));

        colDatos.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().obtenerDatos()));

        // Se guarda el valor numérico (para que ordene bien) y se muestra con formato de moneda
        colCostoTotal.setCellValueFactory(cell ->
                new SimpleDoubleProperty(cell.getValue().calcularValor()));
        colCostoTotal.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : FORMATO_MONEDA.format(valor.doubleValue()));
            }
        });

        colCliente.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCliente().getCodigo()
                        + " - " + cell.getValue().getCliente().getNombre()));

        // Las columnas con texto largo muestran el contenido completo en un tooltip
        agregarTooltip(colDatos);
        agregarTooltip(colCliente);

        // Cambiar estilo de la fila de acuerdo al estado de la reserva
        // Aplicar un estilo diferente a cada fila según el estado de la reserva

        tablaReservas.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(ReservaFoto reserva, boolean vacia) {
                super.updateItem(reserva, vacia);
                // Limpiar estilos anteriores
                setStyle("");

                if (vacia || reserva == null) {
                    return;
                }
                switch (reserva.getEstado().toLowerCase()) {
                    case "pendiente":
                        setStyle("-fx-background-color: #F4E9CD;");
                        break;
                    case "en proceso":
                        setStyle("-fx-background-color: #B8D9E8;");
                        break;
                    case "finalizada":
                        setStyle("-fx-background-color: #B9D8B5;");
                        break;
                }
            }
        });

        tablaReservas.setPlaceholder(new Label("No hay solicitudes para mostrar."));
    }

    // Permite mostrar textos largos en varias líneas
    private void agregarTooltip(TableColumn<ReservaFoto, String> columna) {

        columna.setCellFactory(col -> new TableCell<>() {

            {
                setWrapText(true);
                setPrefHeight(Region.USE_COMPUTED_SIZE);
            }

            @Override
            protected void updateItem(String texto, boolean vacio) {
                super.updateItem(texto, vacio);

                setText(vacio ? null : texto);
                setTooltip(vacio || texto == null ? null : new Tooltip(texto));
            }
        });
    }

    // Lista original -> lista filtrada (buscador) -> lista ordenada (clic en encabezados) -> tabla
    private void configurarBuscador() {
        reservasFiltradas = new FilteredList<>(listaReservas, reserva -> true);

        SortedList<ReservaFoto> reservasOrdenadas = new SortedList<>(reservasFiltradas);
        reservasOrdenadas.comparatorProperty().bind(tablaReservas.comparatorProperty());
        tablaReservas.setItems(reservasOrdenadas);

        // Filtrar cada vez que cambia el texto o el campo seleccionado
        txtBuscarReserva.textProperty().addListener((observable, anterior, nuevo) -> filtrarReservas());
        cbxCampoBusqueda.valueProperty().addListener((observable, anterior, nuevo) -> filtrarReservas());
    }

    private void filtrarReservas() {
        String texto = txtBuscarReserva.getText() == null
                ? "" : txtBuscarReserva.getText().trim().toLowerCase(LOCALE_CL);
        String campo = cbxCampoBusqueda.getValue();

        reservasFiltradas.setPredicate(reserva -> {
            // Buscador vacío: se muestran todas
            if (texto.isEmpty()) {
                return true;
            }
            // "Todos": se busca en todos los campos a la vez
            if (campo == null || CAMPO_TODOS.equals(campo)) {
                return coincide(reserva.getCodigo(), texto)
                        || coincide(reserva.getCliente().getCodigo(), texto)
                        || coincide(reserva.getCliente().getNombre(), texto)
                        || coincide(reserva.getTipo(), texto)
                        || coincide(reserva.getEstado(), texto);
            }
            // Buscar solo en el campo seleccionado
            return switch (campo) {
                case CAMPO_CODIGO -> coincide(reserva.getCodigo(), texto);
                case CAMPO_CODIGO_CLIENTE -> coincide(reserva.getCliente().getCodigo(), texto);
                case CAMPO_NOMBRE_CLIENTE -> coincide(reserva.getCliente().getNombre(), texto);
                case CAMPO_TIPO -> coincide(reserva.getTipo(), texto);
                case CAMPO_ESTADO -> coincide(reserva.getEstado(), texto);
                default -> false;
            };
        });
    }

    // true si el valor contiene el texto buscado (sin distinguir mayúsculas)
    private boolean coincide(String valor, String texto) {
        return valor != null && valor.toLowerCase(LOCALE_CL).contains(texto);
    }

    // Obtiene desde la BD todas las reservas (el filtro activo se mantiene)
    private void cargarReservas() {
        try {
            listaReservas.setAll(reservaRepository.obtenerTodos());
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError("Error al cargar las reservas: " + e.getMessage());
        }
    }

    // Habilitar y deshabilitar campos según el subtipo
    private void configurarCamposPorTipo() {
        String tipo = cbxTipoReserva.getValue();

        boolean esRetrato = "Retrato".equals(tipo);
        boolean esProducto = "Producto".equals(tipo);

        txtCantPersonas.setDisable(!esRetrato);
        cbxFondo.setDisable(!esRetrato);
        cbxEscala.setDisable(!esProducto);
        cbxEdicion.setDisable(!esProducto);
    }


    // Ingresar reserva
    @FXML
    private void ingresarReserva() {
        if (edicionPendiente) {
            mostrarError("Confirme o cancele la edición pendiente antes de ingresar una reserva nueva.");
            return;
        }

        try {
            ReservaFoto reserva = construirReservaDesdeFormulario(null);
            reservaRepository.inserta(reserva);

            cargarReservas();
            limpiarFormulario();
            mostrarExito("¡Reserva registrada exitosamente! Código: " + reserva.getCodigo());

        } catch (IllegalArgumentException e) {
            // Validaciones del formulario o de las reglas de negocio del modelo
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
            e.printStackTrace();
        }
    }


    // Editar reserva
    @FXML
    private void editarReserva() {

        if (!edicionPendiente) {
            // Paso 1: validar y pedir confirmación
            String codigo = txtCodigoReserva.getText().trim();

            if (codigo.isEmpty()) {
                mostrarError("ERROR: Ingrese o seleccione el código de la reserva que desea editar.");
                return;
            }

            try {
                if (reservaRepository.obtenerReserva(codigo) == null) {
                    mostrarError("ERROR: No existe una reserva con el código " + codigo + ".");
                    return;
                }
                // Se valida el formulario ahora, para no pedir confirmación con datos inválidos
                construirReservaDesdeFormulario(codigo);

            } catch (IllegalArgumentException | PersistenciaException e) {
                mostrarError(e.getMessage());
                return;
            }

            edicionPendiente = true;
            codigoEnEdicion = codigo;

            // El código no se puede cambiar mientras se espera la confirmación
            txtCodigoReserva.setDisable(true);
            btnIngresarReserva.setDisable(true);
            btnEliminarReserva.setDisable(true);
            btnEditarReserva.setText("Confirmar");
            btnCancelarEdicion.setVisible(true);
            btnCancelarEdicion.setManaged(true);
            btnAvanzarEstado.setVisible(true);
            btnAvanzarEstado.setManaged(true);

            mostrarInfo("¿Está seguro de que desea modificar la reserva " + codigo
                    + "? Presione \"Confirmar\" para guardar los cambios.");

        } else {
            // Paso 2: confirmar y actualizar
            try {
                ReservaFoto reserva = construirReservaDesdeFormulario(codigoEnEdicion);
                reservaRepository.actualizar(reserva);

                String codigo = reserva.getCodigo();
                restablecerEdicion();
                limpiarFormulario();
                cargarReservas();
                mostrarExito("Reserva " + codigo + " actualizada correctamente.");

            } catch (IllegalArgumentException | PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    private void cancelarEdicion() {
        restablecerEdicion();
        mostrarInfo("Edición cancelada.");
    }

    // Método auxiliar: deja los botones y campos como estaban antes de editar
    private void restablecerEdicion() {
        edicionPendiente = false;
        codigoEnEdicion = null;

        txtCodigoReserva.setDisable(false);
        btnIngresarReserva.setDisable(false);
        btnEliminarReserva.setDisable(false);
        btnEditarReserva.setText("Editar Reserva");
        btnCancelarEdicion.setVisible(false);
        btnCancelarEdicion.setManaged(false);

        ReservaFoto seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        if (seleccionada != null) {
            btnAvanzarEstado.setVisible(true);
            btnAvanzarEstado.setManaged(true);
            btnAvanzarEstado.setDisable("Finalizada".equals(seleccionada.getEstado()));
        }
    }

    // Al presionar Enter en el campo "Código de la reserva" se cargan sus datos en el formulario
    @FXML
    private void buscarReservaParaEditar() {
        String codigo = txtCodigoReserva.getText().trim();

        if (codigo.isEmpty()) {
            btnAvanzarEstado.setVisible(false);
            btnAvanzarEstado.setManaged(false);
            return;
        }

        try {
            ReservaFoto reserva = reservaRepository.obtenerReserva(codigo);

            if (reserva == null) {
                btnAvanzarEstado.setVisible(false);
                btnAvanzarEstado.setManaged(false);
                mostrarError("ERROR: No existe una reserva con el código " + codigo + ".");
                return;
            }
            cargarFormulario(reserva);

            // Mostrar el botón de avanzar estado
            btnAvanzarEstado.setVisible(true);
            btnAvanzarEstado.setManaged(true);

            // Si está finalizada, no puede avanzar
            btnAvanzarEstado.setDisable("Finalizada".equals(reserva.getEstado()));

            mostrarExito("Reserva encontrada correctamente.");

        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Eliminar reserva
    @FXML
    private void eliminarReserva() {
        if (edicionPendiente) {
            mostrarError("Confirme o cancele la edición pendiente antes de eliminar una reserva.");
            return;
        }

        String codigo = txtCodigoReserva.getText().trim();

        if (codigo.isEmpty()) {
            mostrarError("ERROR: Ingrese o seleccione el código de la reserva que desea eliminar.");
            return;
        }

        try {
            ReservaFoto reserva = reservaRepository.obtenerReserva(codigo);

            if (reserva == null) {
                mostrarError("ERROR: No existe una reserva con el código " + codigo + ".");
                return;
            }

            // Pedir confirmación antes de borrar
            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Está seguro de que desea eliminar la reserva " + codigo
                            + " del cliente " + reserva.getCliente().getNombre()
                            + "?\nEsta acción no se puede deshacer.",
                    ButtonType.YES, ButtonType.NO);
            alerta.setTitle("Confirmar eliminación");
            alerta.setHeaderText(null);
            alerta.initOwner(tablaReservas.getScene().getWindow());

            if (alerta.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
                mostrarInfo("Eliminación cancelada.");
                return;
            }

            reservaRepository.eliminar(codigo);

            limpiarFormulario();
            cargarReservas();
            mostrarExito("Reserva " + codigo + " eliminada correctamente.");

        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }


    // Métodos auxiliares del formulario
    private ReservaFoto construirReservaDesdeFormulario(String codigoReserva) throws PersistenciaException {
        String tipo = cbxTipoReserva.getValue();
        String codigoCliente = txtCodigoCliente.getText().trim();
        String sesionesTexto = txtCantSesiones.getText().trim();

        if (tipo == null || codigoCliente.isEmpty() || sesionesTexto.isEmpty()) {
            throw new IllegalArgumentException("ERROR: complete los campos obligatorios.");
        }

        int sesiones = leerEntero(sesionesTexto, "La cantidad de sesiones");

        // Validar cliente existente
        Cliente cliente = clienteRepository.obtenerClientes(codigoCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("ERROR: No existe cliente con ese código.");
        }

        String codigo = codigoReserva == null ? "" : codigoReserva;

        // Las reservas nuevas comienzan en Pendiente
        String estado = "Pendiente";

        // Si estamos editando, conservamos el estado que tiene actualmente
        if (codigoReserva != null) {

            ReservaFoto reservaExistente = reservaRepository.obtenerReserva(codigoReserva);

            if (reservaExistente == null) {
                throw new IllegalArgumentException("No se encontró la reserva que desea modificar.");
            }

            estado = reservaExistente.getEstado();
        }

        if (tipo.equals("Retrato")) {
            String personasTexto = txtCantPersonas.getText().trim();
            String fondo = cbxFondo.getValue();

            if (personasTexto.isEmpty() || fondo == null) {
                throw new IllegalArgumentException("ERROR: Complete los campos de la reserva Retrato.");
            }
            int personas = leerEntero(personasTexto, "La cantidad de personas");
            return new Retrato(codigo, sesiones, estado, cliente, personas, fondo);

        } else if (tipo.equals("Producto")) {
            String escala = cbxEscala.getValue();
            String edicion = cbxEdicion.getValue();

            if (escala == null || edicion == null) {
                throw new IllegalArgumentException("ERROR: Complete los campos de la reserva Producto.");
            }
            return new Producto(codigo, sesiones, estado, cliente, escala, edicion);
        }

        throw new IllegalArgumentException("ERROR: Tipo de reserva no válido.");
    }

    private int leerEntero(String texto, String nombreCampo) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ERROR: " + nombreCampo + " debe ser un número entero.");
        }
    }

    // Carga los datos de una reserva en el formulario
    private void cargarFormulario(ReservaFoto reserva) {
        txtCodigoReserva.setText(reserva.getCodigo());
        cbxTipoReserva.setValue(reserva.getTipo());
        txtCantSesiones.setText(String.valueOf(reserva.getCantSesiones()));
        txtCodigoCliente.setText(reserva.getCliente().getCodigo());

        // Limpiar los campos específicos y completar solo los del subtipo
        txtCantPersonas.clear();
        cbxFondo.setValue(null);
        cbxEscala.setValue(null);
        cbxEdicion.setValue(null);

        if (reserva instanceof Retrato retrato) {
            txtCantPersonas.setText(String.valueOf(retrato.getPersonas()));
            cbxFondo.setValue(capitalizar(retrato.getFondo()));
        } else if (reserva instanceof Producto producto) {
            cbxEscala.setValue(capitalizar(producto.getEscala()));
            cbxEdicion.setValue(capitalizar(producto.getEdicion()));
        }
        configurarCamposPorTipo();
    }

    private void limpiarFormulario() {
        txtCodigoReserva.clear();
        cbxTipoReserva.setValue(null);
        txtCantSesiones.clear();
        txtCodigoCliente.clear();
        txtCantPersonas.clear();
        cbxFondo.setValue(null);
        cbxEscala.setValue(null);
        cbxEdicion.setValue(null);

        configurarCamposPorTipo();
        tablaReservas.getSelectionModel().clearSelection();
    }

    // Deja en mayúscula la primera letra (el modelo guarda "simple", el combo muestra "Simple")
    private String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }


    // Mensajes al usuario
    private void mostrarMensaje(String mensaje, String color) {
        lblMensajeError.setText(mensaje);
        lblMensajeError.setStyle("-fx-text-fill: " + color + ";");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, COLOR_ERROR);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, COLOR_EXITO);
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, COLOR_INFO);
    }


    private String obtenerSiguienteEstado(String estadoActual) {

        switch (estadoActual) {
            case "Pendiente":
                return "En proceso";
            case "En proceso":
                return "Finalizada";
            case "Finalizada":
                return null;
            default:
                return null;
        }
    }

    @FXML
    private void avanzarEstado() {
        String codigo = txtCodigoReserva.getText().trim();

        if (edicionPendiente) {
            mostrarError("Confirme o cancele la edición pendiente antes de avanzar el estado.");
            return;
        }
        if (codigo.isEmpty()) {
            mostrarError("Seleccione una reserva.");
            return;
        }

        ReservaFoto reserva;
        try {
            reserva = reservaRepository.obtenerReserva(codigo);

            if (reserva == null) {
                mostrarError("No se encontró la reserva.");
                return;
            }

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
            return;
        }

        String siguienteEstado = obtenerSiguienteEstado(reserva.getEstado());

        if (siguienteEstado == null) {
            mostrarInfo("La reserva ya se encuentra en su estado final.");
            return;
        }

        // Solicitar confirmación antes de cambiar el estado
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar cambio de estado");
        confirmacion.setHeaderText("¿Está seguro de cambiar el estado?");

        confirmacion.setContentText("El estado de la reserva " + reserva.getCodigo()+ " pasará a ser: " + siguienteEstado);

        confirmacion.initOwner(tablaReservas.getScene().getWindow());

        ButtonType resultado = confirmacion.showAndWait()
                .orElse(ButtonType.CANCEL);

        if (resultado == ButtonType.OK) {
            try {
                reserva.setEstado(siguienteEstado);
                reservaRepository.actualizar(reserva);
                cargarReservas();
                mostrarExito("Estado actualizado a " + siguienteEstado + ".");

            } catch (PersistenciaException | IllegalArgumentException e) {
                // Recuperar los datos originales desde la BD
                cargarReservas();
                mostrarError("Error al cambiar el estado: " + e.getMessage());
            }
        }
    }



}
