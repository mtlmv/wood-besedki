# Wood Besedki

## Структура

- `frontend/src/app/` — страницы и маршруты Next.js.
- `frontend/src/components/` — общие элементы интерфейса и корзина.
- `frontend/src/lib/` — данные каталога и логика корзины.
- `frontend/public/images/` — фотографии, используемые сайтом.
- `frontend/tests/unit/` — тесты логики; `frontend/tests/screenshots/` — снимки браузерных проверок (не хранятся в Git).
- `backend/src/main/java/ru/woodbesedki/catalog/` — API каталога.
- `backend/src/main/java/ru/woodbesedki/order/` — заявки и сохранение в базе.
- `backend/src/test/` — тесты Java API.
- `docs/` — требования и источники фото.

Файлы сборки и конфигурации остаются в корнях `frontend/` и `backend/`.

## Запуск
```sh
export PATH=/home/rustam-linux/.local/share/wood-besedki-tools/node-v24.22.3-linux-x64/bin:$PATH
cd frontend
npm ci
npm run dev
```
http://127.0.0.1:3000

## Проверки
`npm test`, `npm run typecheck`, `npm run build`. При запущенном сервере: `npm run test:browser` (Chromium: `npx playwright install chromium`). Снимки в `frontend/tests/screenshots/`.

## Реализовано
Главная, каталог по категориям, поиск, карточка товара, раскрытие описания/характеристик, добавление изделий, количество и сохранение корзины, форма заявки. Геометрия и цвета мобильных экранов перенесены из пользовательских SVG шириной 390 px. Десктоп — адаптация, отдельного макета нет.

## Ограничения
API отправки не подключён: форма сообщает об этом и не очищает корзину. Базовые цены для восьми изделий указаны; формула расчёта изменённой конфигурации ещё не задана. Разделы беседок, лежаков и кухонь ожидают контент. Избранное сохраняется в браузере; профиль показывает экран входа без авторизации и сохранения данных. Telegram в шапке пока заглушка, WhatsApp ведёт на указанный владельцем номер.
