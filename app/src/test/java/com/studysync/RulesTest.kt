package com.studysync
import org.junit.Test
import org.junit.Assert.*
import com.studysync.domain.AcademicRules
class RulesTest { @Test fun weightedGpa(){assertEquals(3.5,AcademicRules.gpa(listOf(4.0 to 3,2.0 to 1))!!,0.001)}; @Test fun attendance(){assertEquals(75.0,AcademicRules.attendance(3,4)!!,0.001)}; @Test fun urgentFirst(){assertTrue(AcademicRules.priority(0,0,2,60)>AcademicRules.priority(86400000,0,2,60))} }
