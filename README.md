# Ticket Assistant

Support ticket API with AI-based analysis. You create a ticket, it gets saved right
away, and an LLM analyzes it in the background (category, summary, suggested reply,
recommended team). The project supports NVIDIA NIM, OpenAI, and a mock provider for
local testing without an API key.

## Requirements

- Java 17
- That's it — use the included `mvnw`/`mvnw.cmd`, no need to install Maven.

## Running it

```
./mvnw spring-boot:run
```

On Windows:

```
mvnw.cmd spring-boot:run
```

App comes up on `http://localhost:8080`. Database is H2, in-memory, wiped every
restart — fine for dev, not for anything you want to keep.

By default, `llm.provider` is set to `nvidia` in `application.yml`, so the application
uses NVIDIA NIM for ticket analysis.

Set the NVIDIA API key as an environment variable before starting the application:

```
export OPENAI_API_KEY=sk-...        # mac/linux
$env:OPENAI_API_KEY = "sk-..."      # windows powershell
```

Then configure `llm.nvidia.api-key` to read from `NVIDIA_API_KEY` in
`application.yml` instead of storing the key directly in the file.

To use OpenAI instead, set `OPENAI_API_KEY` and run:

```
./mvnw spring-boot:run -Dspring-boot.run.arguments=--llm.provider=openai
```

To run locally without an external API, use the mock provider:

```
./mvnw spring-boot:run -Dspring-boot.run.arguments=--llm.provider=mock
```

Do not commit API keys directly in `application.yml`.

## Tests

```
./mvnw test
```

## Trying the API

Create a ticket:

```
curl -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust-123",
    "subject": "Cannot log in",
    "description": "Getting an error when trying to log in",
    "priority": "HIGH",
    "product": "Portal"
  }'
```

You'll get back the ticket with status `PENDING`. Analysis happens async, so check
back on it:

```
curl http://localhost:8080/api/tickets/1
```

Status goes `PENDING` -> `PROCESSING` -> `COMPLETED` (with the analysis attached) or
`FAILED` (with a reason, e.g. the LLM timed out).

## Config quick reference

Everything's in `src/main/resources/application.yml`:

- `llm.provider` - `nvidia`, `openai`, or `mock`; default is `nvidia`
- `llm.timeout-ms` - timeout for the LLM call, default 5000
- `llm.nvidia.api-key` - NVIDIA API key, ideally from `NVIDIA_API_KEY`
- `llm.nvidia.base-url` - NVIDIA NIM API base URL
- `llm.nvidia.model` - NVIDIA model identifier
- `llm.nvidia.json-mode` - requests JSON-object response mode when supported
- `llm.openai.api-key` - pulled from `OPENAI_API_KEY` env var
- `llm.openai.model` - defaults to `gpt-4o-mini`

H2 console if you want to poke at the DB: `http://localhost:8080/h2-console`,
JDBC URL `jdbc:h2:mem:ticketsdb`, user `sa`, no password.
