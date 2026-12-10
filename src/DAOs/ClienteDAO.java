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


    public boolean existeIdentificacion(int cedula, Integer excluirId) throws SQLException {
        boolean excluir = excluirId != null && excluirId > 0;
        String sql = excluir
                ? "SELECT COUNT(*) FROM clientes WHERE identificacion = ? AND id_cliente <> ?"
                : "SELECT COUNT(*) FROM clientes WHERE identificacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(cedula));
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
        String sql = "INSERT INTO clientes (identificacion, nombre, telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(cliente.getCedula()));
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
                ? "SELECT id_cliente, identificacion, nombre, telefono, correo FROM clientes "
                  + "WHERE identificacion LIKE ? OR nombre LIKE ? ORDER BY id_cliente ASC"
                : "SELECT id_cliente, identificacion, nombre, telefono, correo FROM clientes ORDER BY id_cliente ASC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (tieneFiltro) {
                String patron = "%" + filtro.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int cedulaNum = parsearCedula(rs.getString("identificacion"));
                    Cliente c = new Cliente(
                            rs.getInt("id_cliente"),
                            cedulaNum,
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
        String sql = "UPDATE clientes SET identificacion = ?, nombre = ?, telefono = ?, correo = ? "
                   + "WHERE id_cliente = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(cliente.getCedula()));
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

    private int parsearCedula(String valor) {
        if (valor == null) {
            return 0;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}