# Play Store — Project Documentation

## Overview

This repository is a small microservices-based Play Store prototype. Key components:
- **API Gateway**: `api-gateway` — handles JWT validation and forwards user identity headers.
- **Service Registry & Config**: `eureka-server`, `config-server` — discovery and shared config (JWT secret).
- **Microservices**: `app-service`, `user-service`, `owner-service`, `review-service`, `notification-service`.
- **Frontend**: static SPA in `frontend` (`index.html`, `app.js`, `style.css`).
- **Databases**: Independent MySQL schemas (`usersdb`, `ownersdb`, `appsdb`, `reviewsdb`, `notificationsdb`) run on a single local MySQL instance (`localhost:3306`) to respect bounded contexts.

## How to run (local dev)
- Spin up local MySQL instance using the helper docker-compose:
  ```bash
  docker compose -f docker-compose-mysql.yml up -d
  ```
- Start all services (Windows PowerShell): [run_all.ps1](run_all.ps1#L1-L50)

---

## High-level flows

Below are the main user flows and where the implementation lives.

**Registration / Login**:
- Frontend: `handleAuthSubmit()` in [frontend/app.js](frontend/app.js#L42-L90)
- Gateway endpoints: POST `/api/users/register`, POST `/api/users/login` (or `/api/owners/*` for owners)
- User controller: [user-service/src/main/java/com/playstore/user/controller/UserController.java](user-service/src/main/java/com/playstore/user/controller/UserController.java#L17-L120)
- Owner controller: [owner-service/src/main/java/com/playstore/owner/controller/OwnerController.java](owner-service/src/main/java/com/playstore/owner/controller/OwnerController.java#L1-L80)
- Token creation: `JwtUtils.generateToken()` in
  - [user-service/src/main/java/com/playstore/user/security/JwtUtils.java](user-service/src/main/java/com/playstore/user/security/JwtUtils.java#L1-L120)
  - [owner-service/src/main/java/com/playstore/owner/security/JwtUtils.java](owner-service/src/main/java/com/playstore/owner/security/JwtUtils.java#L1-L120)
- API Gateway JWT validation: [api-gateway/src/main/java/com/playstore/gateway/filter/JwtAuthFilter.java](api-gateway/src/main/java/com/playstore/gateway/filter/JwtAuthFilter.java#L1-L200)

**App publish / update / delete (Owner)**:
- Frontend: `handleDevAppSubmit()` in [frontend/app.js](frontend/app.js#L583-L650)
- OwnerController proxy endpoints (calls AppService via Feign): [owner-service/src/main/java/com/playstore/owner/controller/OwnerController.java](owner-service/src/main/java/com/playstore/owner/controller/OwnerController.java#L1-L200)
- Owner Feign -> AppService: [owner-service/src/main/java/com/playstore/owner/client/AppServiceClient.java](owner-service/src/main/java/com/playstore/owner/client/AppServiceClient.java#L1-L200)
- AppController (create/update/delete/visibility): [app-service/src/main/java/com/playstore/app/controller/AppController.java](app-service/src/main/java/com/playstore/app/controller/AppController.java#L1-L220)
- App business logic: [app-service/src/main/java/com/playstore/app/service/AppServiceImpl.java](app-service/src/main/java/com/playstore/app/service/AppServiceImpl.java#L1-L220)
- App persistence: [app-service/src/main/java/com/playstore/app/repository/AppRepository.java](app-service/src/main/java/com/playstore/app/repository/AppRepository.java#L1-L80)

**Browse / Download (User)**:
- Frontend: `loadCatalogApps()`, `viewAppDetails()`, `triggerDownload()` in [frontend/app.js](frontend/app.js#L207-L260) and [frontend/app.js](frontend/app.js#L387-L420)
- UserController exposes proxy endpoints that call AppService via Feign: [user-service/src/main/java/com/playstore/user/controller/UserController.java](user-service/src/main/java/com/playstore/user/controller/UserController.java#L60-L140)
- AppService endpoints: see [app-service/src/main/java/com/playstore/app/controller/AppController.java](app-service/src/main/java/com/playstore/app/controller/AppController.java#L1-L220) — `GET /api/apps`, `GET /api/apps/{id}`, `POST /api/apps/{id}/download`

**Reviews & Ratings**:
- Frontend: `handleReviewSubmit()` and `loadReviewsList()` in [frontend/app.js](frontend/app.js#L458-L540)
- User-side proxy: `POST /api/users/apps/{id}/review` -> [user-service/src/main/java/com/playstore/user/controller/UserController.java](user-service/src/main/java/com/playstore/user/controller/UserController.java#L100-L140)
- Inter-service: `ReviewServiceClient` in [user-service/src/main/java/com/playstore/user/client/ReviewServiceClient.java](user-service/src/main/java/com/playstore/user/client/ReviewServiceClient.java#L1-L120)
- Review controller: [review-service/src/main/java/com/playstore/review/controller/ReviewController.java](review-service/src/main/java/com/playstore/review/controller/ReviewController.java#L1-L80)
- Review business logic: [review-service/src/main/java/com/playstore/review/service/ReviewServiceImpl.java](review-service/src/main/java/com/playstore/review/service/ReviewServiceImpl.java#L1-L140)
- When a review is added/deleted the review service recalculates the average and calls AppService via Feign ([review-service/src/main/java/com/playstore/review/client/AppServiceClient.java](review-service/src/main/java/com/playstore/review/client/AppServiceClient.java#L1-L80)) to update the app rating.

**Notifications / Announcements**:
- Owners can announce updates: frontend `handleAnnounceSubmit()` -> OwnerController `POST /api/owners/apps/{id}/announce` ([frontend/app.js](frontend/app.js#L650-L720), [owner-service/src/main/java/com/playstore/owner/controller/OwnerController.java](owner-service/src/main/java/com/playstore/owner/controller/OwnerController.java#L80-L160)).
- OwnerController uses `NotificationServiceClient.broadcastAnnouncement(...)` to send broadcast messages: [owner-service/src/main/java/com/playstore/owner/client/NotificationServiceClient.java](owner-service/src/main/java/com/playstore/owner/client/NotificationServiceClient.java#L1-L120)
- NotificationController implements create/broadcast/list: [notification-service/src/main/java/com/playstore/notification/controller/NotificationController.java](notification-service/src/main/java/com/playstore/notification/controller/NotificationController.java#L1-L80)

---

## Key source locations (quick index)

- Frontend UI: [frontend/index.html](frontend/index.html#L1-L500)
- Frontend logic: [frontend/app.js](frontend/app.js#L1-L700)
- API Gateway JWT filter: [api-gateway/src/main/java/com/playstore/gateway/filter/JwtAuthFilter.java](api-gateway/src/main/java/com/playstore/gateway/filter/JwtAuthFilter.java#L1-L200)
- Config (shared JWT secret): [config-server/src/main/resources/config/application.yml](config-server/src/main/resources/config/application.yml#L1-L120)

- User service controller & service:
  - Controller: [user-service/src/main/java/com/playstore/user/controller/UserController.java](user-service/src/main/java/com/playstore/user/controller/UserController.java#L17-L150)
  - Service impl: [user-service/src/main/java/com/playstore/user/service/UserServiceImpl.java](user-service/src/main/java/com/playstore/user/service/UserServiceImpl.java#L1-L120)
  - Feign clients (to App/Review/Notification): [user-service/src/main/java/com/playstore/user/client](user-service/src/main/java/com/playstore/user/client)

- Owner service controller & service:
  - Controller: [owner-service/src/main/java/com/playstore/owner/controller/OwnerController.java](owner-service/src/main/java/com/playstore/owner/controller/OwnerController.java#L1-L200)
  - Service impl: [owner-service/src/main/java/com/playstore/owner/service/OwnerServiceImpl.java](owner-service/src/main/java/com/playstore/owner/service/OwnerServiceImpl.java#L1-L120)

- App service controller & service:
  - Controller: [app-service/src/main/java/com/playstore/app/controller/AppController.java](app-service/src/main/java/com/playstore/app/controller/AppController.java#L1-L220)
  - Service impl: [app-service/src/main/java/com/playstore/app/service/AppServiceImpl.java](app-service/src/main/java/com/playstore/app/service/AppServiceImpl.java#L1-L220)

- Review service controller & service:
  - Controller: [review-service/src/main/java/com/playstore/review/controller/ReviewController.java](review-service/src/main/java/com/playstore/review/controller/ReviewController.java#L1-L120)
  - Service impl: [review-service/src/main/java/com/playstore/review/service/ReviewServiceImpl.java](review-service/src/main/java/com/playstore/review/service/ReviewServiceImpl.java#L1-L140)

- Notification service controller & service:
  - Controller: [notification-service/src/main/java/com/playstore/notification/controller/NotificationController.java](notification-service/src/main/java/com/playstore/notification/controller/NotificationController.java#L1-L80)
  - Service impl: [notification-service/src/main/java/com/playstore/notification/service/NotificationServiceImpl.java](notification-service/src/main/java/com/playstore/notification/service/NotificationServiceImpl.java#L1-L140)

---

## Notes on important functions (short explanation)

- **Register (User / Owner)**: Frontend `handleAuthSubmit()` sends POST to `/api/users/register` or `/api/owners/register`. Backend maps to `register()` in `UserController` / `OwnerController`, which call `registerUser()` / `registerOwner()` in service impls. See: [UserController.register](user-service/src/main/java/com/playstore/user/controller/UserController.java#L33-L40) and [UserServiceImpl.registerUser](user-service/src/main/java/com/playstore/user/service/UserServiceImpl.java#L25-L44).

- **Login**: Frontend `handleAuthSubmit()` posts credentials to `/api/users/login` or `/api/owners/login`. Backend service validates credentials and returns a JWT generated by `JwtUtils.generateToken(...)`. See: [UserController.login](user-service/src/main/java/com/playstore/user/controller/UserController.java#L40-L48) and [UserServiceImpl.loginUser](user-service/src/main/java/com/playstore/user/service/UserServiceImpl.java#L40-L56).

- **Create App (Owner)**: Frontend `handleDevAppSubmit()` POSTs to `/api/owners/apps`; `OwnerController.createApp()` proxies to `app-service` through Feign; `AppController.createApp()` persists via `AppRepository`.

- **Browse Apps (User)**: `loadCatalogApps()` calls `/api/users/apps` or search/category/rating variants, proxied by UserController to AppService via Feign; results are paginated `Page<AppDto>`.

- **Download App**: `triggerDownload()` calls POST `/api/users/apps/{id}/download` which calls AppService.incrementDownloads and also triggers a notification to the app owner through `notification-service`.

- **Submit Review & Update Rating**: `handleReviewSubmit()` posts review to UserController proxy which calls `review-service`. `ReviewServiceImpl.addReview()` saves the review, recalculates average (`calculateAverageRating`) and calls `AppServiceClient.updateRating(...)` to update the aggregated app rating in `app-service`.

- **Notifications**: `notification-service` stores notifications; `NotificationController.broadcast()` and `createNotification()` are used by owner/user flows. Owners use the broadcast endpoint to send system-wide announcements.

---

If you want, I can:
- add sequence diagrams (mermaid) for each flow,
- produce a README-style condensed quickstart, or
- extract Javadoc-style function summaries into a `docs/` folder.

Project documentation file created: [PROJECT_DOCUMENTATION.md](PROJECT_DOCUMENTATION.md#L1-L400)
