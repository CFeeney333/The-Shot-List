package ie.setu.theshotlist.main

import android.app.Application
import android.net.Uri
import ie.setu.theshotlist.models.*
import java.util.*

class MainApp : Application() {

    lateinit var projects: ProjectStore

    override fun onCreate() {
        super.onCreate()
        projects = ProjectJSONStore(applicationContext)

        if (projects.findAll().isEmpty()) {
            fun getNextDate(days: Int): Date {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, days)
                return cal.time
            }

            // Cinematic Placeholders from Unsplash
            val imgHeistCover = Uri.parse("https://images.unsplash.com/photo-1514539079130-25950c84af65?q=80&w=800") // Moody Heist-style Urban Night
            val imgVoltCover = Uri.parse("https://images.unsplash.com/photo-1517836357463-d25dfeac3438?q=80&w=800") // High Energy Gym
            val imgDistrict = Uri.parse("https://images.unsplash.com/photo-1533107862482-0e6974b06ec4?q=80&w=800") // Neon city night
            val imgVan = Uri.parse("https://images.unsplash.com/photo-1551033406-611cf9a28f67?q=80&w=800") // Tech/surveillance interior
            val imgVault = Uri.parse("https://images.unsplash.com/photo-1563986768609-322da13575f3?q=80&w=800") // Industrial steel security
            val imgHallway = Uri.parse("https://images.unsplash.com/photo-1497366216548-37526070297c?q=80&w=800") // Minimalist tech corridor
            val imgDiamond = Uri.parse("https://images.unsplash.com/photo-1617114919297-3c8ddb01f599?q=80&w=800") // Very high quality diamond
            val imgRooftop = Uri.parse("https://images.unsplash.com/photo-1470219556762-1771e7f9427d?q=80&w=800") // Night rooftop cityscape
            val imgHeli = Uri.parse("https://images.unsplash.com/photo-1534067783941-51c9c23ecefd?q=80&w=800") // Helicopter
            val imgKeypad = Uri.parse("https://images.unsplash.com/photo-1558002038-103792e01084?q=80&w=800") // Digital Keypad
            val imgLasers = Uri.parse("https://images.unsplash.com/photo-1550751827-4bd374c3f58b?q=80&w=800") // Tech/Lasers
            val imgGoggles = Uri.parse("https://images.unsplash.com/photo-1573164713988-8665fc963095?q=80&w=800") // Night Vision

            // Scene 1 Specifics
            val imgRainyStreet = Uri.parse("https://images.unsplash.com/photo-1534235826818-4a43c9bb8965?q=80&w=800") // Rainy neon street
            val imgLondonWide = Uri.parse("https://images.unsplash.com/photo-1513635269975-59663e0ac1ad?q=80&w=800") // London wide rainy
            val imgBlackVanDark = Uri.parse("https://images.unsplash.com/photo-1469033011394-4a0b58393d7c?q=80&w=800") // Dark vehicle/van silhouette
            val imgBootsPavement = Uri.parse("https://images.unsplash.com/photo-1594938298603-c8148c4dae35?q=80&w=800") // Boots on ground

            val imgJax = Uri.parse("https://images.unsplash.com/photo-1596215143922-eedeaba0d91c?q=80&w=400") // Leader: Cinematic, leather jacket
            val imgLeo = Uri.parse("https://images.unsplash.com/photo-1605810230434-7631ac76ec81?q=80&w=400") // Hacker: Hooded, technical lighting
            val imgMiller = Uri.parse("https://images.unsplash.com/photo-1504257432389-52343af06ae3?q=80&w=400") // Veteran: Rugged, gritty portrait
            val imgBoss = Uri.parse("https://images.unsplash.com/photo-1560250097-0b93528c311a?q=80&w=400") // Mastermind: Keeping your preferred image
            val imgPilot = Uri.parse("https://images.unsplash.com/photo-1612833603922-3bb8accfbe30?q=80&w=400") // Pilot: Professional, action-movie feel
            val imgAthlete = Uri.parse("https://images.unsplash.com/photo-1541534741688-6078c6bfb5c5?q=80&w=400") // Intense athlete

            val loc1 = LocationModel(id = 1, name = "DIAMOND DISTRICT", address = "Hatton Garden, London", lat = 51.5185, lng = -0.1077, image = imgDistrict)
            val loc2 = LocationModel(id = 2, name = "ROOFTOP", address = "The Shard, London", lat = 51.5045, lng = -0.0865, image = imgRooftop)
            val locVan = LocationModel(id = 3, name = "VAN", address = "Mobile", lat = 51.5185, lng = -0.1077, image = imgVan)
            val locVaultEnt = LocationModel(id = 4, name = "VAULT ENTRANCE", address = "Hatton Garden, London", lat = 51.5185, lng = -0.1077, image = imgVault)
            val locSecCor = LocationModel(id = 5, name = "SECURITY CORRIDOR", address = "Hatton Garden, London", lat = 51.5185, lng = -0.1077, image = imgHallway)
            val locVaultAnt = LocationModel(id = 6, name = "VAULT ANTECHAMBER", address = "Hatton Garden, London", lat = 51.5185, lng = -0.1077, image = imgVault)
            val locMainVault = LocationModel(id = 7, name = "MAIN VAULT", address = "Hatton Garden, London", lat = 51.5185, lng = -0.1077, image = imgVault)

            val castJax = CastModel(id = 1, scriptName = "JAX", realName = "Sarah Jenkins", age = 28, gender = "Female", heightCm = 170, phone = "0871234567", email = "sarah@jax.com", image = imgJax)
            val castLeo = CastModel(id = 2, scriptName = "LEO", realName = "Mark Thompson", age = 24, gender = "Male", heightCm = 182, phone = "0877654321", email = "mark@leo.com", image = imgLeo)
            val castMiller = CastModel(id = 3, scriptName = "MILLER", realName = "Robert Miller", age = 45, gender = "Male", heightCm = 175, phone = "0861122334", email = "miller@heist.com", image = imgMiller)
            val castBoss = CastModel(id = 4, scriptName = "BOSS", realName = "Reginald Sterling", age = 60, gender = "Male", heightCm = 180, phone = "0851112222", email = "sterling@heist.com", image = imgBoss)
            val castPilot = CastModel(id = 5, scriptName = "PILOT", realName = "Sofia Chen", age = 32, gender = "Female", heightCm = 168, phone = "0893334444", email = "sofia@pilot.com", image = imgPilot)

            val crewMembers = mutableListOf(
                CrewModel(id = 1, name = "Christopher Nolan", role = "Director", phone = "0871111111", email = "chris@theshotlist.com"),
                CrewModel(id = 2, name = "Hoyte van Hoytema", role = "Cinematographer", phone = "0872222222", email = "hoyte@theshotlist.com"),
                CrewModel(id = 3, name = "Hans Zimmer", role = "Composer", phone = "0873333333", email = "hans@theshotlist.com"),
                CrewModel(id = 4, name = "Emma Thomas", role = "Producer", phone = "0874444444", email = "emma@theshotlist.com"),
                CrewModel(id = 5, name = "Lee Smith", role = "Editor", phone = "0875555555", email = "lee@theshotlist.com"),
                CrewModel(id = 6, name = "Nathan Crowley", role = "Production Designer", phone = "0876666666", email = "nathan@theshotlist.com"),
                CrewModel(id = 7, name = "Jeffrey Kurland", role = "Costume Designer", phone = "0877777777", email = "jeff@theshotlist.com"),
                CrewModel(id = 8, name = "John Papsidera", role = "Casting Director", phone = "0878888888", email = "john@theshotlist.com"),
                CrewModel(id = 9, name = "Scott Fisher", role = "Special Effects Supervisor", phone = "0879999999", email = "scott@theshotlist.com"),
                CrewModel(id = 10, name = "Andrew Jackson", role = "Visual Effects Supervisor", phone = "0871010101", email = "andrew@theshotlist.com"),
                CrewModel(id = 11, name = "Nilo Otero", role = "First Assistant Director", phone = "0871112111", email = "nilo@theshotlist.com"),
                CrewModel(id = 12, name = "Steve Hall", role = "Gaffer", phone = "0871212121", email = "steve@theshotlist.com"),
                CrewModel(id = 13, name = "Herb Ault", role = "Key Grip", phone = "0871313131", email = "herb@theshotlist.com"),
                CrewModel(id = 14, name = "Ed Novick", role = "Sound Mixer", phone = "0871414141", email = "ed@theshotlist.com"),
                CrewModel(id = 15, name = "Richard King", role = "Sound Designer", phone = "0871515151", email = "richard@theshotlist.com"),
                CrewModel(id = 16, name = "Tom Struthers", role = "Stunt Coordinator", phone = "0871616161", email = "tom@theshotlist.com"),
                CrewModel(id = 17, name = "Gregg Pallante", role = "Script Supervisor", phone = "0871717171", email = "gregg@theshotlist.com"),
                CrewModel(id = 18, name = "Bob Richardson", role = "Unit Production Manager", phone = "0871818181", email = "bob@theshotlist.com"),
                CrewModel(id = 19, name = "Jane Doe", role = "Makeup Artist", phone = "0871919191", email = "jane@theshotlist.com"),
                CrewModel(id = 20, name = "Mark White", role = "Hair Stylist", phone = "0872020202", email = "mark@theshotlist.com"),
                CrewModel(id = 21, name = "Sarah Black", role = "Property Master", phone = "0872121212", email = "sarah@theshotlist.com"),
                CrewModel(id = 22, name = "Lucy Green", role = "Set Decorator", phone = "0872223222", email = "lucy@theshotlist.com"),
                CrewModel(id = 23, name = "David Blue", role = "Location Manager", phone = "0872323232", email = "david@theshotlist.com"),
                CrewModel(id = 24, name = "Emma Red", role = "Production Coordinator", phone = "0872424242", email = "emma.red@theshotlist.com"),
                CrewModel(id = 25, name = "Paul Gray", role = "Still Photographer", phone = "0872525252", email = "paul@theshotlist.com")
            )

            val dummyProject = ProjectModel(
                id = 1,
                title = "The Midnight Heist",
                description = "A high-stakes thriller set in the heart of the city's diamond district. The team has 60 minutes to bypass the vault's security before the morning guard shift arrives.",
                image = imgHeistCover,
                accentColor = "Blue",
                scenes = mutableListOf(
                    SceneModel(
                        id = 1,
                        number = 1,
                        description = "The rain-slicked streets are empty. A black van pulls up across from the vault.",
                        environment = "EXT",
                        location = loc1,
                        timeOfDay = "NIGHT",
                        image = imgRainyStreet,
                        shots = mutableListOf(
                            ShotModel(id = 101, name = "", description = "Establishing wide shot of the district.", size = "WS", movement = "STATIC", isFilmed = true, image = imgLondonWide),
                            ShotModel(id = 1011, name = "i", description = "INSERT: Street sign 'Hatton Garden'.", size = "CU", movement = "STATIC", isFilmed = true, image = imgDistrict),
                            ShotModel(id = 102, name = "A", description = "The van pulls into frame and stops.", size = "WS", movement = "PAN", image = imgBlackVanDark),
                            ShotModel(id = 1021, name = "Ai", description = "INSERT: Van license plate.", size = "CU", movement = "STATIC", image = imgVan),
                            ShotModel(id = 103, name = "B", description = "Close-up of the driver's side mirror, reflecting the vault entrance.", size = "CU", movement = "STATIC", image = imgVan),
                            ShotModel(id = 104, name = "C", description = "Medium shot of the side door sliding open.", size = "MS", movement = "STATIC", image = imgVan),
                            ShotModel(id = 105, name = "D", description = "Low angle shot of boots stepping onto the pavement.", size = "LA", movement = "STATIC", image = imgBootsPavement)
                        )
                    ),
                    SceneModel(
                        id = 2,
                        number = 2,
                        description = "The team finalizes their strategy. Tension is high.",
                        environment = "INT",
                        location = locVan,
                        timeOfDay = "NIGHT",
                        image = imgVan,
                        shots = mutableListOf(
                            ShotModel(id = 201, name = "", description = "Master shot of the team huddled over a digital map.", size = "MS", movement = "STATIC", cast = mutableListOf(castJax, castLeo, castMiller), image = imgVan),
                            ShotModel(id = 202, name = "A", description = "Close-up of the Leader (JAX).", size = "CU", movement = "STATIC", cast = mutableListOf(castJax), image = imgJax),
                            ShotModel(id = 2021, name = "Ai", description = "INSERT: Jax's hand hovering over the map.", size = "CU", movement = "STATIC", cast = mutableListOf(castJax), image = imgJax),
                            ShotModel(id = 203, name = "B", description = "Close-up of the Hacker (LEO) typing frantically.", size = "CU", movement = "STATIC", cast = mutableListOf(castLeo), image = imgLeo),
                            ShotModel(id = 204, name = "C", description = "Over-the-shoulder shot of the blueprint on the tablet.", size = "OTS", movement = "STATIC", cast = mutableListOf(castJax, castLeo), image = imgVan),
                            ShotModel(id = 205, name = "D", description = "Handheld shot moving between the team members to build tension.", size = "MS", movement = "HANDHELD", cast = mutableListOf(castJax, castLeo, castMiller), image = imgVan),
                            ShotModel(id = 206, name = "E", description = "Close-up of a countdown timer on Leo's screen.", size = "CU", movement = "STATIC", cast = mutableListOf(castLeo), image = imgLeo)
                        )
                    ),
                    SceneModel(
                        id = 3,
                        number = 3,
                        description = "The team approaches the heavy steel doors.",
                        environment = "EXT",
                        location = locVaultEnt,
                        timeOfDay = "NIGHT",
                        image = imgVault,
                        shots = mutableListOf(
                            ShotModel(id = 301, name = "", description = "Wide shot of the team moving in shadows.", size = "WS", movement = "TRACKING", image = imgVault),
                            ShotModel(id = 302, name = "A", description = "Medium shot of Jax signaling the team to stop.", size = "MS", movement = "STATIC", image = imgVault),
                            ShotModel(id = 303, name = "B", description = "Close-up of the keypad being opened.", size = "CU", movement = "STATIC", image = imgKeypad),
                            ShotModel(id = 304, name = "C", description = "Point-of-view shot of the security camera above.", size = "POV", movement = "PAN", image = imgVault),
                            ShotModel(id = 305, name = "D", description = "Extreme close-up of wires being cut.", size = "ECU", movement = "STATIC", image = imgVault),
                            ShotModel(id = 306, name = "E", description = "High angle shot of the alleyway.", size = "HA", movement = "STATIC", image = imgVault),
                            ShotModel(id = 307, name = "F", description = "Close-up of the door latch clicking open.", size = "CU", movement = "STATIC", image = imgVault)
                        )
                    ),
                    SceneModel(
                        id = 4,
                        number = 4,
                        description = "A long hallway with laser grids.",
                        environment = "INT",
                        location = locSecCor,
                        timeOfDay = "NIGHT",
                        image = imgHallway,
                        shots = mutableListOf(
                            ShotModel(id = 401, name = "", description = "Long shot down the corridor.", size = "LS", movement = "STATIC", image = imgHallway),
                            ShotModel(id = 402, name = "A", description = "Tracking shot follow Jax as she crawls under lasers.", size = "MS", movement = "TRACKING", image = imgLasers),
                            ShotModel(id = 403, name = "B", description = "Low angle shot of the laser grid pattern.", size = "LA", movement = "STATIC", image = imgLasers),
                            ShotModel(id = 404, name = "C", description = "Medium shot of Leo at a junction box.", size = "MS", movement = "STATIC", image = imgHallway),
                            ShotModel(id = 405, name = "D", description = "Close-up of sweat on Jax's forehead.", size = "CU", movement = "STATIC", image = imgJax),
                            ShotModel(id = 406, name = "E", description = "Zoom in on the alarm light at the end of the hall.", size = "CU", movement = "ZOOM", image = imgHallway)
                        )
                    ),
                    SceneModel(
                        id = 5,
                        number = 5,
                        description = "The final room before the main vault.",
                        environment = "INT",
                        location = locVaultAnt,
                        timeOfDay = "NIGHT",
                        image = imgVault,
                        shots = mutableListOf(
                            ShotModel(id = 501, name = "", description = "Wide shot of the empty chamber.", size = "WS", movement = "STATIC", image = imgVault),
                            ShotModel(id = 502, name = "A", description = "The team enters the room from a vent.", size = "MS", movement = "STATIC", image = imgVault),
                            ShotModel(id = 503, name = "B", description = "Close-up of Jax checking her thermal goggles.", size = "CU", movement = "STATIC", image = imgJax),
                            ShotModel(id = 504, name = "C", description = "POV shot through thermal goggles.", size = "POV", movement = "STATIC", image = imgGoggles),
                            ShotModel(id = 505, name = "D", description = "Pan across the room showing hidden sensors.", size = "MS", movement = "PAN", image = imgVault),
                            ShotModel(id = 506, name = "E", description = "Medium shot of Leo attaching a bypass device.", size = "MS", movement = "STATIC", image = imgVault),
                            ShotModel(id = 507, name = "F", description = "Close-up of the bypass device lights turning green.", size = "CU", movement = "STATIC", image = imgVault),
                            ShotModel(id = 508, name = "G", description = "Wide shot as the main vault door begins to turn.", size = "WS", movement = "STATIC", image = imgVault)
                        )
                    ),
                    SceneModel(
                        id = 6,
                        number = 6,
                        description = "The treasure room. The diamond is at the center.",
                        environment = "INT",
                        location = locMainVault,
                        timeOfDay = "NIGHT",
                        image = imgDiamond,
                        shots = mutableListOf(
                            ShotModel(id = 601, name = "", description = "Slow dolly shot towards the diamond pedestal.", size = "FS", movement = "DOLLY", image = imgDiamond),
                            ShotModel(id = 602, name = "A", description = "Jax approaches the pedestal cautiously.", size = "MS", movement = "TRACKING", image = imgDiamond),
                            ShotModel(id = 603, name = "B", description = "Extreme close-up of the diamond's facets.", size = "ECU", movement = "STATIC", image = imgDiamond),
                            ShotModel(id = 604, name = "C", description = "Jax's hands hover over the glass case.", size = "CU", movement = "STATIC", image = imgDiamond),
                            ShotModel(id = 605, name = "D", description = "Reverse shot of Jax's face reflected in the glass.", size = "CU", movement = "STATIC", image = imgJax),
                            ShotModel(id = 606, name = "E", description = "Medium shot of Leo checking the door behind them.", size = "MS", movement = "STATIC", image = imgLeo),
                            ShotModel(id = 607, name = "F", description = "High angle shot from a security camera perspective.", size = "HA", movement = "STATIC", image = imgDiamond)
                        )
                    ),
                    SceneModel(
                        id = 7,
                        number = 7,
                        description = "The escape route. A helicopter waits.",
                        environment = "EXT",
                        location = loc2,
                        timeOfDay = "NIGHT",
                        image = imgRooftop,
                        shots = mutableListOf(
                            ShotModel(id = 701, name = "", description = "Wide shot of the rooftop with the city lights.", size = "WS", movement = "STATIC", image = imgRooftop),
                            ShotModel(id = 702, name = "A", description = "The team bursts through the roof access door.", size = "MS", movement = "HANDHELD", cast = mutableListOf(castJax, castLeo), image = imgRooftop),
                            ShotModel(id = 703, name = "B", description = "Tracking shot as they run toward the helicopter.", size = "MS", movement = "TRACKING", cast = mutableListOf(castJax, castLeo), image = imgHeli),
                            ShotModel(id = 704, name = "C", description = "Close-up of the pilot's face as the rotors spin up.", size = "CU", movement = "STATIC", cast = mutableListOf(castPilot), image = imgPilot),
                            ShotModel(id = 705, name = "D", description = "Jax looks back at the building one last time.", size = "CU", movement = "STATIC", cast = mutableListOf(castJax), image = imgJax),
                            ShotModel(id = 706, name = "E", description = "Low angle shot of the helicopter lifting off.", size = "LA", movement = "STATIC", image = imgHeli),
                            ShotModel(id = 707, name = "F", description = "Aerial shot of the city as they fly away.", size = "WS", movement = "AERIAL", image = imgRooftop)
                        )
                    )
                ),
                locations = mutableListOf(loc1, loc2, locVan, locVaultEnt, locSecCor, locVaultAnt, locMainVault),
                cast = mutableListOf(castJax, castLeo, castMiller, castBoss, castPilot),
                crew = crewMembers,
                schedule = mutableListOf(
                    ShootDayModel(id = 1, date = getNextDate(0), callTime = "07:00"),
                    ShootDayModel(id = 2, date = getNextDate(1), callTime = "08:00"),
                    ShootDayModel(id = 3, date = getNextDate(2), callTime = "07:30"),
                    ShootDayModel(id = 4, date = getNextDate(3), callTime = "09:00"),
                    ShootDayModel(id = 5, date = getNextDate(4), callTime = "08:00")
                ),
                scheduledItems = mutableListOf(
                    // Day 1: The Heist Setup & Exterior
                    ScheduleItemModel(id = 0, shootDayId = 1, type = ScheduleItemType.NOTE, title = "REMINDER: All crew must wear safety vests on the street."),
                    ScheduleItemModel(id = 1, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 1, shotId = 101, durationMinutes = 45, notes = "Need wet pavement for reflections. Crane shot if possible."),
                    ScheduleItemModel(id = 2, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 1, shotId = 1011, durationMinutes = 15, notes = "Quick insert, keep light moody."),
                    ScheduleItemModel(id = 3, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 1, shotId = 102, durationMinutes = 30, notes = "Precision driving needed. Van must stop exactly on mark."),
                    ScheduleItemModel(id = 4, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 1, shotId = 1021, durationMinutes = 10, notes = "Focus on the grime on the plate."),
                    ScheduleItemModel(id = 5, shootDayId = 1, type = ScheduleItemType.BREAK, title = "COFFEE BREAK", durationMinutes = 15, notes = "Craft services at the corner."),
                    ScheduleItemModel(id = 6, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 1, shotId = 103, durationMinutes = 20, notes = "Ensure camera is hidden from the reflection."),
                    ScheduleItemModel(id = 7, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 1, shotId = 104, durationMinutes = 25, notes = "Sound dept needs clean slide audio."),
                    ScheduleItemModel(id = 8, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 1, shotId = 105, durationMinutes = 20, notes = "Low angle, wide lens for impact."),
                    
                    ScheduleItemModel(id = 9, shootDayId = 1, type = ScheduleItemType.BREAK, title = "LUNCH", durationMinutes = 60),
                    
                    // Afternoon: Move to Interior Van
                    ScheduleItemModel(id = 10, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 2, shotId = 201, durationMinutes = 90, notes = "Tight space, use wide-angle but watch for distortion. Everyone needs to look stressed."),
                    ScheduleItemModel(id = 11, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 2, shotId = 202, durationMinutes = 30, notes = "Catch the light in Jax's eyes. Very shallow DOF."),
                    ScheduleItemModel(id = 12, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 2, shotId = 2021, durationMinutes = 15, notes = "Ensure digital map is bright enough."),
                    ScheduleItemModel(id = 13, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 2, shotId = 203, durationMinutes = 30, notes = "Reflection of code on Leo's glasses."),
                    ScheduleItemModel(id = 14, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 2, shotId = 204, durationMinutes = 20, notes = "Focus rack from Jax to the screen."),
                    ScheduleItemModel(id = 15, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 2, shotId = 205, durationMinutes = 45, notes = "Go gritty. Keep it frantic but readable."),
                    ScheduleItemModel(id = 16, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 2, shotId = 206, durationMinutes = 15, notes = "Sync with VFX timer later."),

                    ScheduleItemModel(id = 161, shootDayId = 1, type = ScheduleItemType.NOTE, title = "Check weather forecast for Day 2 exterior shots."),

                    // End of Day 1: Prep for Day 2 Vault Entrance
                    ScheduleItemModel(id = 17, shootDayId = 1, type = ScheduleItemType.SCENE, sceneId = 3, shotId = 301, notes = "Dusk lighting transition."),

                    // Day 2: Vault Entrance
                    ScheduleItemModel(id = 18, shootDayId = 2, type = ScheduleItemType.SCENE, sceneId = 3, shotId = 302, durationMinutes = 40, notes = "Hand signal needs to be clear for the edit."),
                    ScheduleItemModel(id = 19, shootDayId = 2, type = ScheduleItemType.SCENE, sceneId = 3, shotId = 303, durationMinutes = 30, notes = "Macro lens for the keypad."),
                    ScheduleItemModel(id = 20, shootDayId = 2, type = ScheduleItemType.SCENE, sceneId = 3, shotId = 304, durationMinutes = 20),
                    ScheduleItemModel(id = 21, shootDayId = 2, type = ScheduleItemType.SCENE, sceneId = 3, shotId = 305, durationMinutes = 45),
                    ScheduleItemModel(id = 22, shootDayId = 2, type = ScheduleItemType.BREAK, title = "LUNCH", durationMinutes = 60),
                    ScheduleItemModel(id = 23, shootDayId = 2, type = ScheduleItemType.SCENE, sceneId = 3, shotId = 306, durationMinutes = 30),
                    ScheduleItemModel(id = 24, shootDayId = 2, type = ScheduleItemType.SCENE, sceneId = 3, shotId = 307, durationMinutes = 25),

                    // Day 3: Security Corridor
                    ScheduleItemModel(id = 25, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 4, shotId = 401, durationMinutes = 60, notes = "Deep focus required."),
                    ScheduleItemModel(id = 26, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 4, shotId = 402, durationMinutes = 90, notes = "Coordination with laser lighting team."),
                    ScheduleItemModel(id = 27, shootDayId = 3, type = ScheduleItemType.BREAK, title = "LUNCH", durationMinutes = 60),
                    ScheduleItemModel(id = 28, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 4, shotId = 403, durationMinutes = 40),
                    ScheduleItemModel(id = 29, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 4, shotId = 404, durationMinutes = 45),
                    ScheduleItemModel(id = 30, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 4, shotId = 405, durationMinutes = 20),
                    ScheduleItemModel(id = 31, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 4, shotId = 406, durationMinutes = 30),

                    // Day 4: Antechamber & Main Vault
                    ScheduleItemModel(id = 32, shootDayId = 4, type = ScheduleItemType.SCENE, sceneId = 5, shotId = 501, durationMinutes = 45),
                    ScheduleItemModel(id = 33, shootDayId = 4, type = ScheduleItemType.SCENE, sceneId = 5, shotId = 502, durationMinutes = 60),
                    ScheduleItemModel(id = 34, shootDayId = 4, type = ScheduleItemType.SCENE, sceneId = 5, shotId = 503, durationMinutes = 20),
                    ScheduleItemModel(id = 35, shootDayId = 4, type = ScheduleItemType.BREAK, title = "LUNCH", durationMinutes = 60),
                    ScheduleItemModel(id = 36, shootDayId = 4, type = ScheduleItemType.SCENE, sceneId = 6, shotId = 601, durationMinutes = 90, notes = "Dolly setup will take time."),
                    ScheduleItemModel(id = 37, shootDayId = 4, type = ScheduleItemType.SCENE, sceneId = 6, shotId = 602, durationMinutes = 40),
                    ScheduleItemModel(id = 38, shootDayId = 4, type = ScheduleItemType.SCENE, sceneId = 6, shotId = 603, durationMinutes = 30),

                    // Day 5: The Rooftop Escape
                    ScheduleItemModel(id = 39, shootDayId = 5, type = ScheduleItemType.NOTE, title = "HELI ARRIVAL: 10:00 AM"),
                    ScheduleItemModel(id = 40, shootDayId = 5, type = ScheduleItemType.SCENE, sceneId = 7, shotId = 701, durationMinutes = 60),
                    ScheduleItemModel(id = 41, shootDayId = 5, type = ScheduleItemType.SCENE, sceneId = 7, shotId = 702, durationMinutes = 45),
                    ScheduleItemModel(id = 42, shootDayId = 5, type = ScheduleItemType.SCENE, sceneId = 7, shotId = 703, durationMinutes = 60),
                    ScheduleItemModel(id = 43, shootDayId = 5, type = ScheduleItemType.BREAK, title = "LUNCH", durationMinutes = 60),
                    ScheduleItemModel(id = 44, shootDayId = 5, type = ScheduleItemType.SCENE, sceneId = 7, shotId = 704, durationMinutes = 30),
                    ScheduleItemModel(id = 45, shootDayId = 5, type = ScheduleItemType.SCENE, sceneId = 7, shotId = 705, durationMinutes = 20),
                    ScheduleItemModel(id = 46, shootDayId = 5, type = ScheduleItemType.SCENE, sceneId = 7, shotId = 706, durationMinutes = 90),
                    ScheduleItemModel(id = 47, shootDayId = 5, type = ScheduleItemType.SCENE, sceneId = 7, shotId = 707, durationMinutes = 45)
                )
            )
            projects.create(dummyProject)

            val locGym = LocationModel(id = 8, name = "FITNESS HUB", address = "Industrial Estate, Sector 4", lat = 53.3498, lng = -6.2603, image = imgVoltCover)
            val castAthlete = CastModel(id = 6, scriptName = "RUNNER", realName = "Alex Rivera", age = 24, gender = "Male", heightCm = 178, phone = "0831112222", email = "alex@volt.com", image = imgAthlete)

            val commercialProject = ProjectModel(
                id = 2,
                title = "Volt Energy Drink",
                description = "A 30-second high-energy commercial featuring our new sugar-free range. Fast cuts, heavy bass, and vibrant colors.",
                image = imgVoltCover,
                scenes = mutableListOf(
                    SceneModel(
                        id = 8,
                        number = 1,
                        description = "Gym workout sequence. Sweaty, intense, focused.",
                        environment = "INT",
                        location = locGym,
                        timeOfDay = "DAY",
                        image = imgVoltCover,
                        shots = mutableListOf(
                            ShotModel(id = 801, name = "", description = "Close up on the runner's eyes.", size = "ECU", movement = "STATIC", image = imgAthlete),
                            ShotModel(id = 802, name = "A", description = "Slow motion: Opening the Volt can. Condensation flies.", size = "CU", movement = "STATIC", image = imgVoltCover),
                            ShotModel(id = 803, name = "B", description = "Mid shot: Alex takes a long drink and looks at camera.", size = "MS", movement = "ZOOM", cast = mutableListOf(castAthlete), image = imgAthlete)
                        )
                    )
                ),
                locations = mutableListOf(locGym),
                cast = mutableListOf(castAthlete),
                crew = mutableListOf(crewMembers[0], crewMembers[1], crewMembers[11]),
                schedule = mutableListOf(
                    ShootDayModel(id = 3, date = getNextDate(0), callTime = "06:00"),
                    ShootDayModel(id = 6, date = getNextDate(1), callTime = "09:00"),
                    ShootDayModel(id = 7, date = getNextDate(2), callTime = "14:00")
                ),
                scheduledItems = mutableListOf(
                    ScheduleItemModel(id = 20, shootDayId = 3, type = ScheduleItemType.NOTE, title = "Ensure gym is pre-cooled to 16 degrees."),
                    ScheduleItemModel(id = 21, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 8, shotId = 801, durationMinutes = 60),
                    ScheduleItemModel(id = 22, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 8, shotId = 802, durationMinutes = 90, notes = "Need 50 cans on standby for 'the spray'."),
                    ScheduleItemModel(id = 23, shootDayId = 3, type = ScheduleItemType.BREAK, title = "LUNCH", durationMinutes = 60),
                    ScheduleItemModel(id = 24, shootDayId = 3, type = ScheduleItemType.SCENE, sceneId = 8, shotId = 803, durationMinutes = 45),
                    
                    ScheduleItemModel(id = 48, shootDayId = 6, type = ScheduleItemType.NOTE, title = "Pickup shots for product labels."),
                    ScheduleItemModel(id = 49, shootDayId = 7, type = ScheduleItemType.NOTE, title = "Color grading session prep.")
                )
            )
            projects.create(commercialProject)
        }
    }
}
