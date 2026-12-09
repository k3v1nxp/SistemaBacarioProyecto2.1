/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author 09092026
 */
public class Cliente {
    private int id;
    private int cedula;
    private String name;
    private String phone;
    private String gmail;

    public Cliente(int id, int cedula, String name, String phone, String gmail) {
        this.id = id;
        this.cedula = cedula;
        this.name = name;
        this.phone = phone;
        this.gmail = gmail;
    }

    public int getId() {
        return id;
    }

    public int getCedula() {
        return cedula;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getGmail() {
        return gmail;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCedula(int cedula) {
        this.cedula = cedula;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setGmail(String gmail) {
        this.gmail = gmail;
    }
    
    
    
}
