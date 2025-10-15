package com.example.locadora.adapters.in.web;

import com.example.locadora.api.*;
import com.example.locadora.api.model.*;
import com.example.locadora.adapters.out.memory.*;
import com.example.locadora.application.PricingService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicLong;

@Controller
public class ApiController implements VeiculosApi, ClientesApi, AlugueisApi, DevolucoesApi, PrecoApi {

    private final MemoryRepo repo;
    private final PricingService pricing;
    private final AtomicLong seq = new AtomicLong(1);

    public ApiController(MemoryRepo repo, PricingService pricing) {
        this.repo = repo;
        this.pricing = pricing;
    }

    // Veículos
    @Override
    public ResponseEntity<Vehicle> createVehicle(VehicleCreate vehicleCreate) {
        Vehicle v = new Vehicle(
                vehicleCreate.getPlaca(),
                vehicleCreate.getModelo(),
                vehicleCreate.getCor(),
                vehicleCreate.getAno(),
                vehicleCreate.getPrecoDiario()
        );
        repo.vehicles.put(v.placa(), v);
        return ResponseEntity.status(201).body(toApi(v));
    }

    @Override
    public ResponseEntity<java.util.List<Vehicle>> listVehicles(String placa, String modelo) {
        java.util.List<Vehicle> list = repo.findVehicles(placa, modelo).stream().map(this::toApi).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @Override
    public ResponseEntity<Vehicle> updateVehicle(String placa, VehicleUpdate vehicleUpdate) {
        Vehicle old = repo.vehicles.get(placa);
        if (old == null) return ResponseEntity.notFound().build();
        Vehicle updated = new Vehicle(
                old.placa(),
                vehicleUpdate.getModelo() != null ? vehicleUpdate.getModelo() : old.modelo(),
                vehicleUpdate.getCor() != null ? vehicleUpdate.getCor() : old.cor(),
                vehicleUpdate.getAno() != null ? vehicleUpdate.getAno() : old.ano(),
                vehicleUpdate.getPrecoDiario() != null ? vehicleUpdate.getPrecoDiario() : old.precoDiario()
        );
        repo.vehicles.put(placa, updated);
        return ResponseEntity.ok(toApi(updated));
    }

    // Clientes
    @Override
    public ResponseEntity<Client> createClient(ClientCreate clientCreate) {
        Client c = new Client(clientCreate.getNome(), clientCreate.getCpf(), clientCreate.getCartaoCredito());
        repo.clients.put(c.cpf(), c);
        return ResponseEntity.status(201).body(toApi(c));
    }

    @Override
    public ResponseEntity<java.util.List<Client>> listClients(String cpf) {
        java.util.List<Client> list = repo.findClients(cpf).stream().map(this::toApi).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    // Alugueis
    @Override
    public ResponseEntity<Rental> createRental(RentalCreate rentalCreate) {
        com.example.locadora.adapters.out.memory.Vehicle v = repo.vehicles.get(rentalCreate.getPlaca());
        if (v == null) return ResponseEntity.badRequest().build();
        double preco = v.precoDiario() * rentalCreate.getDias();
        String id = String.valueOf(seq.getAndIncrement());
        Rental r = new Rental(id, rentalCreate.getCpf(), rentalCreate.getPlaca(), rentalCreate.getDias(), preco);
        repo.rentals.put(id, r);
        return ResponseEntity.status(201).body(toApi(r));
    }

    @Override
    public ResponseEntity<java.util.List<Rental>> listRentals(String cpf, String placa) {
        java.util.List<Rental> list = repo.findRentals(cpf, placa).stream().map(this::toApi).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @Override
    public ResponseEntity<Rental> updateRental(String id, RentalUpdate rentalUpdate) {
        com.example.locadora.adapters.out.memory.Rental r = repo.rentals.get(id);
        if (r == null) return ResponseEntity.notFound().build();
        if (rentalUpdate.getDias() != null) {
            r.setDias(rentalUpdate.getDias());
        }
        return ResponseEntity.ok(toApi(r));
    }

    // Devoluções
    @Override
    public ResponseEntity<Rental> createReturn(ReturnCreate returnCreate) {
        com.example.locadora.adapters.out.memory.Rental r = repo.rentals.get(returnCreate.getRentalId());
        if (r == null) return ResponseEntity.notFound().build();
        r.setStatus(com.example.locadora.adapters.out.memory.Rental.Status.DEVOLVIDO);
        return ResponseEntity.ok(toApi(r));
    }

    // Preço
    @Override
    public ResponseEntity<PriceCalcResponse> calcPrice(PriceCalcRequest priceCalcRequest) {
        double total = pricing.calc(
                priceCalcRequest.getPrecoDiario(),
                priceCalcRequest.getDiasContratados(),
                priceCalcRequest.getDiasEfetivos(),
                priceCalcRequest.getAtrasoMinutos()
        );
        PriceCalcResponse resp = new PriceCalcResponse();
        resp.setTotal(total);
        return ResponseEntity.ok(resp);
    }

    // Mappers
    private Vehicle toApi(com.example.locadora.adapters.out.memory.Vehicle v) {
        Vehicle api = new Vehicle();
        api.setPlaca(v.placa());
        api.setModelo(v.modelo());
        api.setCor(v.cor());
        api.setAno(v.ano());
        api.setPrecoDiario(v.precoDiario());
        return api;
    }
    private Client toApi(com.example.locadora.adapters.out.memory.Client c) {
        Client api = new Client();
        api.setNome(c.nome());
        api.setCpf(c.cpf());
        api.setCartaoCredito(c.cartaoCredito());
        return api;
    }
    private Rental toApi(com.example.locadora.adapters.out.memory.Rental r) {
        Rental api = new Rental();
        api.setId(r.getId());
        api.setCpf(r.getCpf());
        api.setPlaca(r.getPlaca());
        api.setDias(r.getDias());
        api.setPrecoTotal(r.getPrecoTotal());
        api.setStatus(Rental.StatusEnum.fromValue(r.getStatus().name()));
        return api;
    }
}
