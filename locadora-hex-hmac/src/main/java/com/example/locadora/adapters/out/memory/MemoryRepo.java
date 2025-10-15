package com.example.locadora.adapters.out.memory;

import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class MemoryRepo {
    public final Map<String, Vehicle> vehicles = new ConcurrentHashMap<>();
    public final Map<String, Client> clients = new ConcurrentHashMap<>();
    public final Map<String, Rental> rentals = new ConcurrentHashMap<>();

    public List<Vehicle> findVehicles(String placa, String modelo) {
        return vehicles.values().stream()
                .filter(v -> placa == null || v.placa().equalsIgnoreCase(placa))
                .filter(v -> modelo == null || v.modelo().equalsIgnoreCase(modelo))
                .collect(Collectors.toList());
    }
    public List<Client> findClients(String cpf) {
        return clients.values().stream()
                .filter(c -> cpf == null || c.cpf().equalsIgnoreCase(cpf))
                .collect(Collectors.toList());
    }
    public List<Rental> findRentals(String cpf, String placa) {
        return rentals.values().stream()
                .filter(r -> cpf == null || r.getCpf().equalsIgnoreCase(cpf))
                .filter(r -> placa == null || r.getPlaca().equalsIgnoreCase(placa))
                .collect(Collectors.toList());
    }
}
