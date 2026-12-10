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
            Object tipoObj = vista.cmbTipo.getSelectedItem();
            if (tipoObj == null) {
                JOptionPane.showMessageDialog(vista, "Seleccione un tipo de operación.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Type_Motion tipo = Type_Motion.valueOf(tipoObj.toString().trim().toUpperCase());
            BigDecimal monto = new BigDecimal(vista.txtMonto.getText().trim());
            String detalle = vista.txtDetalle.getText().trim();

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
                boolean simularError = vista.chkSimularError.isSelected();
                ok = gestor.realizarTransferencia(idOrigen, idDestino, monto, detalle, simularError);
            }

            JOptionPane.showMessageDialog(
                    vista,
                    ok ? "Operación aplicada correctamente." : "Operación rechazada (revise saldo o estado de la cuenta).",
                    "Resultado",
                    ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
            );

            cargarHistorial();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Ingrese IDs enteros válidos y un monto numérico.", "Formato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(vista, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error al ejecutar la operación: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cargarHistorial() {
        String filtro = vista.txtFiltroCuenta.getText().trim();
        try {
            List<Movimiento> movimientos = gestor.obtenerMovimientos(filtro);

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
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error al consultar el historial: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
