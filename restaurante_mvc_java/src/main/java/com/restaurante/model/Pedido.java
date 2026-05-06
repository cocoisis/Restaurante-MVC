package com.restaurante.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pedido {

    private int id, mesaId, meseroId;
    private Integer clienteId;
    private LocalDateTime fecha;
    private String estado;
    private BigDecimal total;

    public Pedido() {
    }

    public Pedido(int id, int mesaId, int meseroId, Integer clienteId, LocalDateTime fecha, String estado, BigDecimal total) {
        this.id = id;
        this.mesaId = mesaId;
        this.meseroId = meseroId;
        this.clienteId = clienteId;
        this.fecha = fecha;
        this.estado = estado;
        this.total = total;
    }

    public int getId() {
        return id;
    }

    public int getMesaId() {
        return mesaId;
    }

    public int getMeseroId() {
        return meseroId;
    }

    public Integer getClienteId() {
        return clienteId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getEstado() {
        return estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setMesaId(int mesaId) {
        this.mesaId = mesaId;
    }

    public void setMeseroId(int meseroId) {
        this.meseroId = meseroId;
    }

    public void setClienteId(Integer clienteId) {
        this.clienteId = clienteId;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
