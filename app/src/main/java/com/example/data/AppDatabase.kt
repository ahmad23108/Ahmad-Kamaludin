package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val id: String,
    val owner: String,
    val phone: String,
    val modelId: String,
    val plate: String,
    val currentKm: Int,
    val lastServiceDate: String,
    val lastServiceKm: Int,
    val oilIntervalKm: Int = 3000,
    val oilIntervalMonths: Int = 3,
    val lastOilKm: Int = 0,
    val lastGardanKm: Int = 0,
    val lastCvtCheckKm: Int = 0,
    val lastChainKm: Int = 0,
    val lastCoolantKm: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history_logs")
data class HistoryEntity(
    @PrimaryKey val id: String,
    val type: String,
    val date: String,
    val vehicleName: String,
    val plate: String,
    val km: Int,
    val title: String,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VehicleEntity>>

    @Query("SELECT COUNT(*) FROM vehicles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(vehicle: VehicleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(vehicles: List<VehicleEntity>)

    @Query("DELETE FROM vehicles WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM vehicles")
    suspend fun clearAll()
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_logs ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<HistoryEntity>>

    @Query("SELECT COUNT(*) FROM history_logs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<HistoryEntity>)

    @Query("DELETE FROM history_logs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM history_logs")
    suspend fun clearAll()
}

@Database(
    entities = [VehicleEntity::class, HistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MotoCekDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: MotoCekDatabase? = null

        fun getInstance(context: Context): MotoCekDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MotoCekDatabase::class.java,
                    "motocek_honda.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object DefaultSeedData {
    fun todayIso(): String = formatIso(Date())

    fun daysAgoIso(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return formatIso(cal.time)
    }

    private fun formatIso(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    fun vehicles(): List<VehicleEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            VehicleEntity(
                id = "veh-budi-1",
                owner = "Budi Santoso",
                phone = "081234567890",
                modelId = "vario160",
                plate = "L 4521 AB",
                currentKm = 11850,
                lastServiceDate = daysAgoIso(78),
                lastServiceKm = 9000,
                oilIntervalKm = 3000,
                oilIntervalMonths = 3,
                lastOilKm = 9000,
                lastGardanKm = 4000,
                lastCvtCheckKm = 4000,
                lastChainKm = 0,
                lastCoolantKm = 0,
                createdAt = now + 100
            ),
            VehicleEntity(
                id = "veh-siti-2",
                owner = "Siti Rahma",
                phone = "085798765432",
                modelId = "beat",
                plate = "L 6280 CD",
                currentKm = 6300,
                lastServiceDate = daysAgoIso(32),
                lastServiceKm = 5200,
                oilIntervalKm = 2000,
                oilIntervalMonths = 2,
                lastOilKm = 5200,
                lastGardanKm = 0,
                lastCvtCheckKm = 0,
                lastChainKm = 0,
                lastCoolantKm = 0,
                createdAt = now
            )
        )
    }

    fun history(): List<HistoryEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            HistoryEntity(
                id = "hist-1",
                type = "Servis",
                date = daysAgoIso(32),
                vehicleName = "Siti Rahma - Honda BeAT (FI/eSP)",
                plate = "L 6280 CD",
                km = 5200,
                title = "Ganti Oli Mesin & Cek Rem",
                note = "Oli SPX2 0,65 L diganti. Kondisi kampas rem aman.",
                createdAt = now + 100
            ),
            HistoryEntity(
                id = "hist-2",
                type = "Diagnosa Suara",
                date = daysAgoIso(10),
                vehicleName = "Budi Santoso - Honda Vario 160 (eSP+)",
                plate = "L 4521 AB",
                km = 11400,
                title = "Gredek / Getar di Tarikan Awal (CVT)",
                note = "Transkrip suara: \"Motor Vario 160 saya gredek pas angkatan awal\". Disarankan servis CVT.",
                createdAt = now
            )
        )
    }
}

class MotoCekRepository(
    private val vehicleDao: VehicleDao,
    private val historyDao: HistoryDao
) {
    val vehicles: Flow<List<VehicleEntity>> = vehicleDao.observeAll()
    val history: Flow<List<HistoryEntity>> = historyDao.observeAll()

    suspend fun seedIfNeeded() {
        if (vehicleDao.count() == 0 && historyDao.count() == 0) {
            vehicleDao.upsertAll(DefaultSeedData.vehicles())
            historyDao.upsertAll(DefaultSeedData.history())
        }
    }

    suspend fun saveVehicle(vehicle: VehicleEntity) = vehicleDao.upsert(vehicle)
    suspend fun deleteVehicle(id: String) = vehicleDao.deleteById(id)

    suspend fun saveHistory(item: HistoryEntity) = historyDao.upsert(item)
    suspend fun deleteHistory(id: String) = historyDao.deleteById(id)

    suspend fun resetDemoVehicles() {
        vehicleDao.clearAll()
        vehicleDao.upsertAll(DefaultSeedData.vehicles())
    }

    suspend fun replaceAllData(vehicles: List<VehicleEntity>?, history: List<HistoryEntity>?) {
        if (vehicles != null) {
            vehicleDao.clearAll()
            vehicleDao.upsertAll(vehicles)
        }
        if (history != null) {
            historyDao.clearAll()
            historyDao.upsertAll(history)
        }
    }
}
