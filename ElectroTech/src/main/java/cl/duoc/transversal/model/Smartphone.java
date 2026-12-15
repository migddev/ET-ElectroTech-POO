package cl.duoc.transversal.model;

import java.util.List;

/**
 * Smartphone.
 * <p>
 * Precio final: precio base; +$25.000 si el almacenamiento es de 256 GB o más;
 * +$15.000 si el sistema operativo es "iOS".
 */
public class Smartphone extends Producto implements IDescuentable {

    public static final String TIPO = "Smartphone";
    public static final List<String> SISTEMAS_OPERATIVOS = List.of("Android", "iOS");
    public static final int ALMACENAMIENTO_MINIMO = 64;
    public static final int ALMACENAMIENTO_MAXIMO = 1024;

    private static final int UMBRAL_ALMACENAMIENTO = 256;
    private static final double RECARGO_ALMACENAMIENTO = 25000;
    private static final double RECARGO_IOS = 15000;

    private int almacenamiento;
    private String sistemaOperativo;

    public Smartphone(String codigo, String marca, String modelo, double precioBase, int almacenamiento, String sistemaOperativo) {
        super(codigo, marca, modelo, precioBase);
        setAlmacenamiento(almacenamiento);
        setSistemaOperativo(sistemaOperativo);
    }

    public int getAlmacenamiento() {
        return almacenamiento;
    }

    public void setAlmacenamiento(int almacenamiento) {
        if (almacenamiento < ALMACENAMIENTO_MINIMO || almacenamiento > ALMACENAMIENTO_MAXIMO) {
            throw new IllegalArgumentException("El almacenamiento debe estar entre " + ALMACENAMIENTO_MINIMO
                    + " y " + ALMACENAMIENTO_MAXIMO + " GB.");
        }
        this.almacenamiento = almacenamiento;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {
        if (sistemaOperativo == null || !SISTEMAS_OPERATIVOS.contains(sistemaOperativo.trim())) {
            throw new IllegalArgumentException("El sistema operativo debe ser uno de: " + String.join(", ", SISTEMAS_OPERATIVOS) + ".");
        }
        this.sistemaOperativo = sistemaOperativo.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase();
        if (almacenamiento >= UMBRAL_ALMACENAMIENTO) {
            precio += RECARGO_ALMACENAMIENTO;
        }
        if (sistemaOperativo.equals("iOS")) {
            precio += RECARGO_IOS;
        }
        return precio;
    }

    @Override
    public double aplicarDescuentoPromocional(double porcentaje) {
        return descontarDelPrecioFinal(porcentaje);
    }
}
