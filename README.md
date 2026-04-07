# API CNPJ Novo

API REST em Java 21 com Spring Boot para validacao de CNPJ numerico e CNPJ alfanumerico.

## Objetivo

- Validar CNPJ no backend com Bean Validation customizada
- Suportar CNPJ tradicional (numerico) e novo CNPJ alfanumerico
- Retornar erro HTTP 400 quando o payload for invalido
- Expor endpoint REST para integracao com ERPs e sistemas fiscais

## Stack

- Java 21
- Spring Boot 3.3
- Spring Web
- Spring Validation (Jakarta Bean Validation)
- Springdoc OpenAPI (Swagger UI)
- Maven
- JUnit 5

## Como funciona a validacao do CNPJ

A anotacao `@CNPJ` usa um `ConstraintValidator` customizado que:

1. Normaliza o valor removendo mascara e caracteres nao alfanumericos
2. Exige 14 caracteres no formato `A-Z0-9`
3. Exige que os dois ultimos caracteres sejam digitos verificadores numericos
4. Calcula os dois DVs com modulo 11
5. Para letras, converte usando a regra `ASCII - 48` (compatibilidade com CNPJ alfanumerico)

## Estrutura

```text
src/main/java/com/example/validation
 ├── annotation/CNPJ.java
 ├── controller/ApiExceptionHandler.java
 ├── controller/EmpresaController.java
 ├── dto/EmpresaRequest.java
 ├── service/EmpresaService.java
 ├── validator/CnpjValidator.java
 └── Application.java
```

## Pre-requisitos

- JDK 21
- Maven 3.9+

## Instalacao

```bash
git clone <url-do-repositorio>
cd api-cnpj-novo
mvn clean install
```

## Execucao

### Rodar em desenvolvimento

```bash
mvn spring-boot:run
```

### Rodar jar empacotado

```bash
mvn clean package
java -jar target/api-cnpj-novo-0.0.1-SNAPSHOT.jar
```

## URLs

- Base URL local: `http://localhost:8080`
- Endpoint principal: `POST http://localhost:8080/empresas`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## Exemplo de requisicao

### Request

```http
POST /empresas
Content-Type: application/json

{
  "nome": "Empresa XPTO",
  "cnpj": "11.222.333/0001-81"
}
```

### Response de sucesso

```json
{
  "mensagem": "Empresa cadastrada com sucesso"
}
```

### Response de erro de validacao

```json
{
  "status": 400,
  "erros": [
    {
      "campo": "cnpj",
      "mensagem": "CNPJ invalido"
    }
  ]
}
```

## Testes

```bash
mvn test
```
