/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Conexion.Conexion;
import DAOs.CuentaDAO;
import DAOs.MovimientoDAO;
import Modelo.Cuenta;
import Modelo.Movimiento;
import Modelo.State;
import Modelo.State_Motion;
import Modelo.Type_Motion;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class GestorMovimiento {

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final CuentaDAO cuentaDAO = new CuentaDAO();

    @FunctionalInterface
    private interface AccionTransaccional {
        void ejecutar(Connection con) throws SQLException;
    }

    public List<Movimiento> obtenerMovimientosPorCuenta(int idCuenta) {
        if (idCuenta <= 0) {
            return List.of();
        }
        try {
            return movimientoDAO.consultarPorCuenta(idCuenta);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public boolean realizarDeposito(int idDestino, BigDecimal monto, String detalle) {
        Cuenta destino = validarCuentaActiva(idDestino, monto);
        if (destino == null) {
            return false;
        }

        BigDecimal nuevoSaldo = destino.getBalance().add(monto);
        String obs = limpiarDetalle(detalle, "Depósito en cuenta");

        return enTransaccion(con -> {
            cuentaDAO.actualizarSaldo(con, idDestino, nuevoSaldo);
            movimientoDAO.registrarMovimiento(null, idDestino, Type_Motion.DEPOSITO, monto, State_Motion.APLICADO, obs);
        });
    }

    public boolean realizarRetiro(int idOrigen, BigDecimal monto, String detalle) {
        Cuenta origen = validarCuentaActiva(idOrigen, monto);
        if (origen == null) {
            return false;
        }

        String obs = limpiarDetalle(detalle, "Retiro en cuenta");
        if (!tieneSaldo(origen, monto)) {
            registrarRechazo(idOrigen, null, Type_Motion.RETIRO, monto, "Fondos insuficientes - " + obs);
            return false;
        }

        BigDecimal nuevoSaldo = origen.getBalance().subtract(monto);

        return enTransaccion(con -> {
            cuentaDAO.actualizarSaldo(con, idOrigen, nuevoSaldo);
            movimientoDAO.registrarMovimiento(idOrigen, null, Type_Motion.RETIRO, monto, State_Motion.APLICADO, obs);
        });
    }

    public boolean realizarTransferencia(int idOrigen, int idDestino, BigDecimal monto, String detalle) {
        if (idOrigen == idDestino) {
            return false;
        }
        Cuenta origen = validarCuentaActiva(idOrigen, monto);
        Cuenta destino = validarCuentaActiva(idDestino, monto);
        if (origen == null || destino == null) {
            return false;
        }

        String obs = limpiarDetalle(detalle, "Transferencia entre cuentas");
        if (!tieneSaldo(origen, monto)) {
            registrarRechazo(idOrigen, idDestino, Type_Motion.TRANSFERENCIA, monto, "Fondos insuficientes - " + obs);
            return false;
        }

        BigDecimal saldoOrigen = origen.getBalance().subtract(monto);
        BigDecimal saldoDestino = destino.getBalance().add(monto);

        return enTransaccion(con -> {
            cuentaDAO.actualizarSaldo(con, idOrigen, saldoOrigen);
            cuentaDAO.actualizarSaldo(con, idDestino, saldoDestino);
            movimientoDAO.registrarMovimiento(idOrigen, idDestino, Type_Motion.TRANSFERENCIA, monto, State_Motion.APLICADO, obs);
        });
    }

    private Cuenta validarCuentaActiva(int idCuenta, BigDecimal monto) {
        if (idCuenta <= 0 || monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        try {
            Cuenta c = cuentaDAO.buscarPorNumero(idCuenta);
            return (c != null && c.getState() == State.ACTIVA) ? c : null;
        } catch (SQLException e) {
            return null;
        }
    }

    private boolean tieneSaldo(Cuenta cuenta, BigDecimal monto) {
        return cuenta.getBalance().compareTo(monto) >= 0;
    }

    private void registrarRechazo(Integer origen, Integer destino, Type_Motion tipo, BigDecimal monto, String detalle) {
        try {
            movimientoDAO.registrarMovimiento(origen, destino, tipo, monto, State_Motion.RECHAZADO, detalle);
        } catch (SQLException ignored) {
        }
    }

    private String limpiarDetalle(String detalle, String defecto) {
        return (detalle == null || detalle.isBlank()) ? defecto : detalle.trim();
    }

    private boolean enTransaccion(AccionTransaccional accion) {
        Connection con = null;
        try {
            con = Conexion.obtenerConexion();
            con.setAutoCommit(false);
            accion.ejecutar(con);
            con.commit();
            return true;
        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ignored) {
                }
            }
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
