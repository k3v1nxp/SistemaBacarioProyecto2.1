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

   public void registrarMovimiento(
            Connection con,
            Integer cuentaOrigen,
            Integer cuentaDestino,
            Type_Motion tipo,
            BigDecimal monto,
            State_Motion estado,
            String detalle
    ) throws SQLException {
        String sql = "{CALL sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cs = con.prepareCall(sql)) {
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
        }
    }

    public List<Movimiento> consultarMovimientos(String filtroCuenta) throws SQLException {
        List<Movimiento> movimientos = new ArrayList<>();
        boolean filtrar = filtroCuenta != null && !filtroCuenta.trim().isEmpty();

        String baseSql = "SELECT m.id_movimiento, m.cuenta_origen, m.cuenta_destino, "
                       + "co.numero_cuenta AS num_origen, cd.numero_cuenta AS num_destino, "
                       + "m.tipo, m.monto, m.fecha, m.estado, m.detalle "
                       + "FROM movimientos m "
                       + "LEFT JOIN cuentas co ON m.cuenta_origen = co.id_cuenta "
                       + "LEFT JOIN cuentas cd ON m.cuenta_destino = cd.id_cuenta ";

        String sql = filtrar
                ? baseSql + "WHERE CAST(m.cuenta_origen AS CHAR) = ? OR CAST(m.cuenta_destino AS CHAR) = ? "
                        + "OR co.numero_cuenta = ? OR cd.numero_cuenta = ? "
                        + "ORDER BY m.fecha DESC, m.id_movimiento DESC"
                : baseSql + "ORDER BY m.fecha DESC, m.id_movimiento DESC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (filtrar) {
                String valor = filtroCuenta.trim();
                ps.setString(1, valor);
                ps.setString(2, valor);
                ps.setString(3, valor);
                ps.setString(4, valor);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movimiento movimiento = new Movimiento();
                    movimiento.setId(rs.getInt("id_movimiento"));

                    String numOrigen = rs.getString("num_origen");
                    int idOrigen = rs.getInt("cuenta_origen");
                    movimiento.setO_account(numOrigen != null ? numOrigen : (rs.wasNull() ? null : String.valueOf(idOrigen)));

                    String numDestino = rs.getString("num_destino");
                    int idDestino = rs.getInt("cuenta_destino");
                    movimiento.setD_account(numDestino != null ? numDestino : (rs.wasNull() ? null : String.valueOf(idDestino)));

                    String tipoTexto = rs.getString("tipo");
                    if (tipoTexto != null && !tipoTexto.isBlank()) {
                        movimiento.setTipo(Type_Motion.valueOf(tipoTexto.trim().toUpperCase()));
                    }

                    movimiento.setMonto(rs.getBigDecimal("monto"));

                    Timestamp fechaSql = rs.getTimestamp("fecha");
                    if (fechaSql != null) {
                        movimiento.setFecha(fechaSql.toLocalDateTime());
                    }

                    String estadoTexto = rs.getString("estado");
                    if (estadoTexto != null && !estadoTexto.isBlank()) {
                        movimiento.setState(State_Motion.valueOf(estadoTexto.trim().toUpperCase()));
                    }

                    movimiento.setDetalle(rs.getString("detalle"));
                    movimientos.add(movimiento);
                }
            }
        }
        return movimientos;
    }
}