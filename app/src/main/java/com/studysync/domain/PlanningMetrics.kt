package com.studysync.domain

import kotlin.math.floor

object PlanningMetrics {
    /** Number of additional absences possible without dropping below target. */
    fun allowableAbsences(present: Int, total: Int, target: Double): Int {
        require(present in 0..total && target > 0 && target <= 1)
        return (floor(present / target + 1e-9).toInt() - total).coerceAtLeast(0)
    }

    fun projectedGpa(grades: List<Pair<Double, Int>>, newGrade: Double, credits: Int): Double? {
        require(newGrade in 0.0..4.0 && credits > 0)
        return GradeMetrics.weightedGpa(grades + (newGrade to credits))
    }
}
