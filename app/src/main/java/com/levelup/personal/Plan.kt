package com.levelup.personal

import java.time.DayOfWeek
import java.time.LocalDate

data class Habit(val id: String, val time: String, val title: String, val detail: String, val category: String)
data class Exercise(val name: String, val target: String)

object Plan {
    val start: LocalDate = LocalDate.of(2026, 12, 19)
    fun gym(date: LocalDate): List<Exercise> = when(date.dayOfWeek) {
        DayOfWeek.MONDAY -> listOf(Exercise("Bench press", "3 × 8–12"), Exercise("Incline dumbbell press", "3 × 10"), Exercise("Shoulder press", "3 × 10"), Exercise("Lateral raises", "2 × 12"), Exercise("Triceps pushdown", "3 × 12"))
        DayOfWeek.TUESDAY -> listOf(Exercise("Lat pulldown", "3 × 10"), Exercise("Seated cable row", "3 × 10"), Exercise("Dumbbell row", "2 × 10"), Exercise("Biceps curl", "3 × 12"), Exercise("Farmer's walk", "3 × 30 sec"))
        DayOfWeek.THURSDAY -> listOf(Exercise("Goblet squat", "3 × 10"), Exercise("Leg press", "3 × 10"), Exercise("Romanian deadlift", "3 × 10"), Exercise("Leg curl", "2 × 12"), Exercise("Calf raises", "3 × 15"), Exercise("Plank", "3 × 30 sec"))
        DayOfWeek.FRIDAY -> listOf(Exercise("Bench press", "3 × 8–12"), Exercise("Lat pulldown", "3 × 10"), Exercise("Dumbbell chest press", "2 × 10"), Exercise("Seated cable row", "2 × 10"), Exercise("Hammer curls", "2 × 12"))
        else -> emptyList()
    }
    fun cardio(date: LocalDate) = date.dayOfWeek in setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SATURDAY)
    fun habits(date: LocalDate, career: Boolean): List<Habit> = buildList {
        if (cardio(date)) add(Habit("cardio", "06:10", "Walk + easy jog", "15–25 min, conversational pace; stop for unusual breathlessness", "Fitness"))
        add(Habit("breakfast", "07:15", "Breakfast", "Curd rice + 2–3 eggs + banana", "Nutrition"))
        add(Habit("oats", "11:00", "Oatmeal", "Oats + milk (optional) + banana + groundnuts + nuts", "Nutrition"))
        add(Habit("lunch", "13:00", "Lunch", "Normal lunch; include dal or other protein and vegetables", "Nutrition"))
        if (gym(date).isNotEmpty()) {
            add(Habit("snack", "16:00", "Pre-workout snack", "Banana or bread if needed", "Nutrition"))
            add(Habit("gym", "17:00", "Gym session", "Controlled form; log actual sets and reps", "Fitness"))
            add(Habit("whey", "18:15", "Post-workout nutrition", "Whey if needed to meet protein target", "Nutrition"))
        }
        add(Habit("dinner", "19:30", "Dinner", "150 g chicken + eggs + banana + rice/chapati + vegetables", "Nutrition"))
        if (career) add(Habit("career", "20:00", "Placement preparation", "60 minutes; save evidence in Career", "Career"))
        if (date.dayOfWeek == DayOfWeek.SUNDAY) add(Habit("review", "21:00", "Weekly review", "Review progress; plan next week", "Recovery"))
        add(Habit("sleep", "22:00", "Wind down for sleep", "Aim for 8 hours; protect recovery", "Recovery"))
    }
    fun completion(habits: List<Habit>, checked: Set<String>): Int = if (habits.isEmpty()) 0 else habits.count { it.id in checked } * 100 / habits.size
}
