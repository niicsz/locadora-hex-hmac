package com.example.locadora.adapters.in.web;

import com.example.locadora.api.*;
import com.example.locadora.api.model.*;
import com.example.locadora.adapters.out.memory.MemoryRepo;
import com.example.locadora.application.PricingService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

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


    public ResponseEntity<Vehicle> createVehicle(VehicleCreate vehicleCreate) {
        Vehicle v = new Vehicle(
        com.example.locadora.adapters.out.memory.Vehicle v = new com.example.locadora.adapters.out.memory.Vehicle(
                vehicleCreate.getCor(),
                vehicleCreate.getAno(),
                vehicleCreate.getPrecoDiario()
                vehicleCreate.getAno(),
        );
        repo.vehicles.put(v.placa(), v);
        repo.vehicles.put(v.getPlaca(), v);
        return ResponseEntity.status(201).body(convertToApiVehicle(v));

    @Override
    public ResponseEntity<java.util.List<Vehicle>> listVehicles(String placa, String modelo) {
    public ResponseEntity<List<Vehicle>> listVehicles(String placa, String modelo) {
        List<Vehicle> list = repo.findVehicles(placa, modelo)
            .stream()
            .map(this::convertToApiVehicle)
            .collect(Collectors.toList());
    }

    @Override
    public ResponseEntity<Vehicle> updateVehicle(String placa, VehicleUpdate vehicleUpdate) {
        Vehicle old = repo.vehicles.get(placa);
        com.example.locadora.adapters.out.memory.Vehicle old = repo.vehicles.get(placa);
                vehicleUpdate.getModelo() != null ? vehicleUpdate.getModelo() : old.modelo(),
        com.example.locadora.adapters.out.memory.Vehicle updated = new com.example.locadora.adapters.out.memory.Vehicle(
                old.getPlaca(),
                vehicleUpdate.getModelo() != null ? vehicleUpdate.getModelo() : old.getModelo(),
                vehicleUpdate.getCor() != null ? vehicleUpdate.getCor() : old.getCor(),
                vehicleUpdate.getAno() != null ? vehicleUpdate.getAno() : old.getAno(),
                vehicleUpdate.getPrecoDiario() != null ? vehicleUpdate.getPrecoDiario() : old.getPrecoDiario()
        repo.vehicles.put(placa, updated);
        return ResponseEntity.ok(toApi(updated));
        return ResponseEntity.ok(convertToApiVehicle(updated));

    // Clientes
        repo.clients.put(c.cpf(), c);
        return ResponseEntity.status(201).body(toApi(c));
        com.example.locadora.adapters.out.memory.Client c = new com.example.locadora.adapters.out.memory.Client(
            clientCreate.getNome(),
            clientCreate.getCpf(),
            clientCreate.getCartaoCredito()
        );
        repo.clients.put(c.getCpf(), c);
        return ResponseEntity.status(201).body(convertToApiClient(c));
    @Override
    public ResponseEntity<java.util.List<Client>> listClients(String cpf) {
        java.util.List<Client> list = repo.findClients(cpf).stream().map(this::toApi).collect(Collectors.toList());
    public ResponseEntity<List<Client>> listClients(String cpf) {
        List<Client> list = repo.findClients(cpf)
            .stream()
            .map(this::convertToApiClient)
            .collect(Collectors.toList());

    // Alugueis
    @Override
        com.example.locadora.adapters.out.memory.Vehicle v = repo.vehicles.get(rentalCreate.getPlaca());
        if (v == null) return ResponseEntity.badRequest().build();
        double preco = v.precoDiario() * rentalCreate.getDias();
        String id = String.valueOf(seq.getAndIncrement());
        double preco = v.getPrecoDiario() * rentalCreate.getDias();
        repo.rentals.put(id, r);
        com.example.locadora.adapters.out.memory.Rental r = new com.example.locadora.adapters.out.memory.Rental(
            id,
            rentalCreate.getCpf(),
            rentalCreate.getPlaca(),
            rentalCreate.getDias(),
            preco
        );

        return ResponseEntity.status(201).body(convertToApiRental(r));
    public ResponseEntity<java.util.List<Rental>> listRentals(String cpf, String placa) {
        java.util.List<Rental> list = repo.findRentals(cpf, placa).stream().map(this::toApi).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    public ResponseEntity<List<Rental>> listRentals(String cpf, String placa) {
        List<Rental> list = repo.findRentals(cpf, placa)
            .stream()
            .map(this::convertToApiRental)
            .collect(Collectors.toList());
    @Override
    public ResponseEntity<Rental> updateRental(String id, RentalUpdate rentalUpdate) {
        com.example.locadora.adapters.out.memory.Rental r = repo.rentals.get(id);
        if (r == null) return ResponseEntity.notFound().build();
        if (rentalUpdate.getDias() != null) {
            r.setDias(rentalUpdate.getDias());
        if (r == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(toApi(r));
    }
            double preco = repo.vehicles.get(r.getPlaca()).getPrecoDiario() * rentalUpdate.getDias();
            r.setPrecoTotal(preco);

        return ResponseEntity.ok(convertToApiRental(r));
    @Override
    public ResponseEntity<Rental> createReturn(ReturnCreate returnCreate) {
        if (r == null) return ResponseEntity.notFound().build();
        r.setStatus(com.example.locadora.adapters.out.memory.Rental.Status.DEVOLVIDO);
        return ResponseEntity.ok(toApi(r));
    }

        return ResponseEntity.ok(convertToApiRental(r));
    @Override
    public ResponseEntity<PriceCalcResponse> calcPrice(PriceCalcRequest priceCalcRequest) {
                priceCalcRequest.getPrecoDiario(),
    public ResponseEntity<PriceCalcResponse> calcPrice(PriceCalcRequest priceCalcRequest) {
                priceCalcRequest.getDiasEfetivos(),
                priceCalcRequest.getAtrasoMinutos()
                priceCalcRequest.getDiasContratados(),
        PriceCalcResponse resp = new PriceCalcResponse();
        resp.setTotal(total);
        return ResponseEntity.ok(resp);
    }

    private Vehicle toApi(com.example.locadora.adapters.out.memory.Vehicle v) {
        Vehicle api = new Vehicle();

    private Vehicle convertToApiVehicle(com.example.locadora.adapters.out.memory.Vehicle v) {
        api.setAno(v.ano());
        if (v != null) {
            api.setPlaca(v.getPlaca());
            api.setModelo(v.getModelo());
            api.setCor(v.getCor());
            api.setAno(v.getAno());
            api.setPrecoDiario(v.getPrecoDiario());
        }
        api.setNome(c.nome());
        return api;

    private Client convertToApiClient(com.example.locadora.adapters.out.memory.Client c) {
        Rental api = new Rental();
        if (c != null) {
            api.setNome(c.getNome());
            api.setCpf(c.getCpf());
            api.setCartaoCredito(c.getCartaoCredito());
        }
        api.setPlaca(r.getPlaca());
    }

    private Rental convertToApiRental(com.example.locadora.adapters.out.memory.Rental r) {
        api.setDias(r.getDias());
        if (r != null) {
            api.setId(r.getId());
            api.setCpf(r.getCpf());
            api.setPlaca(r.getPlaca());
            api.setDias(r.getDias());
            api.setPrecoTotal(r.getPrecoTotal());
            api.setStatus(Rental.StatusEnum.fromValue(r.getStatus().name()));
        }

    }
}
