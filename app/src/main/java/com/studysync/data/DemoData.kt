package com.studysync.data

/** Fictional academic records for demonstrating the application. */
object DemoData {
    val subjects = listOf(
        "Machine Learning", "Data Science", "Software Engineering",
        "Database Systems", "Research Methods", "Artificial Intelligence",
        "Data Structures and Algorithms", "Software Testing", "Data Mining", "Applied Statistics"
    )

    fun randomize(store: StudyRecords, seed: Int) {
        val random = kotlin.random.Random(seed)
        val records = org.json.JSONArray()
        fun add(category: String, title: String, detail: String, value: Double) {
            records.put(org.json.JSONObject()
                .put("category", category)
                .put("title", title)
                .put("detail", detail)
                .put("value", value))
        }
        subjects.forEachIndexed { index, subject ->
            add("Grades", subject, "Final course grade", random.nextInt(10, 17) / 4.0)
            add("Timetable", subject, "Weekday ${index % 5 + 1}, 10:00", 60.0)
            add("Examinations", subject, "Revision assessment", random.nextInt(5, 25).toDouble())
            repeat(12) { lesson ->
                add("Attendance", subject, "Class ${lesson + 1}", if (random.nextInt(100) < 88) 1.0 else 0.0)
            }
            add("Goals", "Revise $subject", "Semester target", random.nextInt(20, 96).toDouble())
            add("Notes", subject, "Review lecture examples and practice questions", 0.0)
            add("Study plan", subject, "Revision block", random.nextInt(2, 7) * 15.0)
            add("Reminders", subject, "Review upcoming deadline", 1.0)
        }
        repeat(28) { day ->
            add("Study history", subjects[day % subjects.size], "Demo day ${day + 1}", random.nextInt(2, 13) * 15.0)
        }
        store.restore(records.toString())
    }

    fun load(store: StudyRecords) {
        val subjects = DemoData.subjects
        subjects.forEachIndexed { index, subject ->
            store.add("Grades", StudyRecord(subject, "Demo assessment", 3.0 + index % 3 * 0.5))
            store.add("Timetable", StudyRecord(subject, "Weekday ${index % 5 + 1}, 10:00", 60.0))
            store.add("Examinations", StudyRecord(subject, "Demo examination", (index + 7).toDouble()))
            repeat(10) { lesson ->
                val present = if (lesson == 9 && index < 5) 0.0 else 1.0
                store.add("Attendance", StudyRecord(subject, "Demo class ${lesson + 1}", present))
            }
        }
        repeat(7) { day ->
            store.add("Study history", StudyRecord("Revision ${day + 1}", "Demo day ${day + 1}", 45.0 + day * 15))
        }
        store.add("Goals", StudyRecord("Finish revision", "Demo semester goal", 65.0))
        store.add("Notes", StudyRecord("Research methods", "Review evaluation metrics and validation", 0.0))
        store.add("Study plan", StudyRecord("Review machine learning", "Demo study block", 60.0))
        store.add("Reminders", StudyRecord("Submit coursework", "Demo reminder", 1.0))
    }
}
