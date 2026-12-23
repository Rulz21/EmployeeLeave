package com.example.employeeleave.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.employeeleave.models.LeaveRequest
import com.example.employeeleave.models.User

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<User>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    suspend fun countAdmins(): Int
}

@Dao
interface LeaveRequestDao {
    @Insert
    suspend fun insertRequest(request: LeaveRequest)

    @Query("SELECT * FROM leave_requests WHERE userEmail = :email")
    suspend fun getRequestsByUser(email: String): List<LeaveRequest>

    @Query("SELECT * FROM leave_requests")
    suspend fun getAllRequests(): List<LeaveRequest>

    @Query("SELECT * FROM leave_requests WHERE status = 'PENDING'")
    suspend fun getPendingRequests(): List<LeaveRequest>

    @Query("SELECT * FROM leave_requests WHERE status = 'APPROVED'")
    suspend fun getApprovedRequests(): List<LeaveRequest>

    @Query("SELECT * FROM leave_requests WHERE status = 'REJECTED'")
    suspend fun getRejectedRequests(): List<LeaveRequest>

    @Query("SELECT * FROM leave_requests WHERE id = :requestId LIMIT 1")
    suspend fun getRequestById(requestId: Int): LeaveRequest?

    @Query("UPDATE leave_requests SET status = :newStatus WHERE id = :requestId")
    suspend fun updateRequestStatus(requestId: Int, newStatus: String)

    // CR-001: only the owner's own PENDING request can be cancelled
    @Query("UPDATE leave_requests SET status = 'CANCELLED', cancelReason = :reason, cancelledAt = :time WHERE id = :requestId AND userEmail = :email AND status = 'PENDING'")
    suspend fun cancelRequest(requestId: Int, email: String, reason: String?, time: Long)
}

@Database(entities = [User::class, LeaveRequest::class], version = 3, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun leaveRequestDao(): LeaveRequestDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** CR-001: adds the two nullable cancellation columns without losing v1.0 data. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE leave_requests ADD COLUMN cancelReason TEXT")
                db.execSQL("ALTER TABLE leave_requests ADD COLUMN cancelledAt INTEGER")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "leave_management_database"
                )
                .addMigrations(MIGRATION_2_3)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}