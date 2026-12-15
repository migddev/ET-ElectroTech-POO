package cl.duoc.transversal.model;

import java.util.Objects;
import java.util.regex.Pattern; // Libreria regex para formato codigo

/**
 * Datos comunes de todos los productos de la tienda.
 * <p>
 * El código (3 letras mayúsculas + 3 dígitos, p. ej. LAP101) es el identificador.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Producto {

    private static final Pattern FORMATO_CODIGO = Pattern.compile("[A-Z]{3}\\d{3}");

    private String codigo;
    private String marca;
    private String modelo;
    private double precioBase;
    private EstadoProducto estado = EstadoProducto.EN_STOCK;
    private Cliente cliente;

    protected Producto(String codigo, String marca, String modelo, double precioBase) {
        setCodigo(codigo);
        setMarca(marca);
        setModelo(modelo);
        setPrecioBase(precioBase);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String normalizado = codigo.trim().toUpperCase();
        if (!FORMATO_CODIGO.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("El código debe tener 3 letras mayúsculas y 3 dígitos (ej.: LAP101).");
        }
        this.codigo = normalizado;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (Double.isNaN(precioBase) || precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero.");
        }
        this.precioBase = precioBase;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProducto estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    /** @return cliente asociado, o null si el producto no tiene cliente. */
    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    /** @return tipo del producto: "Laptop", "Monitor" o "Smartphone". */
    public abstract String getTipo();

    /** @return precio final de venta según las especificaciones del producto, en pesos. */
    public abstract double calcularPrecioFinal();

    /** Descuenta el porcentaje indicado al precio final de venta. */
    protected double descontarDelPrecioFinal(double porcentaje) {
        if (Double.isNaN(porcentaje) || porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        return calcularPrecioFinal() * (1 - porcentaje / 100);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Producto otro && codigo.equals(otro.codigo));
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " — " + getTipo() + " " + marca + " " + modelo + " (" + estado + ")";
    }
}
