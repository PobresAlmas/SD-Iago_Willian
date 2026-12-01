# Sistema de Gerenciamento Hospitalar (Web Services / API REST)

Projeto da disciplina de Sistemas Distribuídos (QXD0043), da Universidade Federal do Ceará — Campus de Quixadá. O trabalho implementa um sistema hospitalar com comunicação cliente-servidor por HTTP/REST e troca de dados em JSON.

## Integrantes

- Antônio Willian Silva Oliveira — Matrícula: 567294
- Iago de Oliveira Lô — Matrícula: 565321

## Arquitetura

### Diagrama de classes

```mermaid
classDiagram
direction TB

class ServidorSistemaHospitalarApplication {
    <<SpringBootApplication>>
    +main(String[] args)$ void
}

class PacienteController {
    <<RestController>>
    -PacienteComponent pacienteComponent
    +cadastrarPaciente(Paciente paciente) ResponseEntity~Paciente~
    +listarPacientes() List~Paciente~
    +buscarPorId(Long id) ResponseEntity~Paciente~
}

class ProntuarioController {
    <<RestController>>
    -ProntuarioComponent prontuarioComponent
    +criarProntuario(Prontuario prontuario) ResponseEntity~Prontuario~
    +listarProntuarios() List~Prontuario~
    +buscarProntuario(Long id) ResponseEntity~Prontuario~
    +registrarAtendimento(Long prontuarioId, Atendimento atendimento) ResponseEntity~Atendimento~
    +listarAtendimentos() List~Atendimento~
}

class PacienteComponent {
    <<Component>>
    -List~Paciente~ pacientes
    +adicionarPaciente(Paciente paciente) Paciente
    +obterTodos() List~Paciente~
    +buscarPorId(Long id) Paciente
}

class ProntuarioComponent {
    <<Component>>
    -List~Prontuario~ prontuarios
    -List~Atendimento~ historicoAtendimentos
    +criarProntuario(Prontuario prontuario) Prontuario
    +obterTodosProntuarios() List~Prontuario~
    +buscarPorId(Long id) Prontuario
    +adicionarAtendimento(Long prontuarioId, Atendimento atendimento) Atendimento
    +obterAtualizacoesAtendimentos() List~Atendimento~
}

class Paciente {
    <<Model / Objeto Distribuído>>
    -Long id
    -String nome
    -String cpf
    +getId() Long
    +setId(Long id) void
    +getNome() String
    +setNome(String nome) void
    +getCpf() String
    +setCpf(String cpf) void
}

class Prontuario {
    <<Model / Objeto Distribuído>>
    -Long id
    -Paciente paciente
    -List~Atendimento~ atendimentos
    +getId() Long
    +setId(Long id) void
    +getPaciente() Paciente
    +setPaciente(Paciente paciente) void
    +getAtendimentos() List~Atendimento~
    +adicionarAtendimento(Atendimento atendimento) void
}

class Atendimento {
    <<Model / Objeto Distribuído>>
    -Long id
    -String descricao
    -String diagnostico
    -String dataHora
    +getId() Long
    +setId(Long id) void
    +getDescricao() String
    +setDescricao(String descricao) void
    +getDiagnostico() String
    +setDiagnostico(String diagnostico) void
    +getDataHora() String
    +setDataHora(String dataHora) void
}

class AdminCLIPython {
    <<Cliente Remoto - Python>>
    -String baseUrl
    +menuPrincipal() void
    +cadastrarPaciente() void
    +criarProntuario() void
    +registrarAtendimento() void
}

class ClienteAssinanteGo {
    <<Cliente Remoto - Go>>
    -String serverURL
    +consultarPacientes() void
    +monitorarProntuarios() void
    +acompanharAtendimentos() void
}


ServidorSistemaHospitalarApplication ..> PacienteController : inicializa contexto
ServidorSistemaHospitalarApplication ..> ProntuarioController : inicializa contexto

PacienteController --> PacienteComponent : injeta dependência
ProntuarioController --> ProntuarioComponent : injeta dependência

PacienteComponent o-- "0..*" Paciente : gerencia em memória
ProntuarioComponent o-- "0..*" Prontuario : gerencia em memória
ProntuarioComponent ..> Atendimento : registra eventos

Prontuario "0..1" --> "1" Paciente : pertence a
Prontuario "1" *-- "0..*" Atendimento : compõe

AdminCLIPython ..> PacienteController : HTTP POST/GET (JSON)
AdminCLIPython ..> ProntuarioController : HTTP POST/GET (JSON)

ClienteAssinanteGo ..> PacienteController : HTTP GET (JSON)
ClienteAssinanteGo ..> ProntuarioController : HTTP GET (JSON)
```

### Diagrama de componentes

```mermaid
flowchart LR
    subgraph Python["Cliente administrativo"]
        CLI["admin_cli.py<br/>Python + requests"]
    end

    subgraph Go["Portal do paciente"]
        GO["main.go<br/>Go + net/http"]
    end

    subgraph Server["ServidorSistemaHospitalar"]
        subgraph Controllers["Controllers"]
            PC["PacienteController"]
            PRC["ProntuarioController"]
        end

        subgraph Components["Components"]
            PACCOMP["PacienteComponent"]
            PRCOMP["ProntuarioComponent"]
        end

        subgraph Memory["Dados em memória"]
            PAC["Paciente"]
            PRON["Prontuario"]
            ATEND["Atendimento"]
        end

        PC --> PACCOMP
        PC --> PRCOMP
        PRC --> PACCOMP
        PRC --> PRCOMP

        PACCOMP --> PAC
        PRCOMP --> PRON
        PRCOMP --> ATEND
        PRON -->|"pacienteId"| PAC
        PRON -->|"atendimentos"| ATEND
    end

    CLI -->|"HTTP/JSON<br/>POST, GET"| PC
    CLI -->|"HTTP/JSON<br/>POST, GET"| PRC
    GO -->|"HTTP/JSON<br/>GET por e-mail"| PRC

    classDef client fill:#e3f2fd,stroke:#1565c0,color:#0d47a1
    classDef controller fill:#ede7f6,stroke:#5e35b1,color:#311b92
    classDef component fill:#e8f5e9,stroke:#388e3c,color:#1b5e20
    classDef model fill:#fff8e1,stroke:#f9a825,color:#e65100

    class CLI,GO client
    class PC,PRC controller
    class PACCOMP,PRCOMP component
    class PAC,PRON,ATEND model
```

### Fluxos principais

```mermaid
sequenceDiagram
    autonumber
    participant CLI as Cliente Python
    participant PC as PacienteController
    participant PRC as ProntuarioController
    participant PAC as PacienteComponent
    participant PRCOMP as ProntuarioComponent

    CLI->>PC: POST /api/pacientes
    PC->>PAC: cadastrar(paciente)
    PAC-->>PC: Paciente com UUID
    PC->>PRCOMP: criarParaPaciente(pacienteId)
    PRCOMP-->>PC: Prontuario vazio
    PC-->>CLI: 201 Created + Paciente

    CLI->>PRC: POST /api/prontuarios/paciente/{id}/atendimentos
    PRC->>PRCOMP: registrarAtendimento(id, atendimento)
    PRCOMP-->>PRC: Atendimento com UUID e dataHora
    PRC-->>CLI: 201 Created + Atendimento
```

```mermaid
sequenceDiagram
    autonumber
    participant GO as Cliente Go
    participant PRC as ProntuarioController
    participant PAC as PacienteComponent
    participant PRCOMP as ProntuarioComponent

    GO->>PRC: GET /api/prontuarios/email?email=...
    PRC->>PAC: buscarPorEmail(email)
    PAC-->>PRC: Paciente
    PRC->>PRCOMP: buscarPorPaciente(pacienteId)
    PRCOMP-->>PRC: Prontuario com atendimentos
    PRC-->>GO: 200 OK + Prontuario
```

## Domínio

- **Paciente**: pessoa cadastrada no sistema, identificada por UUID e com nome, idade e e-mail.
- **Prontuário**: criado automaticamente para cada paciente, com UUID próprio.
- **Atendimento**: registro com UUID associado ao prontuário, contendo profissional, descrição, diagnóstico, medicamentos e data/hora.

Os dados ficam em memória e são perdidos quando o servidor é reiniciado. O modelo de paciente segue o tema do Trabalho 4 (`Paciente` e `Prontuario`); este trabalho mantém a comunicação REST e não depende do RabbitMQ.

## Aplicações

- `ServidorSistemaHospitalar`: API em Java com Spring Boot, organizada em `model`, `component` e `controller`.
- `cliente_admin_python`: painel administrativo em Python para cadastrar e listar pacientes e registrar atendimentos.
- `cliente_assinante_go`: portal do paciente em Go para informar o e-mail e consultar o prontuário.

Os clientes têm papéis diferentes: a equipe hospitalar registra os dados pelo cliente Python; o paciente informa seu e-mail e consulta o prontuário pelo cliente Go.

## Endpoints REST

| Método | Rota | Ação |
| --- | --- | --- |
| `POST` | `/api/pacientes` | Cadastra paciente e cria seu prontuário |
| `GET` | `/api/pacientes` | Lista pacientes |
| `GET` | `/api/pacientes/{id}` | Consulta paciente |
| `GET` | `/api/prontuarios/paciente/{pacienteId}` | Consulta prontuário e atendimentos |
| `GET` | `/api/prontuarios/email?email={email}` | Localiza o prontuário pelo e-mail do paciente |
| `POST` | `/api/prontuarios/paciente/{pacienteId}/atendimentos` | Registra atendimento no prontuário |

Exemplo de cadastro (o servidor gera e retorna o UUID):

```json
{
  "nome": "Maria da Silva",
  "idade": 42,
  "email": "maria@example.com"
}
```

Exemplo de atendimento:

```json
{
  "profissional": "Dra. Ana Souza",
  "descricao": "Consulta clínica",
  "diagnostico": "Gripe",
  "medicamentos": "Repouso e hidratação"
}
```

## Como executar

Pré-requisitos: Java 17 ou superior, Python 3 e Go 1.20 ou superior.

1. Inicie o servidor:

   ```bash
   cd ServidorSistemaHospitalar
   ./mvnw spring-boot:run
   ```

   No Windows, use `mvnw.cmd spring-boot:run`. O servidor inicia por padrão na porta `8080`.

2. Em outro terminal, inicie o cliente Python:

   ```bash
   cd cliente_admin_python
   pip install -r requirements.txt
   python admin_cli.py
   ```

3. Para consulta do paciente, inicie o cliente Go. Cadastre o paciente e registre atendimentos pelo cliente Python; informe o e-mail cadastrado no portal Go para consultar o prontuário.

   ```bash
   cd cliente_assinante_go
   go run main.go
   ```

Os clientes apontam para `http://localhost:8080/api`.

## Demonstração

O vídeo da demonstração está em [`docs/demonstracao.mp4`](docs/demonstracao.mp4).
