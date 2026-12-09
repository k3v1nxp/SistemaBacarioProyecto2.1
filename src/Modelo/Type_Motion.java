/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package Modelo;

/**
 *
 * @author 09092026
 */
public enum Type_Motion {
      DEPOSITO("Deposito"),
    TRANSFERENCIA("Transferencia"),
    RETIRO("Retiro");
    
    private final String tipo;

    private Type_Motion(String tipo) {
        this.tipo = tipo;
    }
}
