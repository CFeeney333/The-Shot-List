package ie.setu.theshotlist

import ie.setu.theshotlist.models.ShotMemStore
import ie.setu.theshotlist.models.ShotModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ShotMemStoreTest {

    private lateinit var store: ShotMemStore

    @Before
    fun setUp() {
        store = ShotMemStore()
    }

    @Test
    fun testCreateAndFindAll() {
        val shot = ShotModel(name = "Test Shot", description = "A test shot description")
        store.create(shot)
        
        val shots = store.findAll()
        assertEquals(1, shots.size)
        assertEquals("Test Shot", shots[0].name)
    }

    @Test
    fun testUpdateShot() {
        val shot = ShotModel(name = "Initial Name")
        store.create(shot)
        
        // Use a copy to simulate update logic
        val updatedShot = shot.copy(name = "Updated Name")
        store.update(updatedShot)
        
        val shots = store.findAll()
        assertEquals("Updated Name", shots[0].name)
    }

    @Test
    fun testDeleteShot() {
        val shot = ShotModel(name = "To be deleted")
        store.create(shot)
        assertEquals(1, store.findAll().size)
        
        store.delete(shot)
        assertTrue(store.findAll().isEmpty())
    }

    @Test
    fun testDeleteAll() {
        store.create(ShotModel(name = "Shot 1"))
        store.create(ShotModel(name = "Shot 2"))
        assertEquals(2, store.findAll().size)
        
        store.deleteAll()
        assertTrue(store.findAll().isEmpty())
    }
}
