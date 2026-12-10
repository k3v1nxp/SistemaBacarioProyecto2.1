/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package sistemabancario;

import Controlador.ControladorOperaciones;
import Modelo.GestorMovimiento;
import Vista.VistaOperaciones;
import javax.swing.SwingUtilities;
/**
 *
 * @author 09092026
 */
public class SistemaBancario {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> {
            VistaOperaciones vista = new VistaOperaciones();
            new ControladorOperaciones(vista, new GestorMovimiento());
            vista.setLocationRelativeTo(null);
            vista.setVisible(true);
        });
    }       // TODO code application logic here
    }
    

