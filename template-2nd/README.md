# Ecommerce Multi-Module Spring Boot

## Cấu trúc project

```
ecommerce-parent/
├── buildSrc/                    ← Quản lý version tập trung
│   └── src/main/kotlin/
│       └── Dependencies.kt
│
├── common/
│   ├── common-dto/              ← Request/Response DTOs, Kafka Events
│   ├── common-exception/        ← ErrorCode, BusinessException, GlobalExceptionHandler
│   └── common-utils/            ← Helpers, constants
│
├── infrastructure/
│   ├── infra-database/          ← JPA Entities, Repositories
│   ├── infra-redis/             ← Redis config, cache
│   ├── infra-kafka/             ← Kafka config, topics
│   ├── infra-elasticsearch/     ← ES client config
│   ├── infra-email/             ← SMTP, email templates
│   └── infra-storage/           ← S3/MinIO file upload
│
├── modules/
│   ├── module-auth/             ← JWT, OAuth2, chữ ký số
│   ├── module-user/             ← Profile, wishlist, địa chỉ
│   ├── module-product/          ← Sản phẩm, danh mục, tồn kho
│   ├── module-order/            ← Đơn hàng, tracking, thống kê
│   ├── module-notification/     ← Email + SocketIO realtime
│   └── module-invoice/          ← PDF, hóa đơn điện tử
│
├── app-bootstrap/               ← Main class + application.yml
├── docker-compose.yml           ← PostgreSQL, Redis, Kafka, ES, MinIO
└── settings.gradle.kts
```

## Luật dependency (QUAN TRỌNG)

```
common  ←  infrastructure  ←  modules  ←  app-bootstrap
```

- `common/*` : Không phụ thuộc gì
- `infrastructure/*` : Chỉ phụ thuộc `common/*`
- `modules/*` : Phụ thuộc `common/*` + `infrastructure/*`
- `modules/*` : **KHÔNG** phụ thuộc lẫn nhau trực tiếp → giao tiếp qua Kafka

## Setup & Chạy

### 1. Khởi động infrastructure
```bash
docker-compose up -d
```

Sau khi chạy bạn có:
| Service        | URL                        |
|----------------|----------------------------|
| PostgreSQL     | localhost:5432             |
| Redis          | localhost:6379             |
| Kafka          | localhost:9092             |
| Kafka UI       | http://localhost:8090      |
| Elasticsearch  | http://localhost:9200      |
| Kibana         | http://localhost:5601      |
| MinIO Console  | http://localhost:9001      |

### 2. Cấu hình environment variables
```bash
# .env hoặc export trực tiếp
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=your-secret-key-minimum-256-bits-long
export REDIS_HOST=localhost
export KAFKA_SERVERS=localhost:9092
export ES_URI=http://localhost:9200
export STORAGE_ACCESS_KEY=minioadmin
export STORAGE_SECRET_KEY=minioadmin
```

### 3. Build project
```bash
./gradlew build
```

### 4. Chạy ứng dụng
```bash
./gradlew :app-bootstrap:bootRun
```

### Build chỉ 1 module (nhanh hơn khi dev)
```bash
./gradlew :modules:module-product:build
```

### Build toàn bộ và bỏ qua test
```bash
./gradlew build -x test
```

## API Endpoints

### Auth
| Method | Endpoint                        | Mô tả              |
|--------|---------------------------------|--------------------|
| POST   | /api/v1/auth/register           | Đăng ký            |
| POST   | /api/v1/auth/login              | Đăng nhập          |
| POST   | /api/v1/auth/refresh            | Làm mới token      |
| POST   | /api/v1/auth/logout             | Đăng xuất          |

### Product
| Method | Endpoint                        | Mô tả              |
|--------|---------------------------------|--------------------|
| GET    | /api/v1/products                | Danh sách SP       |
| GET    | /api/v1/products/search         | Tìm kiếm SP        |
| GET    | /api/v1/products/{id}           | Chi tiết SP        |
| POST   | /api/v1/products                | Tạo SP (ADMIN)     |
| PUT    | /api/v1/products/{id}           | Cập nhật (ADMIN)   |
| DELETE | /api/v1/products/{id}           | Xóa SP (ADMIN)     |

### Order
| Method | Endpoint                        | Mô tả              |
|--------|---------------------------------|--------------------|
| POST   | /api/v1/orders                  | Tạo đơn hàng       |
| GET    | /api/v1/orders/my               | Đơn hàng của tôi   |
| GET    | /api/v1/orders/{id}             | Chi tiết đơn       |
| POST   | /api/v1/orders/{id}/cancel      | Huỷ đơn            |
| GET    | /api/v1/orders/statistics       | Thống kê chi tiêu  |

## Kafka Flow

```
module-order          infra-kafka          module-notification
    │                     │                       │
    │── ORDER_CREATED ────►│                       │
    │                     │── consume ────────────►│── sendEmail()
    │                     │                       │── sendSocket()
    │                     │                       │
    │── ORDER_STATUS ─────►│                       │
    │   CHANGED           │── consume ────────────►│── sendEmail()
    │                     │                       │── sendSocket()
```

## Tech Stack

| Thành phần      | Công nghệ              |
|-----------------|------------------------|
| Framework       | Spring Boot 3.3        |
| Build tool      | Gradle 8.x + Kotlin DSL |
| Database        | PostgreSQL + JPA/Hibernate |
| Migration       | Liquibase              |
| Cache           | Redis                  |
| Messaging       | Apache Kafka           |
| Search          | Elasticsearch          |
| Storage         | MinIO (S3-compatible)  |
| Email           | SMTP + Thymeleaf       |
| Realtime        | Socket.IO              |
| Security        | Spring Security + JWT  |
| Mapping         | MapStruct              |
| PDF             | iText 8                |
