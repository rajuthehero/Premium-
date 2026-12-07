package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.TeamAssignment
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamAssignmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: TeamAssignment)
    @Update
    suspend fun updateAssignment(assignment: TeamAssignment)
    @Query("SELECT * FROM team_assignments WHERE booking_id = :bookingId")
    fun getAssignmentsByBooking(bookingId: Long): Flow<List<TeamAssignment>>
}
