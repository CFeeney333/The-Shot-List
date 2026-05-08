# The Shot List
[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/N7kevuHr)
App for directors to track scenes and shots before, during, and after the filming process

## Overview

**The Shot List** is an Android application designed for filmmakers, cinematographers, and production assistants to plan, document, and manage film productions from pre-production through to the shoot. Productions are organised as **Projects**, each containing **Scenes**, **Shots**, **Cast**, **Crew**, **Locations**, and a **Schedule**. All data is saved to the device and persists between app sessions.

Two sample projects — **"The Midnight Heist"** (a 7-scene heist thriller with a fully populated cast, crew, locations, and 5-day shoot schedule) and **"Volt Energy Drink"** (a 3-scene commercial) — are created automatically the first time the app is run on a new device, so you can explore all features straight away.

---

## Features & Usage Options

### 1. Projects

On launch, the app opens the **Project List** screen. Each project card shows the title, description, scene count, and cover image. Projects are sorted by most recently opened.

- Tap the **"+"** FAB to create a new project (title required; description and cover image optional)
- Tap a project card to open its **Project Dashboard**
- Long-press a card to enter **multi-select mode** — select multiple projects and delete them in bulk
- Tap the 🔍 icon to search projects by name
- Each project can be assigned one of 12 accent colours (see **Theme & Design**)

---

### 2. Project Dashboard

The dashboard is the hub for a single project. It shows summary counts for Scenes, Locations, Cast, Crew, and Schedule days, plus the next upcoming shoot day. Tap any card to enter that module:

| Card | Module |
|------|--------|
| Scenes | Scene list for this project |
| Locations | Scouted locations list |
| Cast | Cast members list |
| Crew | Crew members list |
| Schedule | Shoot days and daily call sheets |

Tap **Edit Project** to update the title, description, cover image, or accent colour.

---

### 3. Scenes

The **Scene List** displays all scenes for a project in a scrollable list or card grid (toggle with the view icon in the toolbar). Each card shows the scene number, location, environment, time of day, shot count, and cover image.

**Adding a scene** — tap the **"+"** FAB and fill in:

| Field | Input Type | Description |
|-------|------------|-------------|
| Scene Number | Number field | Suggested automatically (next available); editable — must be a unique positive integer |
| Description | Text field | Brief description of the scene (optional) |
| Location | Dropdown | Select from the project's scouted locations |
| Environment | Dropdown | `INT`, `EXT`, or `INT/EXT` |
| Time of Day | Dropdown | e.g. `DAY`, `NIGHT`, `MAGIC HOUR`, `DUSK` (19 options) |
| Cover Image | Image picker | Optional scene image |

> **Note:** Location, Environment, and Time of Day are required. Scene Number must be a unique positive integer.

Tap a scene card to open its **Shot List**. Long-press to enter multi-select mode for bulk deletion. Tap the 🔍 icon to search scenes by description or location.

---

### 4. Shots

The **Shot List** displays all shots for a scene. Each card shows the slate-style shot ID (e.g. `1A`, `1B`, `1i`), description, camera size, movement, and assigned cast. Toggle between list and card views using the toolbar icon.

**Adding a shot** — tap the **"+"** FAB and fill in:

| Field | Input Type | Description |
|-------|------------|-------------|
| Shot Name | Autocomplete dropdown | Slate suffix (e.g. `Master`, `A`, `B`); auto-suggested based on existing shots |
| Shot Description | Text field | Brief description of the shot content |
| Shot Size | Dropdown | Camera framing (see full list below) |
| Shot Movement | Dropdown | Camera technique (see full list below) |
| Cast | Multi-select dialog | Assign cast members from the project's cast list |
| Shot Image | Image picker | Optional reference image |

> **Note:** Shot Name is required.

Tap a shot card to open the **Shot Detail** screen, which shows all fields including assigned cast chips and the reference image. Tap the ✏️ FAB on the detail screen to edit. Long-press a card in the list to enter multi-select mode for bulk deletion. The shot list also supports search and size/movement filters.

**Available Shot Sizes:**
`-`, Extreme Wide Shot, Wide Shot, Full Shot, Medium Wide Shot, Cowboy Shot, Medium Shot, Medium Close Up, Close Up, Extreme Close Up, Long Shot, Low Angle, High Angle, Over the Shoulder, Point of View

**Available Shot Movements:**
`-`, Static, Pan, Tilt, Dolly, Truck, Pedestal, Crane, Handheld, Steadicam, Gimbal, Zoom, Dolly Zoom, Tracking, Whip Pan, Aerial

---

### 5. Cast

The **Cast List** shows all cast members for a project. Each card shows the character name (script name), real name, and profile image.

**Adding a cast member** — tap the **"+"** FAB and fill in:

| Field | Description |
|-------|-------------|
| Script Name | Character name as it appears in the script |
| Real Name | Actor's real name |
| Age | Actor's age |
| Gender | Male / Female |
| Height | Height in centimetres |
| Phone | Contact phone number |
| Email | Contact email address |
| Profile Image | Optional photo |

Tap a cast card to view full details. Long-press for multi-select bulk deletion. Cast members can be assigned to individual shots via the Shot edit screen.

---

### 6. Crew

The **Crew List** shows all crew members for a project. Each entry shows the crew member's name and role.

**Adding a crew member** — tap the **"+"** FAB and fill in: Name, Role, Phone, and Email.

Tap a crew card to view full details. Long-press for multi-select bulk deletion.

---

### 7. Locations

The **Location List** shows all scouted locations for a project. Each card displays the location name and address.

**Adding a location** — tap the **"+"** FAB and fill in:

| Field | Description |
|-------|-------------|
| Location Name | Short name for the location (e.g. `DIAMOND DISTRICT`) |
| Address / GPS | Street address — automatically geocoded to set a map pin |
| Map | Interactive Google Map; tap to set/adjust coordinates manually |
| Location Image | Optional photo of the location |

> **Note:** Location Name is required. GPS coordinates are stored alongside the address.

Locations added to the project appear as options in the Scene's location dropdown. Tap a location card to view full details including the map. Long-press for multi-select bulk deletion.

---

### 8. Schedule

The **Schedule** screen shows all shoot days for a project, each displayed as an expandable strip showing the date, call time, and number of scenes scheduled. A **Backlog** panel at the bottom shows all shots not yet assigned to any shoot day.

**Adding a shoot day** — tap the **"+"** FAB to open Shoot Day Settings and set the date and call time.

Tap a shoot day strip to open the **Daily Call Sheet** for that day.

#### Daily Call Sheet

Each day's call sheet lists schedule items in order. Items can be dragged to reorder. The toolbar shows the total estimated duration and wrap time. Tap the **"+"** FAB to add an item:

| Item Type | Description |
|-----------|-------------|
| Scenes/Shots | Opens a scene picker — select a scene to add all its shots, or expand to pick individual shots |
| Break | Add a titled break (e.g. `LUNCH`) with a duration in minutes |
| Note | Add a free-text production note |

Tap any item to view or edit its production notes and estimated duration. Tap the ⋮ menu to move an item to a different shoot day.

---

### 9. Search and Filtering

Every list screen (Projects, Scenes, Shots, Cast, Crew, Locations, Schedule) includes a 🔍 search bar in the toolbar. The shot list additionally supports filtering by **Shot Size** and **Shot Movement** via the overflow menu's **Toggle Filters** option. Filters and search can be combined.

---

### 10. Cancel Without Saving

On any Add or Edit screen, use the back arrow or the **Cancel** option in the top menu to discard changes and return to the previous screen without modifying data.

---

## Navigation Flow

```
App Launch
    └─→ Project List
            ├─→ [Tap "+"]               → Add Project Screen
            │       └─→ [Save / Cancel]
            │
            ├─→ [Tap a Project Card]    → Project Dashboard
            │       ├─→ [Tap "Scenes"]          → Scene List
            │       │       ├─→ [Tap "+"]            → Add Scene Screen
            │       │       └─→ [Tap Scene Card]      → Shot List
            │       │               ├─→ [Tap "+"]         → Add Shot Screen
            │       │               └─→ [Tap Shot Card]   → Shot Detail Screen
            │       │                       └─→ [Tap ✏️]  → Edit Shot Screen
            │       │
            │       ├─→ [Tap "Locations"]       → Location List
            │       │       └─→ [Tap "+"]            → Add Location Screen (with map)
            │       │
            │       ├─→ [Tap "Cast"]             → Cast List
            │       │       └─→ [Tap "+"]            → Add Cast Screen
            │       │
            │       ├─→ [Tap "Crew"]             → Crew List
            │       │       └─→ [Tap "+"]            → Add Crew Screen
            │       │
            │       └─→ [Tap "Schedule"]         → Schedule List
            │               ├─→ [Tap "+"]            → Add Shoot Day Screen
            │               └─→ [Tap Day Strip]      → Daily Call Sheet
            │                       └─→ [Tap "+"]    → Add Scene / Break / Note
            │
            └─→ [Long-press Project Card] → Multi-select mode → Bulk Delete
```

---

## Data Models

### Project
| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `title` | String | Project title |
| `description` | String | Brief project description |
| `scenes` | List\<SceneModel\> | Scenes belonging to this project |
| `locations` | List\<LocationModel\> | Scouted locations |
| `cast` | List\<CastModel\> | Cast members |
| `crew` | List\<CrewModel\> | Crew members |
| `schedule` | List\<ShootDayModel\> | Shoot days |
| `scheduledItems` | List\<ScheduleItemModel\> | All schedule items across shoot days |
| `image` | Uri | Cover image |
| `lastOpened` | Long | Timestamp used to sort projects by recency |
| `accentColor` | String | Project theme colour (one of 12 options) |

### Scene
| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `number` | Int | Scene number |
| `description` | String | Scene description |
| `location` | LocationModel | Selected from the project's location list |
| `environment` | String | `INT`, `EXT`, or `INT/EXT` |
| `timeOfDay` | String | e.g. `DAY`, `NIGHT`, `MAGIC HOUR` |
| `cast` | List\<String\> | Cast names present in this scene |
| `shots` | List\<ShotModel\> | Shots within this scene |
| `image` | Uri | Optional cover image |

### Shot
| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `name` | String | Slate suffix (e.g. `A`, `B`, `Master`) — combined with scene number for display |
| `description` | String | Description of the shot content |
| `size` | String | Camera framing (selected from predefined list) |
| `movement` | String | Camera motion technique (selected from predefined list) |
| `cast` | List\<CastModel\> | Cast members assigned to this shot |
| `image` | Uri | Optional reference image |

### Cast
| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `scriptName` | String | Character name as it appears in the script |
| `realName` | String | Actor's real name |
| `age` | Int | Actor's age |
| `gender` | String | Gender |
| `heightCm` | Int | Height in centimetres |
| `phone` | String | Contact phone |
| `email` | String | Contact email |
| `image` | Uri | Profile photo |

### Crew
| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `name` | String | Crew member's name |
| `role` | String | Job title / role |
| `phone` | String | Contact phone |
| `email` | String | Contact email |

### Location
| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `name` | String | Short location name |
| `address` | String | Street address |
| `lat` | Double | GPS latitude |
| `lng` | Double | GPS longitude |
| `image` | Uri | Location photo |

### Shoot Day / Schedule Item
| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `date` | Date | Shoot date |
| `callTime` | String | Call time (e.g. `08:00`) |
| `type` | ScheduleItemType | `SCENE`, `BREAK`, or `NOTE` |
| `sceneId` / `shotId` | Long? | References the scheduled scene or shot |
| `title` | String | Title for breaks and notes |
| `durationMinutes` | Int | Estimated duration |
| `notes` | String | Production notes |

> **Note:** All project data is persisted to a JSON file on the device (`projects.json`) and survives app restarts.

---

## Theme & Design

The app uses a **Studio Slate** base palette — a technical, storyboard-inspired aesthetic layered on top of **Material Design 3**. Every project can also be assigned its own **accent colour**, which is applied throughout all screens for that project.

### Base Palette (Light Mode)
| Role | Colour | Hex |
|------|--------|-----|
| Background | Light Slate | `#F5F5F5` |
| Surface (cards) | White | `#FFFFFF` |
| Primary Text | Near Black | `#1A1A1A` |
| Secondary Text | Medium Grey | `#666666` |
| Default Accent | Studio Grey | `#707070` |
| Border | Light Grey | `#D1D1D1` |

### Project Accent Colours (12 options)
| Name | Hex |
|------|-----|
| Grey (default) | `#707070` |
| Yellow | `#CC8400` |
| Blue | `#4FC3F7` |
| Mint | `#81C784` |
| Purple | `#BA68C8` |
| Peach | `#FFB74D` |
| Teal | `#4DB6AC` |
| Rose | `#F06292` |
| Periwinkle | `#7986CB` |
| Sage | `#AED581` |
| Coral | `#FF8A65` |
| Cyan | `#4DD0E1` |

Each project's chosen accent colour is applied to toolbars, FABs, chips, and interactive elements throughout that project's screens, giving each production a distinct visual identity.

**Typography:** All text uses a **monospace font**, reinforcing the technical/production-document aesthetic.

**Cards:** Cards use a sharp 2 dp corner radius and 0 dp elevation (flat, border-only style) with a 1 dp outline — clean and clipboard-like on set.

---

## Tech Stack

| Component | Details |
|-----------|---------|
| **Language** | Kotlin |
| **UI** | AndroidX Views with ViewBinding, RecyclerView, CardView, Material Design 3 |
| **Architecture** | Activity-based with a JSON file-backed data store (Gson) |
| **Persistence** | Gson — all project data serialised to `projects.json` on internal storage |
| **Serialisation** | Kotlin `@Parcelize` (kotlin-parcelize plugin) |
| **Images** | Picasso — loads and caches images for projects, scenes, shots, cast, and locations |
| **Maps** | Google Maps SDK + Fused Location Provider — used in the Location screen |
| **Logging** | Timber |
| **Min SDK** | 30 (Android 11) |
| **Target SDK** | 36 (Android 15) |
