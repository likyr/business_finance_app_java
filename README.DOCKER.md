# Docker deployment

## Что добавлено

- `docker-compose.yml` в корне проекта поднимает:
  - `db` (PostgreSQL 16),
  - `backend` (Spring Boot из `spring-back`),
  - `frontend` (React/Vite из `front`, раздача через Nginx).
- Для бэка: `spring-back/Dockerfile`.
- Для фронта: `front/Dockerfile` и `front/nginx.conf` (проксирует `/api/*` на бэк).

## Требования

- Docker Desktop (или Docker Engine + Compose plugin).
- Свободен порт `80` (frontend).

## Быстрый запуск

1. В корне проекта скопируйте шаблон:

```bash
cp .env.example .env
```

Для Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

2. Откройте `.env` и замените секреты (см. раздел ниже).

3. Запустите из корня проекта:

```bash
docker compose up --build -d
```

Проверка статуса:

```bash
docker compose ps
```

Логи:

```bash
docker compose logs -f
```

Открыть приложение: `http://localhost/`

## Остановка

```bash
docker compose down
```

С удалением тома БД:

```bash
docker compose down -v
```

## Что заполнить в `.env`

Файл `.env` должен лежать рядом с `docker-compose.yml`.

- `POSTGRES_PASSWORD` — придумайте сложный пароль БД.
- `DATABASE_PASSWORD` — должен совпадать с `POSTGRES_PASSWORD`.
- `JWT_SECRET` — строка минимум 64 символа (случайная).
- `GOOGLE_OAUTH2_CLIENT_ID` — OAuth Client ID из Google Cloud Console.

Остальные значения из `.env.example` можно оставить как есть для локального запуска.

### Где взять значения

- `POSTGRES_PASSWORD`:
  - придумать самостоятельно (например, через менеджер паролей);
  - длина от 16 символов, буквы разных регистров + цифры + символы.
- `JWT_SECRET`:
  - сгенерировать случайную строку 64+ символов;
  - пример команды в PowerShell:

```powershell
-join ((48..57 + 65..90 + 97..122) | Get-Random -Count 80 | ForEach-Object {[char]$_})
```

- `GOOGLE_OAUTH2_CLIENT_ID`:
  1. Откройте [Google Cloud Console](https://console.cloud.google.com/).
  2. Создайте/выберите проект.
  3. Включите Google Identity (OAuth).
  4. Создайте `OAuth client ID` типа `Web application`.
  5. Добавьте в Authorized JavaScript origins:
     - `http://localhost`
     - при необходимости `http://localhost:80`
  6. Скопируйте значение вида `xxxx.apps.googleusercontent.com`.

### Важно

- Если не используете Google-вход, временно можно оставить значение из `.env.example`.
- Если ранее уже поднимали БД с другим паролем, после смены пароля выполните:

```bash
docker compose down -v
docker compose up --build -d
```

## Важно про схему БД

В compose выставлен `SPRING_JPA_HIBERNATE_DDL_AUTO=update`, чтобы приложение могло стартовать на пустой БД.  
Если у вас есть отдельные миграции/готовая схема, переключите это значение на нужное (например, `none`/`validate`).
