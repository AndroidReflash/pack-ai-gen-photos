# Спецификация: пакетная обработка фотографий ИИ

**Base URL**: `http://localhost:8080`  
**Авторизация**: header `UserId: <uuid>` (временная заглушка)  
**Формат ошибок**: `{ "error": "текст" }`  

## 0) Термины и инварианты

- **Project** — группа обработок (проект клиента/кампании/темы). Содержит processed_photos.
- **Batch** — группа загруженных фотографий (1–100 шт.), единица загрузки.
- **OriginalPhoto** — исходная фотография пользователя. Никогда не удаляется.
- **ProcessingJob** — один запуск обработки (batch или выбранные фото + промпт + режим).
- **ProcessedPhoto** — результат обработки одной исходной фотографии в рамках одного job.
- **PromptSnapshot** — точный текст промпта на момент запуска job (не меняется при редактировании в UI).
- **Галерея** — просмотр сгенерированных фотографий внутри проекта (project → processed_photos).

**Инварианты**:
- Исходные фотографии никогда не удаляются.
- Каждая новая обработка создаёт новые processed_photos — старые остаются.
- Полная история версий сохраняется.
- Нет жёсткой дедупликации — каждый запуск = новая версия.

## 1) Загрузка пакета фотографий

Отдельного эндпоинта для загрузки без обработки нет. Загрузка фотографий происходит в рамках `POST .../process-batch` или `POST .../calibration`.

При загрузке автоматически:
- Создаётся batch (внутренняя группировка загруженных файлов)
- Для каждого файла: сохранение на диск → INSERT INTO original_photos (batch_id, filename, file_path, upload_date, size)

**Проверки** (выполняются в process-batch / calibration):
- Пользователь аутентифицирован (UserId)
- Файлы — валидные изображения (jpg, png и т.д.)
- Размер пакета ≤ лимита (100 файлов / 500 МБ)

2) Запуск обработки (создание ProcessingJob)

API: POST /projects/{project_id}/process-batch (или /calibration, /regenerate — см. ниже)

Ввод (multipart/form-data):

    files[] или original_photo_ids[] (в зависимости от сценария)
    prompt (обязательно)
    mode (обязательно для process-batch и regenerate; "sequential" или "parallel")

Проверки:

    Проект принадлежит пользователю
    Промпт не пустой

Действия:

    Если files[] → создать новый batch
    Если original_photo_ids[] → использовать существующие фото (перегенерация)
    INSERT INTO processing_jobs:
        batch_id (nullable), prompt_snapshot, mode ("sequential"/"parallel"), total_photos, status = 'pending'
        mode — выбирается пользователем (для calibration всегда sequential, т.к. 1 фото)

Результат: 202 Accepted
JSON
{
  "status": "accepted",
  "job_id": "<uuid>",
  "batch_id": "<uuid>",
  "poll_url": "/projects/{project_id}/jobs/{job_id}",
  "message": "Обработка запущена"
}

3) Выполнение обработки (worker / фоновая задача)

Шаг 0. Подготовка
UPDATE processing_jobs SET status = 'running' WHERE id = job_id

Шаг 1. Цикл по фотографиям
Для каждой original_photo:

    Вызов ИИ (image-to-image/edit): файл + prompt_snapshot
    Если успех:
        Сохранить processed_file_path + thumbnail_path
        INSERT processed_photos (original_photo_id, job_id, project_id, processed_file_path, thumbnail_path, success=true)
    Если ошибка:
        INSERT processed_photos (..., success=false)

Шаг 2. Завершение
UPDATE processing_jobs SET status = 'completed' / 'partial' / 'failed'
4) Галерея и просмотр результатов

4.1 Список проектов
GET /projects — список проектов текущего пользователя (UserId из header, с пагинацией, поиском по name/description/tags)

4.2 Галерея проекта
GET /projects/{project_id}/processed-photos — все обработанные фото проекта (пагинация)

4.3 Детали фото
GET /projects/{project_id}/processed-photos/{processed_photo_id} — одна версия

4.4 Повторная обработка
POST /projects/{project_id}/regenerate — перегенерация выбранных original_photo_ids

5) Поведение при изменении промпта

    Промпт фиксируется как prompt_snapshot в processing_jobs — изменения в UI не ломают историю.
    Новая обработка = новый job → новые processed_photos.

6) Дополнительные правила

Удаление:

    original_photos — никогда
    processed_photos — можно удалять (DELETE или soft-delete)
    batches — soft-delete (если нужно очистить список)
    projects — soft-delete

Ошибки:

    Ошибка модели → processed_photos.success = false
    Job может завершиться как 'partial'

Параллельный режим:

    Очередь задач (@Async + ThreadPoolTaskExecutor)
    Ограничение concurrency настраивается в конфигурации приложения

Статусы job:

    pending → running → completed / partial / failed
