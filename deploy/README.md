# Развёртывание на одной виртуальной машине

Контейнеры: Next.js, Spring Boot с Telegram-ботом и Caddy для HTTPS. API доступен только внутри Docker-сети; снаружи открыты порты 80 и 443. База H2, загруженные через бота фото и сертификаты хранятся в `deploy/data/`, которая не попадает в Git и не удаляется при пересборке контейнеров.

## Подготовка сервера

1. Создайте виртуальную машину Oracle Cloud Always Free на Arm (Ubuntu, 2 OCPU, 12 ГБ памяти и загрузочный диск около 100 ГБ) с публичным IP. Проверьте, что выбранные ресурсы помечены Always Free и укладываются в лимит бесплатного блочного хранилища.
2. Укажите в DNS запись `A` вашего домена или поддомена на публичный IP. Откройте входящие TCP-порты 80 и 443 в правилах сети Oracle и в брандмауэре VM, если он включён. Для SSH оставьте доступ только с вашего IP. HTTPS Caddy получит автоматически, когда DNS начнёт указывать на сервер.
3. Установите Docker Engine и Compose plugin по [официальной инструкции для Ubuntu](https://docs.docker.com/engine/install/ubuntu/). Проверьте `docker compose version`.
4. Перенесите на сервер **текущую версию репозитория со всеми новыми фото** (через Git после коммита и отправки изменений либо другим способом). Перейдите в его папку.

## Первый запуск

```bash
cp deploy/.env.example deploy/.env
chmod 600 deploy/.env
nano deploy/.env
```

Замените `SITE_DOMAIN=example.com` на свой домен. Заполните `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID` и `TELEGRAM_ADMIN_IDS` для уведомлений и управления каталогом. Токен храните только в `deploy/.env`; этот файл игнорируется Git и Docker-сборкой. Если бот пока не нужен, поля Telegram можно оставить пустыми.

Если на компьютере уже есть товары, фото или заказы, добавленные после первого запуска, **до первого старта на сервере** перенесите содержимое `backend/data/` в `deploy/data/backend/`, а `backend/uploads/` — в `deploy/data/uploads/`. Копируйте базу только при остановленном локальном бэкенде. Перенос одной лишь папки фото без базы не восстановит карточки товаров.

```bash
cd deploy
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

После запуска откройте `https://ВАШ-ДОМЕН`. Если сайт пока не открывается, проверьте DNS, порты 80/443 и журналы:

```bash
docker compose logs --tail=100 frontend backend caddy
```

## Обновление и резервная копия

Из папки `deploy/` после получения нового кода:

```bash
docker compose up -d --build
```

Для консистентной копии файловой базы кратко остановите API. Следующие команды выполняйте из `deploy/`:

```bash
docker compose stop backend
mkdir -p "$HOME/wood-besedki-backups"
tar -czf "$HOME/wood-besedki-backups/backup-$(date +%F).tar.gz" data/backend data/uploads
docker compose start backend
```

Храните архив вне сервера. В нём находятся заказы и фотографии клиентов; не добавляйте его в Git. Сертификаты Caddy лежат отдельно в `data/caddy/` и автоматически выпускаются заново при необходимости.
