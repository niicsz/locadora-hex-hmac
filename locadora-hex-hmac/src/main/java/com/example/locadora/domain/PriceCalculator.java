package com.example.locadora.domain;

import org.springframework.stereotype.Component;

@Component
public class PriceCalculator {
    public double calculate(double precoDiario, int diasContratados, int diasEfetivos, int atrasoMinutos) {
        double base = precoDiario * diasContratados;
        int extraDays = 0;
        if (diasEfetivos > diasContratados) {
            extraDays += (diasEfetivos - diasContratados);
        }
        if (atrasoMinutos >= 60) {
            extraDays += 1;
        }
        return base + (extraDays * precoDiario);
    }
}
