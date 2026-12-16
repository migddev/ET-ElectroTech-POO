package cl.duoc.transversal.repository;

import cl.duoc.transversal.dao.*;
import cl.duoc.transversal.model.Cliente;
import cl.duoc.transversal.model.EstadoProducto;
import cl.duoc.transversal.model.Producto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository: punto único de gestión de los datos de la tienda.
 * Centraliza las operaciones sobre productos y clientes delegando en los DAO
 * (interfaces), y entrega los objetos ya vinculados: cada Producto referencia a su
 * Cliente y cada Cliente conoce sus productos.
 */
public class InventarioRepository {

    private final ProductoDAO productoDAO;
    private final ClienteDAO clienteDAO;

    public InventarioRepository() {
        this(new ProductoDAOImp(), new ClienteDAOImp());
    }

    public InventarioRepository(ProductoDAO productoDAO, ClienteDAO clienteDAO) {
        this.productoDAO = productoDAO;
        this.clienteDAO = clienteDAO;
    }

    // ---------------------------------------------------------------- consultas

    /** @return todos los productos, vinculados a sus clientes. */
    public List<Producto> listarProductos() throws PersistenciaException {
        List<Cliente> clientes = clienteDAO.obtenerTodos();
        List<Producto> productos = productoDAO.obtenerTodos();
        vincular(clientes, productos);
        return productos;
    }

    /** @return todos los clientes, con sus productos asociados. */
    public List<Cliente> listarClientes() throws PersistenciaException {
        List<Cliente> clientes = clienteDAO.obtenerTodos();
        vincular(clientes, productoDAO.obtenerTodos());
        return clientes;
    }

    public Optional<Producto> buscarProducto(String codigo) throws PersistenciaException {
        return productoDAO.buscarPorCodigo(codigo);
    }

    public Optional<Cliente> buscarCliente(String rut) throws PersistenciaException {
        return clienteDAO.buscarPorRut(rut);
    }

    public int contarNoVendidosPorTipo(String tipo) throws PersistenciaException {
        return productoDAO.contarNoVendidosPorTipo(tipo);
    }

    public int contarProductosDeCliente(String rut) throws PersistenciaException {
        return productoDAO.contarPorCliente(rut);
    }

    // ------------------------------------------------------------- productos

    public void insertarProducto(Producto producto) throws PersistenciaException {
        productoDAO.insertar(producto);
    }

    public void actualizarProducto(Producto producto) throws PersistenciaException {
        productoDAO.actualizar(producto);
    }

    public void actualizarEstado(String codigo, EstadoProducto estado) throws PersistenciaException {
        productoDAO.actualizarEstado(codigo, estado);
    }

    public void eliminarProducto(String codigo) throws PersistenciaException {
        productoDAO.eliminar(codigo);
    }

    // -------------------------------------------------------------- clientes

    public void insertarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws PersistenciaException {
        clienteDAO.eliminar(rut);
    }

    /** Enlaza cada producto con la instancia de su cliente y registra el producto en ese cliente. */
    private void vincular(List<Cliente> clientes, List<Producto> productos) throws PersistenciaException {
        Map<String, Cliente> porRut = new HashMap<>();
        for (Cliente cliente : clientes) {
            porRut.put(cliente.getRut(), cliente);
        }
        for (Producto producto : productos) {
            if (producto.getCliente() == null) {
                continue;
            }
            Cliente cliente = porRut.get(producto.getCliente().getRut());
            if (cliente == null) {
                continue;
            }
            producto.setCliente(cliente);
            try {
                cliente.agregarProducto(producto);
            } catch (IllegalStateException e) {
                throw new PersistenciaException("El cliente " + cliente.getRut()
                        + " tiene más productos asociados que el máximo permitido.", e);
            }
        }
    }
}
