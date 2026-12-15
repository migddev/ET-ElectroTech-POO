package cl.duoc.transversal.model;

import java.util.Optional;

/**
 * Estados de un producto, en orden: En Stock -> Reservado -> Vendido.
 */
public enum EstadoProducto {

    EN_STOCK("En Stock"),
    RESERVADO("Reservado"),
    VENDIDO("Vendido");

    private final String descripcion;

    EstadoProducto(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** @return el estado que sigue en el flujo, o vacío si ya es el último (Vendido). */
    public Optional<EstadoProducto> siguiente() {
        EstadoProducto[] todos = values();
        int siguiente = ordinal() + 1;
        return siguiente < todos.length ? Optional.of(todos[siguiente]) : Optional.empty();
    }

    public static EstadoProducto desdeDescripcion(String descripcion) {
        for (EstadoProducto estado : values()) {
            if (estado.descripcion.equals(descripcion)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + descripcion);
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
