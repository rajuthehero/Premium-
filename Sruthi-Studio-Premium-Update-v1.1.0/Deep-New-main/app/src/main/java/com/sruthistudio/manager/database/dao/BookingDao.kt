package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.Booking
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)
    @Update
    suspend fun updateBooking(booking: Booking)
    @Query("SELECT * FROM bookings WHERE status != 'CANCELLED' ORDER BY start_date ASC")
    fun getAllActiveBookings(): Flow<List<Booking>>
    @Query("SELECT * FROM bookings WHERE team_id = :teamId ORDER BY start_date ASC")
    fun getBookingsByTeam(teamId: Int): Flow<List<Booking>>
}
