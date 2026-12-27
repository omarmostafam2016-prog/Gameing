# Security Specification — منهجي الذكي (Saudi Curriculum Smart Learning)

## 1. Data Invariants
1. **User Isolation**: Every `StudentProfile` at `/users/{userId}` and every `AssessmentAttempt` at `/users/{userId}/assessments/{attemptId}` strictly belongs to the authenticated user (`request.auth.uid == userId` and `data.userId == request.auth.uid`).
2. **Schema & Bounds Integrity**: All strings are bounded with `.size()`, integers are range-checked (`stars`, `xp`, `score`, `totalQuestions`), enums (`activityType`, `maxDifficultyReached`) are restricted to allowed values, and timestamps (`createdAt`, `updatedAt`) must be server timestamps (`<= request.time`).
3. **Immutable History & Immortal Fields**: `userId` and `createdAt` on `/users/{userId}` cannot be mutated on update. `AssessmentAttempt` documents under `/users/{userId}/assessments/{attemptId}` are append-only (`allow update, delete: if false;`).

## 2. The "Dirty Dozen" Payloads
1. **Unauthenticated Profile Read/Write**: `request.auth == null` reading `/users/alice_123`.
2. **Cross-User Profile Read**: User `alice_123` reading `/users/bob_456`.
3. **Identity Spoofing on Create**: User `alice_123` writing `{"userId": "bob_456", ...}` to `/users/alice_123`.
4. **Shadow Field Injection on Profile Create**: Adding `"isAdmin": true` to `/users/alice_123`.
5. **Shadow Field Injection on Profile Update**: Updating `/users/alice_123` with `"isVerified": true`.
6. **Immortal Field Mutation**: Updating `createdAt` or `userId` on `/users/alice_123`.
7. **Negative Stars/XP Injection**: Setting `"stars": -500` or `"xp": -10`.
8. **Oversized String DoS**: Setting `studentName` to a 5,000-character string.
9. **Unbounded Badge List DoS**: Passing 100 items in `unlockedBadges`.
10. **Invalid Assessment Activity Enum**: Creating an assessment with `"activityType": "hacked_mode"`.
11. **Out-of-Range Assessment Score**: Creating an assessment with `"score": 999`.
12. **Mutating Completed Assessment**: Attempting `update` or `delete` on `/users/alice_123/assessments/att_1`.
