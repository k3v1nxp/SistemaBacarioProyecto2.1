/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.GestorMovimiento;
import Modelo.Movimiento;
import Modelo.Type_Motion;
import Vista.VistaOperaciones;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class ControladorOperaciones {

    private final VistaOperaciones vista;
    private final GestorMovimiento gestor;

    public ControladorOperaciones(VistaOperaciones vista, GestorMovimiento gestor) {
        this.vista = vista;
        this.gestor = gestor;
        registrarEventos();
        actualizarCamposPorTipo();
    }

    private void registrarEventos() {
        vista.cmbTipo.addActionListener(e -> actualizarCamposPorTipo());
        vista.btnEjecutar.addActionListener(e -> ejecutarOperacion());
        vista.btnBuscarHistorial.addActionListener(e -> cargarHistorial());
    }

    private void actualizarCamposPorTipo() {
        Object seleccionado = vista.cmbTipo.getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        String tipo = seleccionado.toString().trim().toUpperCase();

        switch (tipo) {
            case "DEPOSITO":
                vista.txtOrigen.setText("");
                vista.txtOrigen.setEnabled(false);
                vista.txtDestino.setEnabled(true);
                vista.chkSimularError.setSelected(false);
                vista.chkSimularError.setEnabled(false);
                break;
            case "RETIRO":
                vista.txtDestino.setText("");
                vista.txtDestino.setEnabled(false);
                vista.txtOrigen.setEnabled(true);
                vista.chkSimularError.setSelected(false);
                vista.chkSimularError.setEnabled(false);
                break;
            case "TRANSFERENCIA":
            default:
                vista.txtOrigen.setEnabled(true);
                vista.txtDestino.setEnabled(true);
                vista.chkSimularError.setEnabled(true);
                break;
        }
    }

    private void ejecutarOperacion() {
        try {
            String tipoTexto = vista.cmbTipo.getSelectedItem().toString().trim().toUpperCase();
            Type_Motion tipo = Type_Motion.valueOf(tipoTexto);
            BigDecimal monto = new BigDecimal(vista.txtMonto.getText().trim());
            String detalle = vista.txtDetalle.getText().trim();

            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(vista, "El monto debe ser mayor que cero.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok = false;

            if (tipo == Type_Motion.DEPOSITO) {
                int idDestino = Integer.parseInt(vista.txtDestino.getText().trim());
                ok = gestor.realizarDeposito(idDestino, monto, detalle);
            } else if (tipo == Type_Motion.RETIRO) {
                int idOrigen = Integer.parseInt(vista.txtOrigen.getText().trim());
                ok = gestor.realizarRetiro(idOrigen, monto, detalle);
            } else if (tipo == Type_Motion.TRANSFERENCIA) {
                int idOrigen = Integer.parseInt(vista.txtOrigen.getText().trim());
                int idDestino = Integer.parseInt(vista.txtDestino.getText().trim());
                if (idOrigen == idDestino) {
                    JOptionPane.showMessageDialog(vista, "La cuenta origen y destino no pueden ser iguales.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                ok = gestor.realizarTransferencia(idOrigen, idDestino, monto, detalle);
            }

            JOptionPane.showMessageDialog(
                    vista,
                    ok ? "Operación ejecutada." : "La operación no se aplicó (revise saldo, estado o datos).",
                    "Resultado",
                    ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
            );

            if (!vista.txtFiltroCuenta.getText().trim().isEmpty()) {
                cargarHistorial();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Ingrese IDs enteros válidos y un monto numérico.", "Formato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(vista, "Tipo de operación no válido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error al ejecutar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cargarHistorial() {
        try {
            int idCuenta = Integer.parseInt(vista.txtFiltroCuenta.getText().trim());
            List<Movimiento> movimientos = gestor.obtenerMovimientosPorCuenta(idCuenta);

            SwingUtilities.invokeLater(() -> {
                DefaultTableModel modelo = (DefaultTableModel) vista.tblMovimientos.getModel();
                modelo.setRowCount(0);
                for (Movimiento m : movimientos) {
                    modelo.addRow(new Object[]{
                        m.getId(),
                        m.getO_account() != null ? m.getO_account() : "—",
                        m.getD_account() != null ? m.getD_account() : "—",
                        m.getTipo(),
                        m.getMonto(),
                        m.getFecha(),
                        m.getState(),
                        m.getDetalle()
                    });
                }
            });
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Ingrese un ID de cuenta válido para consultar el historial.", "Filtro", JOptionPane.WARNING_MESSAGE);
        }
    }
}
