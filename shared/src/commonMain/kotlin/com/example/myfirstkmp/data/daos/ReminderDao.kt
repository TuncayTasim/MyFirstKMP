package com.example.myfirstkmp.data.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.example.myfirstkmp.data.models.Category
import com.example.myfirstkmp.data.models.Priority
import com.example.myfirstkmp.data.models.Reminder
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface ReminderDao {
    @Query("""
        SELECT * FROM reminders
    """)
    fun getAllReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): Reminder?

    @Query("SELECT * FROM reminders where title LIKE '%' || :title || '%' ORDER BY id")
    fun searchByTitle(title: String): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE priorityId = :priorityId ORDER BY dueDate ASC")
    fun filterByPriority(priorityId: Long): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE dueDate > :today AND isDone = 0 ORDER BY dueDate ASC")
    fun getOverdue(today: LocalDate): Flow<List<Reminder>>
    @Insert
    suspend fun insertReminder(reminder: Reminder)

    @Update
    suspend fun updateReminder(reminder: Reminder)

    @Delete
    suspend fun deleteReminder(reminder: Reminder)

    data class DetailedReminder(
        @Embedded val reminder: Reminder,
        @Relation(
            parentColumn = "categoryId",
            entityColumn = "id"
        )
        val category: Category?,

        @Relation(
            parentColumn = "priorityId",
            entityColumn = "id"
        )
        val priority: Priority?
    )

    @Transaction
    @Query("""    SELECT r.* FROM reminders r    LEFT JOIN categories c ON r.categoryId = c.id  LEFT JOIN priorities p ON r.priorityId = p.id   ORDER BY r.id DESC""")
    fun getAllDetailedReminders(): Flow<List<DetailedReminder>>
}