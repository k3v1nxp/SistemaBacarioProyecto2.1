/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.math.BigDecimal;

/**
 *
 * @author 09092026
 */
public class Procesos {
     private final int idSolicitud;
    private final String tipo;
    private final Integer idCuentaOrigen;
    private final String numeroCuentaOrigen;
    private final Integer idCuentaDestino;
    private final String numeroCuentaDestino;
    private final BigDecimal monto;
    private String estado;
    private String resultado;
    private String hiloProcesador;

    public Procesos(int idSolicitud, String tipo, Integer idCuentaOrigen, String numeroCuentaOrigen,
                             Integer idCuentaDestino, String numeroCuentaDestino, BigDecimal monto) {
        this.idSolicitud = idSolicitud;
        this.tipo = tipo;
        this.idCuentaOrigen = idCuentaOrigen;
        this.numeroCuentaOrigen = numeroCuentaOrigen;
        this.idCuentaDestino = idCuentaDestino;
        this.numeroCuentaDestino = numeroCuentaDestino;
        this.monto = monto;
        this.estado = "PENDIENTE";
        this.resultado = "Pendiente de procesar";
        this.hiloProcesador = "—";
    }

    public int getIdSolicitud() {
        return idSolicitud;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getIdCuentaOrigen() {
        return idCuentaOrigen;
    }

    public String getNumeroCuentaOrigen() {
        return numeroCuentaOrigen;
    }

    public Integer getIdCuentaDestino() {
        return idCuentaDestino;
    }

    public String getNumeroCuentaDestino() {
        return numeroCuentaDestino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getHiloProcesador() {
        return hiloProcesador;
    }

    public void setHiloProcesador(String hiloProcesador) {
        this.hiloProcesador = hiloProcesador;
    }
}
