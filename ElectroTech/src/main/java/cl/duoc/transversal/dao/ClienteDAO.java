package cl.duoc.transversal.dao;

import cl.duoc.transversal.model.Cliente;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones de almacenamiento de clientes.
 */
public interface ClienteDAO {

    /** @return todos los clientes (sin sus productos asociados). */
    List<Cliente> obtenerTodos() throws PersistenciaException;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    /** Modifica nombre y región del cliente que tiene el mismo RUT. */
    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}
