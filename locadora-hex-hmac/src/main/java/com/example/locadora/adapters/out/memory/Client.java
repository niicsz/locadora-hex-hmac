package com.example.locadora.adapters.out.memory;

public class Client {
    private String nome;
    private String cpf;
    private String cartaoCredito;

    public Client() {}

    public Client(String nome, String cpf, String cartaoCredito) {
        this.nome = nome;
        this.cpf = cpf;
        this.cartaoCredito = cartaoCredito;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getCartaoCredito() {
        return cartaoCredito;
    }

    public void setCartaoCredito(String cartaoCredito) {
        this.cartaoCredito = cartaoCredito;
    }
}
