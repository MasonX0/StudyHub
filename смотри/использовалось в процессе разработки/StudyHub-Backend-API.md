# StudyHub — API для бэкенда

Срез текущих Retrofit-интерфейсов Android. В документе 33 маршрута, все сетевые DTO и связи. Пути относительны к базовому HTTPS URL. Приложение сейчас работает с моками через Koin.

В схемах ниже ключи записаны как в JSON. `T?` означает, что допустим JSON `null`. Значение после `=` — дефолт Kotlin при отсутствии поля. Nullable-поле без дефолта передавайте явно, даже когда значение равно `null`. Массив над типом означает JSON-массив, а `unique` обозначает множество без повторов. «Без тела» — Retrofit-ответ `Unit`, успешный HTTP-статус можно вернуть как `204`. Для ошибок клиент определяет сбой по HTTP-статусу, общий JSON-формат ошибок пока не задан.

## Авторизация — AuthApi

| Метод и путь | Тело запроса | Ответ |
|---|---|---|
| POST /auth/session | CredentialsDto | SessionDto и заголовок Set-Cookie |
| DELETE /auth/session | — | Без тела |
| POST /auth/password/code | EmailDto | Без тела |
| POST /auth/password/verify | CodeDto | ProofDto |
| POST /auth/password/reset | ResetPasswordDto | Без тела |

~~~text
CredentialsDto   { email: string, password: string }
SessionDto       { user_id: string, expires_at: int64 }
EmailDto         { email: string }
CodeDto          { email: string, code: string }
ProofDto         { proof: string }
ResetPasswordDto { email: string, proof: string, password: string }
~~~

Вход ожидает одновременно JSON `SessionDto` и `Set-Cookie: session=<value>`. Подготовленный Retrofit-интерсептор отправляет `Cookie: session=<value>` на настроенный HTTPS origin. Время жизни сессии по требованиям — сутки, `expires_at` — Unix epoch в миллисекундах. `user_id` используется в запросе своего расписания. Восстановление связывается по email, ответ проверки кода передаётся как `proof` при смене пароля. Мок принимает код без проверки почты.

## Расписание — ScheduleApi

| Метод и путь | Query | Ответ |
|---|---|---|
| GET /users/{userId}/schedule | date? | ScheduleDto |
| GET /schedule/groups | group_name, date? | ScheduleDto |
| GET /schedule/lessons/{lessonId} | — | LessonDetailsDto |

~~~text
ScheduleDto {
  group_id: string, title: string, lessons: LessonPreviewDto[],
  changes: ScheduleChangeDto[] = []
}

LessonPreviewDto {
  id: string, discipline: string, day_of_week: string, time: string,
  week_number: string, type: string, subgroup_number: int,
  lector: string, location: string,
  checked_in: string? = null, note_type: string? = null,
  date: string? = null, starts_at: string? = null, ends_at: string? = null
}

LessonDetailsDto  { id: string, subgroups: LessonSubgroupDto[] }
LessonSubgroupDto { id: string, number: int, teacher: string, room: string }
ScheduleChangeDto { id: string, lesson_id: string? = null, changed_at: int64, summary: string }
~~~

`day_of_week` — имя Java DayOfWeek, например `FRIDAY`. `date` — ISO `YYYY-MM-DD`, в том числе в query. `starts_at` и `ends_at` — ISO local time, например `08:45`. `time` — отображаемый диапазон и запасной источник для клиента, например `08:45 - 10:20`. `changed_at` — epoch в миллисекундах. Часовой пояс локальных полей нужно согласовать перед интеграцией.

`LessonPreviewDto.id` используется при открытии деталей и как `lesson_id` в заметках. В рабочем бэкенде он должен различать конкретные занятия на разных датах. Список подгрупп в деталях содержит преподавателей и аудитории, включая обе подгруппы объединённой лабораторной. Заметки для пары получаются через NoteApi. Экран изменений отбирает события за последние семь дней.

## Чаты — ChannelApi, MessageApi, ChatTopicApi

| Метод и путь | Query или тело | Ответ |
|---|---|---|
| GET /channels | archived?, topic_id?, query? | ChannelPreviewDto[] |
| GET /channels/{id} | — | ChannelDetailsDto |
| PATCH /channels | ChannelUpdateDto | Без тела |
| GET /channels/{id}/messages | — | MessageDto[] |
| GET /messages/search | q, archived | MessageMatchDto[] |
| PUT /channels/{id}/messages/{message_id}/reaction | ReactionDto | Без тела |
| DELETE /channels/{id}/messages/{message_id}/reaction | — | Без тела |
| GET /chat-topics | — | ChatTopicDto[] |
| PUT /chat-topics/{id} | ChatTopicDto | Без тела |
| DELETE /chat-topics/{id} | — | Без тела |

~~~text
ChannelPreviewDto {
  id: string, name: string, teacher: string, preview: string,
  updated_at: int64, priority: int, pinned: bool = false,
  archived: bool = false, topic: string? = null, unread_count: int = 0
}

ChannelDetailsDto {
  id: string, name: string, teacher: string,
  description: string = "", can_post: bool = false
}

ChannelUpdateDto { ids: string[] unique, archived: bool?, pinned: bool?, topic: string? }

MessageDto {
  id: string, author: string, text: string, reaction: string? = null,
  author_role: string = "teacher", priority: int = 0, sent_at: int64? = null
}

MessageMatchDto { channel_id: string, message: MessageDto }
ReactionDto     { emoji: string }
ChatTopicDto    { id: string, name: string }
~~~

`updated_at` и `sent_at` — epoch в миллисекундах. `topic` в DTO и `topic_id` в query ссылаются на `ChatTopicDto.id`. При отсутствии query-фильтра поле не ограничивает выборку. `query` ищет по имени канала и преподавателю, а `q` — по тексту сообщений. Открытие канала раздельно запрашивает детали и историю.

`PATCH` применяет изменения ко всем `ids`. В этом запросе `null` означает оставить поле как есть, `false` явно снимает флаг. В текущем контракте удаление темы очищает её ссылки в каналах. Отдельного действия для снятия темы с выбранного канала нет. Реакция идентифицируется каналом, сообщением и текущим пользователем. Студент читает и ставит реакции, маршрута публикации сообщений сейчас нет.

## Заметки — NoteApi, NoteBlockApi, NoteTopicApi

| Метод и путь | Query или тело | Ответ |
|---|---|---|
| GET /notes | lesson_id?, query?, topic_id? | NotePreviewDto[] |
| GET /notes/{id} | — | NoteDetailsDto |
| PUT /notes/{id} | NoteWriteDto | Без тела |
| DELETE /notes/{id} | — | Без тела |
| PUT /notes/{id}/pin | NotePinDto | Без тела |
| PUT /notes/{id}/lesson | NoteLessonUpdateDto | Без тела |
| PUT /notes/topic | NoteTopicAssignmentDto | Без тела |
| GET /notes/{id}/blocks | — | BlockDto[] |
| PUT /notes/{id}/blocks | BlockDto[] | Без тела |
| GET /note-topics | — | TopicDto[] |
| PUT /note-topics/{id} | TopicDto | Без тела |
| DELETE /note-topics/{id} | — | Без тела |

~~~text
NotePreviewDto {
  id: string, title: string, preview: string = "", pinned: bool = false,
  topic_id: string? = null, lesson_id: string? = null, author_role: string = "personal"
}

NoteDetailsDto {
  id: string, title: string, topic_id: string?, lesson_id: string?,
  preview: string = "", pinned: bool = false, author_role: string = "personal",
  lesson_context: NoteLessonContextDto? = null, description: string = ""
}

NoteWriteDto {
  title: string, topic_id: string?, lesson_id: string?, blocks: BlockDto[],
  description: string = ""
}

BlockDto               { id: string, text: string, title: string = "", emoji: string? = null }
NoteLessonContextDto   { title: string, date: string? = null, room: string? = null }
NoteLessonUpdateDto    { lesson_id: string? }
NoteTopicAssignmentDto { note_ids: string[] unique, topic_id: string? }
NotePinDto             { pinned: bool }
TopicDto               { id: string, name: string }
~~~

Список без `lesson_id` используется для личных заметок. Запрос по `lesson_id` возвращает доступные заметки к паре, включая преподавателя и старосту. `author_role` принимает `personal`, `teacher` или `group_lead`. Право изменения проверяется сервером по автору, студент не изменяет чужие записи. `query` ищет по заголовку, описанию, превью и заголовкам и тексту блоков. При открытии сначала получаются детали заметки, затем блоки.

`PUT /notes/{id}` создаёт или обновляет заметку по ID, сгенерированному клиентом, и передаёт весь список блоков. Отдельный `PUT /notes/{id}/blocks` также заменяет весь список блоков. `lesson_id` при создании из расписания передаётся сразу. Для существующей заметки Android запрашивает расписание на выбранную дату и после подтверждения отправляет `PUT /notes/{id}/lesson`. В этом запросе `lesson_id: null` снимает привязку.

`topic_id` ссылается на `TopicDto.id`. В массовом назначении `topic_id: null` переносит выбранные заметки в «Общее». Удаление темы тоже очищает связь, сохраняя заметки. Темы заметок и чатов независимы. Массовую операцию следует выполнять атомарно.

## Учёба — LearningApi

| Метод и путь | Ответ |
|---|---|
| GET /profile | ProfileDto |
| GET /profile/group/members | string[] |
| GET /courses | CourseDto[] |

~~~text
ProfileDto {
  name: string, group: string, course: int, weekly_tasks: int, total_tasks: int,
  avatar_url: string? = null, academic_performance: AcademicPerformanceDto[] = []
}

AcademicPerformanceDto { period: string, score: double }
CourseDto               { id: string, title: string, teacher: string, resources: string[] }
~~~

`ProfileDto.group` — отображаемое имя группы. В текущем DTO профиля нет ключа `group_id`, поэтому клиент не использует его как ссылку на `ScheduleDto.group_id`. Список участников пока передаётся строками. `course` — номер курса обучения, а `CourseDto.id` идентифицирует запись из `GET /courses`.

## Карта связей

| Откуда | Куда | Связь |
|---|---|---|
| SessionDto.user_id | /users/{userId}/schedule | Пользователь запрашивает расписание своей группы |
| ScheduleDto.lessons[].id | /schedule/lessons/{lessonId} | Превью → детали занятия → подгруппы |
| NotePreviewDto / NoteDetailsDto / NoteWriteDto.lesson_id | LessonPreviewDto.id | У заметки 0 или 1 занятие, у занятия много заметок |
| ScheduleChangeDto.lesson_id | LessonPreviewDto.id | Изменение может относиться к конкретному занятию |
| Note*Dto.topic_id | TopicDto.id | Одна тема на заметку, много заметок на тему |
| /notes/{id}/blocks | ID заметки | Блоки принадлежат заметке, их порядок задаёт массив |
| ChannelPreviewDto.topic | ChatTopicDto.id | Одна тема на канал, много каналов на тему |
| ChannelPreviewDto.id | ChannelDetailsDto.id | Один канал, две формы ответа |
| MessageMatchDto.channel_id | ChannelPreviewDto.id | Результат поиска открывает соответствующий канал |
| /channels/{id}/messages/{message_id}/reaction | ID канала и MessageDto.id | Реакция на сообщение от текущего пользователя |

## Что уточнить при подключении сервера

- Согласовать часовой пояс расписания и проверить, что ID занятия стабилен при повторном запросе той же даты и отличен для другого занятия.
- Зафиксировать HTTP-статусы ошибок, обработку истечения сессии и `401`. Контракты ниже уровня HTTP проверялись по Android-коду и мокам, серверная совместимость в этом документе не подтверждается.
- Добавить контрактные примеры на фильтры, удаление тем, массовое назначение, `null` в запросах связи и сериализацию полей дат.
