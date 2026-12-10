package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("dni"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("telefono"),
                rs.getString("correo"),
                rs.getString("direccion"),
                rs.getBoolean("estado"));
    }

    // RF02 - Listar (incluye inactivos, que se conservan en la BD)
    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT * FROM cliente ORDER BY id_cliente DESC";
        List<Cliente> lista = new ArrayList<>();
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // RF03 - Buscar por DNI, nombres o apellidos
    public List<Cliente> buscar(String texto) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE dni LIKE ? OR nombres LIKE ? OR apellidos LIKE ? "
                + "ORDER BY id_cliente DESC";
        List<Cliente> lista = new ArrayList<>();
        String patron = "%" + texto.trim() + "%";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // Regla: no se pueden registrar dos clientes con el mismo DNI
    public boolean existeDni(String dni, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cliente WHERE dni = ? AND id_cliente <> ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // RF01 - Registrar
    public void insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO cliente (dni, nombres, apellidos, telefono, correo, direccion, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getDni());
            ps.setString(2, c.getNombres());
            ps.setString(3, c.getApellidos());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getCorreo());
            ps.setString(6, c.getDireccion());
            ps.setBoolean(7, c.isEstado());
            ps.executeUpdate();
        }
    }

    // RF04 - Actualizar
    public void actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE cliente SET dni=?, nombres=?, apellidos=?, telefono=?, correo=?, "
                + "direccion=?, estado=? WHERE id_cliente=?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getDni());
            ps.setString(2, c.getNombres());
            ps.setString(3, c.getApellidos());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getCorreo());
            ps.setString(6, c.getDireccion());
            ps.setBoolean(7, c.isEstado());
            ps.setInt(8, c.getIdCliente());
            ps.executeUpdate();
        }
    }

    // RF05 - Eliminar (lógico): el cliente pasa a Inactivo y se conserva en la BD
    public void eliminar(int idCliente) throws SQLException {
        String sql = "UPDATE cliente SET estado = FALSE WHERE id_cliente = ?";
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ps.executeUpdate();
        }
    }
}
