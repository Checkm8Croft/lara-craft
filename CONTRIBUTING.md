# Contributing to Lara Craft

Thanks for your interest in Lara Craft! This is an unofficial fan tribute to
classic Tomb Raider gameplay, built as a Fabric mod for Minecraft 1.21.1 in
Kotlin. By participating you agree to follow our
[Code of Conduct](CODE_OF_CONDUCT.md).

## Ways to contribute

- **Report a bug**: use the *Bug report* issue form.
- **Suggest a feature**: use the *Feature request* issue form.
- **Send a pull request**: code, assets, documentation or CI improvements.

Search the [existing issues](https://github.com/Checkm8Croft/lara-craft/issues)
first. For anything bigger than a small fix (a new system, a new mechanic),
please open a feature request before writing code, so the approach can be
discussed up front.

## Development setup

Requirements:

- JDK 21 or newer (the project targets Java 21; CI builds with JDK 25)
- Git

You do not need to install Gradle, use the wrapper (`gradlew.bat` on Windows):

```bash
git clone --recurse-submodules https://github.com/Checkm8Croft/lara-craft.git
cd lara-craft
# if you cloned without --recurse-submodules: git submodule update --init
./gradlew runClient    # launch a development client
./gradlew runServer    # launch a development dedicated server
./gradlew build        # compile and package into build/libs/
```

## Project layout

| Path | Contents |
|---|---|
| `src/main/kotlin` | Common code (runs on client and server): items, blocks, block entities, game logic |
| `src/client/kotlin` | Client-only code: rendering, model loading, client mixins |
| `src/main/resources` | `fabric.mod.json`, mixin configs, `assets/lara-craft/` (models, textures, sounds, lang) |
| `tools` | Git submodule ([Lara Craft Tools](https://github.com/Checkm8Croft/Lara-Craft-Tools)): scripts such as the OBJ importer |

The mod id is `lara-craft`. The project uses **Yarn** mappings: use Yarn names,
not Mojang names, in code and in mixins.

## Code guidelines

- Kotlin, following the [official style](https://kotlinlang.org/docs/coding-conventions.html).
  Match the surrounding code, and write comments in English.
- Game logic is server-authoritative: check `world.isClient` and keep it out of
  client code. Client-only classes must stay in `src/client` and never be
  referenced from `src/main`.
- Do not keep global mutable state shared by every player. Key it by player
  UUID, world or block entity, and clean it up on disconnect or unload.
- Register content with `LaraCraft.id("name")` through `ModBlocks`,
  `ModBlockEntities`, `ModComponents` and `ModItems`. Registration order is
  defined in `LaraCraft.onInitialize`.

### Adding an item or a block

- [ ] Registry entry (and creative tab entry in `ModItems`)
- [ ] Language keys in `en_us.json` (`item.lara-craft.<name>` / `block.lara-craft.<name>`)
- [ ] Model, texture and blockstate JSON under `assets/lara-craft/`
- [ ] Mention in the README if it is user-facing

## Assets and licensing

- The project is released under [CC0 1.0](LICENSE). By submitting a
  contribution you agree to release it under the same license.
- Only submit code, models, textures and sounds that you created or that you have
  the right to contribute. State the source of every new asset in your pull request.
- Tomb Raider and related names belong to their respective owners. This project
  is not affiliated with or endorsed by them.

## Commits and pull requests

1. Fork the repository and create a branch from `master`, named
   `feature/<short-name>` or `fix/<short-name>`.
2. Keep commits focused, with a short descriptive subject line in the
   imperative mood (e.g. `Add magnum ammo item`).
3. Run `./gradlew build` and test your change in game with `runClient`. For
   server-side logic, test with `runServer` too.
4. Open a pull request against `master` and fill in the template. The `build`
   workflow must pass.
5. Keep one concern per pull request. Maintainers may ask for changes before merging.

Thank you for helping out!
