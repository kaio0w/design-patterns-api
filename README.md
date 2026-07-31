# Delivery Order API

Projeto final do bootcamp de **Padrões de Projeto (Design Patterns)** da [Digital Innovation
One](https://web.dio.me/), construído do zero (não é um fork do laboratório da trilha) para
aplicar os padrões GoF estudados em uma API Spring Boot com cara de aplicação real: um
sistema de pedidos de delivery.

O domínio: um cliente monta um pedido com itens e adicionais, o pedido passa por validação,
tem seu preço calculado, é pago, avança por um ciclo de status (preparo, saiu para entrega,
entregue) e é despachado para uma transportadora.

## Padrões aplicados

| Padrão | Onde está | Papel no domínio |
|---|---|---|
| **Builder** | [`order/builder/OrderBuilder.java`](src/main/java/com/dio/deliveryapi/order/builder/OrderBuilder.java) | Monta o agregado `Order` (cliente, itens, endereço, pagamento) passo a passo |
| **Decorator** | [`pricing/`](src/main/java/com/dio/deliveryapi/pricing) (`Priceable`, `BaseItemPrice`, `ToppingDecorator`) | Empilha o preço de cada adicional (queijo extra, bacon...) sobre o preço base do item |
| **Strategy** | [`payment/`](src/main/java/com/dio/deliveryapi/payment) (`PaymentStrategy` + 3 implementações) | Processa o pagamento de acordo com a forma escolhida (cartão, Pix, boleto) |
| **Factory Method** | [`notification/NotificationSenderFactory.java`](src/main/java/com/dio/deliveryapi/notification/NotificationSenderFactory.java) | Cria o canal de notificação certo (e-mail ou SMS) para cada cliente |
| **Observer** | [`order/status/`](src/main/java/com/dio/deliveryapi/order/status) (`OrderStatusPublisher` + 3 observers) | Reage a cada mudança de status: notifica o cliente, avisa a cozinha, aciona o despacho |
| **Chain of Responsibility** | [`order/validation/`](src/main/java/com/dio/deliveryapi/order/validation) | Valida o pedido em etapas (cliente → itens → endereço → pagamento), cada uma podendo interromper a cadeia |
| **Adapter** | [`shipping/`](src/main/java/com/dio/deliveryapi/shipping) (`ShippingProviderAdapter` + 2 implementações) | Unifica duas APIs fictícias de transportadora, com assinaturas incompatíveis, sob uma interface comum |
| **Facade** | [`order/OrderFacade.java`](src/main/java/com/dio/deliveryapi/order/OrderFacade.java) | Único ponto usado pelo controller: orquestra builder, chain, decorator, strategy, observer e adapter |
| **Singleton** | *(sem classe própria)* | Todo bean do Spring (`@Component`/`@Service`) já é singleton por padrão — é o próprio container aplicando o padrão por baixo dos panos |

## Stack

Java 21 · Spring Boot 4.1 · Spring Data JPA · H2 (in-memory) · Bean Validation · Lombok ·
springdoc-openapi (Swagger UI) · Spring Boot Actuator · Docker · JUnit 5 + Mockito + AssertJ

## Como rodar

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Um `CommandLineRunner`
([`config/DataInitializer.java`](src/main/java/com/dio/deliveryapi/config/DataInitializer.java))
já popula 3 produtos de demonstração. Console do H2 em `http://localhost:8080/h2-console`
(JDBC URL `jdbc:h2:mem:deliverydb`, usuário `sa`, senha em branco).

Rodar os testes:

```bash
./mvnw test
```

## Documentação da API (Swagger / OpenAPI)

Com a aplicação rodando:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Spec OpenAPI (JSON): `http://localhost:8080/v3/api-docs`
- Health check: `http://localhost:8080/actuator/health`

## Roteiro de uso (curl)

```bash
BASE=http://localhost:8080

# 1. Produtos já vêm populados
curl -s $BASE/products

# 2. Criar um cliente (canal de notificação: EMAIL ou SMS)
curl -s -X POST $BASE/customers -H "Content-Type: application/json" -d '{
  "name": "Ana Souza",
  "email": "ana@example.com",
  "phone": "+55 11 90000-0000",
  "deliveryAddress": "Rua das Flores, 123",
  "notificationChannel": "EMAIL"
}'

# 3. Criar um pedido (Builder monta o agregado, Chain valida, Decorator calcula o preço com adicionais)
curl -s -X POST $BASE/orders -H "Content-Type: application/json" -d '{
  "customerId": 1,
  "deliveryAddress": "Rua das Flores, 123",
  "paymentMethod": "PIX",
  "items": [
    {"productId": 1, "quantity": 1, "extras": [{"name": "Extra cheese", "price": 5.00}, {"name": "Bacon", "price": 7.50}]},
    {"productId": 3, "quantity": 2, "extras": []}
  ]
}'

# 4. Pagar o pedido (Strategy resolve a forma de pagamento escolhida)
curl -s -X POST $BASE/orders/1/pay

# 5. Avançar o status (cada mudança dispara os Observers: cliente, cozinha, despacho)
curl -s -X PATCH $BASE/orders/1/status -H "Content-Type: application/json" -d '{"status":"IN_PREPARATION"}'
curl -s -X PATCH $BASE/orders/1/status -H "Content-Type: application/json" -d '{"status":"OUT_FOR_DELIVERY"}'

# 6. Despachar (Adapter aciona a transportadora ativa e grava o código de rastreio)
curl -s -X POST $BASE/orders/1/dispatch
```

Notas sobre o fluxo:
- `PIX` e `CREDIT_CARD` são aprovados na hora; `BOLETO` fica pendente (`approved: false`) até
  compensação, propositalmente, para mostrar que a Strategy pode ter resultados diferentes por
  forma de pagamento — use Pix ou cartão para percorrer o fluxo completo na demo.
- A transportadora ativa é definida em `application.yml` (`delivery.shipping.active-provider`:
  `FAST_EXPRESS` ou `LOGI_CARGO`) — trocar o valor troca qual `ShippingProviderAdapter` é usado
  sem alterar nada no `OrderFacade`.
- A transição de status é sequencial (`CREATED → VALIDATED → PAID → IN_PREPARATION →
  OUT_FOR_DELIVERY → DELIVERED`, com `CANCELLED` permitido a qualquer momento antes da entrega);
  pular uma etapa retorna `409 Conflict`.

## Referências do desafio

- [Padrões de Projeto com Java Puro (DIO)](https://github.com/digitalinnovationone/lab-padroes-projeto-java)
- [Padrões de Projeto com Spring (DIO)](https://github.com/digitalinnovationone/lab-padroes-projeto-spring)
