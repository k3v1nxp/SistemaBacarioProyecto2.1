/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import DAOs.CuentaDAO;
import Modelo.Cuenta;
import Modelo.State;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class GestorCuenta {

    private final CuentaDAO cuentaDAO;

    public GestorCuenta() {
        this.cuentaDAO = new CuentaDAO();
    }

    public String crearCuenta(Cuenta cuenta) {
        try {
            if (cuenta == null) {
                return "Los datos de la cuenta no pueden ser nulos.";
            }

            if (cuenta.getId_Custumer() <= 0) {
                return "Debe seleccionar un cliente válido para la cuenta.";
            }

            if (!cuentaDAO.existeCliente(cuenta.getId_Custumer())) {
                return "El cliente indicado no existe en el sistema.";
            }

            String numeroCuenta = cuenta.getAccount_number() != null ? cuenta.getAccount_number().trim() : "";
            if (numeroCuenta.isEmpty()) {
                return "El número de cuenta es obligatorio.";
            }

            if (cuentaDAO.existeNumeroCuenta(numeroCuenta)) {
                return "Ya existe una cuenta registrada con ese número.";
            }

            BigDecimal saldo = cuenta.getBalance() != null ? cuenta.getBalance() : BigDecimal.ZERO;
            if (saldo.compareTo(BigDecimal.ZERO) < 0) {
                return "El saldo inicial no puede ser negativo.";
            }

            cuenta.setAccount_number(numeroCuenta);
            cuenta.setBalance(saldo);

            if (cuenta.getOpening_date() == null) {
                cuenta.setOpening_date(LocalDateTime.now());
            }

            if (cuenta.getState() == null) {
                cuenta.setState(State.ACTIVA);
            }

            boolean creada = cuentaDAO.insertarCuenta(cuenta);
            if (creada) {
                return "Cuenta creada correctamente.";
            }
            return "No se pudo crear la cuenta.";
        } catch (SQLException e) {
            return "Error de base de datos al crear cuenta: " + e.getMessage();
        }
    }

    public List<Cuenta> consultarCuentas(String filtro) throws SQLException {
        return cuentaDAO.consultarCuentas(filtro);
    }

    public Cuenta buscarPorNumero(String numeroCuenta) throws SQLException {
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            return null;
        }
        return cuentaDAO.buscarPorNumero(numeroCuenta.trim());
    }

    public String cambiarEstadoCuenta(int idCuenta, State nuevoEstado) {
        try {
            if (idCuenta <= 0) {
                return "Seleccione una cuenta válida.";
            }
            if (nuevoEstado == null) {
                return "Debe indicar un estado válido.";
            }

            boolean actualizada = cuentaDAO.actualizarEstado(idCuenta, nuevoEstado.name());
            if (actualizada) {
                return "Estado de la cuenta actualizado correctamente.";
            }
            return "No se encontró la cuenta para actualizar su estado.";
        } catch (SQLException e) {
            return "Error de base de datos al actualizar estado: " + e.getMessage();
        }
    }
}
