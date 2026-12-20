package com.levelup.personal

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Mint = Color(0xFF70E0B1)
private val Ink = Color(0xFF101923)
private val Panel = Color(0xFF1A2835)
private val Muted = Color(0xFFA9B9C8)
private val Sky = Color(0xFF91C9FF)
private val Gold = Color(0xFFFFCE85)
private val palette = darkColorScheme(primary = Mint, onPrimary = Ink, secondary = Sky, tertiary = Gold,
    background = Ink, surface = Panel, onSurface = Color(0xFFF0F5FA), onBackground = Color(0xFFF0F5FA), surfaceVariant = Color(0xFF263746), onSurfaceVariant = Muted)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = palette) { LevelApp() } }
    }
}

@Composable private fun LevelApp(vm: LevelViewModel = viewModel()) {
    val date by vm.date.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    val sets by vm.sets.collectAsStateWithLifecycle()
    val day = date.toString()
    val log = logs.firstOrNull { it.date == day } ?: DailyLog(day)
    val career = vm.career.firstOrNull { it.date == day }
    var tab by rememberSaveable { mutableStateOf("Today") }
    val tabs = listOf("Today", "Career", "Fitness", "Food", "Progress", "Settings")
    Surface(color = Ink, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
            Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp)) {
                Text("LEVEL UP  /  2027", color = Mint, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Build your best self.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { vm.date.value = LocalDate.now() }) { Text("Today") }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    OutlinedButton(onClick = { vm.date.value = date.minusDays(1) }) { Text("‹") }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(date.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH)), fontWeight = FontWeight.SemiBold)
                        Text(career?.let { "Career day ${it.day} of 90" } ?: "Personal routine", color = Muted, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(onClick = { vm.date.value = date.plusDays(1) }) { Text("›") }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    tabs.forEach { item -> FilterChip(selected = tab == item, onClick = { tab = item }, label = { Text(item) }) }
                }
            }
            HorizontalDivider(color = Panel)
            key(tab, day) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when(tab) {
                        "Today" -> TodayScreen(date, log, career, { tab = it }, { id, checked -> vm.toggle(day, id, checked) })
                        "Career" -> CareerScreen(vm, log, career, logs)
                        "Fitness" -> FitnessScreen(vm, date, log, sets.filter { it.date == day })
                        "Food" -> FoodScreen(vm, date, log)
                        "Progress" -> ProgressScreen(date, logs, sets, vm.career)
                        "Settings" -> SettingsScreen(vm)
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable private fun Section(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
            content()
        }
    }
}
@Composable private fun Metric(label: String, value: String, modifier: Modifier = Modifier, color: Color = Mint) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = Muted, style = MaterialTheme.typography.labelMedium)
            Text(value, color = color, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable private fun CheckLine(habit: Habit, checked: Boolean, onCheck: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheck)
        Column(Modifier.weight(1f)) {
            Text("${habit.time}  •  ${habit.title}", fontWeight = FontWeight.Medium)
            Text(habit.detail, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}
@Composable private fun TodayScreen(date: LocalDate, log: DailyLog, career: CareerDay?, navigate: (String) -> Unit, toggle: (String, Boolean) -> Unit) {
    val habits = Plan.habits(date, career != null)
    val checked = log.checked()
    val score = Plan.completion(habits, checked)
    Section("Your day", "One small step at a time. Rest days are part of the plan.") {
        Text("$score%", style = MaterialTheme.typography.displaySmall, color = Mint, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { score / 100f }, modifier = Modifier.fillMaxWidth(), color = Mint, trackColor = Color(0xFF334757))
        Text("${habits.count { it.id in checked }} of ${habits.size} scheduled habits completed", color = Muted)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Metric("Study today", "${log.studyMinutes ?: 0}/60m", Modifier.weight(1f), Sky)
        Metric("Distance", log.distance?.let { "$it m" } ?: "—", Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Metric("Sleep", log.sleep?.let { "${fmt(it)} h" } ?: "—", Modifier.weight(1f), Gold)
        Metric("Weight", log.weight?.let { "${fmt(it)} kg" } ?: "—", Modifier.weight(1f))
    }
    if (career != null) Section("Today's career topic", career.category) {
        Text(career.title, fontWeight = FontWeight.SemiBold)
        Button(onClick = { navigate("Career") }) { Text("Open study plan") }
    }
    Section("Daily routine", "Times are editable in source; this version uses the suggested timetable.") {
        habits.forEach { habit ->
            if (habit.id == "career") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = habit.id in checked, onCheckedChange = null)
                    Column(Modifier.weight(1f)) { Text("20:00  •  Placement preparation"); Text("Mark complete in Career after saving evidence.", color = Muted, style = MaterialTheme.typography.bodySmall) }
                    TextButton(onClick = { navigate("Career") }) { Text("Open") }
                }
            } else CheckLine(habit, habit.id in checked) { toggle(habit.id, it) }
        }
    }
    if (Plan.gym(date).isEmpty() && !Plan.cardio(date)) Text("Recovery day • no workout required.", color = Mint)
}

@Composable private fun CareerScreen(vm: LevelViewModel, log: DailyLog, career: CareerDay?, logs: List<DailyLog>) {
    val completed = logs.count { l -> "career" in l.checked() && vm.career.any { it.date == l.date } }
    var showPlan by remember { mutableStateOf(false) }
    val uri = LocalUriHandler.current
    Section("Career Transformation", "19 Dec 2026 – 18 Mar 2027 • 60 min/day") {
        Text("$completed / 90 days completed", color = Sky, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { completed / 90f }, modifier = Modifier.fillMaxWidth(), color = Sky)
        OutlinedButton(onClick = { showPlan = !showPlan }) { Text(if (showPlan) "Hide 90-day roadmap" else "Browse all 90 days") }
        if (showPlan) vm.career.forEach { task ->
            TextButton(onClick = { vm.date.value = LocalDate.parse(task.date) }, modifier = Modifier.fillMaxWidth()) {
                Text("${if (logs.any { it.date == task.date && "career" in it.checked() }) "✓" else "○"}  Day ${task.day} · ${task.title}", modifier = Modifier.fillMaxWidth())
            }
        }
    }
    if (career == null) { Section("No scheduled topic") { Text("Choose a date within the 90-day plan to view its assignment.") }; return }
    Section("Day ${career.day} • ${career.category}") {
        Text(career.title, style = MaterialTheme.typography.titleMedium, color = Sky)
        Text("15 min learn/review · 35 min practice · 10 min verify. Official assessments may require different timing.")
        Text("Completion criteria", fontWeight = FontWeight.Bold)
        Text(career.criteria)
        career.resources.forEach { link -> TextButton(onClick = { runCatching { uri.openUri(link) } }) { Text(link, style = MaterialTheme.typography.bodySmall) } }
    }
    var minutes by remember(log.date, log.studyMinutes) { mutableStateOf(log.studyMinutes?.toString() ?: "") }
    var problems by remember(log.date, log.problems) { mutableStateOf(log.problems?.toString() ?: "") }
    var evidence by remember(log.date, log.evidence) { mutableStateOf(log.evidence) }
    var complete by remember(log.date, log.checks) { mutableStateOf("career" in log.checked()) }
    val valid = intOk(minutes, 0, 1440) && intOk(problems, 0, 1000) && (!complete || (evidence.isNotBlank() && (minutes.toIntOrNull() ?: 0) > 0))
    Section("Log study session", "Record actual work, not estimated completion.") {
        NumberField("Minutes studied", minutes, { minutes = it }, false)
        NumberField("Problems solved independently", problems, { problems = it }, false)
        OutlinedTextField(value = evidence, onValueChange = { evidence = it }, label = { Text("Evidence / notes / link") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = complete, onCheckedChange = { complete = it }); Text("I met the completion criteria") }
        if (!valid) Text("Use valid numbers; completed days need study time and evidence.", color = MaterialTheme.colorScheme.error)
        SaveButton(valid) { vm.update(log.date) { old ->
            val ids = if (complete) old.checked() + "career" else old.checked() - "career"
            old.copy(studyMinutes = minutes.toIntOrNull(), problems = problems.toIntOrNull(), evidence = evidence.trim(), checks = ids.sorted().joinToString("|"))
        } }
    }
}

@Composable private fun FitnessScreen(vm: LevelViewModel, date: LocalDate, log: DailyLog, sets: List<GymSet>) {
    val planned = Plan.gym(date)
    Section("Strength training", "Baseline: bench press 15 kg × 10 reps (including bar).") {
        if (planned.isEmpty()) Text("No scheduled gym session today. Recovery is encouraged.")
        planned.forEach { exercise -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(exercise.name, Modifier.weight(1f)); Text(exercise.target, color = Mint) } }
        Text("Warm up, leave 1–2 reps in reserve and use a spotter or safety bars for bench press. Increase load only when all sets are controlled.", color = Muted, style = MaterialTheme.typography.bodySmall)
    }
    var exercise by remember { mutableStateOf(planned.firstOrNull()?.name ?: "") }
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("reps") }
    Section("Log a set", "Enter total weight including bar; use 0 for bodyweight. Log seconds for timed exercises.") {
        if (planned.isNotEmpty()) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            planned.forEach { e -> AssistChip(onClick = { exercise = e.name; unit = if (e.target.contains("sec")) "sec" else "reps" }, label = { Text(e.name) }) }
        }
        OutlinedTextField(value = exercise, onValueChange = { exercise = it }, label = { Text("Exercise") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        NumberField("Weight (kg)", weight, { weight = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("reps", "sec").forEach { u -> FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u) }) } }
        NumberField(if (unit == "sec") "Seconds" else "Repetitions", reps, { reps = it }, false)
        val valid = exercise.isNotBlank() && weight.isNotBlank() && reps.isNotBlank() && doubleOk(weight, 0.0, 1000.0) && intOk(reps, 1, 3600)
        Button(enabled = valid, onClick = { vm.add(GymSet(date = log.date, exercise = exercise.trim(), weight = weight.toDouble(), reps = reps.toInt(), unit = unit)); reps = "" }, modifier = Modifier.fillMaxWidth()) { Text("Add set") }
        sets.forEach { set ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(set.exercise, fontWeight = FontWeight.Medium); Text("${fmt(set.weight)} kg × ${set.reps} ${set.unit}", color = Muted) }
                TextButton(onClick = { vm.delete(set) }) { Text("Remove") }
            }
        }
        if (planned.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = "gym" in log.checked(), onCheckedChange = { vm.toggle(log.date, "gym", it) }); Text("Gym session completed") }
    }
    var distance by remember(log.distance) { mutableStateOf(log.distance?.toString() ?: "") }
    var jogDistance by remember(log.jogDistance) { mutableStateOf(log.jogDistance?.toString() ?: "") }
    var duration by remember(log.cardioMinutes) { mutableStateOf(log.cardioMinutes?.toString() ?: "") }
    var effort by remember(log.effort) { mutableStateOf(log.effort) }
    var notes by remember(log.notes) { mutableStateOf(log.notes) }
    Section("Stamina & walking", if (Plan.cardio(date)) "Scheduled easy cardio day" else "Optional activity log") {
        Text("Start with 5 min walking, then 30 sec easy jogging + 2 min walking × 6, followed by 5 min walking. Increase distance gradually only when comfortable.")
        Text("When the current intervals feel easy for several sessions, try 1 min jog + 2 min walk, then 2 min jog + 2 min walk. Repeat or step back whenever needed; there is no required weekly increase.", color = Muted, style = MaterialTheme.typography.bodySmall)
        Text("If breathlessness is unusually severe or persistent, seek medical advice before increasing intensity. Stop for chest pain, faintness or severe breathing difficulty and seek urgent help.", color = Gold, style = MaterialTheme.typography.bodySmall)
        NumberField("Total distance (metres)", distance, { distance = it }, false)
        NumberField("Comfortable continuous jog (metres)", jogDistance, { jogDistance = it }, false)
        NumberField("Total duration (minutes)", duration, { duration = it }, false)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Easy", "Moderate", "Hard", "Breathless").forEach { e -> FilterChip(selected = effort == e, onClick = { effort = if (effort == e) "" else e }, label = { Text(e) }) }
        }
        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / symptoms") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        SaveButton(intOk(distance, 0, 100000) && intOk(jogDistance, 0, 100000) && intOk(duration, 0, 1440) && (distance.isBlank() || jogDistance.isBlank() || (jogDistance.toIntOrNull() ?: Int.MAX_VALUE) <= (distance.toIntOrNull() ?: -1))) { vm.update(log.date) { it.copy(distance = distance.toIntOrNull(), jogDistance = jogDistance.toIntOrNull(), cardioMinutes = duration.toIntOrNull(), effort = effort, notes = notes) } }
        if (Plan.cardio(date)) Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = "cardio" in log.checked(), onCheckedChange = { vm.toggle(log.date, "cardio", it) }); Text("Planned activity completed") }
    }
}

@Composable private fun FoodScreen(vm: LevelViewModel, date: LocalDate, log: DailyLog) {
    Section("Meal routine", "Flexible portions; adjust to appetite, activity and weight trend.") {
        Plan.habits(date, false).filter { it.category == "Nutrition" }.forEach { habit -> CheckLine(habit, habit.id in log.checked()) { vm.toggle(log.date, habit.id, it) } }
    }
    var calories by remember(log.calories) { mutableStateOf(log.calories?.toString() ?: "") }
    var protein by remember(log.protein) { mutableStateOf(log.protein?.toString() ?: "") }
    var water by remember(log.water) { mutableStateOf(log.water?.toString() ?: "") }
    var creatine by remember(log.creatine) { mutableStateOf(log.creatine?.toString() ?: "") }
    Section("Nutrition log", "Starting estimates: 2,700–2,900 kcal and 100–140 g protein. Actual needs vary.") {
        NumberField("Calories (kcal)", calories, { calories = it }, false)
        NumberField("Protein (g)", protein, { protein = it })
        NumberField("Water (litres)", water, { water = it })
        NumberField("Creatine taken (g, optional)", creatine, { creatine = it })
        Text("Log actual amounts from portions or food labels. Creatine is optional; seek medical advice if you have kidney problems.", color = Muted, style = MaterialTheme.typography.bodySmall)
        SaveButton(intOk(calories, 0, 20000) && doubleOk(protein, 0.0, 1000.0) && doubleOk(water, 0.0, 20.0) && doubleOk(creatine, 0.0, 100.0)) { vm.update(log.date) { it.copy(calories = calories.toIntOrNull(), protein = protein.toDoubleOrNull(), water = water.toDoubleOrNull(), creatine = creatine.toDoubleOrNull()) } }
    }
    var body by remember(log.weight) { mutableStateOf(log.weight?.toString() ?: "") }
    var sleep by remember(log.sleep) { mutableStateOf(log.sleep?.toString() ?: "") }
    Section("Body & recovery", "Baseline 63 kg; sleep 6–7 hours. Aim for consistent recovery.") {
        NumberField("Body weight (kg)", body, { body = it })
        NumberField("Last night's sleep (hours)", sleep, { sleep = it })
        SaveButton(doubleOk(body, 1.0, 500.0) && doubleOk(sleep, 0.0, 24.0)) { vm.update(log.date) { it.copy(weight = body.toDoubleOrNull(), sleep = sleep.toDoubleOrNull()) } }
    }
}

@Composable private fun ProgressScreen(date: LocalDate, logs: List<DailyLog>, sets: List<GymSet>, career: List<CareerDay>) {
    val start = date.minusDays(6)
    val week = (0..6).map { start.plusDays(it.toLong()) }
    val recent = logs.filter { it.date >= start.toString() && it.date <= date.toString() }
    val recentSets = sets.filter { it.date >= start.toString() && it.date <= date.toString() }
    val weights = recent.mapNotNull { it.weight }
    val sleeps = recent.mapNotNull { it.sleep }
    val bench = recentSets.filter { it.exercise.equals("Bench press", true) && it.unit == "reps" }.maxWithOrNull(compareBy<GymSet> { it.weight }.thenBy { it.reps })
    Section("7-day review", "${start} to $date • actual entries only") {
        Text("Study: ${recent.sumOf { it.studyMinutes ?: 0 }} minutes / ${week.count { d -> career.any { it.date == d.toString() } } * 60} planned")
        Text("Independent problems: ${recent.sumOf { it.problems ?: 0 }}")
        Text("Gym sessions checked: ${recent.count { "gym" in it.checked() }} • sets logged: ${recentSets.size}")
        Text("Walk/jog distance: ${recent.sumOf { it.distance ?: 0 }} m")
        Text("Average weight: ${if (weights.isEmpty()) "—" else "${fmt(weights.average())} kg"}")
        Text("Average sleep: ${if (sleeps.isEmpty()) "—" else "${fmt(sleeps.average())} h"}")
        Text("Best bench set: ${bench?.let { "${fmt(it.weight)} kg × ${it.reps}" } ?: "—"}")
    }
    Section("Study time", "Minutes per day • missing entries shown as —") {
        week.forEach { d -> val m = recent.firstOrNull { it.date == d.toString() }?.studyMinutes
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(d.dayOfWeek.name.take(3), Modifier.width(42.dp), color = Muted)
                LinearProgressIndicator(progress = { ((m ?: 0) / 60f).coerceIn(0f, 1f) }, modifier = Modifier.weight(1f), color = Sky)
                Text(m?.let { "$it m" } ?: "—", Modifier.width(58.dp).padding(start = 8.dp))
            }
        }
    }
    val monthStart = date.minusDays(29).toString()
    val monthly = logs.filter { it.date >= monthStart && it.date <= date.toString() }
    Section("30-day review", "$monthStart to $date") {
        Text("Study time: ${monthly.sumOf { it.studyMinutes ?: 0 }} minutes")
        Text("Career days completed: ${monthly.count { "career" in it.checked() }}")
        Text("Gym sessions: ${monthly.count { "gym" in it.checked() }}")
        Text("Cardio sessions: ${monthly.count { "cardio" in it.checked() }}")
        Text("Best comfortable jog: ${monthly.mapNotNull { it.jogDistance }.maxOrNull()?.let { "$it m" } ?: "—"}")
    }
    Section("90-day direction", "Personal goals, not guarantees or mandatory targets.") {
        Text("Career: complete the 90 scheduled topics with evidence.")
        Text("Strength: gradually improve from 15 kg × 10 bench press with safe form.")
        Text("Stamina: improve comfortable distance without forcing breathlessness.")
        Text("Recovery: aim for 8 hours of sleep and steady, gradual weight gain.")
    }
    val history = logs.filter { it.date <= date.toString() }.takeLast(30)
    Section("Weight history", "Up to 30 logged days • kg") { Trend(history.mapNotNull { l -> l.weight?.let { l.date to it } }, Mint) }
    Section("Stamina history", "Comfortable continuous jogging distance • metres") { Trend(history.mapNotNull { l -> l.jogDistance?.toDouble()?.let { l.date to it } }, Sky) }
    Section("Bench press history", "Heaviest recorded bench set per day • kg") {
        val points = sets.filter { it.date <= date.toString() && it.exercise.equals("Bench press", true) && it.unit == "reps" }.groupBy { it.date }.toSortedMap().map { (d, s) -> d to s.maxOf { it.weight } }.takeLast(30)
        Trend(points, Gold)
    }
}
@Composable private fun Trend(points: List<Pair<String, Double>>, color: Color) {
    if (points.isEmpty()) { Text("No entries yet. Log actual measurements to see your trend.", color = Muted); return }
    Text("Latest: ${fmt(points.last().second)}", color = color, fontWeight = FontWeight.Bold)
    if (points.size > 1) {
        val low = points.minOf { it.second }; val high = points.maxOf { it.second }; val span = (high - low).coerceAtLeast(0.1)
        val days = points.map { LocalDate.parse(it.first).toEpochDay() }; val daySpan = (days.last() - days.first()).coerceAtLeast(1)
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val pad = 9.dp.toPx()
            val offsets = points.mapIndexed { i, p -> Offset(pad + (size.width - 2 * pad) * ((days[i] - days.first()).toFloat() / daySpan.toFloat()), size.height - pad - (size.height - 2 * pad) * ((p.second - low) / span).toFloat()) }
            offsets.zipWithNext().forEach { (a,b) -> drawLine(color, a, b, strokeWidth = 3.dp.toPx()) }
            offsets.forEach { drawCircle(color, radius = 3.dp.toPx(), center = it) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(points.first().first, color = Muted, style = MaterialTheme.typography.labelSmall); Text(points.last().first, color = Muted, style = MaterialTheme.typography.labelSmall) }
        Text("Range ${fmt(low)} – ${fmt(high)}", color = Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable private fun SettingsScreen(vm: LevelViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("reminders", false)) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Toast.makeText(context, "Notifications are disabled by Android.", Toast.LENGTH_SHORT).show()
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val json = vm.exportJson()
            scope.launch {
                val success = withContext(Dispatchers.IO) { runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) } ?: error("Unable to open file") }.isSuccess }
                Toast.makeText(context, if (success) "Export saved" else "Export failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
    Section("Routine reminders", "Approximate times; Android battery optimization can delay notifications.") {
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Enable notifications", Modifier.weight(1f)); Switch(checked = enabled, onCheckedChange = { value -> enabled = value; Reminders.setEnabled(context, value); if (value && Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS) }) }
        Text("06:10 • Cardio (Mon/Wed/Sat)\n17:00 • Gym (Mon/Tue/Thu/Fri)\n20:00 • Career (within roadmap)\n22:00 • Wind down")
        if (enabled && Build.VERSION.SDK_INT >= 33) TextButton(onClick = { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Request notification permission") }
    }
    Section("Your data", "Offline Room database. No login or cloud sync.") {
        Text("Export a JSON copy of your daily logs and gym sets. This version does not import backups or automatically sync with Todoist or Samsung Health.")
        OutlinedButton(onClick = { export.launch("levelup-${LocalDate.now()}.json") }) { Text("Export my data") }
        Text("Uninstalling the app deletes its local database. Keep your export in a safe location.", color = Gold, style = MaterialTheme.typography.bodySmall)
    }
    Section("About this version") { Text("LEVEL UP 2027 • v1.0\nManual health tracking and original 90-day career topics. Not a medical device. No AI coaching or Health Connect integration in this release.") }
}

@Composable private fun NumberField(label: String, value: String, onChange: (String) -> Unit, decimal: Boolean = true) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number), modifier = Modifier.fillMaxWidth())
}
@Composable private fun SaveButton(valid: Boolean, onSave: () -> Unit) {
    Button(onClick = onSave, enabled = valid, modifier = Modifier.fillMaxWidth()) { Text("Save entry") }
    if (!valid) Text("Check the values before saving.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
private fun fmt(value: Double) = String.format(Locale.US, "%.1f", value)
private fun intOk(s: String, min: Int, max: Int) = s.isBlank() || (s.toIntOrNull()?.let { it in min..max } == true)
private fun doubleOk(s: String, min: Double, max: Double) = s.isBlank() || (s.toDoubleOrNull()?.let { it.isFinite() && it in min..max } == true)
