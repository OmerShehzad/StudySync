package com.studysync.domain

/** Computes a credit-weighted GPA for matched academic records. */
object GradeMetrics {
    fun weightedGpa(grades: List<Pair<Double, Int>>): Double? {
        return AcademicRules.gpa(grades)
    }
}
