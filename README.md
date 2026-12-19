# Oritech ReFramed

Cover Oritech's framed item, fluid, energy, and superconductor pipes while keeping their connections visible. Right-click a framed pipe with a compatible block to apply it. Right-click again with the same block to cycle supported orientations.

- **Without Create**, Shift-right-click the pipe with an empty main hand to remove the facade.
- **With Create**, right-click the pipe with Create's Wrench to remove the facade.

In Survival, removal returns the block. Facades saved by EOTF: Space are loaded automatically.

## Installation

Install ReFramed and Oritech 1.2.14 with its dependencies on the client and server for Minecraft 1.21.1 with NeoForge 21.1.268 or newer. **Create is optional and recommended** for its Copycat material rules and Wrench. If you use it, install Create 6.0.10 or a later 6.0.x release on both sides.

## Development

Run `./gradlew build` to produce the mod in `build/libs/`. Run `./gradlew runGameTestServer` without Create and `./gradlew runGameTestServer -PwithCreate=true` to test the integration.
