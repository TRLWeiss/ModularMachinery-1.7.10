# Modular Machinery - Community Edition (1.7.10)

A Minecraft 1.7.10 Forge mod that replicates core features of Modular Machinery Community Edition (MMCE), originally for 1.12.2.

## Features

- **JSON-defined multiblock structures** - Define custom machines via JSON config files
- **Recipe system** - Item/fluid inputs and outputs with configurable processing time
- **Multiblock formation** - Right-click controller to detect and form structures
- **Bus system** - Item input/output buses with independent inventories
- **MineTweaker3 integration** - Add/remove recipes via MineTweaker scripts
- **Configurable variables** - Reusable block groups in machine definitions

## Installation

1. Install Minecraft Forge 1.7.10 (10.13.4.1614)
2. Place the mod `.jar` file in your `mods/` folder
3. Start the game - default machines and recipes are loaded automatically

## Configuration

Config files are generated in `config/modularmachinery/`:

### Machines (`config/modularmachinery/machines/`)

Define custom multiblock structures:

```json
{
  "registryname": "my_machine",
  "localizedname": "My Machine",
  "parts": [
    { "x": 0, "y": -1, "z": 0, "elements": "modularmachinery:casing@0" },
    { "x": 1, "y": -1, "z": 0, "elements": "modularmachinery:itembus@0" },
    { "x": -1, "y": -1, "z": 0, "elements": "modularmachinery:itembus@1" }
  ]
}
```

### Variables (`config/modularmachinery/variables/`)

Define reusable block groups:

```json
{
  "casings_all": [
    "modularmachinery:casing@0",
    "modularmachinery:casing@1",
    "modularmachinery:itembus@0",
    "modularmachinery:itembus@1"
  ]
}
```

### Recipes (`config/modularmachinery/recipes/`)

Define machine recipes:

```json
{
  "machine": "my_machine",
  "registryName": "my_recipe",
  "recipeTime": 100,
  "requirements": [
    { "type": "modularmachinery:item", "io-type": "input", "item": "minecraft:cobblestone", "amount": 1 },
    { "type": "modularmachinery:item", "io-type": "output", "item": "minecraft:stone", "amount": 1 }
  ]
}
```

## Blocks

| Block | Description |
|-------|-------------|
| Controller | Right-click to form multiblock, shows GUI when formed |
| Casing | Decorative structural blocks (2 variants) |
| Item Input Bus | Accepts items from hoppers/pipes, provides inputs for recipes |
| Item Output Bus | Stores recipe outputs, allows extraction by hoppers/pipes |
| Fluid Input Bus | Accepts fluids from pipes |
| Fluid Output Bus | Stores output fluids |
| Energy Input Bus | Receives RF energy |

## Building

```bash
# Requires JDK 8
export JAVA7_HOME=/path/to/jdk8
./gradlew build
```

Output: `build/libs/ModularMachinery-X.X.X.jar`

## MineTweaker3 Integration

```zs
// Add a recipe
mods.modularmachinery.RecipeBuilder.newRecipe("my_recipe", "my_machine", 100)
    .addItemInput(<minecraft:cobblestone>)
    .addItemOutput(<minecraft:stone>)
    .build();
```

## License

MIT License

## Credits

- Original Modular Machinery by [HellFirePvP](https://github.com/HellFirePvP)
- Community Edition port for 1.7.10
