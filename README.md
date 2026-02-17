# Autoflex - Sistema de Controle de Estoque Industrial

Sistema web full-stack para controle de estoque de matérias-primas em ambiente industrial. Gerencia produtos, matérias-primas, suas composições (bill of materials) e fornece sugestões inteligentes de produção com base no estoque disponível.

---

## Como Rodar o Projeto

### Pré-requisitos

- **Docker** e **Docker Compose** (única dependência obrigatória)

### Inicialização Rápida (recomendado para avaliação)

```bash
git clone <repository-url>
cd autoflex
docker compose up -d --build
```

Aguarde ~2 minutos para o build completo. Após inicializado:

| Serviço       | URL                                    |
|---------------|----------------------------------------|
| **Frontend**  | http://localhost:3000                   |
| **API**       | http://localhost:8080/api               |
| **Swagger UI**| http://localhost:8080/swagger-ui        |
| **PostgreSQL**| localhost:5434 (user: autoflex / pass: autoflex123) |

Para verificar se todos os serviços estão de pé:

```bash
docker ps
```

Devem aparecer 3 containers: `autoflex_postgres`, `autoflex_api`, `autoflex_frontend`.

Para parar:

```bash
docker compose down       # mantém dados
docker compose down -v    # remove dados do banco
```

---

## Desenvolvimento Local (sem Docker)

### 1. Banco de Dados

```bash
docker compose up postgres -d
```

### 2. Backend

```bash
cd autoflex-api
./mvnw quarkus:dev
```

API disponível em **http://localhost:8080** com live reload.

### 3. Frontend

```bash
cd autoflex-ui
npm install
npm run dev
```

UI disponível em **http://localhost:5173**.

---

## Stack Tecnológica

### Backend
- **Java 21** + **Quarkus 3.31** (sugerido pela vaga)
- Hibernate ORM Panache
- RESTEasy (JAX-RS)
- Flyway (migrações de banco)
- Bean Validation (Jakarta Validation)
- PostgreSQL 16

### Frontend
- **React 18** + **TypeScript** (sugerido pela vaga)
- **Redux Toolkit** (sugerido pela vaga)
- Material UI (MUI)
- React Router v6
- Axios
- Vite

### Testes
- **Backend**: JUnit 5 + Mockito (unitários) + RestAssured + H2 (integração)
- **Frontend**: Vitest + React Testing Library (unitários/componentes)
- **E2E**: Cypress (sugerido pela vaga)

### Infraestrutura
- Docker + Docker Compose
- Nginx (proxy reverso para o frontend)
- Multi-stage Dockerfiles (otimização de imagem)

---

## Arquitetura

### Backend - Clean Architecture

```
domain/          → Modelos de domínio, ports (interfaces), exceções
application/     → Serviços (casos de uso), lógica de negócio
adapter/in/rest/ → Controllers REST (DTOs, validações)
adapter/out/     → Repositórios JPA, entidades, mappers
config/          → Exception handler global
```

**Benefícios**: separação de responsabilidades, testabilidade (mocks nos ports), independência de framework.

### Frontend - Feature-Sliced Design

```
app/        → Store Redux, hooks, tema, rotas
features/   → Módulos isolados (products, raw-materials, production)
shared/     → Tipos, serviços e hooks compartilhados
layouts/    → Layout principal da aplicação
```

Cada feature contém: `components/`, `store/` (slice Redux), `services/` (API calls), `types/`.

---

## Endpoints da API

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/products` | Listar todos os produtos |
| GET | `/api/products/{id}` | Buscar produto por ID |
| POST | `/api/products` | Criar produto |
| PUT | `/api/products/{id}` | Atualizar produto |
| DELETE | `/api/products/{id}` | Excluir produto |
| GET | `/api/raw-materials` | Listar todas as matérias-primas |
| GET | `/api/raw-materials/{id}` | Buscar matéria-prima por ID |
| POST | `/api/raw-materials` | Criar matéria-prima |
| PUT | `/api/raw-materials/{id}` | Atualizar matéria-prima |
| DELETE | `/api/raw-materials/{id}` | Excluir matéria-prima |
| GET | `/api/products/{id}/raw-materials` | Listar composição do produto |
| POST | `/api/products/{id}/raw-materials` | Associar matéria-prima ao produto |
| PUT | `/api/products/{id}/raw-materials/{rmId}` | Atualizar quantidade |
| DELETE | `/api/products/{id}/raw-materials/{rmId}` | Remover associação |
| GET | `/api/production/suggestion` | Obter sugestão de produção |

> Documentação interativa completa em **http://localhost:8080/swagger-ui**

---

## Algoritmo de Sugestão de Produção

O sistema utiliza um **algoritmo guloso (greedy)** para sugerir produção otimizada:

1. **Ordena** produtos por valor decrescente (maior valor primeiro)
2. **Para cada produto**, calcula a quantidade máxima produzível com base no estoque disponível
3. **Reserva** (debita) as matérias-primas do estoque disponível
4. **Avança** para o próximo produto com o estoque restante
5. **Retorna** produtos sugeridos, quantidades e valor total

**Justificativa**: A priorização por maior valor garante que os produtos mais valiosos sejam produzidos primeiro, maximizando o valor total da produção — conforme especificado no requisito.

---

## Testes

### Backend — 55 testes (JUnit 5 + Mockito + RestAssured)

```bash
cd autoflex-api
./mvnw test
```

| Tipo | Classe de Teste | Cobertura |
|------|----------------|-----------|
| Unitário | `ProductServiceTest` | CRUD, validações, exceções |
| Unitário | `RawMaterialServiceTest` | CRUD, validações, exceções |
| Unitário | `ProductRawMaterialServiceTest` | Associações, duplicatas, ownership |
| Unitário | `ProductionSuggestionServiceTest` | Algoritmo greedy, priorização, edge cases |
| Integração | `ProductResourceTest` | Endpoints REST (H2 in-memory) |
| Integração | `RawMaterialResourceTest` | Endpoints REST (H2 in-memory) |
| Integração | `ProductRawMaterialResourceTest` | Endpoints de associação |
| Integração | `ProductionSuggestionResourceTest` | Fluxo completo de sugestão |

### Frontend — 52 testes (Vitest + React Testing Library)

```bash
cd autoflex-ui
npm test
```

| Tipo | Arquivo de Teste | Cobertura |
|------|-----------------|-----------|
| Unitário | `productSlice.test.ts` | Reducers, async thunks, estados |
| Unitário | `rawMaterialSlice.test.ts` | Reducers, async thunks, estados |
| Unitário | `productionSlice.test.ts` | Reducers, async thunks, estados |
| Componente | `ProductPage.test.tsx` | Renderização, CRUD UI, formulários |
| Componente | `RawMaterialPage.test.tsx` | Renderização, CRUD UI, formulários |
| Componente | `ProductionPage.test.tsx` | Renderização, dados, loading/error |

### E2E — 16 testes (Cypress)

```bash
# Com backend e frontend rodando:
cd autoflex-ui
npm run cypress:run    # modo headless
npm run cypress:open   # modo interativo
```

| Spec | Cobertura |
|------|-----------|
| `products.cy.ts` | CRUD completo de produtos |
| `raw-materials.cy.ts` | CRUD completo de matérias-primas |
| `product-composition.cy.ts` | Composição de produtos |
| `production-suggestion.cy.ts` | Sugestão de produção com cálculos |

---

## Atendimento aos Requisitos

### Requisitos Não Funcionais

| ID | Requisito | Status |
|----|-----------|--------|
| RNF001 | Plataforma Web (Chrome, Firefox, Edge) | ✅ React + Vite + Responsividade MUI |
| RNF002 | API separada (backend/frontend) | ✅ Quarkus REST API + React SPA |
| RNF003 | Responsividade no frontend | ✅ MUI Grid, Drawer responsivo |
| RNF004 | Banco de dados relacional (PostgreSQL) | ✅ PostgreSQL 16 via Docker |
| RNF005 | Framework backend (Quarkus) | ✅ Quarkus 3.31 |
| RNF006 | Framework frontend (React + Redux) | ✅ React 18 + Redux Toolkit |
| RNF007 | Codificação em inglês | ✅ Código, tabelas e colunas em inglês |

### Requisitos Funcionais

| ID | Requisito | Status |
|----|-----------|--------|
| RF001 | CRUD de Produtos (backend) | ✅ |
| RF002 | CRUD de Matérias-Primas (backend) | ✅ |
| RF003 | Associação produto/matéria-prima (backend) | ✅ |
| RF004 | Consulta de sugestão de produção (backend) | ✅ |
| RF005 | Interface CRUD de Produtos (frontend) | ✅ |
| RF006 | Interface CRUD de Matérias-Primas (frontend) | ✅ |
| RF007 | Interface de associação (dentro de Produtos) | ✅ |
| RF008 | Interface de sugestão de produção | ✅ |

### Desejável

| Requisito | Status |
|-----------|--------|
| Testes unitários backend | ✅ 55 testes (JUnit 5 + Mockito) |
| Testes unitários frontend | ✅ 52 testes (Vitest + RTL) |
| Testes de integração (Cypress) | ✅ 16 testes E2E |

---

## Estrutura do Projeto

```
autoflex/
├── autoflex-api/                      # Backend (Quarkus)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/autoflex/
│       │   ├── domain/
│       │   │   ├── model/             # Product, RawMaterial, ProductRawMaterial
│       │   │   ├── port/in/           # Use case interfaces
│       │   │   ├── port/out/          # Repository interfaces
│       │   │   └── exception/         # BusinessException, ResourceNotFoundException
│       │   ├── application/service/   # ProductService, RawMaterialService, etc.
│       │   ├── adapter/
│       │   │   ├── in/rest/           # REST controllers + DTOs
│       │   │   └── out/persistence/   # JPA entities, mappers, repositories
│       │   └── config/                # GlobalExceptionHandler
│       ├── main/resources/
│       │   ├── application.properties
│       │   └── db/migration/          # Flyway (V1__create_tables.sql)
│       └── test/
│           ├── java/com/autoflex/
│           │   ├── application/service/   # Unit tests (Mockito)
│           │   └── adapter/in/rest/       # Integration tests (RestAssured + H2)
│           └── resources/
│               └── application.properties # Test config (H2 in-memory)
├── autoflex-ui/                       # Frontend (React)
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── cypress.config.ts
│   ├── cypress/                       # E2E tests
│   │   ├── e2e/                       # Test specs
│   │   └── support/                   # Custom commands
│   └── src/
│       ├── app/                       # Store, hooks, theme, routes
│       ├── features/
│       │   ├── products/
│       │   │   ├── components/        # ProductPage + tests
│       │   │   ├── store/             # productSlice + tests
│       │   │   ├── services/          # productService
│       │   │   └── types/
│       │   ├── raw-materials/         # (mesma estrutura)
│       │   └── production/            # (mesma estrutura)
│       ├── shared/                    # api.ts, tipos compartilhados
│       ├── test/                      # setup.ts, test-utils.tsx
│       └── layouts/                   # MainLayout
├── docker-compose.yml
├── .gitignore
└── README.md
```

---

## Decisões Técnicas

1. **Clean Architecture no backend**: Permite trocar a camada de persistência ou framework sem alterar regras de negócio.
2. **Feature-Sliced no frontend**: Cada feature é autocontida, facilitando manutenção e escalabilidade.
3. **Flyway**: Versionamento de schema do banco, garantindo consistência entre ambientes.
4. **H2 para testes de integração**: Testes rodam sem dependência de PostgreSQL externo.
5. **Docker multi-stage build**: Imagens finais menores e otimizadas para produção.
6. **GlobalExceptionHandler**: Tratamento centralizado de erros com respostas JSON padronizadas.
7. **Algoritmo Greedy**: Solução eficiente O(P×M) para sugestão de produção.

---

## Sugestões de Melhorias para o Futuro

Se você quiser ir além na entrevista técnica, pode mencionar:
- Code splitting — O bundle JS está com ~600KB. Pode-se usar React.lazy() e Suspense para lazy loading por rota
- Paginação — Os endpoints de listagem retornam todos os registros. Em cenários reais com muitos dados, seria ideal implementar paginação server-side
- Autenticação/Autorização — Não implementada (não é requisito), mas em produção usaria JWT via Quarkus Security
- Cache — O endpoint de sugestão de produção poderia ter um cache com invalidação ao alterar composições ou estoque
- CI/CD — Um GitHub Actions pipeline com: build > testes > lint > Docker build > deploy
- Monitoramento — Quarkus tem suporte nativo a Micrometer para métricas e health checks

## Autor

Jadson Mattos
