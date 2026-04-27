# Padrão de Projeto Observer — Sistema de Notificação de Ações da Bolsa

## O que é o Observer?

O **Observer** é um padrão comportamental que define uma dependência **um-para-muitos** entre objetos: quando um objeto (o *Subject*) muda de estado, todos os seus dependentes (*Observers*) são notificados e atualizados automaticamente.

É o padrão ideal para sistemas de **eventos**, **notificações em tempo real** e qualquer cenário onde múltiplos componentes precisam reagir a uma mesma mudança de estado — sem que o objeto central precise conhecer quem são esses componentes.

---

## O problema

Imagine um sistema de bolsa de valores onde, ao atualizar o preço de uma ação, você precisa notificar múltiplos canais: Console, E-mail e SMS. Sem um padrão, o código fica assim:

```java
class StockData {
    public void updateStock(String stockName, double stockPrice) {
        System.out.println("Console Notification - Stock: " + stockName + ", Price: " + stockPrice);
        System.out.println("Email Notification - Stock: " + stockName + ", Price: " + stockPrice);
        System.out.println("SMS Notification - Stock: " + stockName + ", Price: " + stockPrice);
    }
}
```

**Problema:** cada novo canal de notificação exige editar a classe `StockData`. O acoplamento cresce junto com o sistema — frágil e difícil de testar.

---

## Estrutura do projeto

```text
src/
├── no_pattern/
│   └── Main.java               # Sem padrão (notificações hardcoded)
├── common_observer/
│   └── CommonObserver.java     # Observer clássico (interface + classes concretas)
└── modern_pattern/
    └── ModernObserver.java     # Observer moderno (BiConsumer + lambda + method reference)
```

---

## As três abordagens

### Sem padrão — `no_pattern/Main.java`

Toda a lógica de notificação fica dentro de `StockData.updateStock()`. Para adicionar um novo canal (ex: push notification), é preciso abrir essa classe e editar o método. Viola o **Open/Closed Principle**.

```java
class StockData {
    public void updateStock(String stockName, double stockPrice) {
        System.out.println("Console Notification - ...");
        System.out.println("Email Notification - ...");
        System.out.println("SMS Notification - ...");
        // cada novo canal: mais uma linha aqui
    }
}
```

---

### Observer Clássico — `common_observer/CommonObserver.java`

Uma interface `Observer` define o contrato. As classes concretas (`ConsoleObserver`, `EmailObserver`, `SMSObserver`) implementam esse contrato. `StockData` mantém uma lista de observers e os notifica sem conhecer suas implementações.

**Interface do contrato:**
```java
interface Observer {
    void update(String stockName, double stockPrice);
}
```

**Classes concretas:**
```java
class EmailObserver implements Observer {
    @Override
    public void update(String stockName, double stockPrice) {
        System.out.println("Email Notification - Stock: " + stockName + " Price: " + stockPrice);
    }
}
```

**Subject (StockData):**
```java
class StockData {
    private List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer observer)    { observers.add(observer); }
    public void removeObserver(Observer observer) { observers.remove(observer); }

    public void newStockData(String stockName, double stockPrice) {
        this.stockName = stockName;
        this.stockPrice = stockPrice;
        notifyObservers();
    }

    private void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(stockName, stockPrice);
        }
    }
}
```

**Registro e uso:**
```java
stockData.addObserver(new ConsoleObserver());
stockData.addObserver(new EmailObserver());
stockData.addObserver(new SMSObserver());
stockData.removeObserver(consoleObserver); // remoção dinâmica

stockData.newStockData("AAPL", 150.0);
```

Vantagem: observers podem ser adicionados e removidos em runtime. `StockData` não precisa ser alterada para suportar novos canais.

---

### Observer Moderno — `modern_pattern/ModernObserver.java`

Em vez de uma interface customizada, usa-se o tipo funcional `BiConsumer<String, Double>` da própria JDK. Os observers são registrados diretamente como **lambdas** ou **referências de método**, eliminando a necessidade de criar classes concretas.

**Subject com tipo funcional:**
```java
class StockData {
    private final List<BiConsumer<String, Double>> observers = new ArrayList<>();

    public void addObserver(BiConsumer<String, Double> observer) {
        observers.add(observer);
    }

    public void newStockData(String stockName, Double stockPrice) {
        observers.forEach(observer -> observer.accept(stockName, stockPrice));
    }
}
```

**Registro com lambda e method reference:**
```java
// Lambda inline para Console
stockData.addObserver((name, price) ->
    System.out.println("Console Notification - Stock: " + name + " Price: " + price));

// Lambda inline para Email
stockData.addObserver((name, price) ->
    System.out.println("Email Notification - Stock: " + name + " Price: " + price));

// Method reference para SMS
stockData.addObserver(NotificationMethods::smsNotification);
```

Zero classes extras de notificação — comportamento injetado diretamente no ponto de registro.

---

## Comparativo das abordagens

| Critério                    | Sem padrão        | Observer Clássico         | Observer Moderno              |
|-----------------------------|-------------------|---------------------------|-------------------------------|
| Acoplamento                 | Alto              | Baixo                     | Muito baixo                   |
| Extensibilidade             | Ruim              | Boa                       | Excelente                     |
| Boilerplate                 | Mínimo            | Médio (1 classe por canal)| Mínimo (lambdas)              |
| Remoção dinâmica de observer| Não               | Sim                       | Limitada (lambdas não têm identidade) |
| Legibilidade                | Direta            | Clara e explícita         | Enxuta                        |
| Testabilidade               | Difícil           | Fácil (mock por interface)| Fácil (funções puras)         |

> **Nota sobre remoção no Observer Moderno:** lambdas não têm identidade de referência estável, então `removeObserver` só funciona de forma confiável com referências de método (como `NotificationMethods::smsNotification`) ou guardando a referência da lambda em uma variável.

---

## Quando usar o Observer

- Mudança de estado em um objeto precisa disparar ações em múltiplos outros objetos.
- O número ou tipo de dependentes não é conhecido em tempo de compilação.
- Você quer desacoplar o produtor de eventos dos consumidores (ex: UI, logs, alertas).
- Sistemas de pub/sub, event bus, reactive streams.

## Quando evitar

- Quando a cadeia de notificações é muito longa e a ordem importa — pode gerar efeitos colaterais difíceis de rastrear.
- Quando a maioria dos observers raramente é acionada — considere pull model ao invés de push.
