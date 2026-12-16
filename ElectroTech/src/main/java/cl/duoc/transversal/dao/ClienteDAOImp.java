package cl.duoc.transversal.dao;

import cl.duoc.transversal.conexion.ConexionBD;
import cl.duoc.transversal.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImp implements ClienteDAO {

    private static final String SQL_SELECT_BASE =
            "SELECT rut, nombre_completo, region FROM cliente";

    private static final String SQL_SELECT_TODOS = SQL_SELECT_BASE + " ORDER BY nombre_completo";

    private static final String SQL_SELECT_POR_RUT = SQL_SELECT_BASE + " WHERE rut = ?";

    private static final String SQL_INSERT =
            "INSERT INTO cliente (rut, nombre_completo, region) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE cliente SET nombre_completo = ?, region = ? WHERE rut = ?";

    private static final String SQL_DELETE = "DELETE FROM cliente WHERE rut = ?";

    // ------------------------------------------------------------------ CRUD

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener los clientes.", e);
        }
        return clientes;
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_POR_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        validar(cliente);
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getRegion());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(MensajesSql.deError("No se pudo registrar el cliente.", e), e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        validar(cliente);
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getRegion());
            ps.setString(3, cliente.getRut());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar: el cliente ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException(MensajesSql.deError("No se pudo actualizar el cliente.", e), e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, rut);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar: el cliente ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException(MensajesSql.deError("No se pudo eliminar el cliente.", e), e);
        }
    }

    // ---------------------------------------------------------------- apoyo

    private Connection abrirConexion() throws PersistenciaException {
        try {
            return ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar con la base de datos.", e);
        }
    }

    private void validar(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new PersistenciaException("No hay un cliente para guardar.");
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException, PersistenciaException {
        String rut = rs.getString("rut");
        try {
            return new Cliente(rut, rs.getString("nombre_completo"), rs.getString("region"));
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("El cliente " + rut + " tiene datos inválidos.", e);
        }
    }
}
