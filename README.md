# Observer Pattern

![Linguagem](https://img.shields.io/static/v1?label=Linguagem&message=Java&color=8257E5&labelColor=000000)
![Padrão](https://img.shields.io/static/v1?label=Padrão&message=Observer&color=8257E5&labelColor=000000)
![Tipo](https://img.shields.io/static/v1?label=Tipo&message=Comportamental&color=8257E5&labelColor=000000)

Aprenda na prática como usar o padrão de projeto **Observer** implementando um sistema de gerenciamento de ações na bolsa de valores. O projeto mostra três abordagens progressivas: sem padrão, com Observer clássico (interface + classes concretas) e com Observer moderno (usando `BiConsumer` + lambda + method reference).

## Arquitetura

![Arquitetura do sistema de notificação de ações](arquitetura.png)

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

## Roteiro

- [x] Sistema de Notificação de Ações sem padrão de projeto
- [x] Com Observer Clássico (interface + classes concretas)
- [x] Com Observer Moderno (BiConsumer + lambda + method reference)
- [x] Conclusão

## As três abordagens

### Sem padrão — `Main.java`

Toda a lógica de notificação fica hardcoded dentro de `StockData`. Cada novo canal exige editar a classe — viola o Open/Closed Principle.

### Observer Clássico — `CommonObserver.java`

Uma interface `Observer` define o contrato. `ConsoleObserver`, `EmailObserver` e `SMSObserver` implementam esse contrato. `StockData` mantém uma lista de observers e os notifica sem conhecer suas implementações. Observers podem ser adicionados e removidos em runtime.

### Observer Moderno — `ModernObserver.java`

Usa `BiConsumer<String, Double>` da JDK no lugar de uma interface customizada. Observers são registrados como lambdas ou referências de método — zero classes extras de notificação.

## Documentação

Veja a documentação completa em [docs/observer-pattern.md](docs/observer-pattern.md).

## Como executar

Clonar o repositório:

```bash
git clone https://github.com/issufibadji/observer-pattern.git
```

Executar na IDE de sua preferência (ex: VS Code com extensão Java).
