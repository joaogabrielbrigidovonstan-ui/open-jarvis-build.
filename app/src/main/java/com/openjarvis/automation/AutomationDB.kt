package com.openjarvis.automation

import android.content.Context
import androidx.room.*
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

@Entity(tableName = "automations")
data class AutomationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val command: String,
    val scheduleType: String,
    val scheduleHour: Int = 0,
    val scheduleMinute: Int = 0,
    val scheduleDayOfWeek: Int = 0,
    val scheduleIntervalMs: Long = 0,
    val scheduleAtMs: Long = 0,
    val enabled: Boolean = true,
    val lastRun: Long? = null,
    val lastResult: String? = null,
    val runCount: Int = 0
)

@Dao
abstract class AutomationDao {

    @Query("SELECT * FROM automations ORDER BY name")
    protected abstract suspend fun getAllEntities(): List<AutomationEntity>

    @Query("SELECT * FROM automations WHERE id = :id")
    protected abstract suspend fun getEntityById(id: String): AutomationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertEntity(entity: AutomationEntity)

    @Update
    protected abstract suspend fun updateEntity(entity: AutomationEntity)

    @Query("DELETE FROM automations WHERE id = :id")
    abstract suspend fun delete(id: String)

    suspend fun getAll(): List<AutomationManager.Automation> =
        getAllEntities().map { it.toAutomation() }

    suspend fun getById(id: String): AutomationManager.Automation? =
        getEntityById(id)?.toAutomation()

    suspend fun insert(automation: AutomationManager.Automation) {
        insertEntity(automation.toEntity())
    }

    suspend fun update(automation: AutomationManager.Automation) {
        updateEntity(automation.toEntity())
    }
}

private fun AutomationEntity.toAutomation(): AutomationManager.Automation {
    val schedule = when (scheduleType) {
        "daily" -> AutomationManager.AutomationSchedule.Daily(
            scheduleHour, scheduleMinute
        )
        "weekly" -> AutomationManager.AutomationSchedule.Weekly(
            scheduleDayOfWeek, scheduleHour, scheduleMinute
        )
        "interval" -> AutomationManager.AutomationSchedule.Interval(
            scheduleIntervalMs
        )
        "once" -> AutomationManager.AutomationSchedule.Once(
            scheduleAtMs
        )
        else -> AutomationManager.AutomationSchedule.Once(scheduleAtMs)
    }

    return AutomationManager.Automation(
        id = id,
        name = name,
        command = command,
        schedule = schedule,
        enabled = enabled,
        lastRun = lastRun,
        lastResult = lastResult,
        runCount = runCount
    )
}

private fun AutomationManager.Automation.toEntity(): AutomationEntity {
    val type: String
    var hour = 0
    var minute = 0
    var day = 0
    var interval = 0L
    var at = 0L

    when (val value = schedule) {
        is AutomationManager.AutomationSchedule.Daily -> {
            type = "daily"
            hour = value.hour
            minute = value.minute
        }
        is AutomationManager.AutomationSchedule.Weekly -> {
            type = "weekly"
            day = value.dayOfWeek
            hour = value.hour
            minute = value.minute
        }
        is AutomationManager.AutomationSchedule.Interval -> {
            type = "interval"
            interval = value.intervalMs
        }
        is AutomationManager.AutomationSchedule.Once -> {
            type = "once"
            at = value.atMs
        }
    }

    return AutomationEntity(
        id = id,
        name = name,
        command = command,
        scheduleType = type,
        scheduleHour = hour,
        scheduleMinute = minute,
        scheduleDayOfWeek = day,
        scheduleIntervalMs = interval,
        scheduleAtMs = at,
        enabled = enabled,
        lastRun = lastRun,
        lastResult = lastResult,
        runCount = runCount
    )
}

@Database(entities = [AutomationEntity::class], version = 1)
abstract class AutomationDB : RoomDatabase() {

    abstract fun automationDao(): AutomationDao

    companion object {
        @Volatile
        private var INSTANCE: AutomationDB? = null

        fun getInstance(context: Context): AutomationDB {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AutomationDB::class.java,
                    "automations.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class AutomationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val id = inputData.getString("automation_id") ?: return Result.failure()

        return try {
            val dao = AutomationDB.getInstance(applicationContext).automationDao()
            val automation = dao.getById(id) ?: return Result.failure()

            kotlinx.coroutines.delay(2000)

            dao.update(
                automation.copy(
                    lastRun = System.currentTimeMillis(),
                    lastResult = "success",
                    runCount = automation.runCount + 1
                )
            )

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
