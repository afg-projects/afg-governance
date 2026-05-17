# AFG Governance

服务治理服务 - AFG 企业级应用平台的服务治理模块。

## 技术栈

- Java 25
- Spring Boot 4.0.6
- gRPC
- AFG Framework 1.0.0-SNAPSHOT

## 构建命令

```bash
./gradlew build          # 构建
./gradlew test           # 运行测试
./gradlew bootJar        # 生成可执行 JAR
```

## 运行

```bash
./gradlew bootRun
# 或
java -jar build/libs/afg-governance-1.0.0-SNAPSHOT.jar
```

## 配置

服务端口：
- HTTP: 8085 (context-path: /gov)
- gRPC: 9090

## 功能

- 配置管理（配置组、配置项、配置值）
- 配置历史追踪
- 配置快照
- gRPC 服务接口