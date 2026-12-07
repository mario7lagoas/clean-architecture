# Wishlist - Clean Architecture

API REST para gerenciar listas de desejos de clientes. O projeto separa domínio, aplicação, interfaces e infraestrutura, e permite executar com H2, PostgreSQL ou MongoDB.

## 1. Visão geral

Os recursos disponíveis são:

- adicionar e remover produtos da lista;
- remover toda a lista de um cliente;
- listar os produtos da lista;
- adicionar e consultar uma nota de cada produto.

A aplicação usa o padrão de Arquitetura Limpa:

```text
interfaces/api       DTOs expostos pela API
infrastructure/web   controller REST e tratamento de excecoes
application          casos de uso e contratos da aplicacao
domain               entidades, value objects e regras de negocio
infrastructure       adaptadores para H2, PostgreSQL e MongoDB
```

## 2. Tecnologias usadas

| Tecnologia | Versao usada |
|---|---|
| Java | 25 |
| Spring Boot | 4.2.0 |
| Maven Wrapper | Maven 3.10.2 |
| MapStruct | 1.5.5.Final |
| PostgreSQL | 16 Alpine |
| MongoDB | latest |
| H2 | 2.4.240 |
| Docker Compose | formato Compose utilizado pelo projeto |
| JUnit 5 e Cucumber | testes unitarios e BDD |
| JaCoCo | cobertura de codigo |

## 3. Pre-requisitos

Instale e confirme:

- **JDK 25** e a variável `JAVA_HOME`;
- **Git**;
- **Docker Desktop** com o recurso Docker Compose habilitado;
- opcionalmente, **Maven 3.10.2** ou superior. Como o projeto inclui o Maven Wrapper, Maven global nao é obrigatório.

No PowerShell:

```powershell
java -version
docker --version
docker compose version
```

## 4. Instalar dependencias

Abra o terminal na raiz do repositorio e entre no módulo:

```powershell
cd D:\estudo\projeto\workspace\arquitetura-limpa
cd wishlist
```

No Windows, instale/resolva as dependencias pelo wrapper sem Maven global:

```powershell
.\mvnw.cmd dependency:resolve
```

Com Maven global instalado, o equivalente é:

```powershell
mvn dependency:resolve
```

O Maven baixara automaticamente todas as dependencias declaradas em `pom.xml` na primeira compilacao.

## 5. Compilar e executar o Docker Compose

Na pasta `wishlist`, gere o pacote sem executar os testes:

```powershell
mvn clean package -DskipTests
```

Ou, para usar o wrapper:

```powershell
.\mvnw.cmd clean package -DskipTests
```

Depois, inicie PostgreSQL e MongoDB definidos em `docker-compose.yml`:

```powershell
docker-compose -f docker-compose.yml up -d
```

Se o comando `docker-compose` nao estiver disponível no ambiente, use a sintaxe moderna:

```powershell
docker compose -f docker-compose.yml up -d
```

Verifique os containers:

```powershell
docker-compose -f docker-compose.yml ps
```

Servicos disponibilizados:

| Servico | Endereco local |
|---|---|
| PostgreSQL | `localhost:5433` |
| MongoDB | `localhost:27017` |

Credenciais do PostgreSQL configuradas no Compose:

- banco: `wishlist`;
- usuario: `wishlist`;
- senha: `wishlist`.

Para derrubar os containers:

```powershell
docker-compose -f docker-compose.yml down
```

## 6. Passo a passo exato de execucao no terminal

### Opcao A: executar com H2

Esta opcao nao exige Docker.

```powershell
cd D:\estudo\projeto\workspace\arquitetura-limpa\wishlist

.\mvnw.cmd clean package -DskipTests

java -jar .\target\wishlist-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2
```

A API ficará disponível em `http://localhost:8080`. O console H2 será iniciado na porta `8082`.

### Opcao B: executar com PostgreSQL

```powershell
cd D:\estudo\projeto\workspace\arquitetura-limpa\wishlist

.\mvnw.cmd clean package -DskipTests
docker-compose -f docker-compose.yml up -d postgres

java -jar .\target\wishlist-0.0.1-SNAPSHOT.jar `
  --spring.profiles.active=postgres `
  --spring.datasource.password=wishlist
```

Antes da primeira execucao, crie as tabelas no banco `wishlist`. O projeto possui `CreateDatabasePostgres.sql` na raiz do repositorio. Execute-o com a ferramenta PostgreSQL de sua preferencia, selecionando o banco `wishlist`; a instrucao SQL também cria a base e as tabelas.

### Opcao C: executar com MongoDB

```powershell
cd D:\estudo\projeto\workspace\arquitetura-limpa\wishlist

.\mvnw.cmd clean package -DskipTests
docker-compose -f docker-compose.yml up -d mongo

java -jar .\target\wishlist-0.0.1-SNAPSHOT.jar --spring.profiles.active=mongo
```

### Executar com o Spring Boot Maven Plugin

H2:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=h2"
```

PostgreSQL:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=postgres --spring.datasource.password=wishlist"
```

MongoDB:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mongo"
```

### Testar um endpoint

Adicionar produto:

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/wishlists/1/products/102"
```

Listar produtos:

```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/wishlists/1/products"
```

Adicionar nota:

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/wishlists/1/products/102/notes" `
  -ContentType "text/plain" `
  -Body "Produto favorito"
```

Importe `WishLists.postman_collection.json` no Postman para executar todos os endpoints.

## Endpoints da API

| Metodo | Caminho | Resposta |
|---|---|---|
| `POST` | `/api/wishlists/{customerId}/products/{productId}` | 201 Created |
| `DELETE` | `/api/wishlists/{customerId}/products/{productId}` | 204 No Content |
| `DELETE` | `/api/wishlists/{customerId}` | 204 No Content |
| `GET` | `/api/wishlists/{customerId}/products` | 200 + IDs e notas |
| `POST` | `/api/wishlists/{customerId}/products/{productId}/notes` | 200 OK |
| `GET` | `/api/wishlists/{customerId}/products/{productId}/notes` | 200 + texto da nota |

O limite padrao de produtos por lista é obtido pela propriedade `wishlist.maxProducts` ou usa o valor padrao `6`.

## Diagrama de Sequencia

```mermaid
sequenceDiagram
    actor Cliente
    participant Controller as WishlistController
    participant UseCase as WishlistUseCaseImpl
    participant Domain as Wishlist
    participant Repository as WishlistRepository
    participant Banco as H2 / PostgreSQL / MongoDB

    Cliente->>Controller: POST /api/wishlists/{customerId}/products/{productId}
    Controller->>UseCase: addProduct(customerId, productId)
    UseCase->>Repository: findByCustomerId(customerId)
    Repository->>Banco: consultar wishlist
    Banco-->>Repository: Wishlist ou vazio
    Repository-->>UseCase: Optional<Wishlist>
    UseCase->>Domain: validar limite e produto duplicado
    Domain-->>UseCase: validacoes concluidas
    UseCase->>Repository: save(wishlist)
    Repository->>Banco: persistir wishlist
    Banco-->>Repository: sucesso
    Repository-->>UseCase: sucesso
    UseCase-->>Controller: void
    Controller-->>Cliente: 201 Created
```

## Diagrama de Componentes

```mermaid
flowchart LR
    Client[Cliente / Postman]

    subgraph Interface["Interfaces"]
        DTO[DTOs da API]
    end

    subgraph InfraWeb["Infraestrutura Web"]
        Controller[WishlistController]
        Handler[GlobalExceptionHandler]
    end

    subgraph App["Aplicacao"]
        UseCaseInterface[WishlistUseCase]
        UseCaseImpl[WishlistUseCaseImpl]
        ProductsDTO[ProductsResponse]
        Props[WishlistPropertiesProvider]
    end

    subgraph Domain["Dominio"]
        Wishlist[Wishlist]
        ProductId[ProductId]
        RepoInterface[WishlistRepository]
        ConfigInterface[ConfigPropertyRepository]
    end

    subgraph Persistence["Adaptadores de Persistencia"]
        H2[H2 Repository]
        Postgres[PostgreSQL Repository]
        Mongo[MongoDB Repository]
    end

    H2DB[(H2)]
    PG[(PostgreSQL)]
    MongoDB[(MongoDB)]

    Client --> Controller
    Controller --> UseCaseInterface
    UseCaseInterface -. implementado por .-> UseCaseImpl
    UseCaseImpl --> Props
    UseCaseImpl --> RepoInterface
    UseCaseImpl --> Wishlist
    Wishlist --> ProductId
    RepoInterface -. implementado por .-> H2
    RepoInterface -. implementado por .-> Postgres
    RepoInterface -. implementado por .-> Mongo
    Props --> ConfigInterface
    H2 --> H2DB
    Postgres --> PG
    Mongo --> MongoDB
    Controller --> DTO
    UseCaseImpl --> ProductsDTO
    Controller --> Handler
```

## Diagrama de Classes

```mermaid
classDiagram
    class WishlistController {
        +addProduct(customerId, productId)
        +removeProduct(customerId, productId)
        +removeCustomerWishlist(customerId)
        +getAllProducts(customerId)
        +addNoteToProduct(customerId, productId, note)
        +getNoteForProduct(customerId, productId)
    }

    class WishlistUseCase {
        <<interface>>
        +addProduct(customerId, productId)
        +removeProduct(customerId, productId)
        +removeCustomerWishlist(customerId)
        +getAllProducts(customerId)
        +addNoteToProduct(customerId, productId, note)
        +getNoteForProduct(customerId, productId)
    }

    class WishlistUseCaseImpl {
        -WishlistRepository wishlistRepository
        -WishlistPropertiesProvider wishlistPropertiesProvider
        +addProduct(customerId, productId)
        +removeProduct(customerId, productId)
        +removeCustomerWishlist(customerId)
        +getAllProducts(customerId)
        +addNoteToProduct(customerId, productId, note)
        +getNoteForProduct(customerId, productId)
    }

    class Wishlist {
        -String id
        -String customerId
        -Set~ProductId~ productIds
        -Map~ProductId,String~ productNotes
        +canAddProduct(maxProducts)
        +containsProduct(productId)
        +addNoteToProduct(productId, note)
        +getNote(productId)
    }

    class ProductId {
        <<record>>
        -String value
        +toString()
    }

    class WishlistRepository {
        <<interface>>
        +findByCustomerId(customerId)
        +save(wishlist)
        +deleteByCustomerId(customerId)
    }

    class WishlistPropertiesProvider {
        <<interface>>
        +getMaxProducts()
    }

    class WishlistPropertiesProviderImpl {
        -ConfigPropertyRepository configRepo
        +getMaxProducts()
    }

    class ConfigPropertyRepository {
        <<interface>>
        +findValueByKey(key)
    }

    WishlistController --> WishlistUseCase
    WishlistUseCase <|.. WishlistUseCaseImpl
    WishlistUseCaseImpl --> WishlistRepository
    WishlistUseCaseImpl --> WishlistPropertiesProvider
    WishlistUseCaseImpl --> Wishlist
    Wishlist o-- ProductId
    WishlistPropertiesProvider <|.. WishlistPropertiesProviderImpl
    WishlistPropertiesProviderImpl --> ConfigPropertyRepository
```
