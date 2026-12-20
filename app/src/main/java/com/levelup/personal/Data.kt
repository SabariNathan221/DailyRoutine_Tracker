package com.levelup.personal

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

@Entity(tableName = "daily_logs")
data class DailyLog(@PrimaryKey val date: String, val checks: String = "", val weight: Double? = null,
    val sleep: Double? = null, val water: Double? = null, val calories: Int? = null, val protein: Double? = null,
    val creatine: Double? = null, val distance: Int? = null, val jogDistance: Int? = null, val cardioMinutes: Int? = null,
    val effort: String = "", val studyMinutes: Int? = null, val problems: Int? = null,
    val evidence: String = "", val notes: String = "") {
    fun checked(): Set<String> = checks.split('|').filter { it.isNotBlank() }.toSet()
}
@Entity(tableName = "gym_sets")
data class GymSet(@PrimaryKey(autoGenerate = true) val id: Long = 0, val date: String, val exercise: String,
    val weight: Double, val reps: Int, val unit: String = "reps")
@Dao
interface LogDao {
    @Query("SELECT * FROM daily_logs ORDER BY date") fun observeLogs(): Flow<List<DailyLog>>
    @Query("SELECT * FROM gym_sets ORDER BY date, id") fun observeSets(): Flow<List<GymSet>>
    @Query("SELECT * FROM daily_logs WHERE date = :date") suspend fun get(date: String): DailyLog?
    @Upsert suspend fun save(log: DailyLog)
    @Insert suspend fun add(set: GymSet)
    @Delete suspend fun delete(set: GymSet)
}
@Database(entities = [DailyLog::class, GymSet::class], version = 1, exportSchema = false)
abstract class LevelDatabase : RoomDatabase() {
    abstract fun dao(): LogDao
}
data class CareerDay(val day: Int, val date: String, val title: String, val category: String, val resources: List<String>, val criteria: String)
fun loadCareer(context: Context): List<CareerDay> {
    val array = JSONArray(context.assets.open("career_plan.json").bufferedReader().use { it.readText() })
    return (0 until array.length()).map { i ->
        val o = array.getJSONObject(i); val r = o.getJSONArray("resources")
        CareerDay(o.getInt("day"), o.getString("date"), o.getString("title"), o.getString("category"),
            (0 until r.length()).map { r.getString(it) }, o.getString("criteria"))
    }
}
class LevelViewModel(app: Application) : AndroidViewModel(app) {
    private val db = Room.databaseBuilder(app, LevelDatabase::class.java, "levelup.db").build()
    private val dao = db.dao()
    val career = loadCareer(app)
    val logs = dao.observeLogs().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val sets = dao.observeSets().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val date = MutableStateFlow(LocalDate.now())
    fun update(date: String, transform: (DailyLog) -> DailyLog) {
        viewModelScope.launch { db.withTransaction { dao.save(transform(dao.get(date) ?: DailyLog(date))) } }
    }
    fun toggle(date: String, id: String, checked: Boolean) = update(date) { log ->
        val new = if (checked) log.checked() + id else log.checked() - id
        log.copy(checks = new.sorted().joinToString("|"))
    }
    fun add(set: GymSet) { viewModelScope.launch { dao.add(set) } }
    fun delete(set: GymSet) { viewModelScope.launch { dao.delete(set) } }
    fun exportJson(): String {
        val daily = JSONArray(); val gym = JSONArray()
        logs.value.forEach { l -> daily.put(JSONObject().apply {
            put("date", l.date); put("checks", l.checks); put("weight", l.weight ?: JSONObject.NULL); put("sleep", l.sleep ?: JSONObject.NULL)
            put("water", l.water ?: JSONObject.NULL); put("calories", l.calories ?: JSONObject.NULL); put("protein", l.protein ?: JSONObject.NULL)
            put("creatine", l.creatine ?: JSONObject.NULL); put("distance", l.distance ?: JSONObject.NULL); put("cardioMinutes", l.cardioMinutes ?: JSONObject.NULL)
            put("jogDistance", l.jogDistance ?: JSONObject.NULL); put("effort", l.effort); put("studyMinutes", l.studyMinutes ?: JSONObject.NULL); put("problems", l.problems ?: JSONObject.NULL)
            put("evidence", l.evidence); put("notes", l.notes)
        }) }
        sets.value.forEach { s -> gym.put(JSONObject().put("date", s.date).put("exercise", s.exercise).put("weight", s.weight).put("reps", s.reps).put("unit", s.unit)) }
        return JSONObject().put("version", 1).put("dailyLogs", daily).put("gymSets", gym).toString(2)
    }
}
