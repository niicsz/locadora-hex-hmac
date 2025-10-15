package com.example.locadora.adapters.out.memory;

public class Rental {
    public enum Status { ATIVO, DEVOLVIDO; }
    private final String id;
    private final String cpf;
    private final String placa;
    private int dias;
    private double precoTotal;
    private Status status = Status.ATIVO;

    public Rental(String id, String cpf, String placa, int dias, double precoTotal) {
        this.id = id; this.cpf = cpf; this.placa = placa; this.dias = dias; this.precoTotal = precoTotal;
    }
    public String getId() { return id; }
    public String getCpf() { return cpf; }
    public String getPlaca() { return placa; }
    public int getDias() { return dias; }
    public void setDias(int d) { this.dias = d; }
    public double getPrecoTotal() { return precoTotal; }
    public void setPrecoTotal(double v) { this.precoTotal = v; }
    public Status getStatus() { return status; }
    public void setStatus(Status s) { this.status = s; }
}
