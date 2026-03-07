package ie.setu.theshotlist.models

var lastId = 0L

internal fun getId(): Long {
    return lastId++
}

class ShotMemStore : ShotStore {

    val shots = ArrayList<ShotModel>()

    override fun findAll(): List<ShotModel> {
        return shots
    }

    override fun create(shot: ShotModel) {
        shot.id = getId()
        shots.add(shot)
    }

    override fun update(shot: ShotModel) {
        val foundShot: ShotModel? = shots.find { s -> s.id == shot.id }
        if (foundShot != null) {
            foundShot.name = shot.name
            foundShot.description = shot.description
            foundShot.size = shot.size
            foundShot.movement = shot.movement
        }
    }

    override fun delete(shot: ShotModel) {
        shots.remove(shot)
    }

    override fun deleteAll() {
        shots.clear()
    }
}