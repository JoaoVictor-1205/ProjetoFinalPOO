# Gerenciador de Ordem de Servicos

Sistema Java orientado a objetos, executado pelo terminal, para cadastrar clientes, tecnicos e ordens de servico. Os dados sao salvos automaticamente em arquivos TXT dentro da pasta `data/`.

## Tecnologias usadas

- Java puro
- Programacao orientada a objetos
- Persistencia em arquivos TXT
- Terminal com `Scanner`
- PlantUML para o diagrama de classes

## Como executar

Requisito: JDK instalado. O projeto usa recursos compativeis com Java 8 ou superior.

No PowerShell, dentro da pasta do projeto:

```powershell
$arquivos = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $arquivos
java -cp out Main
```

Em Linux/macOS:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
```

## Funcionalidades

- Cadastrar clientes
- Listar clientes
- Cadastrar tecnicos
- Listar tecnicos
- Abrir ordem de servico
- Listar ordens de servico
- Buscar ordem de servico por ID
- Alterar status da ordem de servico
- Salvar dados automaticamente em arquivos
- Carregar dados automaticamente ao iniciar

## Estrutura de pastas

```text
src/
├── Main.java
├── model/
│   ├── Cliente.java
│   ├── Tecnico.java
│   ├── OrdemServico.java
│   └── StatusOrdemServico.java
├── service/
│   ├── ClienteService.java
│   ├── TecnicoService.java
│   └── OrdemServicoService.java
├── repository/
│   ├── ClienteRepository.java
│   ├── TecnicoRepository.java
│   └── OrdemServicoRepository.java
├── util/
│   └── FileUtil.java
└── view/
    └── Menu.java
```

## Persistencia em arquivo

O sistema nao usa banco de dados. Cada repository carrega e salva os dados em arquivos de texto:

- `data/clientes.txt`
- `data/tecnicos.txt`
- `data/ordens.txt`

Os registros usam campos separados por ponto e virgula. O utilitario `FileUtil` escapa caracteres especiais, entao textos com `;`, quebra de linha ou barra invertida nao quebram a leitura.

## Menu principal

```text
1 - Cadastrar cliente
2 - Listar clientes
3 - Cadastrar tecnico
4 - Listar tecnicos
5 - Abrir ordem de servico
6 - Listar ordens de servico
7 - Buscar ordem de servico por ID
8 - Alterar status da ordem de servico
0 - Sair
```

## Exemplo de uso no terminal

```text
Escolha uma opcao: 1
Nome: Maria Souza
Telefone: 11999990000
Email: maria@email.com
Cliente cadastrado com ID 1.

Escolha uma opcao: 3
Nome: Joao Tecnico
Especialidade: Redes
Tecnico cadastrado com ID 1.

Escolha uma opcao: 5
ID do cliente: 1
ID do tecnico: 1
Descricao do problema: Computador nao liga
Ordem de servico aberta com ID 1.

Escolha uma opcao: 8
Digite o ID da ordem: 1
Status atual: Aberta
1 - Aberta
2 - Em andamento
3 - Concluida
4 - Cancelada
Escolha o novo status: 2
Status alterado para Em andamento.
```

## Diagrama de classes UML

O arquivo PlantUML completo esta em [`diagrama-classes.puml`](diagrama-classes.puml).

```plantuml
@startuml
title Gerenciador de Ordem de Servicos - Diagrama de Classes

class Main {
  +main(args: String[]): void
}

class Cliente {
  -id: int
  -nome: String
  -telefone: String
  -email: String
  +Cliente(id: int, nome: String, telefone: String, email: String)
  +getId(): int
  +getNome(): String
  +getTelefone(): String
  +getEmail(): String
  +toString(): String
}

class Tecnico {
  -id: int
  -nome: String
  -especialidade: String
  +Tecnico(id: int, nome: String, especialidade: String)
  +getId(): int
  +getNome(): String
  +getEspecialidade(): String
  +toString(): String
}

class OrdemServico {
  -id: int
  -cliente: Cliente
  -tecnico: Tecnico
  -descricao: String
  -status: StatusOrdemServico
  -dataAbertura: LocalDateTime
  +OrdemServico(id: int, cliente: Cliente, tecnico: Tecnico, descricao: String, status: StatusOrdemServico, dataAbertura: LocalDateTime)
  +getId(): int
  +getCliente(): Cliente
  +getTecnico(): Tecnico
  +getDescricao(): String
  +getStatus(): StatusOrdemServico
  +setStatus(status: StatusOrdemServico): void
  +getDataAberturaFormatada(): String
  +toString(): String
}

enum StatusOrdemServico {
  ABERTA
  EM_ANDAMENTO
  CONCLUIDA
  CANCELADA
  +getDescricao(): String
}

class ClienteService {
  -clienteRepository: ClienteRepository
  +cadastrarCliente(nome: String, telefone: String, email: String): Cliente
  +listarClientes(): List<Cliente>
  +buscarClientePorId(id: int): Optional<Cliente>
}

class TecnicoService {
  -tecnicoRepository: TecnicoRepository
  +cadastrarTecnico(nome: String, especialidade: String): Tecnico
  +listarTecnicos(): List<Tecnico>
  +buscarTecnicoPorId(id: int): Optional<Tecnico>
}

class OrdemServicoService {
  -ordemServicoRepository: OrdemServicoRepository
  -clienteService: ClienteService
  -tecnicoService: TecnicoService
  +abrirOrdemServico(clienteId: int, tecnicoId: int, descricao: String): OrdemServico
  +listarOrdensServico(): List<OrdemServico>
  +buscarOrdemServicoPorId(id: int): Optional<OrdemServico>
  +alterarStatus(id: int, novoStatus: StatusOrdemServico): OrdemServico
}

class ClienteRepository {
  -clientes: List<Cliente>
  +listarTodos(): List<Cliente>
  +buscarPorId(id: int): Optional<Cliente>
  +proximoId(): int
  +salvar(cliente: Cliente): void
}

class TecnicoRepository {
  -tecnicos: List<Tecnico>
  +listarTodos(): List<Tecnico>
  +buscarPorId(id: int): Optional<Tecnico>
  +proximoId(): int
  +salvar(tecnico: Tecnico): void
}

class OrdemServicoRepository {
  -clienteRepository: ClienteRepository
  -tecnicoRepository: TecnicoRepository
  -ordens: List<OrdemServico>
  +listarTodos(): List<OrdemServico>
  +buscarPorId(id: int): Optional<OrdemServico>
  +proximoId(): int
  +salvar(ordemServico: OrdemServico): void
}

class FileUtil {
  +lerLinhas(caminhoArquivo: String): List<String>
  +salvarLinhas(caminhoArquivo: String, linhas: List<String>): void
  +juntarCampos(campos: String...): String
  +separarCampos(linha: String): List<String>
}

class Menu {
  -clienteService: ClienteService
  -tecnicoService: TecnicoService
  -ordemServicoService: OrdemServicoService
  +exibir(): void
}

Main --> Menu
Menu --> ClienteService
Menu --> TecnicoService
Menu --> OrdemServicoService

ClienteService --> ClienteRepository
TecnicoService --> TecnicoRepository
OrdemServicoService --> OrdemServicoRepository
OrdemServicoService --> ClienteService
OrdemServicoService --> TecnicoService

ClienteRepository --> FileUtil
TecnicoRepository --> FileUtil
OrdemServicoRepository --> FileUtil
OrdemServicoRepository --> ClienteRepository
OrdemServicoRepository --> TecnicoRepository

OrdemServico "1" --> "1" Cliente
OrdemServico "1" --> "1" Tecnico
OrdemServico "1" --> "1" StatusOrdemServico
@enduml
```
