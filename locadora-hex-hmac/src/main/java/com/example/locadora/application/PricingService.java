package com.example.locadora.application;

import com.example.locadora.domain.PriceCalculator;
import org.springframework.stereotype.Service;

@Service
public class PricingService {
    private final PriceCalculator calculator;

    public PricingService(PriceCalculator calculator) {
        this.calculator = calculator;
    }

    public double calc(double precoDiario, int diasContratados, int diasEfetivos, int atrasoMinutos) {
        return calculator.calculate(precoDiario, diasContratados, diasEfetivos, atrasoMinutos);
    }
}
