# The Shot List
[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/N7kevuHr)
App for directors to track scenes and shots before, during, and after the filming process

## Overview

**The Shot List** is an Android application designed for filmmakers, cinematographers, and production assistants to plan, document, and manage individual shots for a film or video production. Users can record the key details of each shot — name, description, camera size, and camera movement — and edit or delete them at any time. Shot data is saved to the device and persists between app sessions.

---

## Features & Usage Options

### 1. View All Shots
On launch, the app opens the **Shot List** screen, which displays all shots in a scrollable, card-based list. Each card shows:
- **Shot Name** — short identifier (e.g., `1A`, `2B`)
- **Shot Description** — a brief note about the shot content
- **Shot Size** — the camera framing (e.g., `Wide Shot (WS)`, `Close Up (CU)`)
- **Shot Movement** — the camera technique (e.g., `Pan (Horizontal)`, `Dolly (Forward/Backward)`)

Three sample shots are created automatically the first time the app is run on a new device.

---

### 2. Add a New Shot
Tap the **"+"** button in the toolbar on the Shot List screen to open the **Add Shot** screen.

Fill in the following fields and tap **Create Shot** to save:

| Field | Input Type | Description | Max Length |
|-------|------------|-------------|------------|
| Shot Name | Text field | Short identifier for the shot (e.g., `1A`) | 25 characters |
| Shot Description | Text field | Brief description of what happens in the shot | 100 characters |
| Shot Size | Dropdown | Select a camera framing type from a predefined list | — |
| Shot Movement | Dropdown | Select a camera motion technique from a predefined list | — |

> **Note:** Shot Name is required. If left blank, a validation message — *"Please Enter a Shot Name"* — will appear.

**Available Shot Sizes:**
Not Specified, Extreme Wide Shot (EWS), Wide Shot (WS), Full Shot (FS), Medium Wide Shot (MWS), Cowboy Shot (CS), Medium Shot (MS), Medium Close Up (MCU), Close Up (CU), Extreme Close Up (ECU)

**Available Shot Movements:**
Not Specified, Static / Fixed, Pan (Horizontal), Tilt (Vertical), Dolly (Forward/Backward), Truck (Left/Right), Pedestal (Up/Down), Crane / Jib, Handheld, Steadicam, Gimbal, Zoom (Lens only), Dolly Zoom (Vertigo Effect), Tracking Shot, Whip Pan

---

### 3. Edit an Existing Shot
Tap any shot card in the Shot List to open it in the **Edit Shot** screen. All four fields are pre-filled with the existing data (size and movement are pre-selected in the dropdowns). Make any changes and tap **Update Shot** to save them back to the list.

---

### 4. Delete a Shot
Tap the **Delete** button on any shot card to remove that shot from the list. The deletion is immediate and saved to storage.

---

### 5. Delete All Shots
Open the overflow menu (⋮) in the toolbar and tap **Delete All Shots**. A confirmation dialog appears — tap **Delete** to permanently remove all shots, or **Cancel** to abort.

---

### 6. Search Shots by Name
Tap the **Search** (🔍) icon in the toolbar to expand the search bar. Type any text to instantly filter the shot list to only show shots whose name contains the search text. Clearing the search box restores the full list.

---

### 7. Filter Shots by Size and/or Movement
Open the overflow menu (⋮) and tap **Toggle Filters** to reveal the filter panel below the toolbar. Two dropdown spinners appear:
- **Shot Size filter** — select a size to show only shots with that camera framing
- **Shot Movement filter** — select a movement to show only shots with that camera technique

Selecting **Not Specified** in either spinner disables that filter and shows shots of any value. Filters can be combined with each other and with the search bar. Tapping **Toggle Filters** again hides the panel and clears both filter selections.

---

### 8. Cancel Without Saving
On the Add or Edit Shot screen, use the **Cancel** option in the top menu to discard any changes and return to the Shot List without modifying data.

---

## Navigation Flow

```
App Launch
    └─→ Shot List Screen
            ├─→ [Tap "+"]               → Add Shot Screen
            │       ├─→ [Fill fields] → [Tap "Create Shot"] → Shot List (updated)
            │       └─→ [Tap "Cancel"]                      → Shot List (unchanged)
            │
            ├─→ [Tap a Shot Card]        → Edit Shot Screen
            │       ├─→ [Edit fields] → [Tap "Update Shot"] → Shot List (updated)
            │       └─→ [Tap "Cancel"]                      → Shot List (unchanged)
            │
            ├─→ [Tap Delete on a Card]  → Shot deleted immediately
            │
            ├─→ [Menu → Delete All]     → Confirmation dialog → All shots deleted
            │
            ├─→ [Tap 🔍 Search icon]   → Type to filter list by shot name in real time
            │
            └─→ [Menu → Toggle Filters] → Filter panel shown/hidden
                    ├─→ [Select Shot Size spinner]     → List filters by size
                    └─→ [Select Shot Movement spinner] → List filters by movement
```

---

## Data Model

Each shot is stored with the following attributes:

| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `name` | String | Short shot identifier (e.g., `1A`) |
| `description` | String | Description of the shot content |
| `size` | String | Camera framing (selected from predefined list) |
| `movement` | String | Camera motion technique (selected from predefined list) |

> **Note:** Shot data is persisted to a JSON file on the device (`shots.json`) and survives app restarts.

---

## Theme & Design

The app uses a **GitHub-inspired colour palette** layered on top of **Material Design 3 (Material You)**, with full support for both light and dark modes.

### Light Mode
| Role | Colour | Hex |
|------|--------|-----|
| Background | White | `#FFFFFF` |
| Primary Text | Dark Charcoal | `#1F2328` |
| Secondary Text | Medium Grey | `#656D76` |
| Accent / Links | GitHub Blue | `#0969DA` |
| Card Border | Light Grey | `#D0D7DE` |
| Success / Positive | GitHub Green | `#1F883D` |

### Dark Mode
| Role | Colour | Hex |
|------|--------|-----|
| Background | Almost Black | `#0D1117` |
| Primary Text | Off-White | `#E6EDF3` |
| Secondary Text | Mid Grey | `#848D97` |
| Accent / Links | Lighter Blue | `#2F81F7` |
| Card Border | Dark Grey | `#30363D` |

The theme extends `Theme.Material3.DayNight.NoActionBar`, meaning the app **automatically switches between light and dark palettes** based on the device's system setting. Shot cards use a subtle 6 dp corner radius and a 1 dp outline border, keeping the UI clean and readable on set.

---

## Tech Stack

| Component | Details |
|-----------|---------|
| **Language** | Kotlin |
| **UI** | AndroidX Views with ViewBinding, RecyclerView, CardView, Material Design 3 |
| **Architecture** | Activity-based with a JSON file-backed data store (Gson) |
| **Persistence** | Gson — shots serialised to `shots.json` on internal storage |
| **Serialisation** | Kotlin `@Parcelize` (kotlin-parcelize plugin) |
| **Dark Mode** | Full `DayNight` theme support — automatic light/dark switching |
| **Min SDK** | 30 (Android 11) |
| **Target SDK** | 36 (Android 15) |
