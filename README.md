# ParkEase — API de Estacionamento

![Configuração do projeto no Spring Initializr](docs/images/spring-initializr.png)

API REST para controle de entrada, permanência e saída de veículos em um estacionamento, construída com Spring Boot e organizada em torno de quatro padrões de projeto clássicos.


## Sumário

- [O desafio](#o-desafio)
- [Por que este projeto existe](#por-que-este-projeto-existe)
- [Padrões de projeto aplicados](#padrões-de-projeto-aplicados)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Tecnologias](#tecnologias)
- [Como executar](#como-executar)
- [Endpoints](#endpoints)
- [Regras de negócio](#regras-de-negócio)
- [Tratamento de erros](#tratamento-de-erros)
- [Como estender](#como-estender)
- [Collection do Postman](#collection-do-postman)
- [Cenários validados](#cenários-validados)


> **Desafio de Projeto — Padrões de Projeto com Java e IA (DIO)**
>
> Este projeto foi desenvolvido como entrega do desafio "Padrões de Projeto + IA" da
> [DIO](https://www.dio.me/). O ponto de partida era explorar como a inteligência artificial
> pode acelerar a construção de software; o ponto de chegada é uma API em que cada padrão
> resolve um problema concreto de negócio, e não um exemplo de catálogo.

## Por que este projeto existe

Um estacionamento parece simples até você olhar as regras por dentro. "Quanto custa?" tem
três respostas diferentes — e cada mês alguém inventa a quarta. "Pode entrar?" são três
validações independentes que só crescem. "O cliente saiu" dispara notificação, faturamento e
liberação de vaga, cada um com um dono diferente.

O objetivo aqui não é entregar mais um CRUD de estacionamento. É mostrar **onde cada padrão
resolve um problema real** e o que acontece quando você tenta resolver o mesmo problema sem
ele: o `if/else` que ninguém quer editar, o serviço que conhece todos os outros serviços, a
regra de preço que exige mudar sete arquivos.

Quatro padrões, quatro dores concretas:

- **Strategy** para a tarifa, que muda por tipo de contrato
- **Chain of Responsibility** para as validações de entrada, que são independentes e ordenadas
- **Observer** para as reações ao fechamento do ticket, que nascem sem parar
- **Facade** para dar ao controller um único ponto de entrada no negócio

O teste que resume a proposta: criar a tarifa noturna exige **uma classe nova e um valor de
enum**. Nenhuma linha da `EstacionamentoFacade`, do controller ou das outras tarifas muda.





## O problema

Um estacionamento precisa responder a três perguntas o tempo todo:

1. Pode entrar? (a placa é válida, existe vaga, o carro não já está lá dentro)
2. Quanto custa? (a regra de preço muda por tempo e por tipo de cliente)
3. O que acontece quando o cliente sai? (avisar, faturar, liberar a vaga)

Cada uma dessas perguntas tem um comportamento que muda com frequência. O projeto isola cada uma no padrão que a torna barata de alterar.

## Padrões de projeto aplicados

| Padrão | Onde | Problema que resolve |
|---|---|---|
| **Strategy** | `pattern/strategy` | A tarifa muda por tipo de contrato. Cada regra é uma classe isolada, escolhida em tempo de execução por uma factory. Sem Strategy, o cálculo vira um bloco de `if/else` que todo mundo precisa editar. |
| **Chain of Responsibility** | `pattern/chain` | As validações de entrada são independentes e ordenadas. Cada elo decide se passa adiante. Sem Chain, o serviço de entrada acumula condições e cresce a cada regra nova. |
| **Observer** | `pattern/observer` | Ao fechar um ticket, vários interessados reagem (notificação, financeiro). O serviço publica um evento e não conhece nenhum deles. |
| **Facade** | `service/EstacionamentoFacade` | O controller teria que orquestrar cinco colaboradores na ordem certa. A facade expõe uma única porta de entrada para o negócio. |

### Strategy

`TarifaStrategy` é o contrato (`tipo()` e `calcular()`). Três implementações, uma por tipo
de tarifa. `TarifaStrategyFactory` recebe `List<TarifaStrategy>` no construtor — o Spring
injeta as três automaticamente — e monta um `EnumMap` com elas. Buscar a estratégia certa
é uma operação de mapa, sem condicional.

### Chain of Responsibility

A ordem da corrente é: ValidadorPlaca, ValidadorVagaLivre, ValidadorVeiculoNoPatio.

A ordem vai do mais barato ao mais caro: regex antes de consulta ao banco. `definirProximo()`
retorna o próximo elo, o que permite montar a corrente em uma única linha. Se um elo lança
exceção, os seguintes nunca executam.

### Observer

`EstacionamentoFacade` publica `TicketFechadoEvent` via `ApplicationEventPublisher`.
`NotificacaoListener` e `ReceitaListener` reagem com `@EventListener`. Nenhum dos três se
conhece: apagar os listeners não quebra a aplicação, só silencia as reações.

### Facade

`EstacionamentoFacade` concentra o fluxo de entrada e saída. Recebe `PedidoEntrada` (um
record da camada de padrões), não o DTO HTTP — o controller faz a tradução. A facade não
sabe que existe REST.

## Tecnologias

- Java 21
- Spring Boot 4.1.3 (Web, Data JPA, Validation)
- H2 Database em memória
- Bean Validation (Jakarta)
- Maven



## Estrutura do projeto

    parkease/
    ├── src/main/java/com/example/parkease/
    │   ├── ParkeaseApplication.java
    │   ├── config/
    │   │   ├── DadosIniciaisConfig.java      # popula as vagas na inicialização
    │   │   └── ValidacaoEntradaConfig.java   # monta a corrente de validadores
    │   ├── controller/
    │   │   ├── EstacionamentoController.java
    │   │   └── dto/
    │   │       ├── EntradaRequest.java
    │   │       ├── SaidaResponse.java
    │   │       └── TicketResponse.java
    │   ├── domain/
    │   │   ├── StatusTicket.java
    │   │   ├── Ticket.java
    │   │   ├── TipoTarifa.java
    │   │   ├── TipoVeiculo.java
    │   │   └── Vaga.java
    │   ├── exception/
    │   │   ├── ApiExceptionHandler.java
    │   │   ├── EntidadeNaoEncontradaException.java
    │   │   └── RegraNegocioException.java
    │   ├── pattern/
    │   │   ├── chain/
    │   │   │   ├── PedidoEntrada.java
    │   │   │   ├── ValidadorEntrada.java
    │   │   │   ├── ValidadorPlaca.java
    │   │   │   ├── ValidadorVagaLivre.java
    │   │   │   └── ValidadorVeiculoNoPatio.java
    │   │   ├── observer/
    │   │   │   ├── NotificacaoListener.java
    │   │   │   ├── ReceitaListener.java
    │   │   │   └── TicketFechadoEvent.java
    │   │   └── strategy/
    │   │       ├── TarifaDiariaStrategy.java
    │   │       ├── TarifaHoraStrategy.java
    │   │       ├── TarifaMensalistaStrategy.java
    │   │       ├── TarifaStrategy.java
    │   │       └── TarifaStrategyFactory.java
    │   ├── repository/
    │   │   ├── TicketRepository.java
    │   │   └── VagaRepository.java
    │   └── service/
    │       └── EstacionamentoFacade.java
    └── pom.xml

## Como executar

No Linux ou macOS:

    ./mvnw spring-boot:run

No Windows:

    .\mvnw.cmd spring-boot:run

A aplicação sobe em `http://localhost:8080`. O banco é em memória e as cinco vagas
(A1, A2, A3 para carro; M1, M2 para moto) são recriadas a cada inicialização.

Console do H2 em `http://localhost:8080/h2-console`:

    JDBC URL: jdbc:h2:mem:parkease
    User:     SA
    Password: (vazio)

## Endpoints

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/api/estacionamento/entrada` | Registra a entrada de um veículo | 201 |
| POST | `/api/estacionamento/saida/{placa}` | Fecha o ticket e calcula o valor | 200 |
| GET | `/api/estacionamento/patio` | Lista os veículos no pátio | 200 |
| GET | `/api/estacionamento/tickets` | Lista o histórico completo | 200 |

### Entrada

Requisição para `POST /api/estacionamento/entrada` com `Content-Type: application/json`:

    {
      "placa": "ABC1D23",
      "tipoVeiculo": "CARRO",
      "tipoTarifa": "HORA"
    }

Resposta `201 Created`:

    {
      "id": 1,
      "placa": "ABC1D23",
      "tipoVeiculo": "CARRO",
      "tipoTarifa": "HORA",
      "vaga": "A1",
      "entrada": "2026-12-02T10:30:19",
      "saida": null,
      "valor": null,
      "status": "ABERTO"
    }

### Saída

Requisição para `POST /api/estacionamento/saida/ABC1D23`.

Resposta `200 OK`:

    {
      "placa": "ABC1D23",
      "vaga": "A1",
      "tipoTarifa": "HORA",
      "entrada": "2026-12-02T10:36:47",
      "saida": "2026-12-02T10:42:51",
      "valor": 10.00,
      "mensagem": "Estadia encerrada. Vaga A1 liberada."
    }

Seis minutos de permanência resultam em uma hora cheia cobrada — regra da hora iniciada.



## Regras de negócio

| Tarifa | Carro | Moto | Critério |
|---|---|---|---|
| `HORA` | R$ 10,00 | R$ 5,00 | Hora iniciada conta como hora cheia |
| `DIARIA` | R$ 45,00 | R$ 25,00 | Dia de calendário (entrou 23h, saiu 1h = 2 diárias) |
| `MENSALISTA` | R$ 300,00 | R$ 180,00 | Valor fixo, independente da permanência |

Placas aceitas nos formatos `ABC1234` (padrão antigo) e `ABC1D23` (Mercosul).

## Tratamento de erros

`ApiExceptionHandler` centraliza as exceções e devolve um corpo padronizado:

    { "status": 400, "erro": "O veículo ABC1D23 já está no pátio." }

| Exceção | Status | Origem |
|---|---|---|
| `RegraNegocioException` | 400 | Regra de negócio violada (placa inválida, vaga cheia, duplicidade) |
| `EntidadeNaoEncontradaException` | 404 | Saída solicitada para placa sem ticket aberto |
| `MethodArgumentNotValidException` | 400 | Falha de validação do DTO com `@Valid` |
| `HttpMessageNotReadableException` | 400 | JSON malformado ou valor de enum inexistente |

## Como estender

Criar a tarifa noturna exige uma classe e um valor de enum. A classe nova:

    package com.example.parkease.pattern.strategy;

    import java.math.BigDecimal;
    import java.time.LocalDateTime;

    import org.springframework.stereotype.Component;

    import com.example.parkease.domain.Ticket;
    import com.example.parkease.domain.TipoTarifa;

    @Component
    public class TarifaNoturnaStrategy implements TarifaStrategy {

        @Override
        public TipoTarifa tipo() {
            return TipoTarifa.NOTURNA;
        }

        @Override
        public BigDecimal calcular(Ticket ticket, LocalDateTime saida) {
            return new BigDecimal("15.00");
        }
    }

Nenhuma linha da `EstacionamentoFacade`, do controller ou das outras estratégias muda.
Esse é o princípio Aberto/Fechado na prática: aberto para extensão, fechado para modificação.

A mesma lógica vale para a corrente: uma nova validação é uma classe nova, plugada com
`definirProximo()`. E um novo interessado no fechamento do ticket é uma classe com
`@EventListener`.



## Collection do Postman

As 10 requisições estão versionadas em
[`docs/ParkEase.postman_collection.json`](docs/ParkEase.postman_collection.json),
com testes automáticos de status code e agrupadas por cenário.

![Collection ParkEase no Postman](docs/images/postman-collection.png)




## Cenários validados

| Cenário | Resultado esperado |
|---|---|
| Entrada de carro | 201, vaga A1 atribuída automaticamente |
| Placa já no pátio | 400 com mensagem da corrente |
| Placa em formato inválido | 400 sem consultar o banco |
| Entrada de moto | 201, vaga M1 (nunca uma vaga de carro) |
| Saída após 6 minutos | 200, valor R$ 10,00 |
| Saída de placa inexistente | 404 |
| Reentrada na vaga liberada | 201, mesma vaga disponível |

Ao fechar um ticket, dois listeners registram no log a notificação ao cliente e a receita —
mesmo evento, dois consumidores independentes.
