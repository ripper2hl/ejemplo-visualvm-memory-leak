package com.perales.visualvm.model;

public class ObjetoEnMemoria {

    private final int id;
    private final String descripcion;
    // Cada instancia reserva 1 MB para que el consumo se note rápido en la gráfica
    private final byte[] payload = new byte[1024 * 1024];

    public ObjetoEnMemoria(int id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public byte[] getPayload() {
        return payload;
    }
}
