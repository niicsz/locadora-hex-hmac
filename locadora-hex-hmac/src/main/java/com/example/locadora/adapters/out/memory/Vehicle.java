package com.example.locadora.adapters.out.memory;

public class Vehicle {
    private final String placa;
    private final String modelo;
    private final String cor;
    private final int ano;
    private final double precoDiario;

    public Vehicle(String placa, String modelo, String cor, int ano, double precoDiario) {
        this.placa = placa;
        this.modelo = modelo;
        this.cor = cor;
        this.ano = ano;
        this.precoDiario = precoDiario;
    }

    public String getPlaca() {
        return placa;
    }

    public String getModelo() {
        return modelo;
    }

    public String getCor() {
        return cor;
    }

    public int getAno() {
        return ano;
    }

    public double getPrecoDiario() {
        return precoDiario;
    }
}
