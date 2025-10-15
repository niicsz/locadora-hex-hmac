# Locadora - Hexagonal + OpenAPI Spring Codegen + HMAC 

## Build
```bash
mvn clean package
```

Isso vai gerar as interfaces a partir de `src/main/resources/openapi/locadora.yaml`
(`openapi-generator-maven-plugin`, spring codegen, `interfaceOnly=true`).
Se precisar pular a geração (por exemplo, para apenas compilar código já gerado), use:

```bash
mvn -Dopenapi.generator.skip=true clean package
```

## Run
```bash
mvn spring-boot:run
```

Base path: `/api`.

## HMAC
Headers obrigatórios:
- `X-API-Key`: ex. `demo-key`
- `X-Timestamp`: epoch seconds
- `X-Signature`: HMAC-SHA256 (hex)

String canônica:
```
METHOD + "\n" + PATH + "\n" + X-Timestamp + "\n" + SHA256_HEX(body)
```
Tolerância do timestamp: ±5 minutos.
Segredos em `application.yaml`.

## Hexagonal
- `domain/` — Regras (PriceCalculator)
- `application/` — Use cases (PricingService)
- `adapters/in/web` — Controllers implementando interfaces geradas
- `adapters/out/memory` — Persistência em memória

## Endpoints
- Veículos: `POST /api/vehicles`, `GET /api/vehicles`, `PUT /api/vehicles/{placa}`
- Clientes: `POST /api/clients`, `GET /api/clients`
- Aluguéis: `POST /api/rentals`, `GET /api/rentals`, `PUT /api/rentals/{id}`
- Devoluções: `POST /api/returns`
- Preço: `POST /api/pricing/calc`
