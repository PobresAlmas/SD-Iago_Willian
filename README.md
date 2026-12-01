# Sistemas Distribuídos — Projetos

Repositório com exercícios e trabalhos desenvolvidos na disciplina de Sistemas
Distribuídos. Os projetos exploram comunicação entre processos, sockets TCP e
UDP, multicast, Java RMI, APIs REST e mensageria com RabbitMQ.

## Índice

- [Visão geral](#visao-geral)
- [Lab 1 — UDP](#lab-1)
- [Trabalho 1 — Comunicação entre processos](#trabalho-1)
- [Trabalho 2 — Java RMI](#trabalho-2)
- [Trabalho 3 — Web Services e API REST](#trabalho-3)
- [Trabalho 4 — Fila de mensagens](#trabalho-4)

## Visão geral

| Projeto | Conteúdo | Abrir projeto |
| --- | --- | --- |
| [Lab 1 — UDP](#lab-1) | Ping sobre UDP e protocolo UDP confiável com sequência, ACK e retransmissão | [`lab-1/`](./lab-1/) |
| [Trabalho 1 — Comunicação entre processos](#trabalho-1) | Sockets TCP, serialização, streams, multicast e votação distribuída | [`com-processos/`](./com-processos/) |
| [Trabalho 2 — Java RMI](#trabalho-2) | Serviço de notificações com inscrição de clientes e callbacks remotos | [`Trabalho_2_RMI/`](./Trabalho_2_RMI/) · [README](./Trabalho_2_RMI/README.md) |
| [Trabalho 3 — Web Services e API REST](#trabalho-3) | Sistema hospitalar com API Spring Boot e clientes Python e Go | [`Trabalho_3_WS_API/`](./Trabalho_3_WS_API/) · [README](./Trabalho_3_WS_API/README.md) |
| [Trabalho 4 — Fila de mensagens](#trabalho-4) | Produtor e consumidor Java usando RabbitMQ e mensagens JSON | [`Trabalho_4_Fila/`](./Trabalho_4_Fila/) |

Os links dos títulos levam às descrições abaixo; os links de pasta abrem os
arquivos de cada projeto. Use os controles de navegação no fim de cada seção
para percorrer os trabalhos em sequência.

## Projetos

<a id="lab-1"></a>

### Lab 1 — UDP

Contém dois exercícios em Java:

- **Ping UDP:** cliente e servidor trocam datagramas; o servidor pode simular
  perda de pacotes, e o cliente calcula perda e RTT (tempo de ida e volta).
- **UDP confiável:** remetente e receptor demonstram números de sequência,
  confirmações (ACK) e retransmissões com limite de tentativas.

Para compilar e executar o Ping, em terminais separados:

```bash
cd lab-1/src
javac *.java
java PingServer 5000
```

```bash
cd lab-1/src
java PingClient localhost 5000
```

Para testar o exercício de UDP confiável, use outro par de terminais:

```bash
cd lab-1/src
java ReliableUdpReceive 5001
```

```bash
cd lab-1/src
java ReliableUdpSender localhost 5001
```

**Navegação:** [Índice](#indice) · Próximo: [Trabalho 1](#trabalho-1)

<a id="trabalho-1"></a>

### Trabalho 1 — Comunicação entre processos

O diretório [`com-processos/`](./com-processos/) reúne exemplos de diferentes
formas de comunicação:

- **TCP com objetos serializados:** cliente envia uma requisição com dados de
  paciente e recebe uma resposta do servidor.
- **Streams:** classes para transferir e recuperar dados de pacientes e
  prontuários.
- **Multicast:** servidor autentica clientes por TCP e publica notificações
  para o grupo multicast.
- **Votação:** troca de comandos por TCP, votos em candidatos e avisos por
  multicast.

O enunciado está em
[`Trabalho_1_Comunicacao-entre processos.pdf`](./com-processos/Trabalho_1_Comunicacao-entre%20processos.pdf).
Para compilar as classes Java a partir da raiz do repositório:

```bash
cd com-processos
mkdir -p out
javac -d out $(find messages model multicast streams tcp votacao -name '*.java')
```

Exemplo de execução do cliente-servidor TCP serializado, em terminais
separados:

```bash
cd com-processos
java -cp out tcp.SerializableServer
```

```bash
cd com-processos
java -cp out tcp.SerializableClient
```

As demais demonstrações têm seus próprios pares de cliente e servidor nos
pacotes `multicast` e `votacao`.

**Navegação:** [Anterior: Lab 1](#lab-1) · [Índice](#indice) · Próximo:
[Trabalho 2](#trabalho-2)

<a id="trabalho-2"></a>

### Trabalho 2 — Serviço de notificações com Java RMI

Implementa um serviço de notificações em que clientes entram e saem de um
grupo, consultam histórico e recebem publicações em tempo real por callback
RMI. Os dados da aplicação são trocados em JSON. Este projeto não cria sockets
diretamente.

O roteiro de compilação, execução e comandos do cliente está no
[README do Trabalho 2](./Trabalho_2_RMI/README.md).

**Navegação:** [Anterior: Trabalho 1](#trabalho-1) · [Índice](#indice) ·
Próximo: [Trabalho 3](#trabalho-3)

<a id="trabalho-3"></a>

### Trabalho 3 — Sistema hospitalar com Web Services e API REST

Aplicação cliente-servidor para gerenciamento hospitalar, com comunicação
HTTP/REST e dados JSON. O servidor Spring Boot permite cadastrar e consultar
pacientes, criar prontuários e registrar atendimentos. O cliente administrativo
em Python registra dados; o cliente em Go permite ao paciente consultar o
prontuário usando seu UUID. Os dados são mantidos em memória e não persistem
após reiniciar o servidor.

Consulte o [README do Trabalho 3](./Trabalho_3_WS_API/README.md) para os
endpoints, exemplos de requisição e instruções detalhadas de execução. Os
componentes estão em [`ServidorSistemaHospitalar/`](./Trabalho_3_WS_API/ServidorSistemaHospitalar/),
[`cliente_admin_python/`](./Trabalho_3_WS_API/cliente_admin_python/) e
[`cliente_assinante_go/`](./Trabalho_3_WS_API/cliente_assinante_go/).

**Navegação:** [Anterior: Trabalho 2](#trabalho-2) · [Índice](#indice) ·
Próximo: [Trabalho 4](#trabalho-4)

<a id="trabalho-4"></a>

### Trabalho 4 — Comunicação indireta com RabbitMQ

Demonstra comunicação assíncrona usando um exchange `direct` e uma fila
RabbitMQ. O produtor serializa pacientes em JSON e os publica; o consumidor
recebe as mensagens, cria um prontuário de demonstração e confirma o
processamento com ACK. O projeto usa Java, Maven, RabbitMQ, Jackson e Lombok.

Pré-requisitos: JDK 25 (versão configurada no `pom.xml`), Maven e Docker Compose.
Na pasta do projeto, inicie o broker e compile:

```bash
cd Trabalho_4_Fila
docker compose up -d
mvn package
```

Em seguida, execute as classes `br.ufc.sd.mensageria.Consumidor` e
`br.ufc.sd.mensageria.Produtor` pela sua IDE, iniciando primeiro o consumidor.
O produtor publica 20 pacientes de exemplo. O arquivo
[`compose.yml`](./Trabalho_4_Fila/compose.yml) define o serviço RabbitMQ e
expõe as portas AMQP e de gerenciamento.

Para encerrar o broker:

```bash
cd Trabalho_4_Fila
docker compose down
```

**Navegação:** [Anterior: Trabalho 3](#trabalho-3) · [Índice](#indice)
