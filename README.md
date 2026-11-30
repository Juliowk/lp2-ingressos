# Sistema de Gerenciamento de Venda de Ingressos para Eventos

## Integrantes

| Nome | Matrícula |
| ----- | ----- |
| Bernardo Aquino Tavares | 20250041519 |
| Júlio Elias de Sousa Rocha | 20250049105 |
| Luana Medeiros de Carvalho | 20250030328 |

**Repositório:** https://github.com/Juliowk/lp2-ingressos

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

![Diagrama de classes](docs/diagrama.png)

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

### Pelo Terminal (Windows — PowerShell)

No Windows, o separador do classpath é `;` (e não `:`). Na raiz do projeto, execute:

```
# 1. Compilar todos os arquivos Java incluindo o Gson no classpath
javac -encoding UTF-8 -cp lib/gson-2.11.0.jar -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName

# 2. Executar a aplicação principal
java -cp "bin;lib/gson-2.11.0.jar" ingressos.Main

```

### Executar os Testes

```
# Testes da camada de domínio (model)
java -cp bin:lib/gson-2.11.0.jar ingressos.testes.TesteModelo

# Testes dos repositórios (gravação e leitura em JSON)
java -cp bin:lib/gson-2.11.0.jar ingressos.testes.TesteRepositorios

# Testes dos serviços (regras de negócio de ponta a ponta)
java -cp bin:lib/gson-2.11.0.jar ingressos.testes.TesteServicos

# Teste de concorrência (30 compras simultâneas para 10 vagas)
java -cp bin:lib/gson-2.11.0.jar ingressos.testes.TesteConcorrencia

```

No Windows, troque `bin:lib/gson-2.11.0.jar` por `"bin;lib/gson-2.11.0.jar"`.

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

## Requisitos do Enunciado

| Requisito | Como o projeto atende |
|---|---|
| 1. Mínimo de 10 classes | 15 classes de modelo (sem contar enums, serviços e repositórios): `Usuario`, `Cliente`, `Organizador`, `Evento`, `EventoPresencial`, `EventoOnline`, `Lote`, `Ingresso`, `IngressoInteira`, `IngressoMeia`, `IngressoCortesia`, `Pagamento`, `MeioPagamento`, `Pix`, `CartaoCredito` |
| 1.a Encapsulamento | Todo atributo é `private`; estados sensíveis (`Lote.vendidos`, `Ingresso.status`) só mudam por métodos com regra |
| 1.b Polimorfismo (mín. 2) | 3: `Ingresso.calcularValor/transferirPara`, `Evento.percentualReembolso` e `MeioPagamento.calcularTotal/autorizar` |
| 1.c Regras de negócio (mín. 10) | 20 regras (RN01 a RN20), listadas abaixo |
| 1.d Regras não implementadas | Seção "Regras de negócio identificadas e não implementadas" |
| 1.e Interação entre classes | Reservar (Cliente, Evento, Lote, Ingresso), pagar (Ingresso, MeioPagamento, Pagamento), recomendar (Cliente, Evento, Ingresso), cancelar evento (Evento, Ingresso, Pagamento), transferir (Ingresso, Cliente) |
| 1.f Exceções personalizadas | 11 exceções em `exception/`, com validação de dados por `DadoInvalidoException` nos construtores e no `Teclado` |
| 1.g Diagrama UML | `docs/diagrama.puml` e `docs/diagrama.png` |
| 1.h Arquivos | JSON em `dados/`, gravado a cada alteração e carregado no construtor de cada repositório ao iniciar |
| 1.i Estado dinâmico | `Ingresso`, com estados RESERVADO, PAGO, UTILIZADO, CANCELADO e EXPIRADO e transições validadas (`TransicaoInvalidaException`) |
| 1.j Autenticação e autorização | Login com senha; perfis Cliente e Organizador com menus e permissões diferentes; cada um só mexe nos próprios eventos/ingressos (RN13) |
| 1.k Situações de risco | Seção "Situações de risco" (R1 a R5) |
| 1.l Funcionalidades (mín. 15, 7 além do CRUD) | 20 funcionalidades, 11 além do CRUD (tabela abaixo) |
| 2.b Interação pelo terminal | Pacote `ui` (`MenuPrincipal`, `MenuCliente`, `MenuOrganizador`) |
| Git colaborativo | Cada integrante commitou os próprios arquivos; o histórico do GitHub mostra a participação de todos |

## Regras de Negócio Implementadas

| ID | Regra | Onde está no código |
|---|---|---|
| RN01 | Reserva não paga em **10 minutos** expira e devolve a vaga ao lote | `Ingresso.estaVencida/expirar`, `IngressoService.expirarReservasVencidas` |
| RN02 | O ingresso só muda de estado pelas transições permitidas: RESERVADO → PAGO → UTILIZADO, RESERVADO → EXPIRADO e RESERVADO/PAGO → CANCELADO | `Ingresso.pagar/expirar/utilizar/cancelar` |
| RN03 | Cada cliente pode ter no máximo **4 ingressos ativos** por evento | `IngressoService.validarLimite` |
| RN04 | **Virada de lote:** a venda usa sempre o primeiro lote com vaga; quando ele esgota, passa sozinha para o próximo | `Evento.getLoteAtual` |
| RN05 | Um lote novo não pode ser **mais barato** que o anterior | `Evento.adicionarLote` |
| RN06 | A soma dos lotes não pode passar de `capacidade − cota de cortesias` | `Evento.adicionarLote`, `Evento.cotaCortesias` |
| RN07 | Meia custa 50% e **exige comprovante**; cortesia custa R$ 0 | `IngressoMeia`, `IngressoCortesia` |
| RN08 | As cortesias são no máximo **10% da capacidade**, e só o organizador do evento emite | `IngressoService.emitirCortesia` |
| RN09 | O percentual de reembolso depende do **tipo de evento** (ver Polimorfismos); a vaga volta ao lote | `EventoPresencial/Online.percentualReembolso`, `Ingresso.cancelar`, `IngressoService.cancelar` |
| RN10 | O check-in só vale para ingresso **PAGO** e **no dia do evento**; ingresso usado não entra de novo | `Ingresso.utilizar` |
| RN11 | Só **inteira** pode ser transferida, só se estiver PAGA, **1 vez**, e o destinatário precisa respeitar a RN03 | `IngressoInteira.transferirPara`, `IngressoService.transferir` |
| RN12 | Evento cancelado ou que já aconteceu não vende; **cancelar um evento reembolsa 100%** de todos os ingressos | `Evento.estaAbertoParaVenda/cancelar`, `EventoService.cancelarEvento` |
| RN13 | O organizador só mexe nos **próprios** eventos; o cliente só mexe nos **próprios** ingressos | `Evento.verificarDono`, `Ingresso.verificarTitular` |
| RN14 | Evento que já tem ingressos **não pode ser removido**, só cancelado | `EventoService.removerEvento` |
| RN15 | **Classificação indicativa:** só reserva, recebe por transferência ou ganha cortesia quem tem a idade mínima do evento | `Evento.verificarIdade`, `IngressoService` |
| RN16 | Meia-entrada de **idoso** só para quem está na faixa etária IDOSO (60 anos ou mais) | `IngressoService.reservarMeia` |
| RN17 | **Pix** tem 5% de desconto. **Cartão** parcela em até 6x: sem juros até 3x e com 2% por parcela de 4x a 6x | `Pix`, `CartaoCredito.calcularTotal` |
| RN18 | Pagamento recusado (parcela menor que **R$ 10** ou cartão recusado pela operadora) **não muda o estado**: o ingresso continua RESERVADO e o cliente pode tentar de novo dentro do prazo | `CartaoCredito.autorizar`, `Ingresso.pagar` |
| RN19 | **Compras simultâneas:** nunca se vende mais do que o lote tem nem se criam dois ingressos com o mesmo id, mesmo com vários clientes comprando ao mesmo tempo | `IngressoService` (`synchronized`), `Lote.ocuparVaga` |
| RN20 | O organizador também é cliente e pode comprar, mas **não do próprio evento** (para isso existe a cortesia) | `Organizador extends Cliente`, `IngressoService.reservar…` |

## Funcionalidades

Na coluna Tela, "Org" é o menu do organizador e "Cli" é o menu do cliente, seguidos do número da opção.

| ID | Funcionalidade | Perfil | Tela | Método do service | Tipo |
|---|---|---|---|---|---|
| F01 | Cadastrar cliente | qualquer um | Principal 2 | `AuthService.cadastrarCliente` | CRUD |
| F02 | Fazer login | qualquer um | Principal 1 | `AuthService.login` | base |
| F03 | Criar evento (presencial ou online) | Organizador | Org 1, 2 | `EventoService.criarEvento…` | CRUD |
| F04 | Listar eventos disponíveis | Cliente | Cli 1 | `EventoService.listarDisponiveis` | CRUD |
| F05 | Listar meus eventos | Organizador | Org 3 | `EventoService.listarDoOrganizador` | CRUD |
| F06 | Editar evento | Organizador | Org 5 | `EventoService.editarEvento` | CRUD |
| F07 | Remover evento | Organizador | Org 6 | `EventoService.removerEvento` | CRUD |
| F08 | Listar meus ingressos | Cliente | Cli 5 | `IngressoService.listarDoCliente` | CRUD |
| F09 | Adicionar lote | Organizador | Org 4 | `EventoService.adicionarLote` | **além** (RN05, RN06) |
| F10 | Reservar ingresso (inteira ou meia) | Cliente | Cli 2, 3 | `IngressoService.reservar…` | **além** (RN03, RN04, RN07, RN12) |
| F11 | Pagar reserva com Pix ou cartão | Cliente | Cli 4 | `IngressoService.pagar` | **além** (RN01, RN02, RN17, RN18) |
| F12 | Cancelar ingresso com reembolso | Cliente | Cli 6 | `IngressoService.cancelar` | **além** (RN09) |
| F13 | Transferir ingresso | Cliente | Cli 7 | `IngressoService.transferir` | **além** (RN11) |
| F14 | Emitir cortesia | Organizador | Org 8 | `IngressoService.emitirCortesia` | **além** (RN08) |
| F15 | Fazer check-in | Organizador | Org 9 | `IngressoService.fazerCheckIn` | **além** (RN10) |
| F16 | Cancelar evento com reembolso em massa | Organizador | Org 7 | `EventoService.cancelarEvento` | **além** (RN12) |
| F17 | Relatório de vendas do evento | Organizador | Org 10 | `RelatorioService.relatorioDeVendas` | **além** |
| F18 | Expirar reservas vencidas (automático) | sistema | todo menu | `IngressoService.expirarReservasVencidas` | **além** (RN01) |
| F19 | Ver eventos recomendados para a minha faixa etária | Cliente | Cli 8 | `EventoService.recomendarEventos` | **além** (RN15) |
| F20 | Comprar ingressos como organizador (abre a área do cliente) | Organizador | Org 11 | os mesmos de F10 e F11 | base (RN20) |

## Regras de Negócio Identificadas e Não Implementadas

1. **Cota legal de meia-entrada:** a lei (Lei 12.933/2013) garante a meia em 40% dos ingressos de cada evento. O sistema não limita a quantidade de meias.
2. **Taxa de conveniência:** cobrar uma taxa percentual sobre cada ingresso vendido.
3. **Lista de espera:** quando o evento esgota, registrar os interessados e avisá-los quando uma vaga voltar por cancelamento ou expiração.
4. **Bloqueio anti-cambista:** bloquear por 24h o cliente que deixar 3 reservas expirarem.
5. **Evento adiado:** se a data do evento mudar, o cliente pode pedir reembolso integral mesmo fora do prazo.
6. **Limite por CPF:** aplicar o limite de 4 ingressos por CPF, e não por conta, para impedir várias contas da mesma pessoa.
7. **Prazo para cortesia:** cortesias só podem ser emitidas até 24h antes do evento.
8. **Ingresso por dia (sugestão do professor):** um festival vende o ingresso da quinta e o da sexta separadamente. O desenho pensado: uma classe `Sessao`, com data e lotes próprios, dentro do `Evento` (`Evento 1 ◆── 1..* Sessao 1 ◆── 0..* Lote`). O ingresso guardaria o número da sessão, e o check-in e o reembolso usariam a data da sessão. Ficou de fora porque mexeria em lote, reserva, check-in, reembolso e relatório a poucos dias do congelamento do código.
9. **Patrocinadores:** cada patrocinador tem uma cota garantida de ingressos sem pagamento, reservada da capacidade do evento, e poderia entrar no sistema como um terceiro perfil para distribuir a própria cota.
10. **Pedido com vários ingressos:** comprar vários ingressos de uma vez, com um só pagamento (carrinho).

## Situações de Risco (situação → problema → impacto → mitigação)

### R1 · Disputa pelas últimas vagas do lote (mitigada no código)

- **Situação:** o "Show da Turma" abre as vendas e 30 clientes tentam reservar ao mesmo tempo as 10 vagas que restam no lote 2.
- **Problema:** `IngressoService.reservarInteira()` confere a vaga com `Lote.temVaga()`, pega o id com `IngressoRepository.proximoId()` (o maior id + 1) e só depois grava. Sem trava, duas compras passam juntas pela conferência e recebem o mesmo id, e a `ArrayList` do repositório é alterada por duas threads ao mesmo tempo.
- **Impacto:** dois clientes recebem o "mesmo" ingresso, o segundo `salvar` apaga o primeiro e alguém que pagou fica sem ingresso. O lote pode vender mais do que tem, e o evento, passar da capacidade.
- **Mitigação (implementada):** os métodos do `IngressoService` que mexem em vaga ou em estado são `synchronized`, então só uma compra por vez vai da conferência até a gravação, e a que chega depois recebe `IngressoEsgotadoException`. O `TesteConcorrencia` dispara 30 compras simultâneas para 10 vagas e confirma 10 vendas com 10 ids diferentes. **Risco que continua:** dois programas abertos ao mesmo tempo sobre a mesma pasta `dados/` não se enxergam, porque o `synchronized` só vale dentro de um programa. A mitigação seria uma trava no arquivo (`FileChannel.lock()`) ou um banco de dados com transação.
- **Classes:** `Lote`, `IngressoService`, `IngressoRepository`.

### R2 · O mesmo ingresso apresentado em dois portões

- **Situação:** o cliente manda um print do ingresso para um amigo, e os dois chegam ao mesmo tempo em portões diferentes, onde dois organizadores fazem o check-in do mesmo código.
- **Problema:** `IngressoService.fazerCheckIn()` lê o ingresso como PAGO nos dois portões antes de qualquer um gravar UTILIZADO. `Ingresso.utilizar()` só barra a segunda entrada se a primeira já tiver sido salva.
- **Impacto:** duas pessoas entram com um único ingresso, a capacidade é ultrapassada e o organizador perde receita.
- **Mitigação:** dentro de um programa, o `fazerCheckIn()` é `synchronized`, então o segundo portão já encontra o ingresso UTILIZADO e recebe `TransicaoInvalidaException`. Com portões em computadores diferentes, gravar o check-in de forma condicional (só atualiza se o status ainda for PAGO) e usar um código de ingresso dinâmico (QR que muda a cada minuto).
- **Classes:** `Ingresso`, `IngressoService`.

### R3 · A reserva expira durante o pagamento

- **Situação:** o cliente reserva às 20:00, abre o aplicativo do banco às 20:09 e confirma o Pix às 20:11.
- **Problema:** `Ingresso.pagar()` vê que `estaVencida()` é verdadeiro (prazo de `MINUTOS_PARA_PAGAR` = 10) e lança `ReservaExpiradaException`, mas o dinheiro já saiu da conta. Além disso, `expirarReservasVencidas()` já devolveu a vaga ao lote, e ela pode ter sido vendida para outra pessoa.
- **Impacto:** o cliente paga e fica sem ingresso, o estorno é manual e há risco de reclamação no Procon.
- **Mitigação:** criar o estado AGUARDANDO_PAGAMENTO, que congela o prazo quando o pagamento começa, ou registrar automaticamente um `Pagamento` com reembolso integral quando o pagamento chegar atrasado.
- **Classes:** `Ingresso`, `Pagamento`, `IngressoService`.

### R4 · Arquivo de dados corrompido durante a gravação

- **Situação:** falta energia enquanto o sistema salva uma venda.
- **Problema:** `ArquivoJson.salvar()` reescreve o arquivo `dados/ingressos_inteira.json` inteiro com `Files.writeString()`. Se for interrompido no meio, o JSON fica incompleto, e na próxima inicialização `ArquivoJson.carregar()` lança `PersistenciaException`.
- **Impacto:** o sistema não abre, todas as vendas somem e ninguém consegue provar que comprou.
- **Mitigação:** gravar primeiro num arquivo temporário e depois renomear (escrita atômica), mantendo uma cópia `.bak` da última versão boa para carregar quando a principal falhar.
- **Classes:** `ArquivoJson`, `IngressoRepository`.

### R5 · O cancelamento de um evento é interrompido no meio

- **Situação:** o organizador cancela um show com 300 ingressos pagos, e o sistema cai depois de reembolsar 120.
- **Problema:** `EventoService.cancelarEvento()` marca o evento como cancelado e depois percorre os ingressos chamando `Ingresso.cancelar(1.0)` um por um. Não existe registro de quais ficaram faltando.
- **Impacto:** 180 clientes ficam com ingresso PAGO de um evento cancelado e sem reembolso, e o relatório mostra uma receita que não existe.
- **Mitigação:** na inicialização, procurar ingressos PAGO de eventos cancelados e terminar os reembolsos (reprocessamento), ou fazer o cancelamento como uma operação única que só grava no final.
- **Classes:** `Evento`, `Ingresso`, `Pagamento`, `EventoService`.
