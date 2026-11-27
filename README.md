# StudySync V19

Version 19 updates full-screen welcome, two-step registration with optional photo, sign-in styling, and the single prominent academic setup card in More. Clearing records continues to open academic setup while retaining the account. Existing academic editors and storage are unchanged. Android build/device testing remains required.

# StudySync 1.0 — V17 release candidate

Offline Android academic planner by Umar Shehzad. Kotlin, Jetpack Compose, Room and SQLite. Designed for Software Engineering and Data Science students, with support for custom courses.

## Run
Open the inner StudySync directory in Android Studio, sync Gradle, install SDK 35 if requested, select a device and Run. JDK 17. The archive does not bundle a Gradle wrapper; use Android Studio's compatible Gradle setup. Do not uninstall V16 if you want to retain its local data.

## Accounts
Launch → animated splash → Existing member or New member. Register with email and a password of 8–128 characters, then enter profile details and complete the tutorial. Existing members enter email/password to open their workspace. Sign out returns to the splash. Each new account has separate Room and SQLite files, preferences and photo storage. Passwords are salted PBKDF2-HMAC-SHA256 hashes. This is local authentication, not online identity verification or encrypted database storage. No password reset or cloud recovery. V16 users can claim their previous workspace once by registering with the exact previous profile email on the same installation; this is a migration convenience, not verification of ownership. Other new accounts start empty. Email is the fixed account identifier.

## Personal data
More → Set up my academic data. Add courses first, then assignments, timetable, university week, exams, attendance, grades, goals and study history. Course-linked editors offer course selection. Use one final grade per course and attendance 1/0. Analytics use saved records. Clear data affects only the active account and opens setup. Demo generation replaces active academic records after confirmation. Export PDF from Reports; supplementary JSON backup is not a full account backup.

## Source map
- MainActivity: splash and account session lifecycle
- data/LocalAccounts.kt: credentials and storage namespaces
- data/Database.kt: courses and assignments
- data/StudyRecords.kt: supplementary SQLite records
- ui/StudySyncApp.kt: navigation and active workspace
- ui/screens/AccountScreen.kt: sign-in and registration entry
- ui/screens/AcademicSetupScreen.kt: guided setup checklist
- ui/components/RecordEditor.kt: course-linked record entry
- ui/screens/ReportsScreen.kt: PDF sharing

## Release verification checklist (not executed)
1. Register account A; add a course, grade and attendance; verify graphs and PDF.
2. Sign out; register account B; verify empty workspace; load demo data.
3. Sign out; sign into A; verify A's original records and photo only.
4. Try incorrect password and duplicate email; verify rejection.
5. Clear B's data; verify A unaffected; add B's own data and check analytics.
6. Upgrade V16 without uninstalling; register using its saved email and verify old records.
7. Test notifications, rotation, process restart, both themes and document sharing on device.

## Limitations
No Android SDK/Gradle build or device test was available during packaging. Setup is a navigation checklist rather than a single transactional form. Some academic modules still use supplementary SQLite rather than a unified Room schema. Demo/clear operations span two databases and are not atomic. Notifications are approximate, suppressed for inactive accounts, and not restored after reboot. No remember-me, password change, full backup, biometric lock or comprehensive conflict detection. Existing approved design and specification remain in docs; exact visual parity is not certified. Do not publish as verified until device tests pass.

## Version 18

The welcome screen now offers separate registration and sign-in actions. Registration collects name, university, degree level, programme, semester, email and confirmed password before opening the tutorial. Profile photos can be added in Manage profile. The academic workspace provides direct course and assignment entry points and a two-column setup menu. Existing account storage, charts, PDF sharing and week reminders are retained.

Build verification: source review only; Android SDK/Gradle and device tests were not available in the authoring environment. The workspace uses existing editors; not every proposed structured field or edit operation is implemented. Reminders are approximate and not restored after reboot. Backup is supplementary-record only. Local accounts are not cloud accounts.
