# Learn Englisk — Backend API Specification

> **Mục đích**: Tài liệu này mô tả **tất cả tính năng** của frontend, giúp backend developer hiểu rõ dữ liệu cần thiết để xây dựng API.
>
> Frontend: **Next.js 15** + TypeScript, **Tailwind CSS v4**, **shadcn/ui**, **recharts**, **framer-motion**, **@tanstack/react-table**, **Redux Toolkit**

---

## Mục lục

1. [Tổng quan kiến trúc](#1-tổng-quan-kiến-trúc)
2. [Authentication & User](#2-authentication--user)
3. [Module: Lessons — Lộ trình học](#3-module-lessons--lộ-trình-học)
4. [Module: Quiz — Làm bài](#4-module-quiz--làm-bài)
5. [Module: Flashcards — Luyện từ vựng](#5-module-flashcards--luyện-từ-vựng)
6. [Module: TOEIC Vocab Mastery](#6-module-toeic-vocab-mastery)
7. [Module: Learning Hub — Nghe & Đọc](#7-module-learning-hub--nghe--đọc)
8. [Module: User Dashboard — Tiến trình](#8-module-user-dashboard--tiến-trình)
9. [Module: Admin Control Center](#9-module-admin-control-center)
10. [State Management (Redux)](#10-state-management-redux)
11. [Data Models Summary](#11-data-models-summary)
12. [Proposed API Endpoints](#12-proposed-api-endpoints)

---

## 1. Tổng quan kiến trúc

```
App Routes
├── /                    → Home (Dashboard chung)
├── /lessons             → Danh sách Unit & Lesson (lộ trình Duolingo-style)
├── /lessons/[id]        → Chi tiết bài học
├── /lessons/[id]/practice → Làm bài quiz cho lesson
├── /flashcards          → Flashcard cơ bản (swipe left/right)
├── /flashcards/mastery  → TOEIC Vocab Mastery (theo score range)
├── /learning-hub        → PDF Reader + Audio Player + Vocab sidebar
├── /progress            → User Dashboard (tiến trình học tập)
├── /admin               → Admin Control Center
└── /settings            → Cài đặt (chưa implement)
```

### Layout
- **AppLayout**: Sidebar (desktop overlay) + Topbar + MobileNav (drawer)
- Sidebar navigation hiển thị: Trang chủ, Bài học, Flashcards, Nghe & Đọc, Luyện đề, Tiến trình, Admin, Cài đặt
- Hỗ trợ 2 themes: **Adult (Blue)** và **Kids (Yellow/Orange)** via CSS variables

---

## 2. Authentication & User

> ⚠️ **Hiện tại frontend chưa có auth flow.** Backend cần cung cấp:

| Tính năng | Mô tả |
|-----------|-------|
| Register / Login | Email + Password hoặc Google OAuth |
| User Profile | Tên, avatar, target TOEIC score, theme preference (adult/kids) |
| Session | JWT hoặc session cookie |
| Role | `user` / `admin` (để phân quyền Admin panel) |

---

## 3. Module: Lessons — Lộ trình học

**Route**: `/lessons` → danh sách units, `/lessons/[id]` → chi tiết, `/lessons/[id]/practice` → quiz

### 3.1 Data Model: Unit

```typescript
interface Unit {
    id: string;                    // "u1", "u2", ...
    title: string;                 // "Unit 1: Hello & Greetings"
    description: string;           // "Learn how to say hello..."
    level: number;                 // 1, 2, 3, ...
    color: string;                 // Theme color class
    lessons: Lesson[];             // Ordered list of lessons
}
```

### 3.2 Data Model: Lesson

```typescript
type LessonType = "vocab" | "grammar" | "listening" | "quiz";
type LessonStatus = "locked" | "unlocked" | "completed";

interface Lesson {
    id: string;                    // "l1-1", "l1-2", ...
    title: string;                 // "Say Hello"
    type: LessonType;
    status: LessonStatus;          // Computed from user progress
    stars: number;                 // 0-3 (best attempt)
    position: { x: number; y: number };  // Visual layout on path map
    questions?: Question[];        // Questions for this lesson
}
```

### 3.3 Unlock Logic (Frontend hiện tính)
- Lesson đầu tiên luôn `unlocked`
- Lesson N chỉ `unlocked` khi lesson N-1 đã `completed`
- Khi hoàn thành, `status = "completed"` + `stars = 0-3`
- **Backend nên tính toán status** dựa trên `completedLessons` của user

### 3.4 UI Behavior
- Units hiển thị dạng card với color theme
- Lessons hiển thị dạng **path map** (vertical path giống Duolingo)
- Mỗi lesson node: icon theo type, stars, lock state
- Click lesson `unlocked` → navigate to `/lessons/[id]` hoặc `/lessons/[id]/practice`

---

## 4. Module: Quiz — Làm bài

**Route**: `/lessons/[id]/practice`

### 4.1 Data Model: Question

```typescript
type QuestionType = "SELECT_IMAGE" | "SELECT_WORD" | "ARRANGE_SENTENCE";

interface Question {
    id: string;
    type: QuestionType;
    question: string;              // Đề bài (Vietnamese prompt)
    options?: string[];            // Choices (for SELECT_* or ARRANGE_*)
    correctAnswer: string | string[];  // string for SELECT, string[] for ARRANGE
    image?: string;                // Image URL (for SELECT_IMAGE)
    audio?: string;                // Audio URL (for listening)
}
```

### 4.2 Question Types

| Type | UI | Mô tả |
|------|----|--------|
| `SELECT_WORD` | Radio buttons / chips | Chọn 1 từ đúng từ 4 options |
| `SELECT_IMAGE` | Image grid | Chọn hình ảnh đúng |
| `ARRANGE_SENTENCE` | Drag-and-drop word chips | Sắp xếp từ thành câu hoàn chỉnh |

### 4.3 Quiz Flow
1. User mở practice → load `questions[]` của lesson
2. Hiển thị progress bar (% questions answered)
3. Hearts system: bắt đầu = 5 ❤️, sai = -1, hết hearts = fail
4. Hoàn thành → **score** (% đúng), **stars** (1-3 based on score)
5. Submit result: `{ lessonId, stars, score }`

### 4.4 API cần
```
GET  /api/lessons/:lessonId/questions → Question[]
POST /api/lessons/:lessonId/complete  → { stars, score, xpEarned, pointsEarned }
```

---

## 5. Module: Flashcards — Luyện từ vựng

**Route**: `/flashcards`

### 5.1 Data Model: Flashcard

```typescript
interface Flashcard {
    id: string;
    word: string;        // "Apple"
    meaning: string;     // "Quả táo"
    image?: string;      // Image URL
    example?: string;    // "I eat an apple every day."
}
```

### 5.2 UI Behavior
- **Tinder-style swipe cards** (framer-motion drag)
- Mỗi card: mặt trước = word + image, mặt sau = meaning + example
- **Tap** = flip card (xem nghĩa)
- **Swipe right** = "Đã thuộc" ✅
- **Swipe left** = "Học lại" 🔄
- Hoàn thành všech cards → completion screen (số đã thuộc / tổng)
- Nút "Học lại" → reset deck

### 5.3 API cần
```
GET  /api/flashcards?lessonId=xxx    → Flashcard[]
POST /api/flashcards/progress        → { cardId, mastered: boolean }
```

---

## 6. Module: TOEIC Vocab Mastery

**Route**: `/flashcards/mastery`

### 6.1 Data Model: VocabWord

```typescript
interface VocabWord {
    id: string;
    word: string;            // "company"
    meaning: string;         // "công ty"
    phonetic: string;        // "/ˈkʌmpəni/"
    example: string;         // "She works for a large company."
    exampleVi: string;       // "Cô ấy làm việc cho một công ty lớn."
    partOfSpeech: string;    // "noun", "verb", "adj", "adv"
}

interface ScoreRange {
    id: string;              // "100-300"
    label: string;           // "100–300"
    min: number;
    max: number;
    color: string;
    description: string;     // "Cơ bản"
}
```

### 6.2 Score Ranges
Từ vựng được nhóm theo mức điểm TOEIC:

| Range | Label | Description |
|-------|-------|-------------|
| 100-300 | Cơ bản | Basic vocabulary |
| 300-500 | Sơ cấp | Elementary |
| 500-700 | Trung cấp | Intermediate |
| 700-850 | Cao cấp | Advanced |
| 850-990 | Chuyên gia | Expert |

### 6.3 UI Behavior
- User chọn score range trước khi bắt đầu
- Cards **swipe right = biết**, **swipe left = chưa biết**
- Progress bar hiển thị current / total
- Stats per range: `{ known: number, total: number }`
- Completion screen: tỷ lệ thuộc, nút restart hoặc đổi range
- **TTS (Tex-to-Speech)**: browser built-in, không cần backend

### 6.4 API cần
```
GET  /api/vocab?scoreRange=500-700   → VocabWord[]
GET  /api/vocab/ranges               → ScoreRange[] + stats per range
POST /api/vocab/progress             → { wordId, known: boolean }
GET  /api/vocab/progress?range=xxx   → { known: number, total: number }
```

---

## 7. Module: Learning Hub — Nghe & Đọc

**Route**: `/learning-hub`

### 7.1 Data Models

```typescript
// Sách/tài liệu PDF
interface LearningResource {
    id: string;
    title: string;
    pdfUrl: string;          // URL to PDF file
    playlist: Track[];       // Audio tracks associated with this resource
    vocabList: StudyVocab[]; // Vocabulary from this resource
}

// Audio track
interface Track {
    id: string;
    title: string;           // "Introduction to AI"
    artist: string;          // "Learn English Pod"
    src: string;             // Audio URL (MP3)
}

// Vocab from PDF/lesson content
interface StudyVocab {
    id: string;
    word: string;
    meaning: string;
    phonetic: string;
    partOfSpeech: string;    // "verb", "adj", "noun"
    example: string;
}
```

### 7.2 UI Layout
- **Desktop**: 3-panel resizable layout (PDF | Audio | Vocab sidebar)
- **Mobile**: PDF fullscreen + floating audio button + bottom sheet vocab drawer
- **PDF Viewer**: React-PDF, zooming, page navigation
- **Audio Player**: Play/pause, seek, duration, playlist (next/prev track)
- **Vocab Panel**: Từ vựng trích từ tài liệu, có:
  - **TTS** button per word
  - **Favorite** toggle (⭐️)
  - **Highlight** toggle (🖍️)
  - Filter: All / Favorites only
  - Search/count display

### 7.3 API cần
```
GET  /api/resources                  → LearningResource[] (list)
GET  /api/resources/:id              → LearningResource (detail + pdf URL + playlist + vocab)
POST /api/resources/:id/vocab/save   → { vocabId, favorite: boolean, highlighted: boolean }
```

---

## 8. Module: User Dashboard — Tiến trình

**Route**: `/progress`

### 8.1 Sections

#### a) Hero — TOEIC Score Gauge
- Hiển thị **điểm TOEIC dự kiến** (10-990)
- Tính dựa trên lịch sử quiz: accuracy, vocab mastery, lessons completed
- SVG arc gauge với gradient (red→blue theo score)
- Tier label: Beginner / Intermediate / Advanced / Expert

**API cần**:
```
GET /api/user/predicted-score → { score: number, tier: string }
```

#### b) Mini Stats
| Stat | Mô tả |
|------|--------|
| Bài đã làm | Tổng số lessons completed |
| Accuracy | % trả lời đúng trung bình |
| Streak | Số ngày học liên tục |
| Thời gian học | Tổng giờ học |

**API cần**:
```
GET /api/user/stats → { lessonsCompleted, accuracy, streakDays, totalHours }
```

#### c) Activity Map — Learning Streak Heatmap
- Heatmap kiểu **GitHub contribution graph**
- Grid 7 rows (Mon→Sun) × 52 weeks
- Color intensity = số activity trong ngày (0-4 levels)
- **Phone**: chỉ 4 tuần gần nhất
- **Tablet/Desktop**: full year
- Tooltip: ngày + số activities

**API cần**:
```
GET /api/user/activity?year=2026 → Array<{ date: string, level: number }>
```

#### d) Courses In-Progress Cards
- Hiển thị sách/khóa đang học dở
- Mỗi card: title, icon, progress %, done/total
- **Mobile**: horizontal carousel (snap-x scrolling)
- **Desktop**: 3-column grid

**API cần**:
```
GET /api/user/courses/in-progress → Array<{
    id: string,
    title: string,
    emoji: string,
    progress: number,        // 0-100
    total: number,
    done: number,
    color: string
}>
```

#### e) Recent Milestones
- Thành tích gần đây (emoji + text + time + XP earned)
```
GET /api/user/milestones?limit=5 → Array<{ emoji, text, time, xp }>
```

---

## 9. Module: Admin Control Center

**Route**: `/admin` (yêu cầu role `admin`)

### 9.1 Tab: Data Management — Từ vựng

**UI**: Table với filtering + mobile card list

#### Filters:
- **Part of Speech**: noun, verb, adj, adv, prep, conj
- **Score Range**: 100–300, 300–500, 500–700, 700–850, 850–990

#### Table Columns:
| Column | Type |
|--------|------|
| word | string |
| meaning | string |
| partOfSpeech | string (badge) |
| scoreRange | string (color-coded badge) |
| phonetic | string |
| example | string |

#### Features:
- Sorting (by word)
- Pagination (server-side preferred)
- TTS button per row
- Mobile: card list view

**API cần**:
```
GET    /api/admin/vocab?part=noun&range=500-700&page=1&limit=20 → { data: VocabEntry[], total: number }
PUT    /api/admin/vocab/:id → updated VocabEntry
DELETE /api/admin/vocab/:id → void
```

---

### 9.2 Tab: AI Integration

**Workflow**:
1. Admin paste **JSON array** từ ChatGPT vào textarea
2. Click **"Validate & Preview"** → frontend parse JSON, check required fields
3. Preview grid hiển thị từng word card
4. Click **"Push to Backend"** → bulk insert

#### JSON format mà AI trả về:
```json
[
    {
        "word": "negotiate",
        "meaning": "đàm phán",
        "phonetic": "/nɪˈɡoʊʃieɪt/",
        "partOfSpeech": "verb",
        "example": "They negotiated a new contract.",
        "exampleVi": "Họ đã đàm phán một hợp đồng mới.",
        "scoreRange": "500-700"
    }
]
```

#### Validation rules (frontend):
- Mỗi item phải có: `word`, `meaning`, `partOfSpeech`
- Array không rỗng
- JSON hợp lệ

**API cần**:
```
POST /api/admin/vocab/bulk → { items: VocabEntry[] } → { inserted: number, errors: string[] }
```

---

### 9.3 Tab: User Management

Hiển thị thống kê người dùng:

#### Summary Cards:
- Total Users
- Active Users (tháng này)
- Trung bình bài/user
- Tỷ lệ giữ chân (retention %)

#### Charts:
1. **Bar Chart**: Users & Active users theo tháng (12 tháng)
2. **Donut Chart**: Phân bố điểm (A/B/C/D theo score range)
3. **Area Chart**: Xu hướng hoạt động theo tháng

**API cần**:
```
GET /api/admin/stats/users     → { total, activeThisMonth, avgLessonsPerUser, retentionRate }
GET /api/admin/stats/growth    → Array<{ month: string, users: number, active: number }>
GET /api/admin/stats/scores    → Array<{ name: string, value: number, color: string }>
GET /api/admin/stats/activity  → Array<{ month: string, sessions: number }>
```

---

### 9.4 Tab: Drive Sync

**Workflow**:
1. Admin click **"Đồng bộ từ Drive"**
2. Backend đọc Google Sheets / Drive folder → parse dữ liệu
3. Frontend hiển thị progress circle (0→100%)
4. Completion: checkmark + breakdown (số vocab mới, updated, skipped)

**API cần**:
```
POST /api/admin/sync/drive → starts sync job
GET  /api/admin/sync/status → { progress: number, status: string, details?: SyncResult }

interface SyncResult {
    newWords: number;
    updated: number;
    skipped: number;
    lastSyncTime: string;   // ISO datetime
}
```

> **Gợi ý**: Dùng WebSocket hoặc SSE để push progress realtime thay vì polling.

---

## 10. State Management (Redux)

### ProgressSlice (client-side state, cần sync với backend)

```typescript
interface LessonProgress {
    stars: number;     // 0-3
    score: number;     // 0-100
}

interface ProgressState {
    xp: number;                    // Experience points
    hearts: number;                // Remaining hearts (max 5)
    points: number;                // Coins/points
    completedLessons: Record<string, LessonProgress>;  // lessonId → progress
}
```

#### Actions:
| Action | Payload | Effect |
|--------|---------|--------|
| `completeLesson` | `{ id, stars, score }` | Lưu progress, +XP (+10/star), +Points (+5/star) |
| `decreaseHearts` | — | hearts - 1 (min 0) |
| `refillHearts` | — | hearts = 5 |
| `resetProgress` | — | Reset toàn bộ |
| `loadProgress` | `ProgressState` | Load from backend |

**API cần để sync**:
```
GET  /api/user/progress      → ProgressState
POST /api/user/progress/sync  → ProgressState (merge)
```

---

## 11. Data Models Summary

```mermaid
erDiagram
    USER ||--o{ LESSON_PROGRESS : completes
    USER ||--o{ VOCAB_PROGRESS : studies
    USER ||--o{ ACTIVITY_LOG : generates
    USER ||--o{ COURSE_ENROLLMENT : enrolls

    UNIT ||--|{ LESSON : contains
    LESSON ||--o{ QUESTION : has

    SCORE_RANGE ||--|{ VOCAB_WORD : groups
    LEARNING_RESOURCE ||--o{ TRACK : has
    LEARNING_RESOURCE ||--o{ STUDY_VOCAB : contains

    USER {
        string id PK
        string name
        string email
        string role
        int targetScore
        string themePreference
    }

    UNIT {
        string id PK
        string title
        string description
        int level
        string color
    }

    LESSON {
        string id PK
        string unitId FK
        string title
        string type
        int orderIndex
    }

    QUESTION {
        string id PK
        string lessonId FK
        string type
        string question
        json options
        json correctAnswer
        string imageUrl
        string audioUrl
    }

    VOCAB_WORD {
        string id PK
        string word
        string meaning
        string phonetic
        string partOfSpeech
        string example
        string exampleVi
        string scoreRange FK
    }

    LESSON_PROGRESS {
        string userId FK
        string lessonId FK
        int stars
        int score
        datetime completedAt
    }

    VOCAB_PROGRESS {
        string userId FK
        string wordId FK
        boolean known
        datetime lastReviewed
    }

    ACTIVITY_LOG {
        string userId FK
        date date
        int activityCount
    }
}
```

---

## 12. Proposed API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Đăng ký |
| POST | `/api/auth/login` | Đăng nhập → JWT |
| GET | `/api/auth/me` | Profile hiện tại |

### Lessons & Quiz
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/units` | Tất cả units + lessons (summary) |
| GET | `/api/lessons/:id` | Chi tiết lesson |
| GET | `/api/lessons/:id/questions` | Questions cho quiz |
| POST | `/api/lessons/:id/complete` | Submit quiz result |

### Flashcards
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/flashcards` | Flashcard deck (basic) |
| POST | `/api/flashcards/progress` | Update mastery per card |

### TOEIC Vocab
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/vocab/ranges` | Score ranges + stats |
| GET | `/api/vocab?range=xxx` | Vocab by score range |
| POST | `/api/vocab/progress` | Update known/unknown per word |

### Learning Hub
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/resources` | List resources |
| GET | `/api/resources/:id` | Resource + PDF + audio + vocab |
| POST | `/api/resources/:id/vocab/save` | Save favorite/highlight |

### User Progress & Dashboard
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/user/progress` | Full progress state |
| POST | `/api/user/progress/sync` | Sync progress |
| GET | `/api/user/predicted-score` | Predicted TOEIC score |
| GET | `/api/user/stats` | Summary stats |
| GET | `/api/user/activity?year=xxxx` | Activity heatmap data |
| GET | `/api/user/courses/in-progress` | In-progress courses |
| GET | `/api/user/milestones` | Recent achievements |

### Admin
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/vocab` | Vocab list (paginated, filterable) |
| PUT | `/api/admin/vocab/:id` | Update vocab entry |
| DELETE | `/api/admin/vocab/:id` | Delete vocab entry |
| POST | `/api/admin/vocab/bulk` | Bulk insert from AI JSON |
| GET | `/api/admin/stats/users` | User summary stats |
| GET | `/api/admin/stats/growth` | Monthly growth data |
| GET | `/api/admin/stats/scores` | Score distribution |
| GET | `/api/admin/stats/activity` | Activity trends |
| POST | `/api/admin/sync/drive` | Start Drive sync |
| GET | `/api/admin/sync/status` | Sync progress |

---

> **Ghi chú cho Backend Developer:**
> - Tất cả response nên trả JSON với format `{ data, error?, meta? }`
> - Pagination: `{ page, limit, total }` trong `meta`
> - File uploads (PDF, audio): dùng presigned URLs hoặc S3
> - TTS: Frontend dùng browser built-in `speechSynthesis`, không cần API
> - Theme (adult/kids): chỉ là CSS client-side, không cần backend logic
> - Hearts refill: có thể dùng timer-based (refill sau mỗi 30 phút) hoặc point-based
