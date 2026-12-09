/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOs;
import Conexion.Conexion;
import Modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public boolean existeCedula(int cedula, Integer excluirId) throws SQLException {
        boolean excluir = excluirId != null && excluirId > 0;
        String sql = excluir
                ? "SELECT COUNT(*) FROM clientes WHERE cedula = ? AND id_cliente <> ?"
                : "SELECT COUNT(*) FROM clientes WHERE cedula = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cedula);
            if (excluir) {
                ps.setInt(2, excluirId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean registrar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (cedula, nombre, telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cliente.getCedula());
            ps.setString(2, cliente.getName() != null ? cliente.getName().trim() : "");
            ps.setString(3, cliente.getPhone() != null ? cliente.getPhone().trim() : "");
            ps.setString(4, cliente.getGmail() != null ? cliente.getGmail().trim() : "");

            return ps.executeUpdate() == 1;
        }
    }

    public List<Cliente> consultar(String filtro) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        boolean tieneFiltro = filtro != null && !filtro.trim().isEmpty();

        String sql = tieneFiltro
                ? "SELECT id_cliente, cedula, nombre, telefono, correo FROM clientes "
                  + "WHERE CAST(cedula AS CHAR) LIKE ? OR nombre LIKE ? ORDER BY id_cliente ASC"
                : "SELECT id_cliente, cedula, nombre, telefono, correo FROM clientes ORDER BY id_cliente ASC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (tieneFiltro) {
                String patron = "%" + filtro.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getInt("cedula"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    public boolean modificar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET cedula = ?, nombre = ?, telefono = ?, correo = ? "
                   + "WHERE id_cliente = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cliente.getCedula());
            ps.setString(2, cliente.getName() != null ? cliente.getName().trim() : "");
            ps.setString(3, cliente.getPhone() != null ? cliente.getPhone().trim() : "");
            ps.setString(4, cliente.getGmail() != null ? cliente.getGmail().trim() : "");
            ps.setInt(5, cliente.getId());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean tieneCuentasAsociadas(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cuentas WHERE id_cliente = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean eliminar(int idCliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            return ps.executeUpdate() == 1;
        }
    }
}