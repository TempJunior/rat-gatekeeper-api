# Rat Gatekeeper API

### API responsável por ser um orquestrador para decisão de acessos

Permite registrar um usuário e verificar, com uma dupla checagem (email + rosto), se aquela conta pertence a ele mesmo.

A Gatekeeper guarda os usuários no Postgres e decide o acesso. Quem processa as imagens é a Engine facial, [rat-like-face-api](https://github.com/TempJunior/rat-like-face-api), chamada via Feign:

- **No cadastro**, envia a foto para a Engine e salva o embedding devolvido.
- **Na checagem**, busca o usuário pelo email e pede para a Engine comparar a foto nova com o embedding salvo.

**Tecnologias:** Java 21, Spring Boot, Spring Data JPA, OpenFeign, PostgreSQL e Docker.

# Como rodar o projeto localmente

## 1. Rodando o projeto sem Docker

Você precisa do JDK 21 ou superior e de um Postgres rodando.

1. Clone o repositório da Engine e siga as instruções dele para subir a API: [Repositório rat-like-face-api](https://github.com/TempJunior/rat-like-face-api)
2. Configure a **base-url** da Engine e o banco de dados. Você pode editar o ***application.yaml*** ou definir as variáveis de ambiente:

| Variável | Valor padrão | Descrição |
|---|---|---|
| `RAT_ENGINE_URL` | `http://localhost:8002` | URL da Engine |
| `DB_URL` | `jdbc:postgresql://localhost:5434/rat-like-face` | URL do Postgres |
| `DB_USER` | `admin` | Usuário do banco |
| `DB_PASSWORD` | `admin` | Senha do banco |

> [!IMPORTANT]
> Rodando a Engine sem Docker, o uvicorn usa a porta **8000** por padrão, e a Gatekeeper procura na **8002**. Ajuste `RAT_ENGINE_URL` ou suba a Engine com `--port 8002`.

3. Crie o banco `rat-like-face`. A tabela é criada automaticamente ao subir a aplicação.
4. Na raiz deste projeto, rode:

```powershell
# Windows (PowerShell)
$env:RAT_ENGINE_URL = "http://localhost:8000"
.\mvnw.cmd spring-boot:run
```

```bash
# Linux / macOS
RAT_ENGINE_URL=http://localhost:8000 sh mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

## 2. Rodando com Docker

O ***docker-compose.yml*** sobe o Postgres, a Engine e a Gatekeeper juntos. Ele precisa ficar na **pasta que contém os dois repositórios**, e não dentro deste projeto:

```text
cara-de-rato-app/
├── docker-compose.yml
├── rat-gatekeeper-api/
└── rat-like-face-engine/
```

1. Crie a pasta e clone os dois repositórios. O nome `rat-like-face-engine` no segundo clone é obrigatório, pois é o que o compose procura:

```bash
mkdir cara-de-rato-app
cd cara-de-rato-app
git clone https://github.com/TempJunior/rat-gatekeeper-api.git
git clone https://github.com/TempJunior/rat-like-face-api.git rat-like-face-engine
```

2. Copie o compose para a pasta de fora e suba tudo:

```bash
cp rat-gatekeeper-api/docker-compose.yml .
docker compose up --build -d
```

O primeiro build demora mais, porque a imagem da Engine baixa o modelo facial.

| Serviço | Endereço no seu computador |
|---|---|
| Gatekeeper | `http://localhost:8080` |
| Engine | `http://localhost:8002` (Swagger em `/docs`) |
| Postgres | `localhost:5434` |

Comandos úteis, na mesma pasta:

```bash
docker compose logs -f gatekeeper   # acompanhar os logs
docker compose down                 # parar tudo, mantendo os dados
```

# Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/v1/health` | Verifica se a API está no ar |
| POST | `/v1/people/register` | Registra um usuário e o embedding facial |
| POST | `/v1/access/check` | Decide se o acesso é permitido |

Os dois `POST` recebem `multipart/form-data`. A foto deve ter **até 5 MB** e **apenas um rosto**.

## 1 - Register

Para registrar um usuário e o embedding facial, existe a rota **POST `/v1/people/register`**.

| Campo | Tipo | Descrição |
|---|---|---|
| `name` | texto | Nome do usuário |
| `email` | texto | Email único, salvo em letras minúsculas |
| `file` | arquivo | Foto do rosto |

Resposta `200`:

```json
{
  "id": 1,
  "name": "Junior",
  "email": "junior@email.com",
  "active": true
}
```

## 2 - Check

Para verificar se o rosto pertence ao dono do email, existe a rota **POST `/v1/access/check`**.

| Campo | Tipo | Descrição |
|---|---|---|
| `email` | texto | Email cadastrado, em letras minúsculas |
| `file` | arquivo | Foto do rosto a comparar |

Resposta `200` quando o rosto confere:

```json
{ "allowed": true, "reason": "ROSTO_CONFERE" }
```

Resposta `200` quando o rosto não confere:

```json
{ "allowed": false, "reason": "ROSTO_NAO_CONFERE" }
```

> [!IMPORTANT]
> Um acesso negado por rosto diferente também devolve status `200`. Use o campo `allowed` para decidir, e não o status HTTP.

## 3 - Health

**GET `/v1/health`** devolve `200` com o texto `Api no ar`.

## Erros

Os erros tratados seguem este formato:

```json
{
  "codigo": "EMAIL_JA_CADASTRADO",
  "message": "O email digitado já possui cadastro."
}
```

| Status | Código | Quando acontece |
|---|---|---|
| 400 | `IMAGEM_INVALIDA` | O arquivo enviado não é uma imagem válida |
| 401 | `USUARIO_INATIVO` | O usuário está desativado |
| 401 | `USUARIO_SEM_EMBEDDING` | O usuário não tem embedding cadastrado |
| 404 | `USUARIO_NOT_FOUND` | O email não está cadastrado |
| 409 | `EMAIL_JA_CADASTRADO` | O email já foi registrado |
| 409 | `MODELO_INCOMPATIVEL` | O cadastro foi feito com outro modelo facial |
| 413 | `IMAGEM_GRANDE_DEMAIS` | A foto passa de 5 MB |
| 422 | `NENHUM_ROSTO` | Nenhum rosto encontrado na foto |
| 422 | `MAIS_DE_UM_ROSTO` | A foto tem mais de uma pessoa |
| 422 | `EMBEDDING_INVALIDO` | O embedding salvo não é válido |
| 502 | `ERRO_NO_MOTOR` | A Engine respondeu com um erro inesperado |
| 503 | `MOTOR_INDISPONIVEL` | A Engine está desligada ou não respondeu |

# Como testar

Separe duas fotos da mesma pessoa e uma de outra pessoa. Nos exemplos: `foto-1.jpg`, `foto-2.jpg` e `outra-pessoa.jpg`.

## Com curl

Rode os comandos na pasta onde estão as fotos. O `@` antes do nome do arquivo é obrigatório.

> [!NOTE]
> No PowerShell, use `curl.exe` no lugar de `curl`.

**1. Verifique se a API está no ar**

```bash
curl http://localhost:8080/v1/health
```

**2. Registre o usuário**

```bash
curl -X POST http://localhost:8080/v1/people/register -F "name=Junior" -F "email=junior@email.com" -F "file=@foto-1.jpg"
```

**3. Teste com outra foto da mesma pessoa** (esperado: `"allowed": true`)

```bash
curl -X POST http://localhost:8080/v1/access/check -F "email=junior@email.com" -F "file=@foto-2.jpg"
```

**4. Teste com a foto de outra pessoa** (esperado: `"allowed": false`)

```bash
curl -X POST http://localhost:8080/v1/access/check -F "email=junior@email.com" -F "file=@outra-pessoa.jpg"
```

Para ver também o status HTTP, adicione `-i` ao comando.

## Com Postman

**Health**

1. Crie uma requisição **GET** para `http://localhost:8080/v1/health` e clique em **Send**.

**Register**

1. Crie uma requisição **POST** para `http://localhost:8080/v1/people/register`.
2. Na aba **Body**, selecione **form-data**.
3. Adicione os campos abaixo. Em `file`, passe o mouse sobre a coluna **Key** e troque o tipo de **Text** para **File**.

| Key | Tipo | Value |
|---|---|---|
| `name` | Text | `Junior` |
| `email` | Text | `junior@email.com` |
| `file` | File | selecione `foto-1.jpg` |

4. Clique em **Send**.

**Check**

1. Crie uma requisição **POST** para `http://localhost:8080/v1/access/check`.
2. Em **Body > form-data**, adicione:

| Key | Tipo | Value |
|---|---|---|
| `email` | Text | `junior@email.com` |
| `file` | File | selecione `foto-2.jpg` |

3. Clique em **Send** e confira o campo `allowed`.

> [!TIP]
> Não defina o header `Content-Type` manualmente. O Postman já o preenche ao usar **form-data**.

Se preferir, use **Import** no Postman e cole um dos comandos curl acima. Depois, selecione o arquivo de novo no campo `file`.
