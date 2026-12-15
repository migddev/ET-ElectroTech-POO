package cl.duoc.transversal;

import cl.duoc.electrotech.util.Navegador;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Navegador.iniciar(stage);
        Navegador.irAProductos();
    }
}
