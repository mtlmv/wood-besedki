# Wood Besedki: запуск и управление сервером

Сервер FirstVDS: Ubuntu 24.04, `45.8.145.85`. Домен: `wood-besedki.ru`. Проект на сервере: `/opt/wood-besedki`. Команды ниже выполняются **на сервере**, если явно не сказано иначе. Пароли, токен бота и содержимое `deploy/.env` не публикуйте.

## Вход на сервер

На своём компьютере:

```bash
ssh root@45.8.145.85
```

SSH разрешён в UFW только с IP `50.7.86.141`. Если ваш внешний IP изменится, сначала откройте веб-консоль FirstVDS и обновите правило UFW; не удаляйте старое разрешение, пока не проверите вход с нового адреса. Веб-консоль остаётся запасным способом доступа.

## Первый запуск на новом сервере

Если проект уже развёрнут, переходите к разделу «Обычный запуск».

1. Установите Docker Engine и Docker Compose plugin для Ubuntu по [официальной инструкции](https://docs.docker.com/engine/install/ubuntu/). Убедитесь, что `docker compose version` работает. В DNS запись `A` для `@` должна указывать на IP сервера. Запись `www` тоже настроена, но текущий Caddyfile обслуживает только `wood-besedki.ru`; для адреса `www.wood-besedki.ru` потребуется отдельный HTTPS-редирект. Откройте TCP 80/443 в UFW и у провайдера. SSH 22 ограничьте своим IP.
2. Создайте на сервере SSH deploy key для приватного репозитория и добавьте его публичную часть в GitHub: **Settings → Deploy keys**, без `Allow write access`. Приватный ключ храните только на сервере.
3. Загрузите код и настройте ключ для будущих обновлений:

```bash
GIT_SSH_COMMAND='ssh -i /root/.ssh/wood-besedki-deploy -o IdentitiesOnly=yes' git clone --branch main git@github.com:mtlmv/wood-besedki.git /opt/wood-besedki
git -C /opt/wood-besedki config core.sshCommand 'ssh -i /root/.ssh/wood-besedki-deploy -o IdentitiesOnly=yes'
```

4. Перенесите базу и загруженные через бота фотографии **отдельно от GitHub** до первого запуска. С локального компьютера:

```bash
scp /home/rustam-linux/wood-besedki/deploy/wood-besedki-data.tar.gz root@45.8.145.85:/opt/wood-besedki/deploy/
```

На сервере:

```bash
cd /opt/wood-besedki
tar -xzf deploy/wood-besedki-data.tar.gz -C deploy
install -d deploy/data/backend deploy/data/uploads
chown -R 10001:10001 deploy/data/backend deploy/data/uploads
```

Если переносить нечего, создайте только обе папки командой `install -d` и назначьте права. Архив базы может содержать персональные данные; не добавляйте его в GitHub и удалите серверную копию архива после проверки сайта и резервной копии.

5. Создайте настройки **на сервере**:

```bash
cd /opt/wood-besedki
cp deploy/.env.example deploy/.env
chmod 600 deploy/.env
nano deploy/.env
```

Заполните `SITE_DOMAIN=wood-besedki.ru`, актуальный `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID`, `TELEGRAM_ADMIN_IDS`. Не присылайте токен в чат и не запускайте `docker compose config` без `--quiet`: обычный вывод может показать секреты.

6. Проверьте конфигурацию и запустите:

```bash
cd /opt/wood-besedki/deploy
docker compose config --quiet
docker compose run --rm --no-deps caddy caddy validate --config /etc/caddy/Caddyfile --adapter caddyfile
docker compose up -d --build
docker compose ps
```

Все три службы (`backend`, `frontend`, `caddy`) должны иметь статус `Up`. Проверьте `https://wood-besedki.ru/`. Если DNS ещё кэширует старый IP, на сервере можно проверить Caddy напрямую:

```bash
curl -I --max-time 20 --resolve wood-besedki.ru:443:127.0.0.1 https://wood-besedki.ru/
```

Успех — ответ `HTTP/2 200` без `-k`. Затем оформите одну тестовую заявку со своим номером и убедитесь, что она пришла в Telegram.

## Обычный запуск

После остановки контейнеров:

```bash
cd /opt/wood-besedki/deploy
docker compose up -d
docker compose ps
```

У служб стоит `restart: unless-stopped`, поэтому после обычной перезагрузки сервера Docker должен поднять их сам. Проверьте `docker compose ps`.

## Перезапуск

Если код и настройки не менялись:

```bash
cd /opt/wood-besedki/deploy
docker compose restart
docker compose ps
```

Если менялись `deploy/.env`, `deploy/Caddyfile` или Compose-конфигурация, пересоздайте контейнеры:

```bash
cd /opt/wood-besedki/deploy
docker compose config --quiet
docker compose up -d --force-recreate
docker compose ps
```

После изменения **только Caddyfile** сначала выполните проверку `caddy validate` из раздела первого запуска, затем `docker compose up -d --force-recreate caddy`.

## Обновление из GitHub

Перед обновлением сделайте резервную копию базы. Затем:

```bash
cd /opt/wood-besedki
git status --short --branch
git pull --ff-only origin main
cd deploy
docker compose config --quiet
docker compose run --rm --no-deps caddy caddy validate --config /etc/caddy/Caddyfile --adapter caddyfile
docker compose up -d --build
docker compose ps
```

Если `git pull` сообщает о локальных изменениях, не применяйте `reset --hard`: сначала выясните, что изменено. Файлы `deploy/.env` и `deploy/data/` игнорируются Git и должны остаться на сервере. После обновления проверьте сайт и отправку тестовой заявки.

## Остановка

Остановить все три службы без удаления контейнеров и данных:

```bash
cd /opt/wood-besedki/deploy
docker compose stop
docker compose ps
```

Снова запустить — `docker compose up -d`. **Не используйте `docker compose down -v`**: это может удалить данные Docker. `docker compose down` обычно не удаляет bind mount `deploy/data/`, но для обычной остановки он не нужен.

## Проверка ошибок

```bash
cd /opt/wood-besedki/deploy
docker compose ps
docker compose logs --tail=100 backend frontend caddy
```

Для ошибки конфигурации Caddy:

```bash
docker compose run --rm --no-deps caddy caddy validate --config /etc/caddy/Caddyfile --adapter caddyfile
```

Для проверки домена:

```bash
dig @ns1.reg.ru wood-besedki.ru A +short
```

В логах могут встретиться персональные данные заказов. Проверяйте вывод перед отправкой кому-либо.

## Резервная копия

Базу H2 копируйте только при остановленном бэкенде:

```bash
cd /opt/wood-besedki/deploy
docker compose stop backend
mkdir -p /root/wood-besedki-backups
tar -czf "/root/wood-besedki-backups/backup-$(date +%F).tar.gz" data/backend data/uploads
docker compose start backend
```

Проверьте архив и перенесите его в защищённое место вне сервера. Он содержит персональные данные; удаляйте устаревшие копии по принятому сроку хранения. Завершённые заказы отмечайте в Telegram-боте командой `/complete НОМЕР` — только после этого начинается отсчёт 12 месяцев для автоматического удаления из рабочей базы.
