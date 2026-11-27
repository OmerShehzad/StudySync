package com.studysync.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Entity(indices = [Index(value = ["code"], unique = true)])
data class Course(@PrimaryKey(autoGenerate = true) val id: Long = 0, val code: String, val name: String, val credits: Int)
@Entity(foreignKeys = [ForeignKey(entity = Course::class, parentColumns = ["id"], childColumns = ["courseId"], onDelete = ForeignKey.CASCADE)], indices = [Index("courseId")])
data class Assignment(@PrimaryKey(autoGenerate = true) val id: Long = 0, val courseId: Long, val title: String, val due: Long, val minutes: Int, val priority: Int, val done: Boolean = false)
@Dao
interface AcademicDao {
    @Query("SELECT COUNT(*) FROM Course") suspend fun courseCount(): Int
    @Query("SELECT * FROM Course ORDER BY code") fun courses():Flow<List<Course>>
    @Query("SELECT * FROM Assignment ORDER BY due") fun assignments():Flow<List<Assignment>>
    @Query("DELETE FROM Course")
    suspend fun clearCourses()

    @Transaction
    suspend fun replaceDemo(seed: Int) {
        clearCourses()
        val random = kotlin.random.Random(seed)
        DemoData.subjects.forEachIndexed { index, subject ->
            val id = insert(Course(code = "DEMO${101 + index}", name = subject, credits = 3))
            repeat(5) { task ->
                insert(Assignment(
                    courseId = id,
                    title = "$subject · Task ${task + 1}",
                    due = System.currentTimeMillis() + random.nextLong(1, 22) * 86400000L,
                    minutes = random.nextInt(3, 13) * 15,
                    priority = random.nextInt(1, 4),
                    done = random.nextInt(100) < 65
                ))
            }
        }
    }

    @Insert suspend fun insert(course: Course):Long
    @Insert suspend fun insert(assignment: Assignment):Long
    @Update suspend fun update(assignment: Assignment)
    @Delete suspend fun delete(course: Course)
    @Delete suspend fun delete(assignment: Assignment)
}
@Database(entities = [Course::class, Assignment::class], version = 1, exportSchema = true)
abstract class AcademicDatabase: RoomDatabase() {
    abstract fun dao():AcademicDao
}
class AcademicRepository(private val dao: AcademicDao) {
    suspend fun seedDemo() {
        if (dao.courseCount() != 0) return
        val subjects = DemoData.subjects
        subjects.forEachIndexed {
            index, subject ->
            val id = dao.insert(Course(code = "DEMO${index + 101}", name = subject, credits = 3))
            repeat(5) {
                task ->
                dao.insert(Assignment(courseId = id, title = "$subject · Task ${task + 1}", due = System.currentTimeMillis() + (task + index + 1) * 86400000L, minutes = 45 + task * 15, priority = task % 3 + 1, done = task < 3))
            }
        }
    }
    suspend fun replaceDemo(seed: Int) = dao.replaceDemo(seed)
    suspend fun clearAll() = dao.clearCourses()

    val courses = dao.courses()
    val assignments = dao.assignments()
    suspend fun add(course: Course) = dao.insert(course)
    suspend fun add(task: Assignment) = dao.insert(task)
    suspend fun toggle(task: Assignment) = dao.update(task.copy(done = !task.done))
    suspend fun remove(task: Assignment) = dao.delete(task)
    suspend fun remove(course: Course) = dao.delete(course)
}
