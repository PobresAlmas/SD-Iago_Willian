# Sistema de Gerenciamento Hospitalar (Web Services / API REST)

Projeto da disciplina de Sistemas Distribuídos (QXD0043), da Universidade Federal do Ceará — Campus de Quixadá. O trabalho implementa um sistema hospitalar com comunicação cliente-servidor por HTTP/REST e troca de dados em JSON.

## Integrantes

- Antônio Willian Silva Oliveira — Matrícula: 567294
- Iago de Oliveira Lô — Matrícula: 565321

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
|---|---|---|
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
