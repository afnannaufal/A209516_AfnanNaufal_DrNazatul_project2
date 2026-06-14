package com.example.a209516_afnannaufal_drnazatul_project2
//bridges ViewModel and DAOz
import kotlinx.coroutines.flow.Flow

class SubjectRepository(private val dao: SubjectDao) {

    fun getAllSubjects(): Flow<List<SubjectEntity>> = dao.getAll()

    suspend fun insert(subject: SubjectEntity) = dao.insert(subject) //Repository is just a middleman — it passes the data straight to DAO

    suspend fun delete(subject: SubjectEntity) = dao.delete(subject)

    suspend fun update(subject: SubjectEntity) = dao.update(subject)
}