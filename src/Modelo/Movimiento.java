/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *
 * @author 09092026
 */
public class Movimiento {
    private int Id;
    private LocalDateTime fecha;
    private Type_Motion tipo;
    private String O_account;
    private String D_account;
    private BigDecimal monto;
    private State_Motion state;
    private String detalle;

    public Movimiento(int Id, LocalDateTime fecha, Type_Motion tipo, 
            String O_account, String D_account, BigDecimal monto, 
            State_Motion state, String detalle) {
        
        this.Id = Id;
        this.fecha = fecha;
        this.tipo = tipo;
        this.O_account = O_account;
        this.D_account = D_account;
        this.monto = monto;
        this.state = state;
        this.detalle = detalle;
    }

    public Movimiento() {
    }
    
    

   

    public int getId() {
        return Id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public Type_Motion getTipo() {
        return tipo;
    }

    public String getO_account() {
        return O_account;
    }

    public String getD_account() {
        return D_account;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public State_Motion getState() {
        return state;
    }

  

    public String getDetalle() {
        return detalle;
    }

    public void setId(int Id) {
        this.Id = Id;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public void setTipo(Type_Motion tipo) {
        this.tipo = tipo;
    }

    public void setO_account(String O_account) {
        this.O_account = O_account;
    }

    public void setD_account(String D_account) {
        this.D_account = D_account;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public void setState(State_Motion state) {
        this.state = state;
    }

   

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
     
     
    
    
}
