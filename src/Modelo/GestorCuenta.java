/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import DAOs.CuentaDAO;
import java.sql.SQLException;
import java.util.List;

public class GestorCuenta {

   private final CuentaDAO cuentaDAO;

    public GestorCuenta() {
        this.cuentaDAO = new CuentaDAO();
    }

    /**
     * Crea una cuenta activa con saldo 0.00 mediante sp_crear_cuenta y retorna la cuenta creada.
     */
    public Cuenta crearCuenta(int idCliente) throws SQLException {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente válido.");
        }
        if (!cuentaDAO.existeCliente(idCliente)) {
            throw new IllegalArgumentException("El cliente seleccionado no existe.");
        }

        int idGenerado = cuentaDAO.crearCuentaConSP(idCliente);
        if (idGenerado <= 0) {
            throw new SQLException("No se pudo recuperar el identificador de la nueva cuenta.");
        }

        return cuentaDAO.buscarPorId(idGenerado);
    }

    public List<Cuenta> consultarCuentas(String filtro) throws SQLException {
        return cuentaDAO.consultarCuentas(filtro);
    }

    public Cuenta buscarPorId(int idCuenta) throws SQLException {
        if (idCuenta <= 0) {
            return null;
        }
        return cuentaDAO.buscarPorId(idCuenta);
    }

    public Cuenta buscarPorNumero(String numeroCuenta) throws SQLException {
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            return null;
        }
        return cuentaDAO.buscarPorNumero(numeroCuenta.trim());
    }

    /**
     * Cierra una cuenta activa solo si su saldo es cero.
     */
    public boolean cerrarCuenta(int idCuenta) throws SQLException {
        if (idCuenta <= 0) {
            throw new IllegalArgumentException("Seleccione una cuenta válida.");
        }

        Cuenta actual = cuentaDAO.buscarPorId(idCuenta);
        if (actual == null) {
            throw new IllegalArgumentException("La cuenta seleccionada no existe.");
        }
        if (actual.getState() != State.ACTIVA) {
            throw new IllegalStateException("Solo se pueden cerrar cuentas que estén activas.");
        }
        if (actual.getBalance() != null && actual.getBalance().compareTo(java.math.BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("No se puede cerrar una cuenta con saldo distinto de ₡0,00.");
        }

        return cuentaDAO.cerrarCuentaSiSaldoCero(idCuenta);
    }
}
