package vn.lich.app

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID
import vn.lich.calendar.LunarDate
import vn.lich.calendar.VietnamCalendar

@Entity(tableName = "events")
internal data class CalendarEvent(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val epochDay: Long,
    val lunar: Boolean,
    val type: String
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(epochDay)
}

@Dao
internal interface EventDao {
    @Query("SELECT * FROM events ORDER BY epochDay, title, id")
    fun observe(): Flow<List<CalendarEvent>>

    @Upsert suspend fun save(event: CalendarEvent)
    @Delete suspend fun delete(event: CalendarEvent)
}

@Database(entities = [CalendarEvent::class], version = 1, exportSchema = false)
internal abstract class EventDatabase : RoomDatabase() {
    abstract fun events(): EventDao

    companion object {
        @Volatile private var instance: EventDatabase? = null

        fun get(context: Context): EventDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, EventDatabase::class.java, "events.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        // Import inside the database creation transaction, once per installation.
                        val notes = context.applicationContext.getSharedPreferences("daily_notes", Context.MODE_PRIVATE)
                        for ((key, text) in notes.all) {
                            val day = runCatching { LocalDate.parse(key) }.getOrNull() ?: continue
                            if (text !is String || text.isBlank()) continue
                            db.execSQL("INSERT INTO events(id,title,description,epochDay,lunar,type) VALUES(?,?,?,?,0,'NOTE')",
                                arrayOf<Any>(UUID.randomUUID().toString(), text, "", day.toEpochDay()))
                        }
                    }
                }).build().also { instance = it }
        }
    }
}

internal fun upcomingEvents(events: List<CalendarEvent>, today: LocalDate, selected: LocalDate) =
    events.filter { it.date > today && it.date != selected }.sortedBy { it.date }.take(5)

internal fun parseLunarInput(input: String): LunarDate? {
    val parts = input.split('/')
    if (parts.size != 3) return null
    val (day, month, year) = parts.map { it.trim().toIntOrNull() ?: return null }
    return LunarDate(day, month, year)
}

internal fun eventSolarDate(input: String, leap: Boolean): LocalDate? {
    val date = parseLunarInput(input) ?: return null
    return try {
        VietnamCalendar.toSolar(date.copy(isLeapMonth = leap))
    } catch (_: IllegalArgumentException) {
        null
    }
}
