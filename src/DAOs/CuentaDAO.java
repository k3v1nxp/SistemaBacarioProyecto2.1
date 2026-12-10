/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOs;

import Conexion.Conexion;
import Modelo.Cuenta;
import Modelo.State;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;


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

    /**
     * Ejecuta sp_crear_cuenta(IN p_id_cliente, OUT p_id_cuenta) mediante CallableStatement
     * y retorna el id_cuenta generado por la base de datos.
     */
    public int crearCuentaConSP(int idCliente) throws SQLException {
        String sql = "{CALL sp_crear_cuenta(?, ?)}";

        try (Connection con = Conexion.obtenerConexion();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCliente);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();

            return cs.getInt(2);
        }
    }

    public Cuenta buscarPorId(int idCuenta) throws SQLException {
        String sql = "SELECT cu.id_cuenta, cu.id_cliente, cl.nombre AS nombre_cliente, "
                   + "cu.numero_cuenta, cu.saldo, cu.fecha_apertura, cu.estado "
                   + "FROM cuentas cu "
                   + "INNER JOIN clientes cl ON cu.id_cliente = cl.id_cliente "
                   + "WHERE cu.id_cuenta = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCuenta(rs);
                }
            }
        }
        return null;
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
                    return mapearCuenta(rs);
                }
            }
        }
        return null;
    }

    public List<Cuenta> consultarCuentas(String filtro) throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        boolean tieneFiltro = filtro != null && !filtro.trim().isEmpty();

        String baseSql = "SELECT cu.id_cuenta, cu.id_cliente, cl.nombre AS nombre_cliente, "
                       + "cu.numero_cuenta, cu.saldo, cu.fecha_apertura, cu.estado "
                       + "FROM cuentas cu "
                       + "INNER JOIN clientes cl ON cu.id_cliente = cl.id_cliente ";

        String sql = tieneFiltro
                ? baseSql + "WHERE cu.numero_cuenta LIKE ? OR cl.nombre LIKE ? OR cl.identificacion LIKE ? "
                        + "OR CAST(cu.id_cliente AS CHAR) = ? ORDER BY cu.id_cuenta ASC"
                : baseSql + "ORDER BY cu.id_cuenta ASC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (tieneFiltro) {
                String texto = filtro.trim();
                String patron = "%" + texto + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
                ps.setString(4, texto);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCuenta(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Cierra una cuenta activa únicamente si su saldo es exactamente 0.00.
     * Verifica saldo y estado dentro de la condición del UPDATE y revisa filas afectadas.
     */
    public boolean cerrarCuentaSiSaldoCero(int idCuenta) throws SQLException {
        String sql = "UPDATE cuentas SET estado = 'CERRADA' "
                   + "WHERE id_cuenta = ? AND estado = 'ACTIVA' AND saldo = 0.00";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);
            return ps.executeUpdate() == 1;
        }
    }

    private Cuenta mapearCuenta(ResultSet rs) throws SQLException {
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
        return c;
    }
}
