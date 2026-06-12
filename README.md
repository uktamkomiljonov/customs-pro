# Customs Pro - Production-Grade Android App

## 📋 Обзор

Современное Android-приложение для таможенных деклараций с:
- ✅ Offline-first архитектурой
- ✅ Real-time расчётом пошлин
- ✅ OCR сканированием документов
- ✅ Безопасной авторизацией (OAuth2/OIDC)
- ✅ Multi-module Clean Architecture
- ✅ 95%+ test coverage

## 🏗️ Архитектура
```
┌─────────────┐
│   Android   │
│   App       │ ← Kotlin, Jetpack Compose, Material 3
└──────┬──────┘
       │ REST/JSON
┌──────▼──────┐
│   Nginx     │ ← Reverse Proxy (80)
│  Gateway    │
└──────┬──────┘
       │
   ┌───┴────┬──────────┬──────────┐
   │        │          │          │
┌──▼──┐ ┌──▼──┐  ┌───▼───┐  ┌───▼───┐
│ API │ │ KC  │  │ MinIO │  │ Redis │
│     │ │     │  │  S3   │  │ Cache │
└─────┘ └─────┘  └───────┘  └───────┘
```

## 🚀 Quick Start

### Prerequisites

- Android Studio Hedgehog+ (2023.1.1)
- JDK 17
- Docker & Docker Compose
- Git

### 1. Clone Repository
```bash
git clone https://github.com/vireon/customs-pro.git
cd customs-pro
```

### 2. Start Backend
```bash
chmod +x scripts/setup_dev.sh
./scripts/setup_dev.sh
```

Это запустит:
- PostgreSQL (5432)
- Redis (6379)
- MinIO (9000/9001)
- Keycloak (8080)
- API Gateway (8081)
- Nginx (80)

### 3. Configure Android App

Найдите ваш локальный IP и обновите `app/build.gradle.kts`:
```kotlin
buildConfigField("String", "BASE_URL", "\"http://YOUR_IP/api/\"")
```

### 4. Build & Run
```bash
./gradlew assembleDebug
./gradlew installDebug
```

## 📱 Module Structure
```
app/                    # Thin container, navigation, DI
core/
  ├─ common/           # Result, extensions, validators
  ├─ network/          # Retrofit, interceptors
  ├─ database/         # Room, DAOs
  ├─ datastore/        # Preferences
  ├─ security/         # Keystore, biometric
  ├─ analytics/        # Tracking abstraction
  └─ ui/               # Design system, components
domain/                # Business logic (pure Kotlin)
data/                  # Repository implementations
feature/
  ├─ home/
  ├─ auth/
  ├─ hs/
  ├─ calculator/
  ├─ declaration/
  ├─ payment/
  ├─ document/
  └─ profile/
worker/                # Background sync
```

## 🧪 Testing
```bash
# Unit tests
./gradlew test

# Instrumentation tests
./gradlew connectedAndroidTest

# Lint
./gradlew detekt ktlintCheck

# Coverage
./gradlew jacocoTestReport
```

## 🔐 Security

- ✅ Certificate pinning (release)
- ✅ Network Security Config
- ✅ Keystore encryption
- ✅ ProGuard obfuscation
- ✅ No cleartext traffic
- ✅ Biometric authentication

## 📊 Performance

- Baseline profiles generated
- R8 full optimization
- Image optimization (WebP)
- Lazy loading
- Pagination

## 🌍 Localization

- Русский (ru)
- Ўзбекча (uz)

## 📄 License

Proprietary - © 2025 Vireon

## 👥 Contributors

- Lead Android Engineer
- Backend Team (Spring Boot/Kotlin)
- UX/UI Designer

## 📞 Support

- Docs: https://docs.customs.uz
- Email: support@customs.uz
- Telegram: @customs_support