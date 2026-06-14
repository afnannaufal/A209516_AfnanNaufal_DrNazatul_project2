package com.example.a209516_afnannaufal_drnazatul_project2
//This have insert,getAll,delete and update
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subject: SubjectEntity) //DAO tells Room to write  data into the subjects table in SQLite. Then data is now permanently saved on the phone!

    @Query("SELECT * FROM subjects")
    fun getAll(): Flow<List<SubjectEntity>> //Because we use Flow, every time data changes in Room, it automatically sends the new list upward

    @Delete
    suspend fun delete(subject: SubjectEntity)

    @Update
    suspend fun update(subject: SubjectEntity)
}