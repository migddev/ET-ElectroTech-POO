package cl.duoc.transversal.model;

import java.util.List;

/**
 * Laptop.
 * <p>
 * Precio final: precio base; +$40.000 si la memoria RAM supera los 16 GB;
 * +$30.000 si el procesador es "Intel i7" o "AMD Ryzen 7".
 */
public class Laptop extends Producto implements IDescuentable {

    public static final String TIPO = "Laptop";
    public static final List<String> PROCESADORES = List.of("Intel i5", "Intel i7", "AMD Ryzen 5", "AMD Ryzen 7");
    public static final int RAM_MINIMA = 4;
    public static final int RAM_MAXIMA = 64;

    private static final int UMBRAL_RAM = 16;
    private static final double RECARGO_RAM = 40000;
    private static final double RECARGO_PROCESADOR = 30000;

    private int memoriaRam;
    private String procesador;

    public Laptop(String codigo, String marca, String modelo, double precioBase, int memoriaRam, String procesador) {
        super(codigo, marca, modelo, precioBase);
        setMemoriaRam(memoriaRam);
        setProcesador(procesador);
    }

    public int getMemoriaRam() {
        return memoriaRam;
    }

    public void setMemoriaRam(int memoriaRam) {
        if (memoriaRam < RAM_MINIMA || memoriaRam > RAM_MAXIMA) {
            throw new IllegalArgumentException("La memoria RAM debe estar entre " + RAM_MINIMA + " y " + RAM_MAXIMA + " GB.");
        }
        this.memoriaRam = memoriaRam;
    }

    public String getProcesador() {
        return procesador;
    }

    public void setProcesador(String procesador) {
        if (procesador == null || !PROCESADORES.contains(procesador.trim())) {
            throw new IllegalArgumentException("El procesador debe ser uno de: " + String.join(", ", PROCESADORES) + ".");
        }
        this.procesador = procesador.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase();
        if (memoriaRam > UMBRAL_RAM) {
            precio += RECARGO_RAM;
        }
        if (procesador.equals("Intel i7") || procesador.equals("AMD Ryzen 7")) {
            precio += RECARGO_PROCESADOR;
        }
        return precio;
    }

    @Override
    public double aplicarDescuentoPromocional(double porcentaje) {
        return descontarDelPrecioFinal(porcentaje);
    }
}
