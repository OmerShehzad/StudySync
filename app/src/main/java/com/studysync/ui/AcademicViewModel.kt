package com.studysync.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studysync.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** Coordinates database operations without blocking the interface. */
class AcademicViewModel(
    private val repo: AcademicRepository
) : ViewModel() {

    val courses = repo.courses.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val tasks = repo.assignments.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val error = MutableStateFlow("")

    private fun run(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
                error.value = ""
            } catch (exception: Exception) {
                if (exception is kotlinx.coroutines.CancellationException) {
                    throw exception
                }
                error.value = "Could not save change. Check for duplicate or invalid records."
            }
        }
    }

    fun addCourse(code: String, name: String, credits: Int) = run {
        require(code.isNotBlank() && name.isNotBlank() && credits in 1..30)
        val course = Course(
            code = code.trim().uppercase(),
            name = name.trim(),
            credits = credits
        )
        repo.add(course)
    }

    fun addTask(course: Long, title: String, days: Int, minutes: Int, priority: Int) = run {
        require(title.isNotBlank() && days in 0..365 && minutes in 1..1440 && priority in 1..3)
        val assignment = Assignment(
            courseId = course,
            title = title.trim(),
            due = System.currentTimeMillis() + days * 86400000L,
            minutes = minutes,
            priority = priority
        )
        repo.add(assignment)
    }

    fun seedDemo() = run {
        repo.seedDemo()
    }

    fun randomDemo(store: StudyRecords, onComplete: () -> Unit) = run {
        val seed = kotlin.random.Random.nextInt()
        repo.replaceDemo(seed)
        DemoData.randomize(store, seed)
        onComplete()
    }

    fun clearAcademicData(store: StudyRecords, onComplete: () -> Unit) = run {
        repo.clearAll()
        store.restore("[]")
        onComplete()
    }

    fun toggle(task: Assignment) = run {
        repo.toggle(task)
    }

    fun remove(task: Assignment) = run {
        repo.remove(task)
    }

    fun remove(course: Course) = run {
        repo.remove(course)
    }
}
