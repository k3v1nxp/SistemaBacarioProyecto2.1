/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOs;

import Conexion.Conexion;
import Modelo.Movimiento;
import Modelo.State_Motion;
import Modelo.Type_Motion;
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

public class MovimientoDAO {

    public boolean registrarMovimiento(
            Integer cuentaOrigen,
            Integer cuentaDestino,
            Type_Motion tipo,
            BigDecimal monto,
            State_Motion estado,
            String detalle
    ) throws SQLException {
        String sql = "{CALL sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}";

        try (Connection con = Conexion.obtenerConexion();
             CallableStatement cs = con.prepareCall(sql)) {

            if (cuentaOrigen != null) {
                cs.setInt(1, cuentaOrigen);
            } else {
                cs.setNull(1, Types.INTEGER);
            }

            if (cuentaDestino != null) {
                cs.setInt(2, cuentaDestino);
            } else {
                cs.setNull(2, Types.INTEGER);
            }

            cs.setString(3, tipo != null ? tipo.name() : null);
            cs.setBigDecimal(4, monto);
            cs.setString(5, estado != null ? estado.name() : null);
            cs.setString(6, detalle != null ? detalle.trim() : "");

            cs.execute();
            return true;
        }
    }
    
    

    public List<Movimiento> consultarPorCuenta(int idCuenta) throws SQLException {
        List<Movimiento> movimientos = new ArrayList<>();
        String sql = "SELECT id_movimiento, cuenta_origen, cuenta_destino, tipo, monto, fecha, estado, detalle "
                   + "FROM movimientos "
                   + "WHERE cuenta_origen = ? OR cuenta_destino = ? "
                   + "ORDER BY fecha DESC, id_movimiento DESC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);
            ps.setInt(2, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movimiento movimiento = new Movimiento();
                    movimiento.setId(rs.getInt("id_movimiento"));

                    int origenId = rs.getInt("cuenta_origen");
                    movimiento.setO_account(rs.wasNull() ? null : String.valueOf(origenId));

                    int destinoId = rs.getInt("cuenta_destino");
                    movimiento.setD_account(rs.wasNull() ? null : String.valueOf(destinoId));

                    String tipoTexto = rs.getString("tipo");
                    if (tipoTexto != null && !tipoTexto.isBlank()) {
                        movimiento.setTipo(Type_Motion.valueOf(tipoTexto));
                    }

                    movimiento.setMonto(rs.getBigDecimal("monto"));

                    Timestamp fechaSql = rs.getTimestamp("fecha");
                    if (fechaSql != null) {
                        movimiento.setFecha(fechaSql.toLocalDateTime());
                    }

                    String estadoTexto = rs.getString("estado");
                    if (estadoTexto != null && !estadoTexto.isBlank()) {
                        movimiento.setState(State_Motion.valueOf(estadoTexto));
                    }

                    movimiento.setDetalle(rs.getString("detalle"));
                    movimientos.add(movimiento);
                }
            }
        }
        return movimientos;
    }

    public boolean actualizarSaldoCuenta(Connection con, int idCuenta, BigDecimal nuevoSaldo) throws SQLException {
        String sql = "UPDATE cuentas SET saldo = ? WHERE id_cuenta = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, nuevoSaldo);
            ps.setInt(2, idCuenta);
            return ps.executeUpdate() == 1;
        }
    }
}