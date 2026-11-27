package com.studysync

import com.studysync.domain.PlanningMetrics
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanningMetricsTest {
    @Test
    fun attendanceAtTargetAllowsNoAbsences() {
        assertEquals(0, PlanningMetrics.allowableAbsences(9, 12, 0.75))
    }

    @Test
    fun attendanceAboveTargetAllowsAbsences() {
        assertEquals(2, PlanningMetrics.allowableAbsences(9, 10, 0.75))
    }

    @Test
    fun projectedGradeUsesCredits() {
        assertEquals(3.5, PlanningMetrics.projectedGpa(listOf(3.0 to 3), 4.0, 3)!!, 0.001)
    }
}
