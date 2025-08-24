# DDD架构规范设计

## 概述

本设计文档旨在为KingAdmin项目建立标准化的DDD模块化架构。我们将制定严格的包结构规范和ArchUnit架构约束，确保代码质量和架构一致性。

## 技术栈

- **Java 21**
- **Spring Boot 3.5.5**
- **Axon Framework 4.12.1**
- **PostgreSQL数据库**
- **ArchUnit** (用于架构约束测试)
- **Maven构建工具**

## 模块化包结构设计

### 标准包结构规范

```
cn.treedeep.king.admin
├── module/                          # 模块根包
│   ├── account/                     # 账户模块
│   │   ├── domain/                  # 领域层
│   │   │   ├── aggregate/           # 聚合根
│   │   │   │   ├── Account.java
│   │   │   │   └── AccountStatus.java
│   │   │   ├── command/             # 命令对象
│   │   │   │   ├── CreateAccountCommand.java
│   │   │   │   ├── DepositMoneyCommand.java
│   │   │   │   └── ...
│   │   │   ├── event/               # 领域事件
│   │   │   │   ├── AccountCreatedEvent.java
│   │   │   │   ├── MoneyDepositedEvent.java
│   │   │   │   └── ...
│   │   │   ├── query/               # 查询对象
│   │   │   │   ├── FindAccountQuery.java
│   │   │   │   └── ...
│   │   │   └── exception/           # 领域异常
│   │   │       └── AccountBusinessException.java
│   │   ├── application/             # 应用层
│   │   │   ├── service/             # 应用服务
│   │   │   │   ├── AccountApplicationService.java
│   │   │   │   └── AccountQueryService.java
│   │   │   └── projection/          # 事件投影
│   │   │       └── AccountProjection.java
│   │   ├── infrastructure/          # 基础设施层
│   │   │   ├── repository/          # 仓储实现
│   │   │   │   ├── AccountSummaryRepository.java
│   │   │   │   └── TransactionEntryRepository.java
│   │   │   ├── entity/              # JPA实体
│   │   │   │   ├── AccountSummary.java
│   │   │   │   └── TransactionEntry.java
│   │   │   └── config/              # 配置类
│   │   │       └── AccountConfig.java
│   │   └── interfaces/              # 接口层
│   │       ├── web/                 # Web控制器
│   │       │   ├── AccountCommandController.java
│   │       │   └── AccountQueryController.java
│   │       └── dto/                 # 数据传输对象
│   │           ├── request/
│   │           │   ├── CreateAccountRequest.java
│   │           │   └── ...
│   │           └── response/
│   │               ├── AccountResponse.java
│   │               └── ...
│   └── user/                        # 用户模块(新增)
│       ├── domain/                  # 领域层
│       │   ├── aggregate/           # 聚合根
│       │   │   ├── User.java
│       │   │   ├── UserStatus.java
│       │   │   └── UserRole.java
│       │   ├── command/             # 命令对象
│       │   │   ├── CreateUserCommand.java
│       │   │   ├── UpdateUserCommand.java
│       │   │   ├── ActivateUserCommand.java
│       │   │   ├── DeactivateUserCommand.java
│       │   │   └── ChangePasswordCommand.java
│       │   ├── event/               # 领域事件
│       │   │   ├── UserCreatedEvent.java
│       │   │   ├── UserUpdatedEvent.java
│       │   │   ├── UserActivatedEvent.java
│       │   │   ├── UserDeactivatedEvent.java
│       │   │   └── PasswordChangedEvent.java
│       │   ├── query/               # 查询对象
│       │   │   ├── FindUserQuery.java
│       │   │   ├── FindAllUsersQuery.java
│       │   │   ├── FindUsersByRoleQuery.java
│       │   │   └── FindUsersByStatusQuery.java
│       │   └── exception/           # 领域异常
│       │       └── UserBusinessException.java
│       ├── application/             # 应用层
│       │   ├── service/             # 应用服务
│       │   │   ├── UserApplicationService.java
│       │   │   └── UserQueryService.java
│       │   └── projection/          # 事件投影
│       │       └── UserProjection.java
│       ├── infrastructure/          # 基础设施层
│       │   ├── repository/          # 仓储实现
│       │   │   ├── UserSummaryRepository.java
│       │   │   └── UserAuditRepository.java
│       │   ├── entity/              # JPA实体
│       │   │   ├── UserSummary.java
│       │   │   └── UserAudit.java
│       │   └── config/              # 配置类
│       │       └── UserConfig.java
│       └── interfaces/              # 接口层
│           ├── web/                 # Web控制器
│           │   ├── UserCommandController.java
│           │   └── UserQueryController.java
│           └── dto/                 # 数据传输对象
│               ├── request/
│               │   ├── CreateUserRequest.java
│               │   ├── UpdateUserRequest.java
│               │   └── ChangePasswordRequest.java
│               └── response/
│                   ├── UserResponse.java
│                   ├── UserDetailResponse.java
│                   └── UserListResponse.java
├── shared/                          # 共享组件
│   ├── exception/                   # 全局异常处理
│   │   ├── BusinessException.java
│   │   └── GlobalExceptionHandler.java
│   ├── common/                      # 通用组件
│   │   ├── ApiResponse.java
│   │   ├── PageRequest.java
│   │   └── PageResponse.java
│   └── config/                      # 全局配置
│       └── AxonConfig.java
└── KingAdminAxonApplication.java
```

