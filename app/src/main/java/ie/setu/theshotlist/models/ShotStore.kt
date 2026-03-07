package ie.setu.theshotlist.models

interface ShotStore {
    fun findAll(): List<ShotModel>
    fun create(shot: ShotModel)
    fun update(shot: ShotModel)
    fun delete(shot: ShotModel)
    fun deleteAll()
}