package vn.lich.app

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class EventDaoTest {
    @Test fun sameDayEventsCanBeEditedAndDeletedIndependently() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, EventDatabase::class.java).build()
        try {
            val dao = db.events()
            val first = CalendarEvent("a", "A", "", 20000, true, "NOTE")
            val second = first.copy(id = "b", title = "B")
            dao.save(first)
            dao.save(second)
            assertEquals(listOf(first, second), dao.observe().first())
            val moved = first.copy(title = "Edited", epochDay = 20001)
            dao.save(moved)
            assertEquals(listOf(second, moved), dao.observe().first())
            dao.delete(moved)
            assertEquals(listOf(second), dao.observe().first())
        } finally {
            db.close()
        }
    }
}
