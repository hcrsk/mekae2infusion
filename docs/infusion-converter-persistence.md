# Infusion Converter persistence

Human-led, AI-assisted: OpenAI ChatGPT/Codex assisted implementation, analysis,
documentation and CI. The account owner directed requirements/design and previously
reported in-game testing of the combined V5.4 binary. This update was prepared by
the assistant with explicit authorization.

Removing/breaking then placing the converter previously lost machine data. The
standard Mekanism ItemBlockMachine and sustained-data loot transfer preserve name,
ownership/security, upgrades, side configuration, automatic ejection, redstone mode,
internal items, energy and infusion in the single dropped item's mekData. Machines
are non-stackable, including empty ones. No additional content drops or custom
placement/removal path is introduced. Activity and unfinished progress do not transfer.
Removal of survives_explosion matches Mekanism machine loot behavior; explosions
remain untested.

PR #2 now incorporates upstream main 65d6e3646c4a9689d65f7dd17b11c9ca73494517
through a regular merge, retaining the V5.3 visual assets, notices and noOcclusion
property accepted in PR #1. The sole conflict was ModBlocks.java's registration
expression: both noOcclusion and ItemBlockMachine::new must remain.

Original combined V5.4 evidence: [build and two persistence tests](https://github.com/hcrsk/mekae2infusion/actions/runs/47283765688);
JAR SHA-256 `c91b5280e72e02e165172ed457205d15655b56515879376273a2ef013455ee1b`.
Two tests run eight direct WorldUtils.dismantleBlock cycles and eight normal
world.destroyBlock cycles with actual BlockItem.place; compare saved data, upgrades,
slots, items, energy and infusion; assert one drop, no extras and consumption on
placement. Direct dismantling does not emulate Configurator input; NBT reload is
not a separate cold-process restart.

The owner previously reported repeated removal/placement, retained upgrades, full
world reload, correct occlusion and AE2 autocrafting with that original V5.4 JAR.
These are owner reports, not automated evidence for the newly built binary.
See [consolidated compatibility investigation](compatibility-investigation.md)
for the exact new binary's CI coverage and remaining limits.
