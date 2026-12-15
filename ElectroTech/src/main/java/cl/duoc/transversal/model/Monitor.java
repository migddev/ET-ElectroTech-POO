package cl.duoc.transversal.model;

import java.util.List;

/**
 * Monitor.
 * <p>
 * Precio final: precio base; +$10.000 por cada pulgada sobre 19; +$30.000 si el panel es "IPS".
 */
public class Monitor extends Producto implements IDescuentable {

    public static final String TIPO = "Monitor";
    public static final List<String> PANELES = List.of("VA", "IPS", "TN");
    public static final int PULGADAS_MINIMAS = 19;
    public static final int PULGADAS_MAXIMAS = 32;

    private static final double RECARGO_POR_PULGADA = 10000;
    private static final double RECARGO_IPS = 30000;

    private int pulgadas;
    private String panel;

    public Monitor(String codigo, String marca, String modelo, double precioBase, int pulgadas, String panel) {
        super(codigo, marca, modelo, precioBase);
        setPulgadas(pulgadas);
        setPanel(panel);
    }

    public int getPulgadas() {
        return pulgadas;
    }

    public void setPulgadas(int pulgadas) {
        if (pulgadas < PULGADAS_MINIMAS || pulgadas > PULGADAS_MAXIMAS) {
            throw new IllegalArgumentException("Las pulgadas deben estar entre " + PULGADAS_MINIMAS + " y " + PULGADAS_MAXIMAS + ".");
        }
        this.pulgadas = pulgadas;
    }

    public String getPanel() {
        return panel;
    }

    public void setPanel(String panel) {
        if (panel == null || !PANELES.contains(panel.trim())) {
            throw new IllegalArgumentException("El panel debe ser uno de: " + String.join(", ", PANELES) + ".");
        }
        this.panel = panel.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() + RECARGO_POR_PULGADA * (pulgadas - PULGADAS_MINIMAS);
        if (panel.equals("IPS")) {
            precio += RECARGO_IPS;
        }
        return precio;
    }

    @Override
    public double aplicarDescuentoPromocional(double porcentaje) {
        return descontarDelPrecioFinal(porcentaje);
    }
}
