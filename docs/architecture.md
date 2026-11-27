# Implemented architecture
Compose -> AcademicViewModel -> AcademicRepository -> AcademicDao -> Room SQLite. Reactive Flow updates UI; pure AcademicRules contains calculations. Manual dependency injection avoids Hilt overhead.

```mermaid
erDiagram
 Course ||--o{ Assignment : owns
 Course { long id PK
 string code UK
 string name
 int credits }
 Assignment { long id PK
 long courseId FK
 string title
 long due
 int minutes
 int priority
 boolean done }
```
Priority = 4p + 12/(1+max(0,daysUntilDue)) + minutes/60. This ranks work, does not allocate time slots. GPA is credit-weighted on a fixed 4-point scale; attendance is present/total. No migration is needed for initial schema; future changes require explicit migrations.
