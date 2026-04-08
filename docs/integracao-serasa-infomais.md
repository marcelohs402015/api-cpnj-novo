# Integracao com Serasa InfoMais 2.0

## Contexto

Este projeto valida CNPJ numerico e alfanumerico no backend com Bean Validation customizada.
A proxima evolucao e integrar consulta externa para enriquecer o cadastro da empresa com dados de mercado e risco.

## Objetivos da Integracao

- Manter validacao local de CNPJ como gate de entrada
- Consultar a API InfoMais 2.0 somente para CNPJs validos
- Retornar resposta enriquecida para uso em ERP e fluxo de cadastro
- Tratar indisponibilidade externa com resiliencia e degradacao controlada

## Estado Atual da API

- Endpoint atual: `POST /empresas`
- Entrada: `EmpresaRequest(nome, cnpj)`
- Validacao: `@CNPJ` + Bean Validation
- Erros: `400 Bad Request` com estrutura padronizada

## Proposta Arquitetural

### 1. Separacao por Camadas (Clean Architecture)

- **Domain**: regras puras de negocio e contratos (sem dependencia de framework)
- **Use Cases**: orquestracao da regra de cadastro + enriquecimento Serasa
- **Interface Adapters**: mapeamento entre DTO HTTP e modelos internos
- **Infrastructure**: implementacao HTTP da integracao com Serasa

### 2. Portabilidade da Regra

- O nucleo de regra fica isolado em classes Java puras
- O mesmo caso de uso pode ser executado em:
  - Spring Boot API atual
  - Azure Function
  - biblioteca reutilizavel em outra API
  - novo projeto publicado no Azure APIM

Esse desenho reduz lock-in tecnologico e permite mover a mesma regra para outro runtime com impacto minimo.

## Fluxo de Negocio Proposto

1. Receber request em `POST /empresas`
2. Validar payload (`@Valid`, `@CNPJ`)
3. Executar caso de uso de cadastro
4. Consultar dados externos na Serasa (timeout curto)
5. Mesclar dados locais + externos em um response unico
6. Em falha externa:
   - aplicar circuito aberto/retry limitado
   - retornar resposta degradada sem quebrar o cadastro local

## Contrato Sugerido de API Interna

### Request

```json
{
  "nome": "Empresa XPTO",
  "cnpj": "11.222.333/0001-81"
}
```

### Response (enriquecida)

```json
{
  "mensagem": "Empresa cadastrada com sucesso",
  "cnpj": "11222333000181",
  "serasa": {
    "statusConsulta": "SUCESSO",
    "score": 745,
    "segmento": "COMERCIO",
    "porte": "MEDIO"
  }
}
```

### Response degradada (fallback)

```json
{
  "mensagem": "Empresa cadastrada com sucesso",
  "cnpj": "11222333000181",
  "serasa": {
    "statusConsulta": "INDISPONIVEL"
  }
}
```

## Seguranca e Compliance

- Credenciais da Serasa em variaveis de ambiente
  - `SERASA_BASE_URL`
  - `SERASA_CLIENT_ID`
  - `SERASA_CLIENT_SECRET`
- Nao logar token, payload sensivel ou dados pessoais completos
- Mascarar CNPJ em logs quando necessario
- Definir timeout de conexao/leitura e limite de tentativas

## Resiliencia Recomendada

- `Retry` para erros transientes
- `CircuitBreaker` para proteger latencia da API principal
- `TimeLimiter` para fail-fast em chamada externa
- `Fallback` para manter operacao de cadastro mesmo com indisponibilidade

## Concurrency Strategy

Para chamadas I/O bound externas, usar virtual threads no executor dedicado:

- `Executors.newVirtualThreadPerTaskExecutor()`
- Encapsular chamada externa em servico de infraestrutura
- Evitar compartilhamento de estado mutavel

## Plano de Implementacao

1. Extrair regra de enriquecimento para `Use Case` independente de Spring
2. Definir interface `SerasaGateway` no nucleo da aplicacao
3. Implementar `SerasaGatewayHttp` na camada de infraestrutura
4. Aplicar resiliencia (retry/circuit breaker/time limiter) no adapter
5. Conectar controller atual ao `Use Case` via service simples
6. Preparar entrypoint alternativo para Azure Function reutilizando o mesmo `Use Case`
7. Atualizar Swagger com schemas e respostas de fallback
8. Adicionar testes:
   - unitarios do `Use Case`
   - testes do adapter HTTP com mock da API externa
   - testes de fallback e indisponibilidade

## Riscos Tecnicos

- Mudanca de contrato da API externa
- Limites de rate por credencial
- Timeout alto impactando throughput da API local
- Inconsistencia de dados externos em tempo real

## Criterios de Pronto

- Cadastro local continua funcionando sem dependencia hard da Serasa
- Consulta externa observavel (metricas e logs estruturados)
- Erros externos mapeados sem vazar detalhes internos
- Testes de sucesso, timeout e indisponibilidade cobrindo fluxo principal

## Referencias

- [Serasa Experian Developer Portal](https://developer.serasaexperian.com.br/api/infomais-20-api)
- [Documentacao InfoMais 2.0](https://developer.serasaexperian.com.br/api/infomais-20-api/documentacao#description/introduction)
