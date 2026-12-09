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
public class Cuenta {
    private int id_account;
    private int id_Custumer;
    private String account_number;
    private String customer_name;
    private BigDecimal balance;
    private LocalDateTime opening_date;
    private State state;

    public int getId_account() {
        return id_account;
    }

    public int getId_Custumer() {
        return id_Custumer;
    }

    public String getAccount_number() {
        return account_number;
    }

    public String getCustomer_name() {
        return customer_name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDateTime getOpening_date() {
        return opening_date;
    }

    public State getState() {
        return state;
    }

    public void setId_account(int id_account) {
        this.id_account = id_account;
    }

    public void setId_Custumer(int id_Custumer) {
        this.id_Custumer = id_Custumer;
    }

    public void setAccount_number(String account_number) {
        this.account_number = account_number;
    }

    public void setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setOpening_date(LocalDateTime opening_date) {
        this.opening_date = opening_date;
    }

    public void setState(State state) {
        this.state = state;
    }
    
    
}
