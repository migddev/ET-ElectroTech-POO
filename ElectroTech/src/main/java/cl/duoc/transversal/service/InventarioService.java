package cl.duoc.transversal.service;

import cl.duoc.transversal.dao.PersistenciaException;
import cl.duoc.transversal.model.*;
import cl.duoc.transversal.repository.InventarioRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica de negocio de ElectroTech. Aplica las reglas de la tienda y persiste
 * mediante el repositorio:
 * <ul>
 *   <li>R2: máximo 3 productos asociados por cliente.</li>
 *   <li>R3: máximo 10 laptops, 15 smartphones y 30 monitores no vendidos en inventario.</li>
 *   <li>Estados en orden: En Stock -&gt; Reservado -&gt; Vendido (sin retroceder).</li>
 *   <li>Un producto Reservado o Vendido debe tener cliente; un producto Vendido no se modifica.</li>
 * </ul>
 */
public class InventarioService {

    /** Límite de productos no vendidos por tipo (R3), en orden de presentación. */
    private static final Map<String, Integer> LIMITES = new LinkedHashMap<>();

    static {
        LIMITES.put(Laptop.TIPO, 10);
        LIMITES.put(Smartphone.TIPO, 15);
        LIMITES.put(Monitor.TIPO, 30);
    }

    private final InventarioRepository repositorio;

    public InventarioService() {
        this(new InventarioRepository());
    }

    public InventarioService(InventarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public static int limiteDe(String tipo) {
        return LIMITES.getOrDefault(tipo, 0);
    }

    // ---------------------------------------------------------------- consultas

    public List<Producto> listarProductos() throws PersistenciaException {
        return repositorio.listarProductos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return repositorio.listarClientes();
    }

    /** @return cantidad de productos no vendidos de la lista. */
    public int contarNoVendidos(List<Producto> productos) {
        return (int) productos.stream().filter(p -> p.getEstado() != EstadoProducto.VENDIDO).count();
    }

    /** Sobrecarga: cantidad de productos no vendidos de la lista que son del tipo indicado. */
    public int contarNoVendidos(List<Producto> productos, String tipo) {
        return (int) productos.stream()
                .filter(p -> p.getEstado() != EstadoProducto.VENDIDO && p.getTipo().equals(tipo))
                .count();
    }

    /** Suma, de forma polimórfica, el precio final de venta de los productos no vendidos. */
    public double calcularValorInventario(List<Producto> productos) {
        double total = 0;
        for (Producto producto : productos) {
            if (producto.getEstado() != EstadoProducto.VENDIDO) {
                total += producto.calcularPrecioFinal();
            }
        }
        return total;
    }

    // ---------------------------------------------------------------- productos

    public void registrarProducto(Producto producto) throws ReglaNegocioException, PersistenciaException {
        if (producto == null) {
            throw new ReglaNegocioException("No hay un producto para registrar.");
        }
        if (repositorio.buscarProducto(producto.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un producto con el código " + producto.getCodigo() + ".");
        }
        validarCupoDeInventario(producto.getTipo());
        producto.setEstado(EstadoProducto.EN_STOCK);
        validarCliente(producto, null);
        repositorio.insertarProducto(producto);
    }

    /** Actualiza los datos del producto (el código, el tipo y el estado no cambian). */
    public void actualizarProducto(Producto producto) throws ReglaNegocioException, PersistenciaException {
        Producto existente = repositorio.buscarProducto(producto.getCodigo())
                .orElseThrow(() -> new ReglaNegocioException("El producto " + producto.getCodigo() + " ya no existe."));
        if (existente.getEstado() == EstadoProducto.VENDIDO) {
            throw new ReglaNegocioException("Un producto vendido no puede modificarse.");
        }
        if (!existente.getTipo().equals(producto.getTipo())) {
            throw new ReglaNegocioException("No se puede cambiar el tipo de un producto ya registrado.");
        }
        producto.setEstado(existente.getEstado());
        validarCliente(producto, existente);
        repositorio.actualizarProducto(producto);
    }

    /** Avanza el producto al estado siguiente: En Stock -> Reservado -> Vendido. */
    public void avanzarEstado(Producto producto) throws ReglaNegocioException, PersistenciaException {
        EstadoProducto siguiente = producto.getEstado().siguiente()
                .orElseThrow(() -> new ReglaNegocioException("El producto " + producto.getCodigo() + " ya está vendido."));
        if (producto.getCliente() == null) {
            throw new ReglaNegocioException("Asocia un cliente al producto (Editar) antes de pasarlo a "
                    + siguiente.getDescripcion() + ".");
        }
        repositorio.actualizarEstado(producto.getCodigo(), siguiente);
        producto.setEstado(siguiente);
    }

    public void eliminarProducto(Producto producto) throws PersistenciaException {
        repositorio.eliminarProducto(producto.getCodigo());
    }

    /**
     * @return valor neto del producto tras aplicar el descuento promocional.
     * @throws IllegalArgumentException si el porcentaje está fuera de rango.
     */
    public double aplicarDescuento(Producto producto, double porcentaje) throws ReglaNegocioException {
        if (producto instanceof IDescuentable descuentable) {
            return descuentable.aplicarDescuentoPromocional(porcentaje);
        }
        throw new ReglaNegocioException("El producto " + producto.getCodigo() + " no admite descuentos.");
    }

    // ---------------------------------------------------------------- clientes

    public void registrarCliente(Cliente cliente) throws ReglaNegocioException, PersistenciaException {
        if (repositorio.buscarCliente(cliente.getRut()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        repositorio.insertarCliente(cliente);
    }

    public void actualizarCliente(Cliente cliente) throws PersistenciaException {
        repositorio.actualizarCliente(cliente);
    }

    public void eliminarCliente(Cliente cliente) throws ReglaNegocioException, PersistenciaException {
        int cantidad = repositorio.contarProductosDeCliente(cliente.getRut());
        if (cantidad > 0) {
            throw new ReglaNegocioException("No se puede eliminar: el cliente tiene " + cantidad
                    + " producto(s) asociado(s).");
        }
        repositorio.eliminarCliente(cliente.getRut());
    }

    // ---------------------------------------------------------------- reglas

    /** R3. */
    private void validarCupoDeInventario(String tipo) throws ReglaNegocioException, PersistenciaException {
        int limite = limiteDe(tipo);
        if (repositorio.contarNoVendidosPorTipo(tipo) >= limite) {
            throw new ReglaNegocioException("Se alcanzó el límite de " + limite + " productos de tipo "
                    + tipo + " sin vender en el inventario.");
        }
    }

    /** R2 y obligatoriedad de cliente según el estado. */
    private void validarCliente(Producto nuevo, Producto existente) throws ReglaNegocioException, PersistenciaException {
        Cliente cliente = nuevo.getCliente();
        if (cliente == null) {
            if (nuevo.getEstado() != EstadoProducto.EN_STOCK) {
                throw new ReglaNegocioException("Un producto " + nuevo.getEstado().getDescripcion()
                        + " debe tener un cliente asociado.");
            }
            return;
        }
        if (repositorio.buscarCliente(cliente.getRut()).isEmpty()) {
            throw new ReglaNegocioException("El cliente " + cliente.getRut() + " ya no existe.");
        }
        boolean yaAsociado = existente != null && existente.getCliente() != null
                && existente.getCliente().getRut().equals(cliente.getRut());
        if (!yaAsociado && repositorio.contarProductosDeCliente(cliente.getRut()) >= Cliente.MAX_PRODUCTOS) {
            throw new ReglaNegocioException("El cliente " + cliente.getNombreCompleto() + " ya tiene "
                    + Cliente.MAX_PRODUCTOS + " productos asociados.");
        }
    }
}


/**
 * TODO:
 * Repository (gestión de los datos)
 */