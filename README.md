# Sistema de Gerenciamento de Venda de Ingressos para Eventos

Projeto desenvolvido para a disciplina **Linguagem de Programação II (LP2)** — Bacharelado em Tecnologia da Informação (BTI / IMD — UFRN).

O sistema gerencia a criação de eventos presenciais e online, controle de lotes, reservas com expiração automática, pagamentos polimórficos (Pix e Cartão de Crédito), emissão de cortesias, check-in, relatórios financeiros e recomendação de eventos por faixa etária, persistindo os dados em arquivos JSON.

## Equipe e Divisão de Responsabilidades

| Integrante | Papel / Camadas | Responsabilidades Principais | 
| ----- | ----- | ----- | 
| **Bernardo** | `model` e `exception` | Modelagem do domínio (usuários, eventos, lotes, ingressos, pagamentos), regras de negócio internas, hierarquia de exceções, diagrama UML (`docs/diagrama.puml`) e documentação (`README.md`). | 
| **Júlio** | `service` e `Testes` | Camada de serviços (`AuthService`, `EventoService`, `IngressoService`, `RelatorioService`), controle de concorrência (`synchronized`), recomendação por faixa etária e testes de integração/concorrência. | 
| **Luana** | `repository`, `ui` e `Main` | Persistência em JSON com Gson (`ArquivoJson` e repositórios), adaptadores para `java.time`, utilitários de console (`Teclado` e `Impressora`) e menus interativos (`MenuPrincipal`, `MenuCliente`, `MenuOrganizador`). | 

## Arquitetura do Projeto

O sistema está organizado em pacotes com responsabilidades bem definidas:

```
lp2-ingressos/
├── dados/                  # Arquivos JSON gerados em tempo de execução
├── docs/
│   ├── diagrama.puml       # Código-fonte PlantUML do diagrama de classes
│   └── diagrama.png        # Diagrama de classes renderizado
├── lib/
│   └── gson-2.11.0.jar     # Biblioteca Google Gson para serialização JSON
└── src/
    └── ingressos/
        ├── Main.java       # Ponto de entrada da aplicação
        ├── exception/      # Hierarquia de exceções de negócio e persistência
        ├── model/          # Entidades, enums e regras de domínio (v3)
        ├── repository/     # Leitura e gravação em JSON
        ├── service/        # Orquestração de regras e controle transacional
        ├── testes/         # Testes automatizados de modelo, serviços e concorrência
        └── ui/             # Interface de linha de comando (CLI)

```

## Diagrama de Classes

O diagrama completo das classes, heranças, composições e dependências entre pacotes está disponível em [`docs/diagrama.puml`](docs/diagrama.puml) e renderizado abaixo:

## Como Compilar e Executar

### Pré-requisitos

* **Java JDK 21** ou superior (testado no JDK 25).

* Biblioteca `lib/gson-2.11.0.jar` presente no diretório `lib/`.

### Pelo VS Code / GitHub Codespaces

1. Abra a pasta raiz do projeto (`lp2-ingressos`).

2. Aguarde a extensão **Extension Pack for Java** carregar o projeto e o classpath automaticamente.

3. Abra o arquivo `src/ingressos/Main.java` e clique em **Run** acima do método `main`.

### Pelo Terminal (Linux / macOS / Git Bash)

Na raiz do projeto, execute:

```
# 1. Compilar todos os arquivos Java incluindo o Gson no classpath
mkdir -p bin
javac -cp lib/gson-2.11.0.jar -d bin $(find src -name "*.java")

# 2. Executar a aplicação principal
java -cp bin:lib/gson-2.11.0.jar ingressos.Main

```

### Executar os Testes

```
# Testes da camada de domínio (model)
java -cp bin:lib/gson-2.11.0.jar ingressos.testes.TesteModelo

```

## Credenciais Padrão

Na primeira execução, se o arquivo `dados/organizadores.json` ainda não existir, o sistema cria automaticamente dois organizadores padrão:

| Perfil | Login | Senha | Observação | 
| ----- | ----- | ----- | ----- | 
| **Organizador 1** | `admin` | `admin` | Pode gerenciar eventos e também comprar ingressos de outros organizadores. | 
| **Organizador 2** | `org2` | `org2` | Segundo organizador pré-cadastrado para testes de posse e compra entre organizadores. | 

Novos clientes podem ser cadastrados diretamente pela opção **2 — Cadastrar novo cliente** no menu inicial.

## Destaques de Orientação a Objetos

### 1. Polimorfismos Implementados

1. **Tipos de Ingresso (`Ingresso`** $\rightarrow$ **`IngressoInteira`, `IngressoMeia`, `IngressoCortesia`):**

   * `calcularValor()`: cobra 100% do lote na inteira, 50% na meia-entrada e `R$ 0,00` na cortesia.

   * `transferirPara()`: permite até 1 transferência quando `PAGO` apenas na inteira; bloqueia na meia-entrada e na cortesia.

2. **Modalidades de Evento (`Evento`** $\rightarrow$ **`EventoPresencial`, `EventoOnline`):**

   * `percentualReembolso()`: devolve 100% ($\ge 7$ dias), 50% ($\ge 48$h) ou 0% ($< 48$h) em eventos presenciais; devolve 100% ($\ge 24$h) ou 0% ($< 24$h) em eventos online.

3. **Meios de Pagamento (`MeioPagamento`** $\rightarrow$ **`Pix`, `CartaoCredito`):**

   * `calcularTotal()` e `autorizar()`: o `Pix` concede 5% de desconto com aprovação imediata; o `CartaoCredito` parcela em até 6x (sem juros até 3x; 2% por parcela de 4x a 6x) e recusa parcelas abaixo de `R$ 10,00` ou cartões terminados em `0000`.

### 2. Herança em Cadeia e Encapsulamento

* **`Organizador extends Cliente extends Usuario`:** Permite que um organizador utilize o mesmo cadastro para acessar tanto o painel administrativo quanto a área de compra de ingressos (com bloqueio para compra no próprio evento).

* **Encapsulamento e Máquina de Estados:** Atributos sensíveis como `Lote.vendidos` e `Ingresso.status` não possuem setters públicos, sendo alterados exclusivamente por métodos que validam as regras de transição (`ocuparVaga()`, `pagar()`, `utilizar()`, `cancelar()`, `expirar()`).

### 3. Regras de Negócio e Concorrência

* **Expiração de Reservas:** Reservas não pagas em até **10 minutos** expiram automaticamente e devolvem a vaga ao lote.

* **Controle de Lotes e Cortesias:** Preços crescentes entre lotes, virada automática quando um lote esgota e reserva de **10% da capacidade** para ingressos cortesia.

* **Classificação Indicativa e Faixa Etária:** Bloqueio automático de compra/transferência para menores da idade mínima do evento, validação de idade $\ge 60$ anos para meia de idoso e recomendação de eventos ordenados pela popularidade na faixa etária do cliente.

* **Segurança em Concorrência:** Operações críticas no `IngressoService` utilizam `synchronized` para evitar venda duplicada da última vaga ou colisão de IDs entre threads simultâneas.
