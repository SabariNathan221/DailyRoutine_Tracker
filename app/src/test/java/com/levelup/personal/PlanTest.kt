package com.levelup.personal

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class PlanTest {
    @Test fun weeklySchedule() {
        val monday = LocalDate.of(2026, 12, 21)
        val week = (0L..6L).map { monday.plusDays(it) }
        assertEquals(4, week.count { Plan.gym(it).isNotEmpty() })
        assertEquals(3, week.count { Plan.cardio(it) })
        assertTrue(Plan.gym(week.last()).isEmpty())
        assertFalse(Plan.cardio(week.last()))
    }
    @Test fun restDayNotPenalized() {
        val habits = Plan.habits(LocalDate.of(2026, 12, 27), true)
        assertFalse(habits.any { it.id == "gym" || it.id == "cardio" })
        assertEquals(100, Plan.completion(habits, habits.map { it.id }.toSet()))
        assertEquals(0, Plan.completion(habits, setOf("gym", "cardio")))
    }
    @Test fun careerOnlyWithinPlan() {
        assertFalse(Plan.habits(LocalDate.of(2027, 3, 19), false).any { it.id == "career" })
    }
}
