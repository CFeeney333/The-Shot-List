package ie.setu.theshotlist.models

interface SceneStore {
    fun findAll(): List<SceneModel>
    fun create(scene: SceneModel)
    fun update(scene: SceneModel)
    fun delete(scene: SceneModel)
    fun deleteAll()
    fun findById(id: Long): SceneModel?
}
