# Numenology

**Language:** English · [Русский](README.ru.md)

A Fabric mod for **Minecraft 1.20.1** about a world that runs on **Numen** — an invisible field of energy that flows through chunks, feeds strange trees, and reacts badly when it is over-harvested or polluted.

Numenology treats magic as a resource with consequences. Drawing energy is easy; keeping the land around you stable is the real work.

## Features

### The Numen field

Every chunk is a vessel with three values: **energy**, **miasma**, and **stability**. Energy can be spent and replenished, miasma slowly poisons the field, and stability is its direct mirror — the more miasma, the less stable the chunk becomes.

- Numen trees raise a chunk's energy cap; lumen trees feed it on their own.
- Numen and lumen nodes restore energy and stability, while infungum nodes spread miasma.
- **Numenometer** and **Monocular** show the state of the chunk you are standing in.
- Polluted chunks become visible from afar: green-teal spores rise from the ground once miasma crosses 70%.

### Numen Codex and research

Progression runs through the **Numen Codex**, an in-game knowledge book split into research circles: **0 — Natural Science**, **I — Fundamentals**, **II — Alchemy**, and **III — Metallurgy** (declared, not yet populated).

- Knowledge is discovered through play, not handed out at once: a trigger raises a *suspicion*, which is carried to the Research Table or written into a **research note**.
- Notes can be traded between players, copied at the table, and found in fortress, ancient city, pyramid, and dungeon loot.
- Studied research can be expanded with extra pages, each unlocked by a new in-game discovery.

### Alchemy and processing

A complete production chain, from raw resin to finished elixirs:

- **Mechanical Press** — a multiblock of a drive and a platform, pressing juice and stamping blanks.
- **Fermentation Barrel** and **Drying Table** — slow processing of juices and raw materials.
- **Distillation Station** — a modular set of heating station, still, cooling coil, pipe, and drain tap that splits wort into fractions.
- **Magnetic Mixer** — contactless mixing of distillates with reagents.
- **Numen Crucible** — resin solutions, water boiling, and item transmutation.
- **Numen Smeltery** — alloys and materials that ordinary furnaces cannot produce.
- **Artificer's Workbench** — instant 3×3 crafting that consumes resin solutions and Plero, drawing on a **Numen Accumulator** when chunk energy is low.

### Anomalies

Two ways for a chunk to go wrong — and both are visible, audible, and dangerous:

- **Magnetic anomaly** — caused by low stability. Grass and stone turn into magnetite, and metal-clad players are dragged toward it with three escalating tiers of slowdown and pull.
- **Graviton** — caused by drained energy. Stone and soil collapse into gravitin, and a radius-18 antigravity field slows falling, boosts jumps, and, at its core, periodically throws the player upward. When the anomaly retreats, it leaves compressed rock behind.

The two never occupy the same chunk at once.

### Trees and resins

Three trees grow in the world — **Numen**, **Umbra**, and **Lumen** — each with a full wood set and its own resin. Resin is obtained by stripping a resinous log, by smelting, or by felling a living tree, and it feeds the whole crafting chain.

### Equipment and instruments

- **Numen steel** tools, weapons, and armor, plus a **lamellar** armor set.
- **Ice axe** for climbing walls, breaking ice, and faster stone mining.
- **Trinkets**: radiator backpack (heat and fire protection) and iron lining.
- **Weapon poison**: coat any melee weapon with poison charges, or throw a poison bottle that leaves a lingering cloud.
- Boats made from all three modded woods.

## Requirements

- Minecraft **1.20.1**
- Fabric Loader **>= 0.14.21**
- Fabric API
- Trinkets
- GeckoLib
- Java **17+** at runtime

Optional integrations: **ModMenu** (config entry) and **EMI** (recipe viewer). Terraform API is bundled inside the mod jar.

## Building

Building requires a **Java 21 JDK** (Loom 1.15 needs it), even though the mod itself targets Java 17.

```sh
./gradlew build
```

The jar lands in `build/libs/numenology-<version>.jar`. On Windows use `gradlew.bat build` instead.

## Development

```sh
./gradlew runClient    # launch Minecraft with the mod in a dev client
./gradlew runServer    # launch a dev server
./gradlew runDatagen   # regenerate data and assets into src/main/generated
```

Generated resources are committed to the repository, so run datagen after changing any provider.

## Status

**Alpha 0.3.2** — the core systems are in place: energy, research, alchemy, anomalies, equipment. Some stations and items are still being finished and balanced.

## License

[Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](LICENSE)

You are free to share and adapt this work, provided you give credit, do not use it commercially, and distribute your derivative work under the same license.
