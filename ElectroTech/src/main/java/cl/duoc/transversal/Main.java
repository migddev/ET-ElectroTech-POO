package cl.duoc.transversal;

import cl.duoc.transversal.util.Navegador;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Navegador.iniciar(stage);
        Navegador.irAProductos();
    }
}
