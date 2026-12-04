## AI-assisted contribution

Human-led, AI-assisted: OpenAI ChatGPT/Codex assisted implementation, analysis, documentation and CI. The account owner directed requirements/design and personally tested in game.

## Problem and fix

Removing/breaking then placing an Infusion Converter loses machine data: the ordinary BlockItem lacks Mekanism sustained inventory capabilities and the loot table creates a bare item. Use standard ItemBlockMachine and copy name, owner/security, upgrades, side configuration, automatic ejection, redstone mode, internal items, energy and infusion into the single dropped item's mekData. Machines become non-stackable, including empty ones. No additional content drops or custom placement/removal path is introduced. Activity and unfinished recipe progress are not transferred. Removal of survives_explosion matches Mekanism machine loot behavior; explosions have not been tested.

## Independent scope

Based directly on upstream main 769d18ae14a134a1465dc0957b31dae088d5a157. Ports only the two persistence changes from ac00efa4d5627c89e8e3bfbbf682feaa78366bf4 and eadd9965c8898b9bbb7f9dce440212a28602c865. No visual resources, noOcclusion change, dependency changes or CI harness are included. Independent of visual PR #1; no stacking/merge order required.

## Evidence and limits

- Successful combined V5.4 CI: https://github.com/hcrsk/mekae2infusion/actions/runs/47283765688, CI commit ea469b12d7067606e3a26e393cbf3b77716a0b51; production code eadd9965c8898b9bbb7f9dce440212a28602c865. JDK 17, Gradle 8.8, Forge 47.4.10, Mekanism 10.4.16.80, AE2 15.4.9, Applied Mekanistics 1.4.2; clean build reobfJar.
- Two server tests, eight cycles each: WorldUtils.dismantleBlock directly and world.destroyBlock, actual BlockItem.place; compare saved data, upgrades/slots, items, energy and infusion, exactly one drop, no extra drops and consumption on placement. Direct dismantle call does not simulate Configurator input; NBT reload does not equal a full world restart.
- Owner personally reports V5.4 passed repeated removal/placement of several machines, retained upgrades, full world reload, correct occlusion and AE2 autocrafting. This does not claim every setting or third-party interaction was exhaustively tested.
- Tested combined JAR SHA-256: c91b5280e72e02e165172ed457205d15655b56515879376273a2ef013455ee1b.
- This independent port excludes the V5.3 rendering property and visual resources. The exact standalone head has not yet been rebuilt or game-tested; the linked CI tests the combined version. No release publication or merge.
