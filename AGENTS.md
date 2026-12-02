# Repository Guidelines

## Overview

Chest Cavity EMI is a client-side Forge 1.20.1 mod that exposes Chest Cavity chest types and entity assignments in EMI and JEI. All rendering and data discovery happen on the client.

## Layout

| Path | Contents |
| --- | --- |
| `src/main/java/ayac/chestcavityemi/` | Mod entry point and shared client code |
| `src/main/java/ayac/chestcavityemi/client/` | EMI category, recipes, data snapshots, rendering |
| `src/main/java/ayac/chestcavityemi/client/jei/` | JEI plugin, category, ingredients, rendering |
| `src/main/resources/` | `mods.toml`, translations, GUI textures |

## Toolchain

- Java 17, Gradle 8.8, Forge 47.4.22, Minecraft 1.20.1.
- Build: `gradlew.bat build --no-daemon` on Windows, `./gradlew build --no-daemon` elsewhere.
- Third-party mod jars are not committed. Put them in `libs/`, or set `modsDir` in `local.properties` or with `-PmodsDir=<path>`.
- Output: `build/libs/chestcavity_emi-forge-1.20.1-<version>.jar`.

## Runtime Targets

- EMI 1.1.24 or newer and JEI 15.49 or newer; both are optional.
- Chest Cavity 2.17.1 or newer and BooneForgeAPI 1.2 are required.
- At least one recipe viewer must be installed to browse the categories.

## Code Style

- Four-space indentation, UTF-8, LF line endings.
- English Java identifiers; comments should explain behavior and constraints.
- Keep client-only rendering and integration code under `client`.
- Preserve dynamic discovery of Chest Cavity types and entity assignments. Do not hard-code organ ids, entity ids, or Chest Cavity type names.
- Prefer the existing data snapshots and rendering helpers over ad-hoc resource parsing.

## Verification

- `build` must pass before a change is considered complete.
- Inspect the jar with `jar tf` before publishing.
- Client rendering changes require in-game verification with the target EMI and JEI versions, covering the chest type page, entity pagination, search portraits, and cursor tracking.

## Versioning

Follow Semantic Versioning 2.0.0.

- PATCH: backward-compatible fixes, visual corrections, translations, performance, compatibility guards.
- MINOR: backward-compatible user-visible features, searches, integrations, or workflows.
- MAJOR: incompatible changes, removed behavior, required migration, Minecraft/Forge transitions.
- Prereleases: `1.1.0-alpha.1`, `1.1.0-beta.1`, `1.1.0-rc.1`. Do not use `-fix`, `-hotfix`, or four-part versions.
- Do not bump for comments, formatting, identical rebuilds, or behavior-preserving refactors.
- Never publish different code under an existing version.

## Release Checklist

1. Update `gradle.properties` and `CHANGELOG.md`.
2. Build and inspect the jar.
3. Confirm `META-INF/MANIFEST.MF` contains no build timestamp.
4. Commit the version bump as its own commit.
5. Tag `v<version>` and publish the jar.

## Commits

Use Conventional Commits with an English subject: `type(scope): description`.

- Types: `feat`, `fix`, `docs`, `chore`, `build`, `refactor`, `perf`, `test`, `ci`.
- Breaking changes: `!` before the colon or a `BREAKING CHANGE:` footer.
- Keep the subject under 72 characters; explain the why in the body.

## AI Assistance

Code and documentation are developed with assistance from `gpt-5.6-sol`. Attribution is recorded in `gradle.properties` and the README. Do not add AI co-author trailers to commits.

## License

MIT. See `LICENSE`.
