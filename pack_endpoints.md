# API Reference — ai-pack-img-back

Base URL: `http://localhost:8080`
Авторизация: header `UserId: <uuid>` (временная заглушка)
Формат ошибок: `{ "error": "текст" }`

---

## Краткое описание экранов и эндпоинтов к ним

### Вне приложения

Фактически, для работы приложения, от пользователя нужен только id.

POST users - добавить пользователя (для разработки)

GET users - получить всех пользователей (для разработки)

GET users/{id} - получить одного пользователя (для разработки)

DELETE users/{id} - удалить пользователя (каскадно: soft-delete проектов + удаление сгенерированных фото; оригиналы не удаляются)

### Главный экран - галерея проектов

Подгружаются список предыдущих результатов генераций (Projects) - название проекта, описание, вверху экрана поле ввода, можно фильтровать по тегам или по совпадению слов в описании
GET /projects - получить все проекты текущего пользователя (UserId из header)

Внизу кнопка "создать новый проект" - перекидывает на экран создания проекта (где пакет фотографий закидывать будем для обработки)

Нажимаем на проект - подгружаем картинки выбранного проекта
GET /projects/{project_id}/processed-photos - получаем все привязанные к этому проекту сгенерированные картинки

Удалить неудачно сгенерированную фотографию - выделить, нажать кнопку "Удалить"
DELETE /projects/{project_id}/processed-photos/{processed_photo_id} - удалить сгенерированную фотографию


### Второй экран - генерация

Кнопка "Добавить фотографию" - выбираем картинку для калибровки промпта
Прописываем промпт, нажимаем "Ок" - отправляем запрос (картинка + промпт)
POST /projects/{project_id}/calibration - сам эндпоинт

Когда настроили промпт нажимаем "Добавить пакет" - выбираем все интересующие картинки, выбираем режим обработки (последовательный / параллельный) и отправляем их (картинки + промпт + режим)
POST /projects/{project_id}/process-batch

Фотографии, которые надо перегенерировать, выделяем, выбираем режим обработки и отправляем запрос ещё раз
POST /projects/{project_id}/regenerate

### Users

| Метод   | URL              | UserId | Body                                      | Описание                         |
|---------|------------------|--------|-------------------------------------------|----------------------------------|
| POST    | `/users`         | —      | `{  "displayName": "..." }`               | Создать пользователя (dev)       |
| GET     | `/users`         | —      | —                                         | Все пользователи (dev)           |
| GET     | `/users/{id}`    | —      | —                                         | Один пользователь (dev)          |
| DELETE  | `/users/{id}`    | —      | —                                         | Удалить пользователя (каскадно: soft-delete проектов + удаление сгенерированных фото; оригиналы не удаляются) |

---

### Projects

| Метод   | URL                           | UserId | Body / Query                                               | Ответ / Описание                         |
|---------|-------------------------------|--------|------------------------------------------------------------|------------------------------------------|
| GET     | `/projects`                   | ✅     | ?search=строка&tags=тег1,тег2&page=1&limit=20              | Список проектов пользователя (пагинация) |
| POST    | `/projects`                   | ✅     | `{ "name": "...", "description": "...", "tags": ["..."] }` | Создать проект → { "id": "...", ... }    |
| GET     | `/projects/{project_id}`      | ✅     | —                                                          | Детали проекта (name, desc, tags, counts)|
| DELETE  | `/projects/{project_id}`      | ✅     | —                                                          | Удалить проект (soft-delete)             |

---

### Processed Photos (галерея внутри проекта)

| Метод   | URL                                                            | UserId | Query / Описание                                      | Ответ                                     |
|---------|----------------------------------------------------------------|--------|-------------------------------------------------------|-------------------------------------------|
| GET     | `/projects/{project_id}/processed-photos`                      | ✅     | ?page=1&limit=50&sort=created_at_desc&success=true    | Список картинок проекта (пагинация)       |
| GET     | `/projects/{project_id}/processed-photos/{processed_photo_id}` | ✅     | —                                                     | Одна конкретная сгенерированная фотография|
| DELETE  | `/projects/{project_id}/processed-photos/{processed_photo_id}` | ✅     | —                                                     | 204 No Content (удалена)                  |

Ответ GET (список с пагинацией):

```json
{
  "items": [
    {
      "id": "<uuid>",
      "original_photo_id": "<uuid>",
      "job_id": "<uuid>",
      "project_id": "<uuid>",
      "processed_url": "https://...",
      "thumbnail_url": "https://...",
      "success": true,
      "created_at": "2026-03-01T14:30:00Z",
      "size": 1245678
    }
  ],
  "total": 150,
  "page": 1,
  "limit": 50
}
```

### Калибровочная обработка

POST /projects/{project_id}/calibration

Headers: UserId: <uuid>
Body (multipart/form-data):

file — одна картинка (обязательно)
prompt — текст промпта (обязательно)

Ответ (202 Accepted):
JSON{
  "status": "accepted",
  "job_id": "<uuid>",
  "original_photo_id": "<uuid>",
  "batch_id": "<uuid>",
  "poll_url": "/projects/{project_id}/jobs/{job_id}",
  "message": "Генерация запущена (~15–60 сек)"
}

Фронтенд потом опрашивает:
GET /projects/{project_id}/jobs/{job_id} → статус + когда готово → processed_photo_id → GET /projects/{project_id}/processed-photos/{processed_photo_id}


### Пакетная обработка

POST /projects/{project_id}/process-batch  
Headers: UserId: <uuid>  

Body (multipart/form-data):
- files[] — несколько изображений
- prompt — текст промпта
- mode — режим обработки: `"sequential"` или `"parallel"` (обязательно)

Ответ (202 Accepted):  
{  
  "status": "accepted",  
  "batch_id": "<uuid>",  
  "job_id": "<uuid>",  
  "total_photos": N,  
  "poll_url": "/projects/{project_id}/jobs/{job_id}"  
}

Фронтенд потом опрашивает:
GET /projects/{project_id}/jobs/{job_id} → статус + когда готово → processed_photo_id → GET /projects/{project_id}/processed-photos/{processed_photo_id}


### Повторная генерация
POST /projects/{project_id}/regenerate

JSON{
  "original_photo_ids": ["uuid1", "uuid2", "uuid3"],
  "prompt": "тот же / новый промпт",
  "mode": "sequential" | "parallel"
}

Ответ (202 Accepted):
{
  "status": "accepted",
  "job_id": "<uuid>",
  "poll_url": "/projects/{project_id}/jobs/{job_id}",
  "message": "Перегенерация запущена для N фото"
}

Фронтенд потом опрашивает:
GET /projects/{project_id}/jobs/{job_id} → статус + когда готово → processed_photo_id → GET /projects/{project_id}/processed-photos/{processed_photo_id}

###Jobs (статус обработки)

GET /projects/{project_id}/jobs/{job_id}
Headers: UserId: <uuid>

Ответ (200 OK):
{
  "status": "pending" | "running" | "completed" | "failed" | "partial",
  "processed_photo_ids": ["uuid1", "uuid2"]   // если completed
  "error_message": "..."                      // если failed
}
