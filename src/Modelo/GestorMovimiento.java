/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Conexion.Conexion;
import DAOs.MovimientoDAO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class GestorMovimiento {

    private static final BigDecimal SALDO_MAXIMO = new BigDecimal("9999999999999.99");
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    private record FilaCuenta(int idCuenta, BigDecimal saldo, String estado) {}

    public List<Movimiento> obtenerMovimientos(String filtroCuenta) throws SQLException {
        return movimientoDAO.consultarMovimientos(filtroCuenta);
    }

    public boolean realizarDeposito(int idDestino, BigDecimal monto, String detalle) throws SQLException {
        validarDatosBasicos(monto, null, idDestino, false);
        String obs = limpiarDetalle(detalle, "Depósito en cuenta");

        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                FilaCuenta destino = bloquearCuenta(con, idDestino);
                if (destino == null) {
                    con.rollback();
                    throw new IllegalArgumentException("La cuenta de destino no existe.");
                }

                if (!"ACTIVA".equalsIgnoreCase(destino.estado())) {
                    movimientoDAO.registrarMovimiento(
                            con, null, idDestino, Type_Motion.DEPOSITO, monto,
                            State_Motion.RECHAZADO, "Rechazado: cuenta de destino cerrada - " + obs
                    );
                    con.commit();
                    return false;
                }

                BigDecimal nuevoSaldo = destino.saldo().add(monto);
                if (nuevoSaldo.compareTo(SALDO_MAXIMO) > 0) {
                    movimientoDAO.registrarMovimiento(
                            con, null, idDestino, Type_Motion.DEPOSITO, monto,
                            State_Motion.RECHAZADO, "Rechazado: supera capacidad máxima de saldo - " + obs
                    );
                    con.commit();
                    return false;
                }

                actualizarSaldo(con, idDestino, nuevoSaldo);
                movimientoDAO.registrarMovimiento(
                        con, null, idDestino, Type_Motion.DEPOSITO, monto,
                        State_Motion.APLICADO, obs
                );
                con.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean realizarRetiro(int idOrigen, BigDecimal monto, String detalle) throws SQLException {
        validarDatosBasicos(monto, idOrigen, null, false);
        String obs = limpiarDetalle(detalle, "Retiro en cuenta");

        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                FilaCuenta origen = bloquearCuenta(con, idOrigen);
                if (origen == null) {
                    con.rollback();
                    throw new IllegalArgumentException("La cuenta de origen no existe.");
                }

                if (!"ACTIVA".equalsIgnoreCase(origen.estado())) {
                    movimientoDAO.registrarMovimiento(
                            con, idOrigen, null, Type_Motion.RETIRO, monto,
                            State_Motion.RECHAZADO, "Rechazado: cuenta de origen cerrada - " + obs
                    );
                    con.commit();
                    return false;
                }

                if (origen.saldo().compareTo(monto) < 0) {
                    movimientoDAO.registrarMovimiento(
                            con, idOrigen, null, Type_Motion.RETIRO, monto,
                            State_Motion.RECHAZADO, "Rechazado: fondos insuficientes - " + obs
                    );
                    con.commit();
                    return false;
                }

                BigDecimal nuevoSaldo = origen.saldo().subtract(monto);
                actualizarSaldo(con, idOrigen, nuevoSaldo);
                movimientoDAO.registrarMovimiento(
                        con, idOrigen, null, Type_Motion.RETIRO, monto,
                        State_Motion.APLICADO, obs
                );
                con.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean realizarTransferencia(
            int idOrigen,
            int idDestino,
            BigDecimal monto,
            String detalle,
            boolean simularError
    ) throws SQLException {
        validarDatosBasicos(monto, idOrigen, idDestino, true);
        String obs = limpiarDetalle(detalle, "Transferencia entre cuentas");

        int menorId = Math.min(idOrigen, idDestino);
        int mayorId = Math.max(idOrigen, idDestino);

        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                FilaCuenta primera = bloquearCuenta(con, menorId);
                FilaCuenta segunda = bloquearCuenta(con, mayorId);

                FilaCuenta origen = (idOrigen == menorId) ? primera : segunda;
                FilaCuenta destino = (idDestino == menorId) ? primera : segunda;

                if (origen == null || destino == null) {
                    con.rollback();
                    throw new IllegalArgumentException("Una o ambas cuentas no existen.");
                }

                if (!"ACTIVA".equalsIgnoreCase(origen.estado()) || !"ACTIVA".equalsIgnoreCase(destino.estado())) {
                    String motivo = !"ACTIVA".equalsIgnoreCase(origen.estado())
                            ? "cuenta de origen cerrada"
                            : "cuenta de destino cerrada";
                    movimientoDAO.registrarMovimiento(
                            con, idOrigen, idDestino, Type_Motion.TRANSFERENCIA, monto,
                            State_Motion.RECHAZADO, "Rechazado: " + motivo + " - " + obs
                    );
                    con.commit();
                    return false;
                }

                if (origen.saldo().compareTo(monto) < 0) {
                    movimientoDAO.registrarMovimiento(
                            con, idOrigen, idDestino, Type_Motion.TRANSFERENCIA, monto,
                            State_Motion.RECHAZADO, "Rechazado: fondos insuficientes - " + obs
                    );
                    con.commit();
                    return false;
                }

                BigDecimal nuevoSaldoOrigen = origen.saldo().subtract(monto);
                BigDecimal nuevoSaldoDestino = destino.saldo().add(monto);

                if (nuevoSaldoDestino.compareTo(SALDO_MAXIMO) > 0) {
                    movimientoDAO.registrarMovimiento(
                            con, idOrigen, idDestino, Type_Motion.TRANSFERENCIA, monto,
                            State_Motion.RECHAZADO, "Rechazado: supera capacidad máxima de saldo - " + obs
                    );
                    con.commit();
                    return false;
                }

                actualizarSaldo(con, idOrigen, nuevoSaldoOrigen);

                if (simularError) {
                    throw new SQLException("Error simulado en la transferencia");
                }

                actualizarSaldo(con, idDestino, nuevoSaldoDestino);
                movimientoDAO.registrarMovimiento(
                        con, idOrigen, idDestino, Type_Motion.TRANSFERENCIA, monto,
                        State_Motion.APLICADO, obs
                );
                con.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private FilaCuenta bloquearCuenta(Connection con, int idCuenta) throws SQLException {
        String sql = "SELECT id_cuenta, saldo, estado FROM cuentas WHERE id_cuenta = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new FilaCuenta(
                            rs.getInt("id_cuenta"),
                            rs.getBigDecimal("saldo"),
                            rs.getString("estado")
                    );
                }
            }
        }
        return null;
    }

    private void actualizarSaldo(Connection con, int idCuenta, BigDecimal nuevoSaldo) throws SQLException {
        String sql = "UPDATE cuentas SET saldo = ? WHERE id_cuenta = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, nuevoSaldo);
            ps.setInt(2, idCuenta);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new SQLException("No se actualizó exactamente un registro en la cuenta " + idCuenta);
            }
        }
    }

    private void validarDatosBasicos(BigDecimal monto, Integer idOrigen, Integer idDestino, boolean esTransferencia) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        if (monto.scale() > 2) {
            throw new IllegalArgumentException("El monto admite máximo dos decimales.");
        }
        if (monto.compareTo(SALDO_MAXIMO) > 0) {
            throw new IllegalArgumentException("El monto excede la capacidad permitida.");
        }
        if (idOrigen != null && idOrigen <= 0) {
            throw new IllegalArgumentException("La cuenta de origen no es válida.");
        }
        if (idDestino != null && idDestino <= 0) {
            throw new IllegalArgumentException("La cuenta de destino no es válida.");
        }
        if (esTransferencia && idOrigen != null && idDestino != null && idOrigen.equals(idDestino)) {
            throw new IllegalArgumentException("Las cuentas de origen y destino deben ser diferentes.");
        }
    }

    private String limpiarDetalle(String detalle, String defecto) {
        return (detalle == null || detalle.isBlank()) ? defecto : detalle.trim();
    }
}
