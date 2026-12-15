package cl.duoc.transversal.service;

/**
 * Se lanza cuando una operación incumple una regla de negocio de la tienda
 * (límites de inventario, máximo de productos por cliente, flujo de estados, etc.).
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
