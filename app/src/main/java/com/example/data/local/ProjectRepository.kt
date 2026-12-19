package com.example.data.local

import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val dao: ProjectDao) {
    val allProjects: Flow<List<ProjectEntity>> = dao.observeAllProjects()

    suspend fun getById(id: Long): ProjectEntity? = dao.getProjectById(id)

    suspend fun saveProject(project: ProjectEntity): Long {
        return if (project.id == 0L) {
            dao.insertProject(project.copy(updatedAt = System.currentTimeMillis()))
        } else {
            dao.updateProject(project.copy(updatedAt = System.currentTimeMillis()))
            project.id
        }
    }

    suspend fun duplicate(project: ProjectEntity): Long {
        return dao.insertProject(
            project.copy(
                id = 0L,
                title = "${project.title} (Copy)",
                status = "Draft",
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun delete(id: Long) = dao.deleteProjectById(id)

    suspend fun count(): Int = dao.countProjects()
}
