package cl.duoc.transversal.controller;

import cl.duoc.transversal.dao.PersistenciaException;
import cl.duoc.transversal.model.*;
import cl.duoc.transversal.service.InventarioService;
import cl.duoc.transversal.service.ReglaNegocioException;
import cl.duoc.transversal.util.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Controlador de la ventana de productos: formulario, tabla y área de mensajes.
 * Valida el formulario y delega las reglas de negocio en InventarioService.
 */
public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final InventarioService servicio = new InventarioService();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtMemoriaRam;
    @FXML private ComboBox<String> cbProcesador;
    @FXML private TextField txtPulgadas;
    @FXML private ComboBox<String> cbPanel;
    @FXML private TextField txtAlmacenamiento;
    @FXML private ComboBox<String> cbSistemaOperativo;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colMarca;
    @FXML private TableColumn<Producto, String> colModelo;
    @FXML private TableColumn<Producto, String> colPrecioBase;
    @FXML private TableColumn<Producto, String> colPrecioFinal;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, String> colCliente;
    @FXML private TableColumn<Producto, String> colDetalle;

    @FXML private TextField txtDescuento;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;

    /** Producto que se está editando; null cuando el formulario registra uno nuevo. */
    private Producto enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Laptop.TIPO, Monitor.TIPO, Smartphone.TIPO));
        cbProcesador.setItems(FXCollections.observableArrayList(Laptop.PROCESADORES));
        cbPanel.setItems(FXCollections.observableArrayList(Monitor.PANELES));
        cbSistemaOperativo.setItems(FXCollections.observableArrayList(Smartphone.SISTEMAS_OPERATIVOS));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colPrecioBase.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().getPrecioBase())));
        colPrecioFinal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPesos(c.getValue().calcularPrecioFinal())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getDescripcion()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente() == null ? "—" : c.getValue().getCliente().getNombreCompleto()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(describirDetalle(c.getValue())));
        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        limpiarFormulario();
        recargar();
    }

    /**
     * Recibe datos desde la pantalla de clientes: deja al cliente seleccionado en el formulario
     * para asociarle el producto que se va a registrar.
     */
    public void preseleccionarCliente(Cliente cliente) {
        cbCliente.setValue(cliente);
        mostrarInfo("Completa los datos del producto para asociarlo a " + cliente.getNombreCompleto() + ".");
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Producto producto;
        try {
            producto = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                servicio.registrarProducto(producto);
                mostrarExito(describir(producto) + " registrado correctamente.");
            } else {
                servicio.actualizarProducto(producto);
                mostrarExito(describir(producto) + " actualizado correctamente.");
            }
            limpiarFormulario();
            recargar();
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        txtMarca.setText(seleccionado.getMarca());
        txtModelo.setText(seleccionado.getModelo());
        txtPrecioBase.setText(String.valueOf((long) seleccionado.getPrecioBase()));
        cbCliente.setValue(seleccionado.getCliente());
        if (seleccionado instanceof Laptop laptop) {
            txtMemoriaRam.setText(String.valueOf(laptop.getMemoriaRam()));
            cbProcesador.setValue(laptop.getProcesador());
        } else if (seleccionado instanceof Monitor monitor) {
            txtPulgadas.setText(String.valueOf(monitor.getPulgadas()));
            cbPanel.setValue(monitor.getPanel());
        } else if (seleccionado instanceof Smartphone smartphone) {
            txtAlmacenamiento.setText(String.valueOf(smartphone.getAlmacenamiento()));
            cbSistemaOperativo.setValue(smartphone.getSistemaOperativo());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtMarca.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }
        try {
            servicio.eliminarProducto(seleccionado);
            if (enEdicion != null && enEdicion.equals(seleccionado)) {
                limpiarFormulario();
            }
            recargar();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para cambiar su estado.");
            return;
        }
        try {
            servicio.avanzarEstado(seleccionado);
            recargar();
            mostrarExito(describir(seleccionado) + " ahora está " + seleccionado.getEstado().getDescripcion() + ".");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCalcularDescuento() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para calcular el descuento.");
            return;
        }
        try {
            double porcentaje = leerDecimal(txtDescuento.getText(), "Descuento: debe ser un número (ej.: 15).");
            double neto = servicio.aplicarDescuento(seleccionado, porcentaje);
            mostrarInfo(describir(seleccionado) + ": precio final " + formatearPesos(seleccionado.calcularPrecioFinal())
                    + ", con " + txtDescuento.getText().trim() + "% de descuento: " + formatearPesos(neto) + ".");
        } catch (IllegalArgumentException | ReglaNegocioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onQuitarCliente() {
        cbCliente.setValue(null);
    }

    @FXML
    private void onIrAClientes() {
        try {
            Navegador.irAClientes();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista de clientes.");
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer clientes y productos desde la base de datos. */
    private void recargar() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(servicio.listarClientes()));
            List<Producto> productos = servicio.listarProductos();
            tabla.setItems(FXCollections.observableArrayList(productos));
            lblResumen.setText(resumir(productos));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            lblResumen.setText("");
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private String resumir(List<Producto> productos) {
        return "Sin vender — Laptops: " + servicio.contarNoVendidos(productos, Laptop.TIPO)
                + "/" + InventarioService.limiteDe(Laptop.TIPO)
                + " · Smartphones: " + servicio.contarNoVendidos(productos, Smartphone.TIPO)
                + "/" + InventarioService.limiteDe(Smartphone.TIPO)
                + " · Monitores: " + servicio.contarNoVendidos(productos, Monitor.TIPO)
                + "/" + InventarioService.limiteDe(Monitor.TIPO)
                + " · Total: " + servicio.contarNoVendidos(productos)
                + " · Valor del inventario: " + formatearPesos(servicio.calcularValorInventario(productos));
    }

    private Producto crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        double precioBase = leerPrecio(txtPrecioBase.getText(), "Precio base: debe ser un número (ej.: 450000).");

        Producto producto;
        if (Laptop.TIPO.equals(tipo)) {
            producto = new Laptop(codigo, marca, modelo, precioBase,
                    leerEntero(txtMemoriaRam.getText(), "Memoria RAM: debe ser un número entero."),
                    cbProcesador.getValue());
        } else if (Monitor.TIPO.equals(tipo)) {
            producto = new Monitor(codigo, marca, modelo, precioBase,
                    leerEntero(txtPulgadas.getText(), "Pulgadas: debe ser un número entero."),
                    cbPanel.getValue());
        } else {
            producto = new Smartphone(codigo, marca, modelo, precioBase,
                    leerEntero(txtAlmacenamiento.getText(), "Almacenamiento: debe ser un número entero."),
                    cbSistemaOperativo.getValue());
        }
        producto.setCliente(cbCliente.getValue());
        return producto;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** Acepta montos como 450000, 450.000 o $450.000 (el punto es separador de miles). */
    private double leerPrecio(String texto, String mensajeError) {
        return leerDecimal(texto.replace("$", "").replace(".", "").replace(" ", ""), mensajeError);
    }

    private void actualizarCamposPorTipo() {
        boolean esLaptop = Laptop.TIPO.equals(cbTipo.getValue());
        boolean esMonitor = Monitor.TIPO.equals(cbTipo.getValue());
        boolean esSmartphone = Smartphone.TIPO.equals(cbTipo.getValue());
        txtMemoriaRam.setDisable(!esLaptop);
        cbProcesador.setDisable(!esLaptop);
        txtPulgadas.setDisable(!esMonitor);
        cbPanel.setDisable(!esMonitor);
        txtAlmacenamiento.setDisable(!esSmartphone);
        cbSistemaOperativo.setDisable(!esSmartphone);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtPrecioBase.clear();
        cbCliente.setValue(null);
        txtMemoriaRam.clear();
        cbProcesador.setValue(null);
        txtPulgadas.clear();
        cbPanel.setValue(null);
        txtAlmacenamiento.clear();
        cbSistemaOperativo.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describirDetalle(Producto producto) {
        if (producto instanceof Laptop laptop) {
            return laptop.getMemoriaRam() + " GB RAM · " + laptop.getProcesador();
        } else if (producto instanceof Monitor monitor) {
            return monitor.getPulgadas() + "\" · Panel " + monitor.getPanel();
        } else if (producto instanceof Smartphone smartphone) {
            return smartphone.getAlmacenamiento() + " GB · " + smartphone.getSistemaOperativo();
        }
        return "";
    }

    private String describir(Producto producto) {
        return producto.getCodigo() + " (" + producto.getTipo() + ")";
    }

    private String formatearPesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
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
