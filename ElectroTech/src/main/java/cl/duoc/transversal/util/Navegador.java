package cl.duoc.transversal.util;

import cl.duoc.transversal.controller.ClienteController;
import cl.duoc.transversal.controller.MainController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Navegación entre las Inventario y Cliente.
 */
public final class Navegador {

    private static final String RUTA_VISTAS = "/cl/duoc/transversal/view/";

    private static Stage stage;

    private Navegador() {
    }

    public static void iniciar(Stage ventana) {
        stage = ventana;
    }

    public static MainController irAProductos() throws IOException {
        return mostrar("main-view.fxml", "ElectroTech — Inventario de productos");
    }

    public static ClienteController irAClientes() throws IOException {
        return mostrar("clientes-view.fxml", "ElectroTech — Clientes");
    }

    private static <T> T mostrar(String vista, String titulo) throws IOException {
        FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(RUTA_VISTAS + vista));
        Parent raiz = loader.load();
        if (stage.getScene() == null) {
            stage.setScene(new Scene(raiz));
        } else {
            stage.getScene().setRoot(raiz);
            stage.sizeToScene();
        }
        stage.setTitle(titulo);
        stage.show();
        return loader.getController();
    }
}

/**
 * TODO:
 * Controller
 * DAO
 **/