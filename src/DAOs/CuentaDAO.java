/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOs;

import Conexion.Conexion;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import Modelo.Cuenta;
import Modelo.State;


/**
 *
 * @author 09092026
 */
public class CuentaDAO {
     public boolean existeCliente(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes WHERE id_cliente = ?";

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

    public boolean existeNumeroCuenta(String numeroCuenta) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cuentas WHERE numero_cuenta = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, numeroCuenta.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public boolean actualizarSaldo(Connection con, int idCuenta, BigDecimal nuevoSaldo) throws SQLException {
    String sql = "UPDATE cuentas SET saldo = ? WHERE id_cuenta = ?";
    try (PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setBigDecimal(1, nuevoSaldo);
        ps.setInt(2, idCuenta);
        return ps.executeUpdate() == 1;
    }
}

    /**
     * Verifica la firma exacta de sp_crear_cuenta en sistema_bancario.sql
     * antes de ejecutarlo (orden y cantidad de parámetros).
     */
    public boolean crearCuentaConSP(int idCliente, String numeroCuenta, BigDecimal saldoInicial) throws SQLException {
        String sql = "{CALL sp_crear_cuenta(?, ?, ?)}";

        try (Connection con = Conexion.obtenerConexion();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCliente);
            cs.setString(2, numeroCuenta.trim());
            cs.setBigDecimal(3, saldoInicial);

            return cs.executeUpdate() >= 0;
        }
    }

    public boolean insertarCuenta(Cuenta cuenta) throws SQLException {
        String sql = "INSERT INTO cuentas (id_cliente, numero_cuenta, saldo, estado) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cuenta.getId_Custumer());
            ps.setString(2, cuenta.getAccount_number().trim());
            ps.setBigDecimal(3, cuenta.getBalance());
            
            //
           ps.setString(4, cuenta.getState() != null ? cuenta.getState().name() : null); 

            return ps.executeUpdate() == 1;
        }
    }

    public List<Cuenta> consultarCuentas(String filtro) throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        boolean tieneFiltro = filtro != null && !filtro.trim().isEmpty();

        String baseSql = "SELECT cu.id_cuenta, cu.id_cliente, cl.nombre AS nombre_cliente, "
                       + "cu.numero_cuenta, cu.saldo, cu.fecha_apertura, cu.estado "
                       + "FROM cuentas cu "
                       + "INNER JOIN clientes cl ON cu.id_cliente = cl.id_cliente ";

        String sql = tieneFiltro
                ? baseSql + "WHERE cu.numero_cuenta LIKE ? OR cl.nombre LIKE ? OR cl.identificacion LIKE ? ORDER BY cu.id_cuenta ASC"
                : baseSql + "ORDER BY cu.id_cuenta ASC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (tieneFiltro) {
                String patron = "%" + filtro.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cuenta c = new Cuenta();
                    c.setId_account(rs.getInt("id_cuenta"));
                    c.setId_Custumer(rs.getInt("id_cliente"));
                    c.setCustomer_name(rs.getString("nombre_cliente"));
                    c.setAccount_number(rs.getString("numero_cuenta"));
                    c.setBalance(rs.getBigDecimal("saldo"));

                    Timestamp ts = rs.getTimestamp("fecha_apertura");
                    if (ts != null) {
                        c.setOpening_date(ts.toLocalDateTime());
                    }

                   String estadoBD = rs.getString("estado");
                    if (estadoBD != null) {
                        c.setState(State.valueOf(estadoBD.trim().toUpperCase()));
                    }
                }
            }
        }
        return lista;
    }

    public Cuenta buscarPorNumero(String numeroCuenta) throws SQLException {
        String sql = "SELECT cu.id_cuenta, cu.id_cliente, cl.nombre AS nombre_cliente, "
                   + "cu.numero_cuenta, cu.saldo, cu.fecha_apertura, cu.estado "
                   + "FROM cuentas cu "
                   + "INNER JOIN clientes cl ON cu.id_cliente = cl.id_cliente "
                   + "WHERE cu.numero_cuenta = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, numeroCuenta.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cuenta c = new Cuenta();
                    c.setId_account(rs.getInt("id_cuenta"));
                    c.setId_Custumer(rs.getInt("id_cliente"));
                    c.setCustomer_name(rs.getString("nombre_cliente"));
                    c.setAccount_number(rs.getString("numero_cuenta"));
                    c.setBalance(rs.getBigDecimal("saldo"));

                    Timestamp ts = rs.getTimestamp("fecha_apertura");
                    if (ts != null) {
                        c.setOpening_date(ts.toLocalDateTime());
                    }

                   String estadoBD = rs.getString("estado");
                        if (estadoBD != null) {
                            c.setState(State.valueOf(estadoBD.trim().toUpperCase()));
                        }
                }
            }
        }
        return null;
    }

    public boolean actualizarEstado(int idCuenta, String nuevoEstado) throws SQLException {
        String sql = "UPDATE cuentas SET estado = ? WHERE id_cuenta = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idCuenta);

            return ps.executeUpdate() == 1;
        }
    }
}
