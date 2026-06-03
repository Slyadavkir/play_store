# Play Store Capstone Project

A complete, enterprise-level microservices-based Play Store application designed using Java 17, Spring Boot, Spring Cloud, MySQL Database, OpenFeign, JWT authentication, and a responsive frontend web client.

## Microservices Topology

The platform comprises 8 independent, cooperative services:

1. **Eureka Server (`eureka-server` on `:8761`)** - Central Service Registry.
2. **Config Server (`config-server` on `:8888`)** - Centralized management of property profiles for all microservices (utilizing native search path `classpath:/config`).
3. **API Gateway (`api-gateway` on `:8080`)** - Smart Routing central access point executing Global JWT Authentication, injecting `X-User-Id` and `X-User-Role` downstreams.
4. **User Service (`user-service` on `:8081`)** - Consumer profiles, registrations, log-ins (JWT creation), app catalog browsing, Feign proxies for reviews, notifications and download trackers.
5. **Owner Service (`owner-service` on `:8082`)** - Developer profiles, app CRUD managers, broadcast announcers.
6. **App Service (`app-service` on `:8083`)** - Main application data catalog (name, description, versions, average rating tracker, download counts, and category indexes).
7. **Review Service (`review-service` on `:8084`)** - Feedback engine capturing textual reviews and numeric stars, recalculating app averages upon post or deletion via Feign callback.
8. **Notification Service (`notification-service` on `:8085`)** - Asynchronous/simulated email logger and system-wide announcements delivery system.

---

## Directory Structure

```
playstore-capstone/
├── eureka-server/           # Port 8761
├── config-server/           # Port 8888
├── api-gateway/             # Port 8080
├── user-service/            # Port 8081
├── owner-service/           # Port 8082
├── app-service/             # Port 8083
├── review-service/          # Port 8084
├── notification-service/    # Port 8085
├── frontend/                # SPA Static Web Portal
└── README.md
```

---

## Technical Features

* **JWT Gateway Verification**: Secures communications globally at the API Gateway level. Extracted identities are cleanly pushed downstreams as transparent HTTP headers (`X-User-Id`, `X-User-Role`).
* **Microservices Synchronicity**: Cooperates dynamic transactions across boundaries with declarative Spring Cloud OpenFeign interfaces.
* **Separated Databases**: Respects bounded contexts with independent MySQL database domains for UserService, OwnerService, AppService, ReviewService, and NotificationService.
* **Unified Design aesthetics**: Sleek frontend styling containing default custom dark theme, HSL-harmonious visual identifiers, smooth hover scales, pop modals, and a single-page flow.

---

## Setup & Running Instructions

### 1. Database Setup (MySQL)
Before running the services, start a local MySQL instance on port `3306`.
You can easily spin one up using the provided Docker Compose helper file:
```bash
docker compose -f docker-compose-mysql.yml up -d
```
The individual databases (`usersdb`, `ownersdb`, `appsdb`, `reviewsdb`, and `notificationsdb`) will be created automatically on the first startup using `createDatabaseIfNotExist=true` in the JDBC URL connection string.

Default Connection Credentials:
- Username: `root`
- Password: `password`

To override connection properties, you can configure the environment variables `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`.

### 2. Build Backend Services
From each service directory, execute Maven compiler builds:
```bash
mvn clean install -DskipTests
```

### 2. Startup Order
To launch successfully, run each service jar or boot module in the following order (allow ~10 seconds between each):

1. **`eureka-server`** (port `8761`)
2. **`config-server`** (port `8888`)
3. **`api-gateway`** (port `8080`)
4. **`app-service`** (port `8083`)
5. **`review-service`** (port `8084`)
6. **`notification-service`** (port `8085`)
7. **`user-service`** (port `8081`)
8. **`owner-service`** (port `8082`)

You can launch them from terminal shells using:
```bash
mvn spring-boot:run
```

### 3. Open Frontend Portal
Serve the `frontend` folder using any static web server (e.g. VS Code Live Server, python http server, etc.) or simply double click `frontend/index.html` to open it in your browser.

* **Eureka Dashboard**: `http://localhost:8761`
* **Swagger/OpenAPI Documentation Docs**:
  * App Service: `http://localhost:8083/swagger-ui.html`
  * Review Service: `http://localhost:8084/swagger-ui.html`
  * User Service: `http://localhost:8081/swagger-ui.html`
  * Owner Service: `http://localhost:8082/swagger-ui.html`
  * Notification Service: `http://localhost:8085/swagger-ui.html`
