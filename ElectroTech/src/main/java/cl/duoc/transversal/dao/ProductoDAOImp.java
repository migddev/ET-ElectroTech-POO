package cl.duoc.transversal.dao;

import cl.duoc.transversal.conexion.ConexionBD;
import cl.duoc.transversal.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoDAOImp implements ProductoDAO {

    private static final int LARGO_MAXIMO_TEXTO = 60;

    private static final String SQL_SELECT_BASE =
            "SELECT p.codigo, t.descripcion AS tipo, e.descripcion AS estado, p.marca, p.modelo, "
                    + "p.precio_base, p.memoria_ram, p.procesador, p.pulgadas, p.panel, "
                    + "p.almacenamiento, p.sistema_operativo, "
                    + "c.rut, c.nombre_completo, c.region "
                    + "FROM producto p "
                    + "INNER JOIN tipo_producto t ON t.id_tipo = p.id_tipo "
                    + "INNER JOIN estado_producto e ON e.id_estado = p.id_estado "
                    + "LEFT JOIN cliente c ON c.rut = p.rut_cliente ";

    private static final String SQL_SELECT_TODOS = SQL_SELECT_BASE + "ORDER BY p.codigo";

    private static final String SQL_SELECT_POR_CODIGO = SQL_SELECT_BASE + "WHERE p.codigo = ?";

    private static final String SQL_INSERT =
            "INSERT INTO producto (codigo, id_tipo, id_estado, rut_cliente, marca, modelo, precio_base, "
                    + "memoria_ram, procesador, pulgadas, panel, almacenamiento, sistema_operativo) "
                    + "VALUES (?, (SELECT id_tipo FROM tipo_producto WHERE descripcion = ?), "
                    + "(SELECT id_estado FROM estado_producto WHERE descripcion = ?), "
                    + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE producto SET codigo = ?, "
                    + "id_tipo = (SELECT id_tipo FROM tipo_producto WHERE descripcion = ?), "
                    + "id_estado = (SELECT id_estado FROM estado_producto WHERE descripcion = ?), "
                    + "rut_cliente = ?, marca = ?, modelo = ?, precio_base = ?, "
                    + "memoria_ram = ?, procesador = ?, pulgadas = ?, panel = ?, "
                    + "almacenamiento = ?, sistema_operativo = ? "
                    + "WHERE codigo = ?";

    private static final String SQL_UPDATE_ESTADO =
            "UPDATE producto SET id_estado = (SELECT id_estado FROM estado_producto WHERE descripcion = ?) "
                    + "WHERE codigo = ?";

    private static final String SQL_DELETE = "DELETE FROM producto WHERE codigo = ?";

    private static final String SQL_CONTAR_NO_VENDIDOS_POR_TIPO =
            "SELECT COUNT(*) FROM producto p "
                    + "INNER JOIN tipo_producto t ON t.id_tipo = p.id_tipo "
                    + "INNER JOIN estado_producto e ON e.id_estado = p.id_estado "
                    + "WHERE t.descripcion = ? AND e.descripcion <> ?";

    private static final String SQL_CONTAR_POR_CLIENTE =
            "SELECT COUNT(*) FROM producto WHERE rut_cliente = ?";

    // ------------------------------------------------------------------ CRUD

    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        List<Producto> productos = new ArrayList<>();
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener los productos.", e);
        }
        return productos;
    }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_POR_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el producto.", e);
        }
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        validar(producto);
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            asignarDatos(ps, producto);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(MensajesSql.deError("No se pudo registrar el producto.", e), e);
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        validar(producto);
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            asignarDatos(ps, producto);
            ps.setString(14, producto.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar: el producto ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException(MensajesSql.deError("No se pudo actualizar el producto.", e), e);
        }
    }

    @Override
    public void actualizarEstado(String codigo, EstadoProducto estado) throws PersistenciaException {
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE_ESTADO)) {
            ps.setString(1, estado.getDescripcion());
            ps.setString(2, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo cambiar el estado: el producto ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado del producto.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar: el producto ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el producto.", e);
        }
    }

    @Override
    public int contarNoVendidosPorTipo(String tipo) throws PersistenciaException {
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_NO_VENDIDOS_POR_TIPO)) {
            ps.setString(1, tipo);
            ps.setString(2, EstadoProducto.VENDIDO.getDescripcion());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar el inventario.", e);
        }
    }

    @Override
    public int contarPorCliente(String rut) throws PersistenciaException {
        try (Connection con = abrirConexion();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_POR_CLIENTE)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar los productos del cliente.", e);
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

    private void validar(Producto producto) throws PersistenciaException {
        if (producto == null) {
            throw new PersistenciaException("No hay un producto para guardar.");
        }
        if (producto.getMarca().length() > LARGO_MAXIMO_TEXTO) {
            throw new PersistenciaException("La marca no puede superar " + LARGO_MAXIMO_TEXTO + " caracteres.");
        }
        if (producto.getModelo().length() > LARGO_MAXIMO_TEXTO) {
            throw new PersistenciaException("El modelo no puede superar " + LARGO_MAXIMO_TEXTO + " caracteres.");
        }
        if (!(producto instanceof Laptop || producto instanceof Monitor || producto instanceof Smartphone)) {
            throw new PersistenciaException("Tipo de producto no soportado.");
        }
    }

    /** Parámetros 1 a 13, comunes al INSERT y al UPDATE. */
    private void asignarDatos(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setString(1, producto.getCodigo());
        ps.setString(2, producto.getTipo());
        ps.setString(3, producto.getEstado().getDescripcion());
        if (producto.getCliente() != null) {
            ps.setString(4, producto.getCliente().getRut());
        } else {
            ps.setNull(4, Types.VARCHAR);
        }
        ps.setString(5, producto.getMarca());
        ps.setString(6, producto.getModelo());
        ps.setDouble(7, producto.getPrecioBase());

        // Datos propios de cada tipo: los que no corresponden quedan en NULL.
        ps.setNull(8, Types.INTEGER);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.INTEGER);
        ps.setNull(11, Types.VARCHAR);
        ps.setNull(12, Types.INTEGER);
        ps.setNull(13, Types.VARCHAR);

        if (producto instanceof Laptop laptop) {
            ps.setInt(8, laptop.getMemoriaRam());
            ps.setString(9, laptop.getProcesador());
        } else if (producto instanceof Monitor monitor) {
            ps.setInt(10, monitor.getPulgadas());
            ps.setString(11, monitor.getPanel());
        } else if (producto instanceof Smartphone smartphone) {
            ps.setInt(12, smartphone.getAlmacenamiento());
            ps.setString(13, smartphone.getSistemaOperativo());
        }
    }

    /** Laptop, Monitor o Smartphone, con su estado y su cliente (si tiene). */
    private Producto mapear(ResultSet rs) throws SQLException, PersistenciaException {
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        double precioBase = rs.getDouble("precio_base");

        try {
            Producto producto;
            if (Laptop.TIPO.equals(tipo)) {
                producto = new Laptop(codigo, marca, modelo, precioBase,
                        rs.getInt("memoria_ram"), rs.getString("procesador"));
            } else if (Monitor.TIPO.equals(tipo)) {
                producto = new Monitor(codigo, marca, modelo, precioBase,
                        rs.getInt("pulgadas"), rs.getString("panel"));
            } else if (Smartphone.TIPO.equals(tipo)) {
                producto = new Smartphone(codigo, marca, modelo, precioBase,
                        rs.getInt("almacenamiento"), rs.getString("sistema_operativo"));
            } else {
                throw new PersistenciaException("El producto " + codigo + " tiene un tipo desconocido.");
            }
            producto.setEstado(EstadoProducto.desdeDescripcion(rs.getString("estado")));

            String rut = rs.getString("rut");
            if (rut != null) {
                producto.setCliente(new Cliente(rut, rs.getString("nombre_completo"), rs.getString("region")));
            }
            return producto;
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("El producto " + codigo + " tiene datos inválidos.", e);
        }
    }
}
