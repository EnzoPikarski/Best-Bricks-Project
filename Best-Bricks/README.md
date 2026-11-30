# Best Bricks — E-Commerce de Conjuntos LEGO (Java 21 + Spring Boot + JDBC + POO)

Projeto acadêmico da disciplina de **Programação Orientada a Objetos (ADS — FATEC)** que implementa a loja virtual **Best Bricks**, especializada em conjuntos LEGO, utilizando **Spring Boot 4.1.3**, **Thymeleaf**, **Spring Security**, **PostgreSQL** e persistência relacional via **JDBC manual (`JdbcTemplate` + DAOs + SQL explícito)**, sem uso de JPA, Hibernate ou ORM.

> **Aviso acadêmico:** A **Best Bricks** é um projeto acadêmico independente sem vínculo societário com o Grupo LEGO. Todos os pagamentos via PIX e Cartão de Crédito operam em **modo demonstrativo**, sem cobrança financeira real, e nenhum número completo de cartão ou CVV é armazenado no banco de dados.

---

## 1. Objetivo do Projeto

Entregar uma aplicação web funcional e visualmente completa de e-commerce, construída de forma didática e alinhada ao conteúdo ministrado em sala:

- Arquitetura em camadas **Controller → Service → DAO → PostgreSQL**.
- Persistência relacional com **JDBC (`JdbcTemplate` + `DataSource`)** e comandos SQL escritos manualmente (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) com parâmetros preparados (`?`).
- Aplicação real de conceitos de **Programação Orientada a Objetos do 2º bimestre** (interface, classe abstrata, herança, sobrescrita `@Override`, sobrecarga de métodos e polimorfismo com `ArrayList`).
- Preservação do banco PostgreSQL local existente (`lego`) e da interface completa da loja.

---

## 2. Tecnologias Utilizadas

- **Linguagem:** Java 21 (LTS)
- **Framework Web:** Spring Boot 4.1.3 (`spring-boot-starter-webmvc`)
- **Templates / Frontend:** Thymeleaf (`spring-boot-starter-thymeleaf`, `thymeleaf-extras-springsecurity6`), HTML5, CSS3 (`bestbricks.css`), JavaScript (`bestbricks.js`)
- **Persistência de Dados:** JDBC puro com `JdbcTemplate` e `DataSource` (`spring-boot-starter-data-jdbc` apenas para infraestrutura JDBC — **sem** repositórios automáticos, **sem** JPA e **sem** Hibernate)
- **Banco de Dados:** PostgreSQL (`org.postgresql:postgresql`)
- **Segurança e Validação:** Spring Security (`BCryptPasswordEncoder`, CSRF, controle por papéis `CUSTOMER` e `ADMIN`) e Jakarta Bean Validation
- **QR Code PIX Demonstrativo:** Google ZXing (`core` e `javase` 3.5.3)
- **Build e Testes:** Maven Wrapper (`mvnw` / `mvnw.cmd`), JUnit 5, Spring Boot Test, MockMvc e Spring Security Test

---

## 3. Como Configurar o PostgreSQL e o `application.yaml`

A aplicação conecta-se ao banco PostgreSQL local existente chamado **`lego`**, rodando na porta padrão `5432` em `127.0.0.1`, e sobe o servidor HTTP na porta **`8081`**.

### Conexão configurada em `src/main/resources/application.yaml`

| Parâmetro | Valor |
| --- | --- |
| Host PostgreSQL | `127.0.0.1` |
| Porta PostgreSQL | `5432` |
| Banco de dados | `lego` |
| Usuário | `postgres` |
| Senha | Configurada localmente no `application.yaml` (nunca expor em logs ou repositórios públicos) |
| Porta da aplicação | `8081` |

Exemplo de configuração segura sem expor credenciais:

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://127.0.0.1:5432/lego
    username: postgres
    password: <SUA_SENHA_LOCAL_POSTGRESQL>
    driver-class-name: org.postgresql.Driver
  sql:
    init:
      mode: always
      schema-locations: classpath:schema.sql
  thymeleaf:
    cache: false
    encoding: UTF-8

bestbricks:
  admin:
    name: ${ADMIN_NAME:Administrador Best Bricks}
    email: ${ADMIN_EMAIL:admin@bestbricks.local}
    password: ${ADMIN_PASSWORD:}
```

> **Boas práticas de credenciais:** antes de publicar no GitHub, evite versionar a senha real (utilize variáveis de ambiente ou um arquivo local ignorado pelo Git).

### Schema do Banco (`src/main/resources/schema.sql`)

O script `schema.sql` é executado de forma **incremental e não destrutiva** (`CREATE TABLE IF NOT EXISTS` e `CREATE INDEX IF NOT EXISTS`):

- Preserva a tabela original `cliente` do projeto-base.
- Cria as tabelas do domínio Best Bricks: `customers`, `addresses`, `categories`, `products`, `product_images`, `carts`, `cart_items`, `customer_orders`, `order_items`, `payments` e `contact_messages`.
- Na primeira inicialização, `CatalogSeedConfig` carrega automaticamente (e de forma idempotente) as **16 linhas LEGO** e **96 conjuntos verificados** com suas galerias de imagens a partir de `src/main/resources/data/catalog.json`.

---

## 4. Como Executar

### Pré-requisitos
- Java 21 instalado
- PostgreSQL ativo em `127.0.0.1:5432` com o banco `lego` criado

### Subir a aplicação

No PowerShell, dentro da pasta `Best-Bricks`:

```powershell
# Opcional: defina ADMIN_EMAIL e ADMIN_PASSWORD para criar o administrador inicial
$env:ADMIN_EMAIL = "admin@bestbricks.local"
$env:ADMIN_PASSWORD = "DefinaUmaSenhaSegura!"

.\mvnw.cmd spring-boot:run
```

Acesse a loja em: `http://localhost:8081`

### Executar os testes automatizados

```powershell
.\mvnw.cmd test
```

> Os testes de integração utilizam o PostgreSQL real com `@Transactional` (rollback automático ao final de cada teste), validando SQL e integridade sem alterar ou apagar dados reais do banco `lego`.

---

## 5. Organização dos Pacotes

```text
src/main/java/com/projeto/Best/Bricks/
├── BestBricksApplication.java
├── config/
│   ├── AdminBootstrapConfig.java         # Criação opcional do admin inicial via env
│   ├── CatalogSeedConfig.java            # Carga idempotente do catálogo (16 linhas / 96 sets)
│   └── SecurityConfig.java               # Spring Security, BCrypt, CSRF, papéis e merge de carrinho
├── controller/
│   ├── HomeController.java               # Página inicial e acesso negado
│   ├── CatalogController.java            # Catálogo, filtros, linhas e detalhes do produto
│   ├── AuthController.java               # Login e cadastro
│   ├── CartController.java               # Carrinho (visitante e autenticado)
│   ├── CheckoutController.java           # Checkout, confirmação, QR Code PIX e simulação
│   ├── AccountController.java            # Perfil, endereços e histórico de pedidos
│   ├── InstitutionalController.java      # Sobre, Contato, FAQ, Privacidade e Termos
│   ├── GlobalModelAttributes.java        # Atributos globais de navegação e contador do carrinho
│   └── admin/
│       ├── AdminDashboardController.java # Dashboard, clientes e mensagens de contato
│       ├── AdminCategoryController.java  # CRUD de linhas LEGO
│       ├── AdminProductController.java   # CRUD de produtos e estoque
│       └── AdminOrderController.java     # Listagem, detalhe e status de pedidos
├── dao/
│   ├── CustomerDAO.java                  # SQL manual da tabela customers
│   ├── AddressDAO.java                   # SQL manual da tabela addresses
│   ├── CategoryDAO.java                  # SQL manual da tabela categories
│   ├── ProductDAO.java                   # SQL manual de products + product_images + filtros
│   ├── CartDAO.java                      # SQL manual de carts + cart_items
│   ├── OrderDAO.java                     # SQL manual de customer_orders + order_items
│   ├── PaymentDAO.java                   # SQL manual da tabela payments
│   └── ContactMessageDAO.java            # SQL manual da tabela contact_messages
├── dto/                                  # Formulários com validações Bean Validation
├── exception/                            # Exceções de domínio e GlobalExceptionHandler
├── model/                                # POJOs puros do domínio (sem anotações ORM)
├── pagamento/                            # Hierarquia POO de processamento de pagamentos
│   ├── ValidavelPagamento.java           # Interface com método default (Aula 9)
│   ├── ProcessadorPagamento.java         # Classe abstrata base + sobrecarga (Aulas 8 e 9)
│   ├── ProcessadorPagamentoPix.java      # Subclasse PIX com @Override
│   ├── ProcessadorPagamentoCartao.java   # Subclasse Cartão com @Override
│   └── GerenciadorPagamentos.java        # Polimorfismo com ArrayList<ProcessadorPagamento>
└── service/                              # Regras de negócio transacionais
```

---

## 6. Padrão Arquitetural: Controller → Service → DAO → PostgreSQL

Seguindo o padrão apresentado na `aula10-v-garcia`:

1. **Controller** recebe a requisição HTTP, valida o formulário e chama o **Service** (nunca executa SQL diretamente).
2. **Service** aplica regras de negócio, transações (`@Transactional`), validações de estoque, cálculo de 10% de desconto com `BigDecimal` e chama o **DAO**.
3. **DAO** (`@Repository`) injeta o `DataSource`, inicializa `JdbcTemplate` no método `@PostConstruct private void initialize()` e executa comandos SQL escritos manualmente com parâmetros preparados (`?`).

### Exemplo de operação JDBC utilizada nos DAOs

```java
@Repository
public class CustomerDAO {
    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    public Customer inserir(Customer customer) {
        String sql = "INSERT INTO customers (full_name, email, cpf, phone, password_hash, role, active, created_at) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        Long id = jdbc.queryForObject(sql, Long.class, /* parâmetros preparados */);
        customer.setId(id);
        return customer;
    }
}
```

### Mapa de Comandos SQL Implementados por DAO

| DAO | `INSERT` | `SELECT` | `UPDATE` | `DELETE` |
| --- | --- | --- | --- | --- |
| `CustomerDAO` | `inserir` | `buscarPorId`, `buscarPorEmail`, `existePorEmail`, `existePorCpf`, `listarTodos` | `atualizar` | `excluir` |
| `AddressDAO` | `inserir` | `listarPorCliente`, `buscarPorIdECliente` | `atualizar`, `desmarcarPadraoDoCliente` | `excluir` |
| `CategoryDAO` | `inserir` | `buscarPorId`, `buscarPorSlug`, `listarAtivasOrdenadas`, `listarTodasOrdenadas`, `existePorSlug`, `existePorNome` | `atualizar` | `excluir` |
| `ProductDAO` | `inserir`, `salvarImagens` | `buscarPorId`, `buscarAtivoPorSlug`, `buscarPorSku`, `existePorSku`, `contarPorCategoria`, `listarTodosOrdenadosPorIdDesc`, `listarDestaques`, `listarLancamentos`, `listarOfertas`, `listarAtivosPorCategoria`, `buscarCatalogoComFiltros`, `carregarImagens` | `atualizar`, `atualizarEstoque` | `excluir` (e substituição de imagens) |
| `CartDAO` | `inserirCarrinho`, `inserirItem` | `buscarPorClienteId`, `buscarPorSessionToken`, `somarQuantidadeItensPorCliente`, `somarQuantidadeItensPorSessao`, `carregarItens` | `atualizarQuantidadeItem`, `atualizarDataCarrinho` | `removerItem`, `removerItensPorProduto`, `limparItens`, `excluirCarrinho` |
| `OrderDAO` | `inserirPedidoCompleto` (`customer_orders` + `order_items`) | `listarPorCliente`, `buscarPorNumeroECliente`, `buscarPorId`, `listarTodosMaisRecentes`, `carregarDetalhes` | `atualizarStatus`, `desvincularProdutoDosItens` | — (pedidos preservam histórico imutável) |
| `PaymentDAO` | `inserir` | `buscarPorPedidoId` | `atualizarStatusEPagamento` | — (pagamentos preservam histórico) |
| `ContactMessageDAO` | `inserir` | `listarTodasMaisRecentes`, `buscarPorId` | `atualizarResolvida` | — |

---

## 7. Programação Orientada a Objetos (2º Bimestre — Aulas 8 e 9)

Os conceitos de POO foram aplicados de forma real e executável no módulo de **Processamento de Pagamentos** (`com.projeto.Best.Bricks.pagamento`), utilizado diretamente no checkout pelo `OrderService`:

| Conceito de POO | Referência de Aula | Onde está implementado |
| --- | --- | --- |
| **Interface e método `default`** | Aula 9 (`Brincavel`) | `ValidavelPagamento` (`validar`, `getMetodoSuportado` e `default boolean suporta(PaymentMethod)`) |
| **Abstração (classe abstrata)** | Aulas 8 e 9 | `ProcessadorPagamento` (define contrato abstrato `processarPagamento(...)` e estado/comportamento comum) |
| **Herança (`extends` e `super`)** | Aulas 8 e 9 (`Animal`/`Cachorro`) | `ProcessadorPagamentoPix extends ProcessadorPagamento` e `ProcessadorPagamentoCartao extends ProcessadorPagamento` |
| **Sobrescrita (`@Override`)** | Aulas 8 e 9 | `validar`, `processarPagamento` e `gerarResumoOperacao` sobrescritos em PIX e Cartão |
| **Sobrecarga (Overload)** | Aula 8 (`Foo`) | `ProcessadorPagamento.calcularValorParcela(BigDecimal)` e `calcularValorParcela(BigDecimal, int)` |
| **Polimorfismo com `ArrayList`** | Aula 9 (`PetShop` com `ArrayList<Animal>`) | `GerenciadorPagamentos` mantém `ArrayList<ProcessadorPagamento>` e invoca `validar` e `processarPagamento` via referência da classe-base |

O fluxo de checkout (`OrderService.placeOrder`) valida e processa o pagamento polimorficamente por meio de `gerenciadorPagamentos.validarCheckout(form)` e `gerenciadorPagamentos.executarProcessamento(order, form)`.
