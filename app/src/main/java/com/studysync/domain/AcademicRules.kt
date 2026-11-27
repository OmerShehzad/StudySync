package com.studysync.domain
object AcademicRules {
    fun gpa(grades: List<Pair<Double, Int>>):Double? {
        require(grades.all {
            it.first in 0.0..4.0 && it.second>0
        })
        return if (grades.isEmpty()) null else grades.sumOf {
            it.first*it.second
        }/grades.sumOf {
            it.second
        }
    }
    fun attendance(present: Int, total: Int):Double? {
        require(total>=0 && present in 0..total)
        return if (total==0)null else 100.0*present/total
    }
    fun priority(due: Long, now: Long, priority: Int, minutes: Int):Double {
        require(priority in 1..3 && minutes>0)
        val days = ((due-now)/86400000.0).coerceAtLeast(0.0)
        return 4.0*priority+12.0/(1+days)+minutes/60.0
    }
}
