# Giant Wheel

Android participation and spin-wheel application backed by a Spring Boot modular monolith, PostgreSQL, and a React admin panel.

Participants join active campaigns through fixed contribution tiers (`₹1`, `₹50`, `₹100`), receive a proportional colored arc on a 360-degree bicycle-inspired wheel rim, and track round progress live until the target amount is reached and a winner is drawn.

## Project Layout

```text
.
├── admin-web/     # React + Tailwind CSS admin panel
├── android/       # Kotlin + Jetpack Compose Android client (MVVM)
├── backend/       # Java 17 + Spring Boot API, WebSocket/STOMP, Flyway SQL migrations
├── docker/        # Docker setup for PostgreSQL and Nginx
└── docs/          # OpenAPI notes, DB schema references, and Postman collections
```

## Tech Stack

- **Mobile:** Kotlin, Jetpack Compose (`Canvas`, `Animatable`), MVVM, Retrofit, OkHttp
- **Backend:** Java 17, Spring Boot, Spring Security (JWT), WebSocket + STOMP, Spring Data JPA, Spring Scheduler
- **Database:** PostgreSQL
- **Admin Dashboard:** React.js, Tailwind CSS
- **Build & Testing:** Gradle, Maven, Docker, JUnit 5, Mockito, Postman, Swagger/OpenAPI

## How It Works

1. Users register/log in and pick an active campaign.
2. Each contribution (`₹1` = 0.5 cm, `₹50` = 2 cm, `₹100` = 5 cm rim weight) is verified server-side and assigned a unique participant color and normalized arc on the 360-degree wheel.
3. Live pool progress (e.g., toward a `₹10,000` round target) and wheel updates are pushed to connected clients over WebSocket/STOMP.
4. Once the target is met or the round closes, entries are locked and the server picks a winner via weighted random selection using `SecureRandom`.
5. The Android wheel animation resolves to the backend-selected segment and records the result in participation history and audit logs.

## Module Breakdown

**Android (`android/app/src/main/java/com/giantwheel/app`)**
- `core/` — app config, DI, Retrofit/OkHttp/WebSocket clients, storage, shared Compose components & theme
- `data/` & `domain/` — remote API/DTOs, repositories, domain models, use cases
- `feature/` — `auth`, `home`, `campaign`, `participation`, `wheel`, `winner`, `history`, `profile`

**Backend (`backend/src/main/java/com/giantwheel/api`)**
- `common/` — JWT security, configuration, exception handling, utilities
- `modules/` — `auth`, `user`, `campaign` (with scheduler), `participation`, `payment`, `wheel` (rim geometry + STOMP), `draw` (weighted `SecureRandom`), `notification`, `audit`, `admin`

**Admin Web (`admin-web/src`)**
- `pages/` — `dashboard`, `campaigns`, `participants`, `payments`, `wheel-config`, `draws`, `users`, `audit-logs`, `auth`

## Team Ownership (5 Members)

| Member | Focus Area | Owned Directories | Day 1 Target | Core Deliverables |
|---|---|---|---|---|
| Member 1 | Backend Core, Auth & Infra | `docker/`, `backend/.../common/`, `modules/{auth,user,notification,audit}/`, `db/migration/` | Docker PostgreSQL setup, Spring Boot Maven bootstrap, `V1__init_schema.sql` (`users`), `/api/health`, `/api/auth/{register,login}` + JWT | User/profile APIs, OTP/password reset, FCM notifications, audit logs, OpenAPI config, Docker/Nginx setup |
| Member 2 | Backend Wheel Engine, Payments & Draw | `backend/.../modules/{campaign,participation,payment,wheel,draw}/`, `backend/src/test/`, `docs/database/` | ER schema in `docs/database/`, API payload contracts in `docs/api/`, campaign/tier/payment migrations & entities | Campaign CRUD, ₹10,000 target & entry locking, tier validation, payment verification, 360-degree rim math (`wheel/geometry/`), STOMP live updates, `SecureRandom` winner draw, JUnit/Mockito tests |
| Member 3 | Android Core, Auth & Entry Flow | `android/.../{core,data,domain,navigation}/`, `feature/{auth,home,campaign,participation,profile,history}/` | Gradle + Compose setup, Hilt DI, theme, Retrofit client, `navigation/`, working Login & Register screens | Home dashboard + progress bar, campaign screens, tier selection (`₹1`/`₹50`/`₹100`), color/radius preview, friend entries, checkout, profile & history |
| Member 4 | Android Wheel Canvas, Sync & Winner UI | `android/.../core/network/ws/`, `feature/{wheel,winner}/`, `android/.../{test,androidTest}/` | STOMP/WebSocket client stub + `Canvas` bicycle-wheel prototype with mock segments | Live WebSocket rim updates, `Animatable` spin physics & stop-angle sync with backend winner, Winner Celebration & claim UI, Android tests, signed APK/AAB |
| Member 5 | Admin Web, Admin APIs & QA | `admin-web/`, `backend/.../modules/admin/`, `docs/{api,postman}/` | React + Vite + Tailwind setup, routing, layout shell, API client, Admin Login page, starter Postman collection | Admin backend endpoints (`modules/admin/`), dashboard/campaign/participant/payment/wheel/draw/user/audit-log pages, end-to-end Postman & UI QA, final demo prep |

## Day 1 Milestone Checklist

- PostgreSQL runs via Docker and Flyway applies `V1__init_schema.sql` cleanly on backend startup.
- `backend/`, `android/`, and `admin-web/` build cleanly from a fresh clone.
- Register and login return a valid JWT in Postman and work from the Android emulator.
- Team integration sync: Members 3 & 5 connect to Member 1's `/api/health` and auth endpoints; work stays on feature branches with PRs into `main`.

## Current Status

Folder structure is set up; implementation of backend services, Android screens, and admin UI is pending.
