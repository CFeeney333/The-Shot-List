# The Shot List
App for directors to track scenes and shots before, during, and after the filming process
[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/N7kevuHr)

## Overview

**The Shot List** is an Android application designed for filmmakers, cinematographers, and production assistants to plan, document, and manage individual shots for a film or video production. Users can record the key details of each shot — name, description, camera size, and camera movement — and edit them at any time.

---

## Features & Usage Options

### 1. View All Shots
On launch, the app opens the **Shot List** screen, which displays all shots in a scrollable, card-based list. Each card shows:
- **Shot Name** — short identifier (e.g., `1A`, `2B`)
- **Shot Description** — a brief note about the shot content
- **Shot Size** — the camera framing (e.g., `Wide`, `Close-up`)
- **Shot Movement** — the camera technique (e.g., `Pan`, `Dolly`)

Two sample shots are loaded automatically when the app is first run.

---

### 2. Add a New Shot
Tap the **"+"** button in the toolbar on the Shot List screen to open the **Add Shot** screen.

Fill in the following fields and tap **Create Shot** to save:

| Field | Description | Max Length |
|-------|-------------|------------|
| Shot Name | Short identifier for the shot (e.g., `1A`) | 25 characters |
| Shot Description | Brief description of what happens in the shot | 100 characters |
| Shot Size | Camera framing type (e.g., `Extreme Wide`, `Medium`, `Close-up`) | — |
| Shot Movement | Camera motion technique (e.g., `Drone`, `Pan`, `Tilt`, `Dolly`) | — |

> **Note:** Shot Name is required. If left blank, a validation message — *"Please Enter a Shot Name"* — will appear.

---

### 3. Edit an Existing Shot
Tap any shot card in the Shot List to open it in the **Edit Shot** screen. All four fields are pre-filled with the existing data. Make any changes and tap **Update Shot** to save them back to the list.

---

### 4. Cancel Without Saving
On the Add or Edit Shot screen, use the **Cancel** option in the top menu to discard any changes and return to the Shot List without modifying data.

---

## Navigation Flow

```
App Launch
    └─→ Shot List Screen
            ├─→ [Tap "+"] → Add Shot Screen
            │       ├─→ [Fill in fields] → [Tap "Create Shot"] → Shot List (updated)
            │       └─→ [Tap "Cancel"]                        → Shot List (unchanged)
            │
            └─→ [Tap a Shot Card] → Edit Shot Screen
                    ├─→ [Edit fields] → [Tap "Update Shot"] → Shot List (updated)
                    └─→ [Tap "Cancel"]                      → Shot List (unchanged)
```

---

## Data Model

Each shot is stored with the following attributes:

| Attribute | Type | Description |
|-----------|------|-------------|
| `id` | Long | Auto-generated unique identifier |
| `name` | String | Short shot identifier (e.g., `1A`) |
| `description` | String | Description of the shot content |
| `size` | String | Camera framing (e.g., `Wide`, `Close-up`) |
| `movement` | String | Camera motion technique (e.g., `Pan`, `Dolly`) |

> **Note:** Data is stored in memory only. All shots are lost when the app is closed.

---

## Tech Stack

- **Language:** Kotlin
- **UI:** AndroidX Views with ViewBinding, RecyclerView, CardView, Material Design
- **Architecture:** Activity-based with an in-memory data store
- **Min SDK:** 30 (Android 11)
