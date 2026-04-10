package ie.setu.theshotlist.models

interface ProjectStore {
    fun findAll(): List<ProjectModel>
    fun create(project: ProjectModel)
    fun update(project: ProjectModel)
    fun delete(project: ProjectModel)
    fun findById(id: Long): ProjectModel?
    fun deleteAll()
}
