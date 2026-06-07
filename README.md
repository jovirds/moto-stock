# Moto-Stock

Moto-Stock e um sistema fullstack para gestao de estoque, catalogo, clientes, fornecedores, usuarios, autenticacao e vendas de uma loja de motos, pecas e produtos.

O projeto e dividido em:

- `back`: API REST em Java com Spring Boot.
- `front`: aplicacao web em React, Vite e TypeScript.
- `docker-compose.yml`: ambiente completo com PostgreSQL, backend e frontend.

## Sumario

- [Stack](#stack)
- [Funcionalidades](#funcionalidades)
- [Arquitetura](#arquitetura)
- [Regras de Negocio Protegidas](#regras-de-negocio-protegidas)
- [Como Rodar com Docker](#como-rodar-com-docker)
- [Como Rodar Localmente](#como-rodar-localmente)
- [Variaveis de Ambiente](#variaveis-de-ambiente)
- [Autenticacao e Permissoes](#autenticacao-e-permissoes)
- [Endpoints Principais](#endpoints-principais)
- [Swagger](#swagger)
- [Comandos Uteis](#comandos-uteis)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Troubleshooting](#troubleshooting)

## Stack

### Backend

- Java 21
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA
- Hibernate
- PostgreSQL
- Spring Security
- JWT
- Bean Validation
- MapStruct
- Lombok
- Springdoc OpenAPI/Swagger
- Maven

### Frontend

- React 19
- Vite
- TypeScript
- Tailwind CSS
- shadcn/ui
- Axios
- React Router
- Recharts
- Lucide React

### Infraestrutura

- Docker
- Docker Compose
- PostgreSQL 16
- Nginx para servir o frontend em producao

## Funcionalidades

- Login com JWT.
- Registro de usuario.
- Rotas protegidas no frontend.
- Cadastro e listagem de produtos.
- Cadastro, edicao, listagem e exclusao de categorias.
- Cadastro, edicao, listagem e exclusao de fornecedores.
- Cadastro, edicao, listagem e exclusao de clientes.
- Registro de vendas.
- Cancelamento de vendas.
- Movimentacoes de estoque por entrada e saida.
- Baixa automatica de estoque ao realizar venda.
- Estorno automatico de estoque ao cancelar venda.
- Relatorios com dados reais vindos da API.
- Swagger com autenticacao Bearer.

## Arquitetura

O backend segue organizacao modular:

```text
back/src/main/java/dev/gui/moto_stock
├── core
│   ├── common
│   ├── config
│   ├── exception
│   └── security
└── modules
    ├── catalog
    ├── inventory
    ├── partner
    ├── sales
    └── user
```

Padrao usado nos modulos:

- `controller`: endpoints REST.
- `service`: orquestracao das regras e transacoes.
- `ensurer`: validacoes de existencia e regras de dominio.
- `repository`: acesso ao banco via Spring Data JPA.
- `entity`: entidades JPA.
- `dto/request`: payloads de entrada.
- `dto/response`: payloads de saida.
- `mapper`: conversao entre DTO e entidade.

O frontend esta organizado por paginas, servicos, tipos e componentes:

```text
front/src
├── components
├── hooks
├── lib
├── pages
├── services
└── types
```

## Regras de Negocio Protegidas

### Produtos

- Produto possui SKU e codigo de barras unicos.
- Produto deve ter categoria existente.
- Produto deve ter fornecedor existente.
- `salePrice` deve ser maior que zero.
- `costPrice` deve ser maior que zero.
- Estoque inicial e estoque minimo nao podem ser negativos.
- Produto excluido fica inativo por exclusao logica.
- Listagem geral de produtos retorna apenas produtos ativos.
- Estoque nao pode ser alterado diretamente pelo cadastro do produto; alteracoes devem passar por movimentacoes de estoque.

### Estoque

- Movimentacao exige produto, tipo, quantidade e observacao.
- Quantidade de movimentacao deve ser maior que zero.
- Saida de estoque valida saldo suficiente.
- Entrada soma no estoque do produto.
- Saida subtrai do estoque do produto.
- Movimentacao registra o usuario responsavel autenticado.

### Vendas

- Venda deve conter ao menos um item.
- Item de venda exige produto e quantidade maior que zero.
- Produto inativo nao pode ser vendido.
- Venda gera movimentacao de saida no estoque.
- Cancelamento de venda gera movimentacao de entrada para estorno.
- Venda cancelada nao pode ser cancelada novamente.
- Usuario responsavel pela venda e pelo cancelamento vem do token JWT, nao do payload enviado pelo cliente.

### Categorias, Fornecedores e Clientes

- Categoria nao pode ser excluida se possuir produtos vinculados.
- Fornecedor nao pode ser excluido se possuir produtos vinculados.
- Cliente nao pode ser excluido se possuir vendas vinculadas.
- CPF e email de cliente sao unicos.
- CNPJ de fornecedor e unico.

### Erros

- Erros de validacao retornam resposta padronizada.
- Recurso inexistente retorna `404`.
- Violacao de regra de negocio retorna `400`.
- Falha de autenticacao retorna `401`.
- Violacao de integridade do banco retorna `409`.

## Como Rodar com Docker

Requisitos:

- Docker
- Docker Compose

Na raiz do projeto, execute:

```bash
docker compose up --build
```

Servicos:

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- PostgreSQL: `localhost:5432`

Para parar:

```bash
docker compose down
```

Para parar e remover o volume do banco:

```bash
docker compose down -v
```

Atencao: remover o volume apaga os dados locais do PostgreSQL usado pelo Docker.

## Como Rodar Localmente

### Banco de dados

Suba um PostgreSQL local com:

- database: `moto_stock`
- usuario: `postgres`
- senha: `admin`
- porta: `5432`

Ou use apenas o banco do Docker:

```bash
docker compose up postgres
```

### Backend

Entre na pasta do backend:

```bash
cd back
```

Compile:

```bash
mvn -DskipTests compile
```

Rode:

```bash
mvn spring-boot:run
```

A API ficara disponivel em:

```text
http://localhost:8080
```

### Frontend

Entre na pasta do frontend:

```bash
cd front
```

Instale as dependencias:

```bash
npm install
```

Rode em desenvolvimento:

```bash
npm run dev
```

O frontend ficara disponivel em:

```text
http://localhost:5173
```

## Variaveis de Ambiente

### Backend

O backend carrega variaveis de `.env` na raiz ou em `back/.env`.

Exemplo:

```env
SERVER_PORT=8080

DB_URL=jdbc:postgresql://localhost:5432/moto_stock
DB_USERNAME=postgres
DB_PASSWORD=admin

JPA_DDL_AUTO=update
JPA_SHOW_SQL=true

JWT_SECRET=MotoStockSuperSecretKeyParaJWTComPeloMenos32CaracteresDeTamanho
JWT_EXPIRATION_MILLISECONDS=86400000

FRONTEND_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
```

Variaveis usadas:

| Variavel | Descricao | Padrao |
| --- | --- | --- |
| `SERVER_PORT` | Porta da API | `8080` |
| `DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/moto_stock` |
| `DB_USERNAME` | Usuario do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | `admin` |
| `JPA_DDL_AUTO` | Estrategia de schema do Hibernate | `update` |
| `JPA_SHOW_SQL` | Exibe SQL no console | `true` |
| `JWT_SECRET` | Chave usada para assinar JWT | valor default de desenvolvimento |
| `JWT_EXPIRATION_MILLISECONDS` | Duracao do token em ms | `86400000` |
| `FRONTEND_ALLOWED_ORIGINS` | Origens permitidas no CORS | `http://localhost:5173,http://localhost:3000` |

### Frontend

O frontend usa `front/.env`.

Exemplo:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

No Docker, o build do frontend recebe:

```text
VITE_API_BASE_URL=http://localhost:8080/api
```

## Autenticacao e Permissoes

### Login

Endpoint:

```http
POST /api/auth/login
```

Payload:

```json
{
  "email": "admin@email.com",
  "password": "123456"
}
```

Resposta:

```json
{
  "token": "...",
  "type": "Bearer"
}
```

O frontend salva o token no `localStorage` usando a chave:

```text
auth_token
```

As proximas requisicoes enviam:

```http
Authorization: Bearer <token>
```

### Registro

Endpoint:

```http
POST /api/auth/register
```

O registro publico cria usuario com role `EMPLOYEE`.

### Roles

Roles existentes:

- `ADMIN`
- `MANAGER`
- `EMPLOYEE`

Permissoes configuradas:

| Recurso | Permissao |
| --- | --- |
| `/api/auth/**` | Publico |
| Swagger/OpenAPI | Publico |
| `GET /api/products/**` | Publico |
| `POST/PUT/DELETE /api/products/**` | `ADMIN`, `MANAGER` |
| `/api/categories/**` | `ADMIN`, `MANAGER` |
| `/api/suppliers/**` | `ADMIN`, `MANAGER` |
| `/api/stock-movements/**` | `ADMIN`, `MANAGER` |
| `/api/customers/**` | `ADMIN`, `MANAGER`, `EMPLOYEE` |
| `/api/sales/**` | `ADMIN`, `MANAGER`, `EMPLOYEE` |
| `/api/users/**` | `ADMIN` |
| Demais rotas | Usuario autenticado |

## Endpoints Principais

Base URL local:

```text
http://localhost:8080/api
```

### Autenticacao

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/auth/register` | Registra usuario |
| `POST` | `/auth/login` | Autentica usuario |

### Usuarios

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/users` | Cria usuario |
| `GET` | `/users` | Lista usuarios |
| `GET` | `/users/{id}` | Busca usuario por ID |

### Produtos

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/products` | Cria produto |
| `GET` | `/products` | Lista produtos ativos |
| `GET` | `/products/{id}` | Busca produto por ID |
| `GET` | `/products/low-stock` | Lista produtos com estoque baixo |
| `GET` | `/products/category/{categoryId}` | Lista produtos por categoria |
| `PUT` | `/products/{id}` | Atualiza produto |
| `DELETE` | `/products/{id}` | Inativa produto |

### Categorias

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/categories` | Cria categoria |
| `GET` | `/categories` | Lista categorias |
| `GET` | `/categories/{id}` | Busca categoria por ID |
| `GET` | `/categories/name/{name}` | Busca categoria por nome |
| `PUT` | `/categories/{id}` | Atualiza categoria |
| `DELETE` | `/categories/{id}` | Exclui categoria se nao possuir produtos |

### Fornecedores

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/suppliers` | Cria fornecedor |
| `GET` | `/suppliers` | Lista fornecedores |
| `GET` | `/suppliers/{supplierId}` | Busca fornecedor por ID |
| `PUT` | `/suppliers/{supplierId}` | Atualiza fornecedor |
| `DELETE` | `/suppliers/{supplierId}` | Exclui fornecedor se nao possuir produtos |

### Clientes

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/customers` | Cria cliente |
| `GET` | `/customers` | Lista clientes |
| `GET` | `/customers/{id}` | Busca cliente por ID |
| `GET` | `/customers/cpf/{cpf}` | Busca cliente por CPF |
| `PUT` | `/customers/{id}` | Atualiza cliente |
| `DELETE` | `/customers/{id}` | Exclui cliente se nao possuir vendas |

### Estoque

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/stock-movements` | Cria movimentacao de estoque |
| `GET` | `/stock-movements` | Lista movimentacoes |
| `GET` | `/stock-movements/{id}` | Busca movimentacao por ID |
| `GET` | `/stock-movements/product/{productId}` | Lista movimentacoes por produto |

Tipos de movimento:

- `ENTRY`: entrada de estoque.
- `EXIT`: saida de estoque.

### Vendas

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/sales` | Cria venda |
| `GET` | `/sales` | Lista vendas |
| `GET` | `/sales/{id}` | Busca venda por ID |
| `GET` | `/sales/customer/{customerId}` | Lista vendas por cliente |
| `GET` | `/sales/user/{userId}` | Lista vendas por usuario |
| `PATCH` | `/sales/{id}/cancel` | Cancela venda e estorna estoque |

## Swagger

Com o backend rodando, acesse:

```text
http://localhost:8080/swagger-ui.html
```

Para testar endpoints protegidos:

1. Faca login em `/api/auth/login`.
2. Copie o token retornado.
3. Clique em `Authorize`.
4. Informe:

```text
Bearer <token>
```

## Comandos Uteis

### Backend

```bash
cd back
mvn -DskipTests compile
mvn test
mvn spring-boot:run
```

### Frontend

```bash
cd front
npm install
npm run dev
npm run build
npm run lint
```

### Docker

```bash
docker compose up --build
docker compose down
docker compose down -v
```

## Estrutura do Projeto

```text
.
├── back
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/dev/gui/moto_stock
├── front
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── src
├── docker-compose.yml
└── README.md
```

## Troubleshooting

### Frontend nao conecta no backend

Confira `front/.env`:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

Tambem verifique se o backend esta rodando em `http://localhost:8080`.

### Erro de CORS

Confira a variavel do backend:

```env
FRONTEND_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
```

### Banco nao conecta

Verifique se o PostgreSQL esta rodando e se as credenciais batem com:

```env
DB_URL=jdbc:postgresql://localhost:5432/moto_stock
DB_USERNAME=postgres
DB_PASSWORD=admin
```

No Docker, o backend usa:

```env
DB_URL=jdbc:postgresql://postgres:5432/moto_stock
```

### Swagger retorna 401 em endpoints protegidos

Use o botao `Authorize` e informe:

```text
Bearer <token>
```

### Produto nao aparece na listagem

A listagem geral retorna apenas produtos ativos. Se um produto foi excluido, ele fica com `isActive=false`.

### Nao consigo excluir categoria, fornecedor ou cliente

O sistema bloqueia exclusao quando existem vinculos:

- Categoria com produtos.
- Fornecedor com produtos.
- Cliente com vendas.

Essa regra preserva o historico e evita erro de integridade no banco.

## Observacoes de Desenvolvimento

- Evite alterar estoque diretamente pelo cadastro de produto.
- Use movimentacoes de estoque para entrada, saida e ajustes.
- Vendas baixam estoque automaticamente.
- Cancelamentos de venda estornam estoque automaticamente.
- Nao versionar arquivos `.env` reais.
- Em producao, configure um `JWT_SECRET` forte e diferente do valor de desenvolvimento.
