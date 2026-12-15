package cl.duoc.transversal.model;

/**
 * Comportamiento común de los productos que admiten campañas o promociones especiales.
 */
public interface IDescuentable {

    /**
     * @param porcentaje descuento a aplicar, entre 0 y 100.
     * @return valor neto (precio final de venta menos el descuento), en pesos.
     * @throws IllegalArgumentException si el porcentaje está fuera de rango.
     */
    double aplicarDescuentoPromocional(double porcentaje);
}
