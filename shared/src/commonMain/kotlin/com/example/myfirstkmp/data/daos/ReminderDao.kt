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
import kotlinx.datetime.LocalDateTime

@Dao
interface ReminderDao {
    @Query("""
        SELECT * FROM reminders WHERE userId = :userId
    """)
    fun getAllReminders(userId: String): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE id = :id AND userId = :userId")
    suspend fun getById(id: Long, userId: String): Reminder?

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getByIdRaw(id: Long): Reminder?

    @Query("SELECT * FROM reminders where userId = :userId AND title LIKE '%' || :title || '%' ORDER BY id")
    fun searchByTitle(title: String, userId: String): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE userId = :userId AND priorityId = :priorityId ORDER BY dueDate ASC")
    fun filterByPriority(priorityId: Long, userId: String): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE userId = :userId AND dueDate > :now AND isDone = 0 ORDER BY dueDate ASC")
    fun getOverdue(now: LocalDateTime, userId: String): Flow<List<Reminder>>
    @Insert
    suspend fun insertReminder(reminder: Reminder): Long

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
    @Query("""    SELECT r.* FROM reminders r    LEFT JOIN categories c ON r.categoryId = c.id  LEFT JOIN priorities p ON r.priorityId = p.id WHERE userId = :userId AND isDone = 0 ORDER BY r.id DESC""")
    fun getAllDetailedReminders(userId: String): Flow<List<DetailedReminder>>

    @Transaction
    @Query("""    SELECT r.* FROM reminders r    LEFT JOIN categories c ON r.categoryId = c.id  LEFT JOIN priorities p ON r.priorityId = p.id WHERE userId = :userId AND isDone = 1 ORDER BY r.id DESC""")
    fun getAllArchivedReminders(userId: String): Flow<List<DetailedReminder>>

    @Transaction
    @Query("""    SELECT r.* FROM reminders r    LEFT JOIN categories c ON r.categoryId = c.id  LEFT JOIN priorities p ON r.priorityId = p.id WHERE userId = :userId AND isDone = 0 AND r.title LIKE '%' || :title || '%' ORDER BY r.id DESC""")
    fun searchDetailedByTitle(title: String, userId: String): Flow<List<DetailedReminder>>

    @Transaction
    @Query("""    SELECT r.* FROM reminders r    LEFT JOIN categories c ON r.categoryId = c.id  LEFT JOIN priorities p ON r.priorityId = p.id WHERE userId = :userId AND isDone = 1 AND r.title LIKE '%' || :title || '%' ORDER BY r.id DESC""")
    fun searchArchivedDetailedByTitle(title: String, userId: String): Flow<List<DetailedReminder>>
}