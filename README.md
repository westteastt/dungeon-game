# Dungeon Game

A turn-based dungeon crawler written in Java 21. The player moves around a grid-based
dungeon, collects items, crafts equipment, fights enemies and works towards a goal
such as reaching the exit or collecting all the treasure.

The game runs as a local web server (Spark) with a browser front end.

## Features

- **Entities:** walls, boulders, switches, doors and keys, portals, exits, and bombs
- **Enemies:** spiders, zombie toasts (and their spawners), mercenaries and assassins,
  each with their own movement strategy (random, hostile, flee, allied)
- **Items:** swords, arrows, wood, treasure, and a range of potions
- **Crafting:** build bows and shields from collected materials
- **Combat:** round-based battles with attack, defence and health modifiers
- **Goals:** exit, boulders-on-switches and treasure goals, combined with AND/OR logic
- **Configurable:** game rules (health, attack, durations, radii and so on) are set
  through JSON config files, and dungeon layouts through JSON dungeon files

## Requirements

- JDK 21 (Gradle can download a matching toolchain automatically)
- Node.js 20 and npm, only if you want to modify the front end in `client/`

## Running the game

```bash
./gradlew run
```

On Windows PowerShell use `.\gradlew.bat run`. This starts the server and opens the
game in your browser at `http://localhost:<port>/app/`.

## Development

```bash
./gradlew test       # run the unit tests
./gradlew lint       # run Checkstyle on main and test code
./gradlew coverage   # generate a coverage report and enforce the branch coverage threshold
```

## Project structure

```
app/src/main/java/dungeonmania/
  battles/     combat rounds and statistics
  entities/    all game entities
    buildables/    craftable items and recipes
    collectables/  items the player can pick up, including potions
    enemies/       enemy types and their movement strategies
    inventory/     player inventory
    powerups/      temporary player effects
  goals/       win conditions, composed with the Composite pattern
  map/         the game grid and tiles
  response/    data returned to the front end
app/src/main/resources/
  dungeons/    dungeon layouts (JSON)
  configs/     game rule configurations (JSON)
client/        TypeScript front end source (the built version is bundled in resources)
config/        Checkstyle rules
```

## Credits

The game engine skeleton, web server integration and front end were provided as
starter code. The game logic was implemented and refactored on top of that.
