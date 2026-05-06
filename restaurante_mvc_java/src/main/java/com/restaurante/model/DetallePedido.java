package com.restaurante.model;

import java.math.BigDecimal;

public class DetallePedido {

    private int productoId, cantidad;
    private BigDecimal precioUnitario;

    public DetallePedido(int productoId, int cantidad, BigDecimal precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getProductoId() {
        return productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }
}
