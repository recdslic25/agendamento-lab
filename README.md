# LabAgenda — API REST de Agendamento de Laboratórios da Faculdade

**Instituição:** Universidade do Estado do Amazonas (UEA)  
**Curso:** Licenciatura em Computação  
**Disciplina:** Análise e Projeto de Sistemas  
**Docente:** Prof. Dr. João da Mata  
**Acadêmico:** Ronaldo Ewertom Costa dos Santos

---

## Sobre o Projeto (Etapa 2 – PBL)

Implementação da camada de domínio e da API RESTful do sistema **LabAgenda** em **Spring Boot**, utilizando arquitetura em camadas (`model`, `repository`, `service`, `controller`) e persistência com **Spring Data JPA / Hibernate** em banco de dados em memória **H2** com geração automática de esquema (ORM).

## Tecnologias Utilizadas

- **Java 21 LTS**
- **Spring Boot 4.2** (Web MVC, Data JPA, Validation, H2 Console)
- **Banco de Dados H2** (em memória)
- **Maven Wrapper (`mvnw`)**

## Estrutura de Pacotes

```text
src/main/java/br/edu/uea/agendamentolab/
├── model/          # Entidades JPA (Usuario, Recurso, Laboratorio, Reserva) e Enums
├── repository/     # Interfaces Spring Data JPA (queries de domínio e conflitos)
├── service/        # Regras de negócio (validação de conflitos, capacidade, status)
└── controller/     # Endpoints RESTful e tratamento global de exceções
```

## Entidades do Domínio (ORM)

1. **`Usuario`** (`usuarios`): representa docentes, alunos, técnicos e administradores (`PerfilUsuario`).
2. **`Recurso`** (`recursos`): softwares, hardwares e equipamentos disponíveis (`CategoriaRecurso`).
3. **`Laboratorio`** (`laboratorios`): salas/laboratórios com capacidade, bloco, flag de uso discente e relacionamento `@ManyToMany` com `Recurso` (`laboratorio_recursos`).
4. **`Reserva`** (`reservas`): agendamentos com início/término, finalidade (`FinalidadeUso`), participantes, situação (`SituacaoReserva`) e chaves estrangeiras `@ManyToOne` para `Usuario` e `Laboratorio`.

## Como Executar o Projeto

No terminal, dentro da pasta do projeto:

```bash
# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```

A aplicação subirá em `http://localhost:8081` e criará automaticamente as tabelas no H2 junto com uma carga inicial de exemplo.

### Acessando o Console do Banco H2

- **URL:** `http://localhost:8081/h2-console`
- **JDBC URL:** `jdbc:h2:mem:labagenda`
- **User Name:** `sa`
- **Password:** *(vazio)*

## Principais Endpoints REST (para testar no Insomnia)

| Recurso | Método | Endpoint | Descrição |
| :--- | :---: | :--- | :--- |
| Usuários | `GET` | `/api/usuarios` | Lista todos os usuários (aceita `?perfil=PROFESSOR`) |
| Usuários | `POST` | `/api/usuarios` | Cadastra novo usuário |
| Recursos | `GET` | `/api/recursos` | Lista recursos cadastrados |
| Recursos | `POST` | `/api/recursos` | Cadastra novo software/equipamento |
| Laboratórios | `GET` | `/api/laboratorios` | Lista laboratórios e seus recursos |
| Laboratórios | `POST` | `/api/laboratorios` | Cadastra novo laboratório |
| Laboratórios | `POST` | `/api/laboratorios/{labId}/recursos/{recursoId}` | Associa um recurso a um laboratório |
| Reservas | `GET` | `/api/reservas` | Lista reservas (aceita `?laboratorioId=` ou `?solicitanteId=`) |
| Reservas | `POST` | `/api/reservas` | Cria nova reserva (valida capacidade e conflitos) |
| Reservas | `PATCH` | `/api/reservas/{id}/aprovar` | Aprova reserva pendente de aluno |
| Reservas | `PATCH` | `/api/reservas/{id}/cancelar` | Cancela reserva antes do início (exige `{"motivo": "..."}`) |
| Reservas | `PATCH` | `/api/reservas/{id}/check-in` | Inicia uso (`EM_ANDAMENTO`) |
| Reservas | `PATCH` | `/api/reservas/{id}/concluir` | Conclui uso (`CONCLUIDA`) |

### Exemplo de JSON para `POST /api/reservas`

```json
{
  "solicitanteId": "<UUID_DO_USUARIO>",
  "laboratorioId": "<UUID_DO_LABORATORIO>",
  "dataHoraInicio": "2026-12-10T14:00:00",
  "dataHoraFim": "2026-12-10T16:00:00",
  "finalidade": "AULA_PRATICA",
  "quantidadeParticipantes": 20
}
```

## Executando os Testes

```bash
.\mvnw.cmd test
```
