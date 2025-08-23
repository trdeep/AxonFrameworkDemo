# Axon Framework 演示项目设计文档

## 概述

本项目是一个基于 Spring Boot 和 Axon Framework 的完整演示项目，旨在展示 Axon Framework 的核心功能，包括 CQRS（命令查询职责分离）、事件溯源（Event Sourcing）、聚合（Aggregate）、投影（Projection）等概念的实际应用。

### 演示场景
我们将构建一个**银行账户管理系统**，这是学习 Axon Framework 的经典场景，能够很好地展示事件驱动架构的优势。

### 核心功能
- 账户创建
- 账户存款
- 账户取款
- 账户余额查询
- 账户交易历史查询
- 账户状态管理（激活/冻结）

## 技术架构

### 整体架构图

```mermaid
graph TB
    subgraph "Web Layer"
        A[REST Controllers]
    end
    
    subgraph "Command Side (写操作)"
        B[Command Handlers]
        C[Account Aggregate]
        D[Event Store]
    end
    
    subgraph "Query Side (读操作)"
        E[Query Handlers]
        F[Account Projection]
        G[Query Database]
    end
    
    subgraph "Infrastructure"
        H[JPA Repository]
        I[H2 Database]
        J[Axon Server]
    end
    
    A --> B
    A --> E
    B --> C
    C --> D
    D --> J
    J --> F
    F --> G
    E --> G
    G --> H
    H --> I
```

### CQRS 架构设计

#### 命令侧（Command Side）
负责处理业务逻辑和状态变更：
- **Command**: 表示用户意图的消息
- **Command Handler**: 处理命令的业务逻辑
- **Aggregate**: 业务聚合根，封装业务规则
- **Event**: 聚合产生的领域事件

#### 查询侧（Query Side）
负责数据查询和展示：
- **Query**: 查询请求消息
- **Query Handler**: 处理查询逻辑
- **Projection**: 事件投影，构建查询视图
- **Query Model**: 优化的查询数据模型

## 领域模型设计

### 聚合设计

#### Account Aggregate
```mermaid
classDiagram
    class Account {
        -String accountId
        -String accountNumber
        -String holderName
        -BigDecimal balance
        -AccountStatus status
        +createAccount(CreateAccountCommand)
        +deposit(DepositMoneyCommand)
        +withdraw(WithdrawMoneyCommand)
        +freeze(FreezeAccountCommand)
        +activate(ActivateAccountCommand)
    }
    
    class AccountStatus {
        <<enumeration>>
        ACTIVE
        FROZEN
        CLOSED
    }
    
    Account --> AccountStatus
```

### 命令设计

| 命令类型 | 描述 | 参数 |
|---------|------|------|
| CreateAccountCommand | 创建账户 | accountId, accountNumber, holderName, initialDeposit |
| DepositMoneyCommand | 存款 | accountId, amount |
| WithdrawMoneyCommand | 取款 | accountId, amount |
| FreezeAccountCommand | 冻结账户 | accountId |
| ActivateAccountCommand | 激活账户 | accountId |

### 事件设计

| 事件类型 | 描述 | 数据字段 |
|---------|------|---------|
| AccountCreatedEvent | 账户已创建 | accountId, accountNumber, holderName, initialBalance |
| MoneyDepositedEvent | 已存款 | accountId, amount, newBalance |
| MoneyWithdrawnEvent | 已取款 | accountId, amount, newBalance |
| AccountFrozenEvent | 账户已冻结 | accountId |
| AccountActivatedEvent | 账户已激活 | accountId |

### 查询设计

| 查询类型 | 描述 | 参数 | 返回值 |
|---------|------|------|-------|
| FindAccountQuery | 查找账户信息 | accountId | AccountSummary |
| FindAllAccountsQuery | 查找所有账户 | - | List&lt;AccountSummary&gt; |
| FindTransactionHistoryQuery | 查找交易历史 | accountId | List&lt;TransactionEntry&gt; |

## 数据模型设计

### 查询侧数据模型

#### AccountSummary (账户摘要)
```mermaid
erDiagram
    AccountSummary {
        string account_id PK
        string account_number
        string holder_name
        decimal balance
        string status
        datetime created_at
        datetime updated_at
    }
```

#### TransactionEntry (交易记录)
```mermaid
erDiagram
    TransactionEntry {
        string id PK
        string account_id FK
        string transaction_type
        decimal amount
        decimal balance_after
        datetime timestamp
        string description
    }
    
    TransactionEntry ||--o{ AccountSummary : belongs_to
```

## API 接口设计

### REST API 规范

#### 命令 API (POST)

| 端点 | 方法 | 描述 | 请求体 |
|------|------|------|-------|
| /api/accounts | POST | 创建账户 | CreateAccountRequest |
| /api/accounts/{id}/deposit | POST | 存款 | DepositRequest |
| /api/accounts/{id}/withdraw | POST | 取款 | WithdrawRequest |
| /api/accounts/{id}/freeze | POST | 冻结账户 | - |
| /api/accounts/{id}/activate | POST | 激活账户 | - |

#### 查询 API (GET)

| 端点 | 方法 | 描述 | 响应 |
|------|------|------|------|
| /api/accounts | GET | 获取所有账户 | List&lt;AccountResponse&gt; |
| /api/accounts/{id} | GET | 获取账户详情 | AccountResponse |
| /api/accounts/{id}/transactions | GET | 获取交易历史 | List&lt;TransactionResponse&gt; |

### 请求/响应模型

#### CreateAccountRequest
```json
{
  "accountNumber": "ACC001",
  "holderName": "张三",
  "initialDeposit": 1000.00
}
```

#### DepositRequest / WithdrawRequest
```json
{
  "amount": 500.00
}
```

#### AccountResponse
```json
{
  "accountId": "uuid",
  "accountNumber": "ACC001",
  "holderName": "张三",
  "balance": 1500.00,
  "status": "ACTIVE",
  "createdAt": "2024-01-01T10:00:00Z",
  "updatedAt": "2024-01-01T11:00:00Z"
}
```

## 组件架构设计

### 包结构规划

```
cn.treedeep.king.admin
├── aggregate
│   └── Account.java
├── command
│   ├── CreateAccountCommand.java
│   ├── DepositMoneyCommand.java
│   ├── WithdrawMoneyCommand.java
│   ├── FreezeAccountCommand.java
│   └── ActivateAccountCommand.java
├── event
│   ├── AccountCreatedEvent.java
│   ├── MoneyDepositedEvent.java
│   ├── MoneyWithdrawnEvent.java
│   ├── AccountFrozenEvent.java
│   └── AccountActivatedEvent.java
├── query
│   ├── FindAccountQuery.java
│   ├── FindAllAccountsQuery.java
│   └── FindTransactionHistoryQuery.java
├── projection
│   ├── AccountProjection.java
│   └── TransactionProjection.java
├── controller
│   ├── AccountCommandController.java
│   └── AccountQueryController.java
├── dto
│   ├── request/
│   └── response/
├── entity
│   ├── AccountSummary.java
│   └── TransactionEntry.java
├── repository
│   ├── AccountSummaryRepository.java
│   └── TransactionEntryRepository.java
├── exception
│   └── BusinessException.java
└── config
    └── AxonConfig.java
```

### 核心组件关系图

```mermaid
graph TB
    subgraph "Controllers"
        ACC[AccountCommandController]
        AQC[AccountQueryController]
    end
    
    subgraph "Command Side"
        AGG[Account Aggregate]
        CMD[Commands]
        EVT[Events]
    end
    
    subgraph "Query Side"
        PROJ[AccountProjection]
        QRY[Queries]
        ENT[JPA Entities]
        REPO[JPA Repositories]
    end
    
    subgraph "Infrastructure"
        ES[Event Store]
        DB[H2 Database]
    end
    
    ACC --> CMD
    CMD --> AGG
    AGG --> EVT
    EVT --> ES
    EVT --> PROJ
    PROJ --> ENT
    ENT --> REPO
    REPO --> DB
    
    AQC --> QRY
    QRY --> REPO
```

## 业务流程设计

### 创建账户流程

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant CommandGateway
    participant Account
    participant EventStore
    participant Projection
    participant Database
    
    Client->>Controller: POST /api/accounts
    Controller->>CommandGateway: send(CreateAccountCommand)
    CommandGateway->>Account: handle(CreateAccountCommand)
    Account->>Account: validate business rules
    Account->>EventStore: apply(AccountCreatedEvent)
    EventStore->>Projection: on(AccountCreatedEvent)
    Projection->>Database: save(AccountSummary)
    Controller->>Client: 201 Created
```

### 存款操作流程

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant CommandGateway
    participant Account
    participant EventStore
    participant Projection
    participant Database
    
    Client->>Controller: POST /api/accounts/{id}/deposit
    Controller->>CommandGateway: send(DepositMoneyCommand)
    CommandGateway->>Account: handle(DepositMoneyCommand)
    Account->>Account: validate amount > 0
    Account->>Account: calculate new balance
    Account->>EventStore: apply(MoneyDepositedEvent)
    EventStore->>Projection: on(MoneyDepositedEvent)
    Projection->>Database: update balance & save transaction
    Controller->>Client: 200 OK
```

### 取款操作流程

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant CommandGateway
    participant Account
    participant EventStore
    participant Projection
    participant Database
    
    Client->>Controller: POST /api/accounts/{id}/withdraw
    Controller->>CommandGateway: send(WithdrawMoneyCommand)
    CommandGateway->>Account: handle(WithdrawMoneyCommand)
    Account->>Account: validate sufficient balance
    Account->>Account: validate account not frozen
    Account->>Account: calculate new balance
    Account->>EventStore: apply(MoneyWithdrawnEvent)
    EventStore->>Projection: on(MoneyWithdrawnEvent)
    Projection->>Database: update balance & save transaction
    Controller->>Client: 200 OK
```

## 配置和依赖

### 所需依赖添加

需要在 `pom.xml` 中添加以下依赖：

```xml
<!-- JPA and H2 Database -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

### 应用配置

`application.properties` 配置：

```properties
# Application Info
spring.application.name=KingAdmin-Axon

# H2 Database Configuration
spring.datasource.url=jdbc:h2:mem:axon-demo
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# H2 Console (for development)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Axon Configuration
axon.serializer.general=jackson
axon.serializer.events=jackson
axon.serializer.messages=jackson

# Server Configuration
server.port=8080

# Logging Configuration
logging.level.cn.treedeep.king.admin=DEBUG
logging.level.org.axonframework=INFO
```

## 测试策略

### 单元测试设计

#### 聚合测试
使用 Axon Test 框架测试聚合行为：
- 测试命令处理逻辑
- 验证事件产生
- 验证业务规则

#### 投影测试
测试事件处理和数据投影：
- 测试事件监听器
- 验证数据库更新
- 测试查询处理器

### 集成测试设计

#### API 集成测试
- 测试完整的命令-查询流程
- 验证事件的端到端处理
- 测试异常场景处理

### 测试场景规划

| 测试场景 | 测试类型 | 验证点 |
|---------|---------|--------|
| 创建账户成功 | 单元+集成 | 聚合状态、事件产生、投影更新 |
| 存款成功 | 单元+集成 | 余额计算、事件产生、交易记录 |
| 取款余额不足 | 单元 | 业务规则验证、异常抛出 |
| 冻结账户后取款 | 单元 | 状态验证、操作拒绝 |
| 查询账户信息 | 集成 | 数据一致性、查询性能 |

## 演示和验证

### 启动和访问

1. **启动应用**
   ```bash
   mvn spring-boot:run
   ```

2. **访问 H2 控制台**
   - URL: http://localhost:8080/h2-console
   - JDBC URL: jdbc:h2:mem:axon-demo
   - 用户名: sa
   - 密码: (空)

3. **API 测试示例**

   创建账户：
   ```bash
   curl -X POST http://localhost:8080/api/accounts \
   -H "Content-Type: application/json" \
   -d '{"accountNumber":"ACC001","holderName":"张三","initialDeposit":1000}'
   ```

   存款：
   ```bash
   curl -X POST http://localhost:8080/api/accounts/{accountId}/deposit \
   -H "Content-Type: application/json" \
   -d '{"amount":500}'
   ```

   查询账户：
   ```bash
   curl http://localhost:8080/api/accounts/{accountId}
   ```

### 验证要点

1. **CQRS 分离验证**
   - 命令操作和查询操作完全分离
   - 写操作通过聚合处理
   - 读操作通过投影查询

2. **事件溯源验证**
   - 查看 H2 数据库中的事件存储表
   - 验证事件的序列化和反序列化
   - 确认事件驱动的状态重建

3. **最终一致性验证**
   - 命令执行后立即查询可能看不到最新状态
   - 通过事件异步更新查询侧数据
   - 验证数据的最终一致性

### 学习要点

通过这个演示项目，您将学习到：
- Axon Framework 的核心概念和组件
- CQRS 架构模式的实际应用
- 事件溯源的实现方式
- 聚合的设计和实现
- 事件驱动架构的优势和挑战
- Spring Boot 与 Axon Framework 的集成方式