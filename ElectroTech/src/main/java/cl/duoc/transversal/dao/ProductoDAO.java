package cl.duoc.transversal.dao;

import cl.duoc.transversal.model.EstadoProducto;
import cl.duoc.transversal.model.Producto;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones de almacenamiento de productos (Laptop, Monitor y Smartphone).
 * <p>
 * Si una operación no puede completarse, lanza PersistenciaException con un mensaje
 * que indica qué operación falló.
 */
public interface ProductoDAO {

    /** @return todos los productos, cada uno como objeto de su tipo, con su estado y su cliente (sin sus productos). */
    List<Producto> obtenerTodos() throws PersistenciaException;

    Optional<Producto> buscarPorCodigo(String codigo) throws PersistenciaException;

    /** Guarda un producto nuevo con todos sus datos, incluidos los propios de su tipo. */
    void insertar(Producto producto) throws PersistenciaException;

    /** Modifica todos los datos del producto que tiene el mismo código. */
    void actualizar(Producto producto) throws PersistenciaException;

    void actualizarEstado(String codigo, EstadoProducto estado) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    /** @return cantidad de productos del tipo indicado que no están vendidos. */
    int contarNoVendidosPorTipo(String tipo) throws PersistenciaException;

    /** @return cantidad de productos asociados al cliente. */
    int contarPorCliente(String rut) throws PersistenciaException;
}
