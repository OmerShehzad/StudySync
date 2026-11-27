# Version 0.4.0 — release candidate

Open the inner StudySync folder. Load synthetic demo data from More on a fresh install. Existing records are retained; demo loading is guarded by the existing flags.

New: richer demo data, attendance/GPA/session charts, saved completed focus sessions, expanded ViewModel formatting.

Source walkthrough: MainActivity → ui/StudySyncApp → ui/screens → AcademicViewModel → data/Database. Supplementary tools use StudyRecords. Compose replaces XML layouts.

Limitations: no Android build or device verification here; reporting, backup/restore, onboarding, background notifications and full scheduling remain incomplete. GPA is unweighted. Some inherited source remains compact. Demo data is fictional.
