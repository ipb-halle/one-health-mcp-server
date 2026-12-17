# One Health MCP Server

A Model Context Protocol (MCP) server providing controlled, read-oriented access to One Health data stored in PostgreSQL and Neo4j.

## 1. Overview

The One Health MCP Server is a standalone Spring Boot application that exposes selected One Health data access operations as MCP tools.

It connects to the existing One Health infrastructure and provides three tools:

- `nodes` – Retrieve graph nodes with optional filters.
- `edges` – Retrieve graph relationships with optional filters.
- `search` – Search indexed entities in PostgreSQL and retrieve their corresponding graph nodes from Neo4j.

The MCP server runs in a separate Docker container and connects to the existing One Health Docker network.

## 2. Technology Stack

- Java 21
- Spring Boot 3.5.16
- Spring AI 1.1.8
- Maven
- Model Context Protocol (MCP), Streamable HTTP
- Neo4j Java Driver
- PostgreSQL JDBC
- Spring Security
- Docker and Docker Compose
- JUnit 5, Mockito and JaCoCo

## 3. Architecture

The application follows a Ports and Adapters (Hexagonal Architecture) structure.

```text
MCP Client
    |
    | Streamable HTTP
    | Bearer Token
    v
One Health MCP Server
    |
    v
Inbound Adapter
OneHealthMcpTools
    |
    v
Application Services
    |                   |
    v                   v
GraphReadPort       EntitySearchPort
    |                   |
    v                   v
Neo4j Adapter       PostgreSQL Adapter
    |                   |
    v                   v
Neo4j Database      PostgreSQL Database
```

### Package Structure

```text
de.ipb_halle.onehealth.mcp
|
+-- adapter
|   +-- inbound
|   |   +-- mcp
|   |       +-- OneHealthMcpTools.java
|   |
|   +-- outbound
|       +-- neo4j
|       |   +-- Neo4jGraphReadAdapter.java
|       |
|       +-- postgres
|           +-- PostgresEntitySearchAdapter.java
|
+-- application
|   +-- port
|   |   +-- out
|   |       +-- GraphReadPort.java
|   |       +-- EntitySearchPort.java
|   |
|   +-- service
|       +-- GraphQueryService.java
|       +-- EntitySearchService.java
|
+-- domain
|   +-- model
|       +-- GraphNode.java
|       +-- GraphEdge.java
|
+-- infrastructure
    +-- config
    |   +-- McpToolConfig.java
    |   +-- Neo4jDriverConfig.java
    |
    +-- security
        +-- SecurityConfig.java
```

The inbound MCP adapter exposes the tools. Application services implement the query orchestration and validation. Outbound ports define database access contracts, while the Neo4j and PostgreSQL adapters implement those contracts.

## 4. MCP Tools

All tools are exposed through the MCP endpoint:

```text
POST /mcp
```

### 4.1 nodes

Retrieves graph nodes from Neo4j.

Optional parameters:

| Parameter | Description               |
| --------- | ------------------------- |
| `label`   | Neo4j node label          |
| `uuid`    | Node OHUUID               |
| `limit`   | Maximum number of results |

Example:

```json
{
  "label": "Plant",
  "limit": 5
}
```

The requested label is preserved when mapping nodes with multiple Neo4j labels.

### 4.2 edges

Retrieves graph relationships from Neo4j.

Optional parameters:

| Parameter          | Description               |
| ------------------ | ------------------------- |
| `sourceUuid`       | Source node OHUUID        |
| `targetUuid`       | Target node OHUUID        |
| `relationshipType` | Relationship type         |
| `limit`            | Maximum number of results |

Example:

```json
{
  "relationshipType": "HAS_SYNONYM",
  "limit": 5
}
```

Some graph nodes, such as Synonym nodes, do not have an OHUUID. Consequently, the corresponding `targetUuid` can be `null`.

### 4.3 search

Searches indexed entity identifiers in PostgreSQL and retrieves the corresponding graph nodes from Neo4j.

Required parameter:

| Parameter | Description    |
| --------- | -------------- |
| `query`   | Search keyword |

Optional parameter:

| Parameter | Description               |
| --------- | ------------------------- |
| `limit`   | Maximum number of results |

Example:

```json
{
  "query": "quercetin",
  "limit": 5
}
```

The PostgreSQL adapter searches the `entity_string_index` table using case-insensitive substring matching (`ILIKE`). The resulting entity identifiers are used to retrieve the corresponding Neo4j nodes by OHUUID.

### Result Limits

- Default limit: 20
- Maximum limit: 50
- Non-positive limits are normalized to the default.

## 5. Security

The MCP endpoint is protected by Bearer Token authentication.

Clients must provide:

```text
Authorization: Bearer <MCP_SERVER_BEARER_TOKEN>
```

Security characteristics:

- Stateless authentication.
- No HTTP session is required.
- Constant-time token comparison.
- CSRF, form login and HTTP Basic authentication are disabled.
- Requests without a valid token are rejected with HTTP 401.
- The health endpoint is publicly accessible.

### Health Endpoint

```text
GET /auth/health
```

Example response:

```json
{
  "status": "UP"
}
```

The health endpoint reports application health. It should not be interpreted as a complete verification of database connectivity.

### Database Permissions

The application code performs read operations only.

For production deployment, dedicated database accounts with read-only privileges must be configured for PostgreSQL and Neo4j. Production database permissions are managed separately from the MCP application.

## 6. Configuration

Configuration is supplied through environment variables.

Create a local `.env` file based on the example:

```bash
cp .env.example .env
```

Set the following values in `.env`:

```dotenv
NEO4J_USERNAME=
NEO4J_PASSWORD=

SPRING_DATASOURCE_USERNAME=
SPRING_DATASOURCE_PASSWORD=

MCP_SERVER_BEARER_TOKEN=
```

Use appropriate credentials and a strong, independently generated Bearer Token.

Do not commit `.env` or expose its contents.

## 7. Docker Deployment

The MCP server is deployed independently from the existing One Health services.

The Docker Compose configuration uses the external network:

```text
one-health_one-health-network
```

The existing Neo4j and PostgreSQL containers are not recreated by this Compose configuration.

### Build the image

```bash
docker compose --env-file .env \
  -f deployment/docker-compose.yml build mcp-server
```

### Start the MCP server

```bash
docker compose --env-file .env \
  -f deployment/docker-compose.yml up -d --no-deps mcp-server
```

### Check container status

```bash
docker compose --env-file .env \
  -f deployment/docker-compose.yml ps
```

### Check application health

```bash
curl -i http://localhost:8081/auth/health
```

The server listens on port `8081`.

## 8. Local Development and Tests

### Requirements

- Java 21
- Maven
- Access to the required PostgreSQL and Neo4j instances
- Required environment variables

### Run tests

```bash
mvn clean test
```

JaCoCo coverage report:

```text
target/site/jacoco/index.html
```

The project includes unit tests for:

- MCP tool exposure
- Neo4j graph access
- PostgreSQL entity search
- Application services
- Security configuration

## 9. Current Implementation Scope

The current MVP provides:

- A standalone Spring Boot MCP server.
- Streamable HTTP MCP transport.
- Bearer Token authentication.
- PostgreSQL entity search.
- Neo4j node and relationship retrieval.
- Docker deployment on the existing One Health network.
- Automated unit tests and code coverage reporting.

The implementation is read-oriented and does not provide database write operations.

## 10. Production Considerations

The following items require deployment-level coordination:

- Provisioning dedicated read-only PostgreSQL and Neo4j accounts.
- Supplying production credentials and the Bearer Token securely.
- Verifying connectivity and permissions in the production environment.
- Integrating the server with the intended MCP client.

The development deployment and its test results do not constitute production deployment approval.
