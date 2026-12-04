# V5.4 production compatibility matrix

AI-assisted test infrastructure, isolated to hcrsk/mekae2infusion branch ci/compatibility-matrix.
No upstream, main, existing PR branch, PR metadata or release is changed.

## Binary identity

Every case downloads the original artifact from run 47283765688 and must match:
c91b5280e72e02e165172ed457205d15655b56515879376273a2ef013455ee1b

Original source: ea469b12d7067606e3a26e393cbf3b77716a0b51.
The production jar is never recompiled or modified. A separate reobfuscated test mod
is compiled once per workflow against fixed compile dependencies; all cases use that
same harness. The actual tests use installed production Forge servers, not a Gradle
development launch that substitutes project classes for the production mod.

## Discovery

The exact upstream README is snapshotted with SHA256. Modrinth's published Forge
1.20.1 files and Maven metadata are cross-checked. Missing Maven-only candidates
are downloaded and verified to contain Forge mods.toml before inclusion. Alpha/beta
AE2 artifacts are catalogued separately; exact 15.0.0 without a suffix is not invented.
Required Modrinth transitives are resolved recursively. Every dependency JAR is
hashed and its complete mods.toml saved per case. Native Forge dependency validation
is retained. GuideME 20.1.13 is used where required and published; older AE2 versions
that do not require it run without it. Applied Mekanistics 1.4.2 is resolved from the
official GitHub release because the Modrinth Forge/1.20.1 query omits it.

## Stages and bounds

- smoke: paired minimum-stable, README baseline, paired maximum with latest Forge.
- endpoints: 3 Mekanism x 3 AE2 x baseline/latest Forge x all 4 AppMek/JEI presence combinations.
- releases: every verified Mekanism release with baseline AE2, every verified AE2
  release/prerelease with baseline Mekanism, every published supported Forge with
  both baseline dependency versions. Options absent in this sweep.
- cross: available separately for full Mekanism x stable AE2 combinations at baseline
  Forge, options absent. This stage is implemented but not automatically selected.

Four shards and at most four concurrent standard Linux runners; no fail-fast.
Each shard refuses more than 24 cases. Each server process has a 180 second timeout,
installer 300 seconds, runner job 35 minutes. Complete selected plans are saved.
No unassigned full-product case is reported as passed. Full Cartesian coverage of
all mods, Forge versions and optional states is not implied by release coverage.

The workflow is push-triggered only on the dedicated branch and compatibility files.
To choose another bounded stage, edit the selected stage and shard count in the
workflow. Increasing breadth is explicit; there is no recursive/background dispatcher.

## Assertions

1. Original persistence/no-duplication tests: 8 repeated wrench cycles and 8 normal
   break/place cycles, real loot and item placement, all inventories, upgrades, energy,
   tank, side configuration, ejector settings, name and control data, NBT save/load.
   CompatibilityHelper substitutes only GameTestHelper's assertion/position methods,
   because Forge disables the built-in GameTest launcher in production.
2. One coal is consumed by real world ticks, yielding exactly 10 carbon infusion and
   consuming energy.
3. A real, powered AE2 Pattern Provider loads a processing pattern and delivers one
   coal through its pushPattern implementation into the converter.
4. Real ticks convert that delivered coal; final carbon is exactly 20 and input empty.

The declared pattern output is a placeholder item. This exercises provider delivery,
not a crafting CPU job, chemical-key return to ME storage, or all automation layouts.
Persistence assertions exercise NBT reload, not a separate cold-process restart.

## Results and interpretation

Only a harness result plus every required assertion marker AND a clean process exit
can yield PASS. All results retain exact requested versions, dependency file SHA256s,
loaded mod versions, production/harness hashes, logs, duration and CI artifact links.

Failures are separated as DEPENDENCY_INCOMPATIBILITY, LAUNCH_FAILURE, LAUNCH_TIMEOUT,
API_LINKAGE, FUNCTIONAL_REGRESSION or INFRASTRUCTURE_FAILURE. A linkage or assertion
failure still needs stacktrace review: harness-only API differences must not be blamed
on the production mod. Missing downloads are infrastructure failures, never passes.
The first baseline run (47318928570) used the wrong provider side; its AE2 assertion
failure is an invalid fixture, superseded by the corrected successful smoke run
47319572412. Preserve that failed CI evidence instead of rewriting history.

## Client checks: NOT TESTED

Server installation with JEI does not validate JEI discovery, catalyst registration,
recipes, GUI, rendering or visuals. Manual client validation must use the exact same
production SHA256 and record the full mod list plus screenshots:
- Open converter GUI and verify live energy/progress/infusion indicators.
- Open JEI infusion conversion category; verify converter catalyst and recipes.
- Run a conversion, normal break and wrench pickup in survival.
- Check exterior occlusion and block rotation.
These checks, full crafting CPU automation and chemical return are never inferred
from a headless server PASS.
