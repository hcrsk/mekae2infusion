# V5.4 production compatibility results — 2026-12-04

AI-assisted implementation and verification, isolated to `hcrsk/mekae2infusion:ci/compatibility-matrix`.

**157 unique configurations: 153 PASS, 1 API_LINKAGE, 1 LAUNCH_FAILURE, 2 DEPENDENCY_INCOMPATIBILITY.**
169 execution attempts including smoke checks and targeted repeats; one interrupted download
was recovered by a successful repeat. Its original infrastructure failure remains in the history.

## Binary and source identity

- Production SHA256: `c91b5280e72e02e165172ed457205d15655b56515879376273a2ef013455ee1b`
- Original binary: [run 47283765688](https://github.com/hcrsk/mekae2infusion/actions/runs/47283765688), source commit `ea469b12d7067606e3a26e393cbf3b77716a0b51`.
- Main matrix code: `23e310dfe5316490c6e38673f286c92a8227967c`; targeted confirmation code: `441cccc019a685ce686ac42765d22d7140ca7f07`.
- The production mod metadata says version 0.1.0; V5.4 identifies this exact tested revision/hash.
- Exact [upstream README](https://github.com/moyanj/mekae2infusion/blob/main/README.md) snapshot SHA256: `74cddc8bfbf70edd45a7b06f89337653769ac7b12062b69e19a6facd87651b2d`.

The original production binary was neither modified nor rebuilt. A separate three-class test
mod was built and reobfuscated once, then used with installed production Forge servers.
Main/retest harness SHA256: `22195fb385eb93fe4b496da51ddf2e23ed47a458ef042abdd5b66a1d92a3c065`.

## Coverage and evidence

- [Corrected smoke run](https://github.com/hcrsk/mekae2infusion/actions/runs/47319572412): 3/3 PASS.
- [Main matrix](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687): all 72 endpoint/optional cases PASS; 91 release-sweep cases executed.
- [Targeted confirmations](https://github.com/hcrsk/mekae2infusion/actions/runs/47326210275): interrupted AE2 15.0.3-alpha download recovered to PASS; Mekanism 10.4.7.42 and AE2 15.2.14 failures reproduced.
- 17 Mekanism releases, 45 stable AE2 releases, 13 AE2 prereleases, 18 Forge versions.
- Endpoint stage: 3 Mekanism × 3 AE2 × 2 Forge × 4 AppMek/JEI presence states.
- Release sweep: each Mekanism against AE2 15.4.9, each AE2 against Mekanism 10.4.15.75,
  and each Forge against both README baseline dependencies; options absent.
- GuideME 20.1.13 is added where required by AE2; older AE2 versions run without it.
- Maximum 4 concurrent main jobs, 24 cases per shard, 35-minute jobs, 180-second server timeout.
- Every case retains dependency hashes/mods.toml, loaded versions, assertion results, logs and
  crash reports in CI artifacts (30-day retention). Expected incompatibilities keep CI red.

## Four non-passing configurations

All use Forge 47.4.10 without AppMek/JEI. For the Mekanism failure AE2 is 15.4.9;
for the AE2 failures Mekanism is 10.4.15.75.

| Dependency | Outcome | Observed cause |
|---|---|---|
| Mekanism 10.4.7.42 | API_LINKAGE | Production `ModBlockEntityTypes.<clinit>:13` calls missing `TileEntityTypeDeferredRegister.register(BlockRegistryObject, BlockEntitySupplier)`; NoSuchMethodError, reproduced. |
| AE2 15.2.14 | LAUNCH_FAILURE | AE2 `spatial.MinecraftServerMixin` cannot find shadow field `levels`; reproduced. |
| AE2 15.0.0-alpha | DEPENDENCY_INCOMPATIBILITY | V5.4 requires AE2 `[15,16)`; this alpha sorts below the lower bound. |
| AE2 15.0.5-beta | DEPENDENCY_INCOMPATIBILITY | This AE2 requires Forge `[47.0.1,47.1.3]`, incompatible with the requested `>=47.4.10`. |

The AE2 15.2.14 trace is consistent with the publisher's documented
[build fix in 15.2.15](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2/files/5973834).
AE2 15.2.15 passed the server harness. This is a dependency launch failure, not evidence
of a converter functional regression. Mekanism 10.4.7.42 fails in production mod
construction, before the test harness executes.

The exact unqualified AE2 15.0.0 artifact was not found in the checked indices.
The published early artifact is [15.0.0-alpha](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2/files/4585775).
Modrinth and Maven were cross-checked. Maven-only candidate JARs were fetched and checked
for Forge metadata before inclusion; Mekanism 10.4.3.17 was found this way.

## What PASS means; what remains untested

PASS requires all assertion markers and a clean process exit:
16 real break/wrench/place cycles with inventory/upgrades/energy/tank/configuration/name
conservation and NBT reload; real-tick coal-to-carbon conversion with energy consumption;
a powered AE2 Pattern Provider actually pushing a coal into the converter; exact final
carbon count after that coal is converted.

**NOT_TESTED:** JEI client recipe/catalyst behavior, GUI, rendering/visuals, crafting CPU
jobs, chemical return to ME storage, and persistence across a cold process restart.
Installing JEI on a headless server does not validate client behavior.
**NOT_RUN:** full Cartesian combinations; AE2 15.4.11/15.4.12 are beyond the requested upper
endpoint. Version-sweep coverage must not be interpreted as every possible combination.

The [first baseline run](https://github.com/hcrsk/mekae2infusion/actions/runs/47318928570)
used a provider aimed at the BACK energy slot. Its raw assertion failure is retained as an
invalid test fixture, superseded by corrected FRONT input placement and the successful
smoke run. No unexplained failure was silently converted to PASS.

Production source/resources, main, existing branches, PRs and releases were not changed.
These findings apply specifically to the pinned V5.4 binary.

## Exact tested configurations

Each row shows the latest substantive result. Prior attempts, including the recovered
download failure and repeated incompatibilities, remain in CI evidence and the exported JSON.

| Mekanism | AE2 | Forge | AppMek | JEI server | Result | CI |
|---|---|---|---|---|---|---|
| 10.4.0.14 | 15.0.10 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.0.14 | 15.0.10 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.0.14 | 15.0.10 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.0.14 | 15.0.10 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.0.14 | 15.0.10 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.0.14 | 15.0.10 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.0.14 | 15.0.10 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.0.14 | 15.0.10 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.0.14 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.0.14 | 15.4.9 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.0.14 | 15.4.9 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.0.14 | 15.4.9 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.0.14 | 15.4.9 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.0.14 | 15.4.9 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.0.14 | 15.4.9 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.0.14 | 15.4.9 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.0.14 | 15.4.10 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.0.14 | 15.4.10 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.0.14 | 15.4.10 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.0.14 | 15.4.10 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.0.14 | 15.4.10 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.0.14 | 15.4.10 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.0.14 | 15.4.10 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.0.14 | 15.4.10 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.1.15 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.2.16 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.3.17 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.4.18 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.5.19 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.6.20 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.7.42 | 15.4.9 | 47.4.10 | absent | absent | API_LINKAGE | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47326210275/job/145017902945) |
| 10.4.8.43 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.9.61 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.10.66 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.11.67 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.12.68 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.13.69 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.14.71 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.0.0-alpha | 47.4.10 | absent | absent | DEPENDENCY_INCOMPATIBILITY | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.0.1-alpha | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.0.2-alpha | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.0.3-alpha | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47326210275/job/145017902351) |
| 10.4.15.75 | 15.0.4-beta | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.0.5-beta | 47.4.10 | absent | absent | DEPENDENCY_INCOMPATIBILITY | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.0.6-beta | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.0.7-beta | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.0.8-beta | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.0.9-beta | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.0.10 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.0.10 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.15.75 | 15.0.10 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.15.75 | 15.0.10 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.15.75 | 15.0.10 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.15.75 | 15.0.10 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.15.75 | 15.0.10 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.15.75 | 15.0.10 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.15.75 | 15.0.11 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.0.12 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.0.13 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.0.14 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.0.15 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.0.17 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.0.18 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.0.19 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.0.20 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.0.21 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.0.23 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.1.0 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.1.1 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.2.0 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.2.1 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.2.2 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.2.3 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.2.4 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.2.5 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.2.6 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.2.7 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.2.8 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.2.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.2.10 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.2.11 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.2.13 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.2.14 | 47.4.10 | absent | absent | LAUNCH_FAILURE | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47326210275/job/145017902793) |
| 10.4.15.75 | 15.2.15 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.2.16 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.3.0-beta | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.3.1-beta | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.3.2-beta | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.3.3 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.3.4 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.3.5 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.3.6 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.4.0 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.4.1 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.4.2 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.4.3 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.4.4 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.4.5 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.4.6 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.4.7 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.4.8 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.4.9 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.15.75 | 15.4.9 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.15.75 | 15.4.9 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.15.75 | 15.4.9 | 47.4.11 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.4.9 | 47.4.12 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.4.9 | 47.4.13 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.4.9 | 47.4.15 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.4.9 | 47.4.16 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.4.9 | 47.4.17 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.4.9 | 47.4.18 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.4.9 | 47.4.20 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.4.9 | 47.4.21 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.4.9 | 47.4.22 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.4.9 | 47.4.23 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.4.9 | 47.4.24 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.4.9 | 47.4.25 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.4.9 | 47.4.26 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434689) |
| 10.4.15.75 | 15.4.9 | 47.4.27 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.4.9 | 47.4.28 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434581) |
| 10.4.15.75 | 15.4.9 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434603) |
| 10.4.15.75 | 15.4.9 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.15.75 | 15.4.9 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.15.75 | 15.4.9 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.15.75 | 15.4.10 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.15.75 | 15.4.10 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.15.75 | 15.4.10 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.15.75 | 15.4.10 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.15.75 | 15.4.10 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.15.75 | 15.4.10 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.15.75 | 15.4.10 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.15.75 | 15.4.10 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.16.80 | 15.0.10 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.16.80 | 15.0.10 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.16.80 | 15.0.10 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.16.80 | 15.0.10 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.16.80 | 15.0.10 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.16.80 | 15.0.10 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.16.80 | 15.0.10 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.16.80 | 15.0.10 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.16.80 | 15.4.9 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/145006434675) |
| 10.4.16.80 | 15.4.9 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.16.80 | 15.4.9 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.16.80 | 15.4.9 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.16.80 | 15.4.9 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.16.80 | 15.4.9 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.16.80 | 15.4.9 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.16.80 | 15.4.9 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.16.80 | 15.4.10 | 47.4.10 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.16.80 | 15.4.10 | 47.4.10 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.16.80 | 15.4.10 | 47.4.10 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.16.80 | 15.4.10 | 47.4.10 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |
| 10.4.16.80 | 15.4.10 | 47.4.29 | absent | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690240) |
| 10.4.16.80 | 15.4.10 | 47.4.29 | absent | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690146) |
| 10.4.16.80 | 15.4.10 | 47.4.29 | 1.4.2 | absent | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690239) |
| 10.4.16.80 | 15.4.10 | 47.4.29 | 1.4.2 | 15.2.0.27 | PASS | [logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687/job/144998690123) |

## Dependency file SHA256 inventory

Exact bytes used across all cases, excluding Minecraft/Forge's installer-managed libraries.
Required dependency version ranges are retained in the exported JSON and per-case mods.toml evidence.

| File | SHA256 |
|---|---|
| Applied-Mekanistics-1.4.2.jar | `f74951da47703f5439ea9cd996f312899874fe10c05108d659d2db1d5e9a6439` |
| appliedenergistics2-forge-15.0.0-alpha.jar | `8754e11a4f694d52514cb4f562062b93eaff3f544aba4d47cba32e83b9fdcb4a` |
| appliedenergistics2-forge-15.0.1-alpha.jar | `b9663d7fb5e1c73941e35f80d5f2c26f7db2e36d33001a34fdce4e7b9b0769d9` |
| appliedenergistics2-forge-15.0.10.jar | `9878a3404692e79ff1aa681a3daf741519d5129568be64123a4c1879cc1146eb` |
| appliedenergistics2-forge-15.0.11.jar | `87737c662fcef3e0816fc48ad79b3e5ee3ce7704fe2be6d335bb7b04f3e4bc22` |
| appliedenergistics2-forge-15.0.12.jar | `3e4d5483f45cdd88ffc6b6853544a41fdf52aa9205d2c56f9aab830f6ed34bb2` |
| appliedenergistics2-forge-15.0.13.jar | `2a5f35f668a733ff66c8ce503b73d9fe11c8fb1185397991668c45098563d03f` |
| appliedenergistics2-forge-15.0.14.jar | `7d54a664bc73cd8ce3208a7703d7153b7aa0f4b78af3a97b57985b2314dad411` |
| appliedenergistics2-forge-15.0.15.jar | `bdd171d8025ec73af5dc8d43792ad7f6f9f7601c97765859585bdab4536c66de` |
| appliedenergistics2-forge-15.0.17.jar | `8537ab051009691d18c8dabdba014d088775447ae1d585b82897a0fa916dbde4` |
| appliedenergistics2-forge-15.0.18.jar | `cf30a2b5692fca7150c9152a41c01cce8efaf0b6568af37992fdb1faf004e1e8` |
| appliedenergistics2-forge-15.0.19.jar | `1e6d4ed50c0fd59bb259cef4dafbc9e258f857c294cc18798d5d799cca0e68e4` |
| appliedenergistics2-forge-15.0.2-alpha.jar | `82fc36b738a5946425056f61cde12b8c6551c17bb5f0a4d80e4f5ec79afed42b` |
| appliedenergistics2-forge-15.0.20.jar | `0b984ee1130819cf9885886223541f39aa86d45ecaac0df609e7df2f8cfd51a7` |
| appliedenergistics2-forge-15.0.21.jar | `8978681749e9450b869deb12153bfe9f1486aabd6fc50b7b45c38c868f9885ce` |
| appliedenergistics2-forge-15.0.23.jar | `7c5ae622907031ba56532a03b0c3209554e67b91e8a8d2b72fb12fe2bd86a019` |
| appliedenergistics2-forge-15.0.3-alpha.jar | `a3e04198460ae186262d9e4fd468270aa9f76b991f3a69d57accff3d1e517b22` |
| appliedenergistics2-forge-15.0.4-beta.jar | `d93db74807d1ffd975c27761b1db6e13a4e3a5f3501bd91dabb559df03dd4335` |
| appliedenergistics2-forge-15.0.5-beta.jar | `9ef382831a2d2cee19c974e60c59d113400a183395837e03e8b0ea1ccdaa0ba0` |
| appliedenergistics2-forge-15.0.6-beta.jar | `db94018327e3776136128787151e8a33477f7ad5a205c2bdf303fe730f2986f1` |
| appliedenergistics2-forge-15.0.7-beta.jar | `932cee48d4167119e290a29ba348edb34b375d8627110393dbcb40b28ae51e58` |
| appliedenergistics2-forge-15.0.8-beta.jar | `ca814e85901960f8cd467c8b6b331177a7a26fdc9ead4b62e97ece2971502a07` |
| appliedenergistics2-forge-15.0.9-beta.jar | `d4a634085d58aea2a965f35e240a32d332f86033c4dfb0278ae75af38d6bd422` |
| appliedenergistics2-forge-15.1.0.jar | `476a667e4331082c3e8891cbcb692680b095d13fa7967ab8323b578094ff2b28` |
| appliedenergistics2-forge-15.1.1.jar | `e7bc415eac7f41fb4cbbfeff70282f465c2cb554ad6542df22064b84f023fe6a` |
| appliedenergistics2-forge-15.2.0.jar | `3c1fb65de794d4cb77fea24a57b6fcad425a2ccd62ac4f6fff9f3226ccc0fec2` |
| appliedenergistics2-forge-15.2.1.jar | `5dd037d7c99459a923f75c7e4f28d9f7c74c0daac1e498cff85c6196f1d3b9f6` |
| appliedenergistics2-forge-15.2.10.jar | `97eb6a4bc0b82759e27be56514a2f60a31d59f513aa1d76107c704a3c4acee37` |
| appliedenergistics2-forge-15.2.11.jar | `1f3afe2c71fd0012e8f6a6bf04b8fa640e162600404c8c1a78b1a3642bd4daf1` |
| appliedenergistics2-forge-15.2.13.jar | `c841ad36508a0fc966182edb210952cf8c9e81269ff86bf77e7121d8da2a393a` |
| appliedenergistics2-forge-15.2.14.jar | `6e0d4cc867e724e4829f636c5ef8be361b7f1dd9ad99cf74ee34fd9f89267574` |
| appliedenergistics2-forge-15.2.15.jar | `8772defc9574221fe169d8a04e7142318ec791dffa0c7515a1d2cf1f8af0958d` |
| appliedenergistics2-forge-15.2.16.jar | `33cada23ecf968d33afd163d6c97f755a3a26ba8efa0af36765b921b58561c0a` |
| appliedenergistics2-forge-15.2.2.jar | `db7dd7f94db89a163d3a140e1912beff277f5d76ae1b37f65a54130eae8290ee` |
| appliedenergistics2-forge-15.2.3.jar | `c9f332a2e4ace02ea5385cb3404445cf634d6720048d4223c19ef4567824ab05` |
| appliedenergistics2-forge-15.2.4.jar | `7a5bf3463316d53f667847a4a73ee4edc9041ba671aa18a17de89aa6bd36f0ec` |
| appliedenergistics2-forge-15.2.5.jar | `a7895e563d567a928755efc69fc311344d09ab59d4cc17c7d0254ce91be790fb` |
| appliedenergistics2-forge-15.2.6.jar | `65c717d9820451f37545ff22116b43c6f38dfec6173a3ceeda24b14abcc1a480` |
| appliedenergistics2-forge-15.2.7.jar | `3d980824065276faeaee063a3ee7a139b14d699ef2db041404f5f8246d4c617c` |
| appliedenergistics2-forge-15.2.8.jar | `739afe03dd1827454be5e1be50673c333fb4368d6f51e34eeb79f60c679e3937` |
| appliedenergistics2-forge-15.2.9.jar | `5ade0b9974e05600a8e825c2c7893b56e41763c07f61faf029b749f513ce6580` |
| appliedenergistics2-forge-15.3.0-beta.jar | `4e9767be057322902179930890deb106db7cc88e0ccab0bff96ea51807f1a2b5` |
| appliedenergistics2-forge-15.3.1-beta.jar | `be16e69c919f6c17cbbdff8a16427b3513262ed90719e937d5ca2af1fb71e32b` |
| appliedenergistics2-forge-15.3.2-beta.jar | `49a485b9e4dea008a52dca583045c010c317bce4367d2966f1b068a376e9a6f5` |
| appliedenergistics2-forge-15.3.3.jar | `80aaefa6f09b2de805dcab45736ec232a8be60dc4eefdfd802c17ab946904dc0` |
| appliedenergistics2-forge-15.3.4.jar | `906bfc38d6c90840c552c61da88d6592ecbd264e837b091f25ddeb7b08916b84` |
| appliedenergistics2-forge-15.3.5.jar | `9a3fb5a5a1cfb21c02976c566a380bdff2ce1e858a15e8dd9811d885c7668dfa` |
| appliedenergistics2-forge-15.3.6.jar | `4da423065ba24a26f672f3af72f233cc22a517baf18fef9d63352daa2fe614fe` |
| appliedenergistics2-forge-15.4.0.jar | `0f9230305f56131603e5a6cc198bcfb58bfe3f3f66af47fcd67f60483b89487b` |
| appliedenergistics2-forge-15.4.1.jar | `88ed471f5b9ab2176627f861bc5078efc19e3259e389b529b585f5653ec227b2` |
| appliedenergistics2-forge-15.4.10.jar | `fbfee05c6674cb6b00fe425e945ca4818d41eb34069b60dcb4a36221a0390fcc` |
| appliedenergistics2-forge-15.4.2.jar | `221ccade735df157f04873d1c0d8bfc022f0844c3e29e09ee6fc9856d7bbd836` |
| appliedenergistics2-forge-15.4.3.jar | `b738575683ce211a3c7bfa30b3a7bbadb5c7ae4e8572874fdf7e9491ecdd1d6d` |
| appliedenergistics2-forge-15.4.4.jar | `d4a44382b71e5bf317f52ebbaded1d140fb6bea272c67c7fdbe317a374db23e1` |
| appliedenergistics2-forge-15.4.5.jar | `106f1b5fa7ebe7a312bfe1d8a82d3eb6df98c71dacbeb6791572a522ef6e05d2` |
| appliedenergistics2-forge-15.4.6.jar | `b2b55e0fa0dbfc72c654b963e1c683d5fccd1f97227f60ea908ab41699143ef5` |
| appliedenergistics2-forge-15.4.7.jar | `593dc3c205a531adfa6cf7bca89c50e6c62d4bccd62f6d0dc9364035a9089ef3` |
| appliedenergistics2-forge-15.4.8.jar | `046b37c9893f6429fe6fd55ed4eb22803707ca5aa21ef8a647b634f78566d927` |
| appliedenergistics2-forge-15.4.9.jar | `52c85b33e483f1ebaca1ff9c81040e6d178dfd571ece96f6fd0d4dc76f682e42` |
| guideme-20.1.13.jar | `b51fa954815a0a0998235fb607de0cc926268886946e1b6ab93f15274fc7322d` |
| jei-1.20.1-forge-15.2.0.27.jar | `43c66b26b541614b168f2d8dc881254dc1f40611e093ed55c7a46299c5c45f49` |
| Mekanism-1.20.1-10.4.0.14.jar | `469a04f7dd603773e6fa7f2414f97daa7eb752b2fcdadb9d24b2c234fba24a84` |
| Mekanism-1.20.1-10.4.1.15.jar | `9eabe514968a5731cde720ae0275c06b99290c3935384e3d8ae9e695ce038a5b` |
| Mekanism-1.20.1-10.4.10.66.jar | `259d35a7a5f008a46a38e02b9b2071175e5d0ad023c99a62c39047ecca48a9a0` |
| Mekanism-1.20.1-10.4.11.67.jar | `04b2cf4706caf16079abc3757be398698e108624cbdb9e9d25f62916cf435c6c` |
| Mekanism-1.20.1-10.4.12.68.jar | `74ca6263a21f9c2f6406711f6f398bfa39a14887409738d183c93939ce546d5e` |
| Mekanism-1.20.1-10.4.13.69.jar | `c99a6584a9f5b616dc5b5833583293ab022f532589bf9fd4c753c62c82b9bac7` |
| Mekanism-1.20.1-10.4.14.71.jar | `d39703c40bdaeceb3ba0fac6b7bd5b029c947ee4d8192fa4a1b23dbca01f096e` |
| Mekanism-1.20.1-10.4.15.75.jar | `5ad0efe29f32524be436e0843f930b03702678703b82a6bf66d3cb987369671e` |
| Mekanism-1.20.1-10.4.16.80.jar | `3b0d191fa4a45e662f9725991d76a30192f30186abb2ba694b873b5f7b9358d2` |
| Mekanism-1.20.1-10.4.2.16.jar | `ac9eed8faff497d60149265f78ac9c3379910fe7163a5f4aa3de2bf84be6f680` |
| Mekanism-1.20.1-10.4.3.17-all.jar | `55e3179d4f3fcc6748439bc32aebc3704ec6fe430969ce9a86828801a3cb2e30` |
| Mekanism-1.20.1-10.4.4.18.jar | `d205e18a68d7d1831ca74d93dfe2be5e79cc682d7d83f10326d6b9c6b1f2e99d` |
| Mekanism-1.20.1-10.4.5.19.jar | `43018a6fafa7e83047214e3da1120d1ffe7b5975c1b88b01e7a2fd459541b3d0` |
| Mekanism-1.20.1-10.4.6.20.jar | `e38a30df8db0029a8513f7b015b1bf1312e35a5bb36a54a9930e3c6b84b7640f` |
| Mekanism-1.20.1-10.4.7.42.jar | `0b7d778bd6be8b9f3810b2bbd1da99b2775cff7b39d794879d980e3f9d46f7a5` |
| Mekanism-1.20.1-10.4.8.43.jar | `e61790e82452a5c6a3977b216f0738f283d10d9e1723d5beeb2102c602367e95` |
| Mekanism-1.20.1-10.4.9.61.jar | `8c34e03e2f6b704adde7d9a0e3aed8e4d6f1198ff57b4ef61dc9a90baff8558c` |
