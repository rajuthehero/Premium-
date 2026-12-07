package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.TeamMember
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamMemberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: TeamMember)

    @Update
    suspend fun updateMember(member: TeamMember)

    @Delete
    suspend fun deleteMember(member: TeamMember)

    @Query("SELECT * FROM team_members WHERE is_active = 1 ORDER BY name ASC")
    fun getAllMembers(): Flow<List<TeamMember>>
}
