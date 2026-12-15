package cl.duoc.transversal.model;

import cl.duoc.transversal.util.RutValidador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Cliente de la tienda. Puede tener hasta {@value #MAX_PRODUCTOS} productos asociados.
 * El RUT es su identificador y se guarda normalizado (sin puntos, con guion: 12345678-5).
 */
public class Cliente {

    public static final int MAX_PRODUCTOS = 3;

    private String rut;
    private String nombreCompleto;
    private String region;
    private final List<Producto> productos = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String region) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setRegion(region);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = RutValidador.normalizar(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        if (region == null || region.isBlank()) {
            throw new IllegalArgumentException("La región no puede estar vacía.");
        }
        this.region = region.trim();
    }

    /** @return vista de solo lectura de los productos asociados. */
    public List<Producto> getProductos() {
        return Collections.unmodifiableList(productos);
    }

    public boolean puedeAgregarProducto() {
        return productos.size() < MAX_PRODUCTOS;
    }

    /** Asocia un producto al cliente respetando el máximo permitido. */
    public void agregarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("No hay un producto para asociar.");
        }
        if (productos.contains(producto)) {
            return;
        }
        if (!puedeAgregarProducto()) {
            throw new IllegalStateException("El cliente ya tiene " + MAX_PRODUCTOS + " productos asociados.");
        }
        productos.add(producto);
    }

    public void quitarProducto(Producto producto) {
        productos.remove(producto);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Cliente otro && rut.equals(otro.rut));
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
