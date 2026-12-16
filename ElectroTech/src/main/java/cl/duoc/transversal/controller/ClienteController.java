package cl.duoc.transversal.controller;

import cl.duoc.transversal.dao.PersistenciaException;
import cl.duoc.transversal.model.Cliente;
import cl.duoc.transversal.model.Producto;
import cl.duoc.transversal.service.InventarioService;
import cl.duoc.transversal.service.ReglaNegocioException;
import cl.duoc.transversal.util.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.List;

/**
 * Controlador de la ventana de clientes: formulario, tabla, productos del cliente
 * seleccionado y área de mensajes.
 */
public class ClienteController {

    private static final List<String> REGIONES = List.of(
            "Arica y Parinacota", "Tarapacá", "Antofagasta", "Atacama", "Coquimbo", "Valparaíso",
            "Metropolitana de Santiago", "O'Higgins", "Maule", "Ñuble", "Biobío", "La Araucanía",
            "Los Ríos", "Los Lagos", "Aysén", "Magallanes y de la Antártica Chilena");

    private final InventarioService servicio = new InventarioService();

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cbRegion;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Cliente> tabla;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colRegion;
    @FXML private TableColumn<Cliente, String> colCantidad;
    @FXML private ListView<Producto> lstProductos;

    @FXML private Label lblMensaje;

    /** Cliente que se está editando; null cuando el formulario registra uno nuevo. */
    private Cliente enEdicion;

    @FXML
    private void initialize() {
        cbRegion.setItems(FXCollections.observableArrayList(REGIONES));

        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colRegion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRegion()));
        colCantidad.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getProductos().size() + " / " + Cliente.MAX_PRODUCTOS));
        tabla.setPlaceholder(new Label("No hay clientes para mostrar."));
        lstProductos.setPlaceholder(new Label("Selecciona un cliente para ver sus productos."));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) ->
                lstProductos.setItems(FXCollections.observableArrayList(
                        actual == null ? List.of() : actual.getProductos())));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Cliente cliente;
        try {
            cliente = new Cliente(txtRut.getText(), txtNombre.getText(), cbRegion.getValue());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                servicio.registrarCliente(cliente);
                mostrarExito("Cliente " + cliente.getRut() + " registrado correctamente.");
            } else {
                servicio.actualizarCliente(cliente);
                mostrarExito("Cliente " + cliente.getRut() + " actualizado correctamente.");
            }
            limpiarFormulario();
            cargarTabla();
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(seleccionado.getNombreCompleto());
        cbRegion.setValue(seleccionado.getRegion());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando a " + seleccionado.getNombreCompleto() + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        try {
            servicio.eliminarCliente(seleccionado);
            if (enEdicion != null && enEdicion.equals(seleccionado)) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Cliente " + seleccionado.getRut() + " eliminado correctamente.");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    /** Navega a la ventana de productos entregándole el cliente seleccionado. */
    @FXML
    private void onAsignarProducto() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para asociarle un producto.");
            return;
        }
        if (!seleccionado.puedeAgregarProducto()) {
            mostrarError("El cliente ya tiene " + Cliente.MAX_PRODUCTOS + " productos asociados.");
            return;
        }
        try {
            Navegador.irAProductos().preseleccionarCliente(seleccionado);
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista de productos.");
        }
    }

    @FXML
    private void onIrAProductos() {
        try {
            Navegador.irAProductos();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista de productos.");
        }
    }

    // ---------------------------------------------------------------- apoyo

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(servicio.listarClientes()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtRut.setDisable(false);
        txtRut.clear();
        txtNombre.clear();
        cbRegion.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tabla.getSelectionModel().clearSelection();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
