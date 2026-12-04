# Compatibility investigation and consolidated update

This is an AI-assisted contribution directed and authorized by the account owner.
No merge or release publication is performed. CI/harness code remains isolated in
the fork's ci/compatibility-matrix branch.

## Original evidence reopened

- [Original matrix, 47320375687](https://github.com/hcrsk/mekae2infusion/actions/runs/47320375687)
- [Exact-binary confirmations, 47326210275](https://github.com/hcrsk/mekae2infusion/actions/runs/47326210275)
- Production JAR SHA-256: `c91b5280e72e02e165172ed457205d15655b56515879376273a2ef013455ee1b`.
- 157 unique configurations, 153 PASS, one API linkage failure, one launch failure
  and two dependency rejections. This is the original binary's result.
- Plans: 72 endpoint configurations and 91 individual-release sweep configurations
  with overlap, not a full Cartesian product. Original evidence includes a recovered
  network interruption and an earlier corrected provider-side fixture error.
- The harness runs separately from the unchanged reobfuscated production JAR on
  installed production Forge servers. PASS requires every assertion marker and a
  clean exit, not merely server startup or a zero exit code.

## Controls and exact causes

[Control CI and reprinted original server logs](https://github.com/hcrsk/mekae2infusion/actions/runs/47342693099).
Original upstream control source:
`769d18ae14a134a1465dc0957b31dae088d5a157`.
Built with JDK 17, Mekanism compile dependency 10.4.16.80;
control JAR SHA-256:
`378f6a31bfb54365049b43cfbbdc91b6be9b84dd52572c9bd5b9b2cdd0f860bf`.
Only the historical hardcoded Java home was overridden for the runner; no production
source or dependency requirements were edited. Control launches omit the test harness.
All four use Forge 47.4.10, optional mods absent.

| Case | Without add-on | Original upstream add-on | Attribution |
|---|---|---|---|
| Mekanism 10.4.7.42 / AE2 15.4.9 | Startup PASS | Same NoSuchMethodError | Existing add-on API incompatibility |
| Mekanism 10.4.15.75 / AE2 15.2.14 | Same mixin failure | Same mixin failure | AE2 artifact problem |
| Mekanism 10.4.15.75 / AE2 15.0.0-alpha | Startup PASS | Native dependency rejection | Existing add-on requirement excludes alpha |
| Mekanism 10.4.15.75 / AE2 15.0.5-beta | Native Forge rejection | Same Forge rejection | Dependency combination incompatible |

These controls validate startup attribution, not converter functionality.
V5.4 and original upstream use identical registration source, build.gradle dependency
ranges and mods.toml template; none of these four conditions was introduced by V5.4.

### Mekanism 10.4.7.42: confirmed add-on problem

Exact exception:
```text
java.lang.NoSuchMethodError: 'mekanism.common.registration.impl.TileEntityTypeRegistryObject mekanism.common.registration.impl.TileEntityTypeDeferredRegister.register(mekanism.common.registration.impl.BlockRegistryObject, net.minecraft.world.level.block.entity.BlockEntityType$BlockEntitySupplier)'
```
The stack reaches production ModBlockEntityTypes.<clinit>:13 before the harness runs.
The two-argument overload exists before and after this release, but is absent in
[10.4.7.42's registry source](https://github.com/mekanism/Mekanism/blob/v1.20.1-10.4.7.42/src/main/java/mekanism/common/registration/impl/TileEntityTypeDeferredRegister.java).
The builder API exists in the checked minimum, affected and maximum versions.
Use that builder with explicit TileEntityMekanism client/server tickers, preserving
the original overload's behavior without reflection or dependency-range changes.
Mekanism itself requires Minecraft [1.20.1] and Forge [47.1.1,).
AE2 15.4.9 requires Forge [47.1.3,), Minecraft [1.20.1,1.20.2), and
GuideME [20.1.7,20.2.0); GuideME 20.1.13 is retained.

### AE2 15.2.14: dependency artifact fails without the add-on

Exact root exception:
```text
org.spongepowered.asm.mixin.transformer.throwables.InvalidMixinException: @Shadow field levels was not located in the target class net.minecraft.server.MinecraftServer. Using refmap ae2.mixins.refmap.json
```
Mixin: ae2.mixins.json:spatial.MinecraftServerMixin.
This reproduces without the add-on and with original upstream.
AE2 declares Forge [47.1.3,) and Minecraft [1.20.1,1.20.2), so this is not a
native version-range rejection. The [15.2.15 publisher changelog](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2/files/5973834)
confirms a build fix for 15.2.14. The trace and no-add-on control establish the
problem belongs to that AE2 artifact; this update does not patch AE2.

### AE2 15.0.0-alpha: excluded by unchanged add-on requirement

Forge raises net.minecraftforge.fml.ModLoadingException:
`Mod mekae2infusion requires ae2 15 or above, and below 16`.
The actual version is 15.0.0-alpha, ordered below the lower bound of [15,16).
AE2 itself permits Forge [47.0.1,48.0.0) and Minecraft [1.20.1,1.20.2).
Startup succeeds without the add-on; original upstream rejects it just like V5.4.
Do not relax the requirement or infer prerelease support from other prerelease passes.

### AE2 15.0.5-beta: Forge range conflicts with test baseline

Forge raises net.minecraftforge.fml.ModLoadingException:
`Mod ae2 requires forge between 47.0.1 and 47.1.3 (inclusive)`.
AE2's actual mods.toml requires Forge [47.0.1,47.1.3] and Minecraft [1.20.1,1.20.2).
The selected Forge 47.4.10 is outside that interval. This reproduces without the
add-on. No requirement was bypassed, and an older-Forge combination is not claimed
supported or functionally tested.

## Declared requirements and tested baseline

The add-on's unchanged packaged requirements are Forge [47,), Minecraft
[1.20.1,1.21), Mekanism [10.4,10.5), AE2 [15,16); optional Applied Mekanistics
has range [1.0,2.0). The project targets Minecraft 1.20.1, and its mandatory
dependencies impose their own tighter Minecraft/Forge ranges. The README/test
baseline is Forge 47.4.10, Mekanism 10.4.15.75, AE2 15.4.9, with GuideME 20.1.13
where required. These metadata ranges and the baseline are distinct; neither
overrides any dependency's own native Forge requirements.

## PR #2 merge conflict

[Exact Git conflict audit](https://github.com/hcrsk/mekae2infusion/actions/runs/47343462215)
found precisely one conflicted file: src/main/java/com/moyan/mekae2infusion/registry/ModBlocks.java.
The same registration line gained noOcclusion in accepted PR #1 and ItemBlockMachine
in PR #2. The regular merge preserves both, all accepted upstream assets/notices,
and upstream's current version metadata. No force push is needed.

## Consolidated binary validation

[Completed exact-JAR CI, all jobs successful](https://github.com/hcrsk/mekae2infusion/actions/runs/47344132780).
[Production JAR, manifest and build evidence](https://github.com/hcrsk/mekae2infusion/actions/runs/47344132780/artifacts/15846102538).
[Machine-readable final results](https://github.com/hcrsk/mekae2infusion/actions/runs/47344132780/artifacts/15849631686).

- Production source: `d985e82d2d5cf86557ba7b4c73966cc7b57842bd`.
  Subsequent result documentation changes do not change production build inputs.
- Production JAR SHA-256:
  `311d476cd768900ba548ef0d51199fada040cf0bd24f62680e76dc73331a8e48`.
- Built once with JDK 17, Gradle 8.8, Forge 47.4.10 and compile Mekanism 10.4.16.80:
  clean build/reobfJar. Upstream's packaged version 0.1.1 is retained; no release
  is published.
- The original separate harness is reused unchanged, SHA-256:
  `22195fb385eb93fe4b496da51ddf2e23ed47a458ef042abdd5b66a1d92a3c065`.
- Package contains 13 production classes, no harness classes. Compared with original
  V5.4, only ModBlockEntityTypes.class changes byte-for-byte; the other production
  classes are identical. Accepted assets/notices and dependency range sources are
  checked against upstream 65d6e36; packaged assets are checked against source bytes.
- 163 executions cover exactly the same 157 unique case definitions as the original.
  All dependency filenames and SHA-256s match the original per-case report; no
  transitive artifact was substituted. Production/harness identities match in every
  case.
- **154 PASS**, **1 LAUNCH_FAILURE** (AE2 15.2.14), **2 DEPENDENCY_INCOMPATIBILITY**
  (15.0.0-alpha and 15.0.5-beta), no API linkage or infrastructure failures.
  The only status change versus the recovered original report is Mekanism
  10.4.7.42: API_LINKAGE -> PASS.
- Mekanism 10.4.7.42 now completes persistence/no-duplication, real coal conversion,
  AE2 provider delivery and conversion-conservation assertions.
- A green workflow means no unexpected outcomes: the three native failures above
  remain explicitly non-PASS and must match their exact diagnostic messages.
  They are not bypassed or counted as passing.

| Stage | Executions | PASS | Non-PASS |
|---|---:|---:|---:|
| Endpoint combinations | 72 | 72 | 0 |
| Individual release sweep | 91 | 88 | 3 known cases |
| Deduplicated coverage | 157 | 154 | 3 known cases |

The existing PR #2 is used for the consolidated update. Future findings are to be
batched, rather than submitted as separate incremental small PRs.

## Coverage limits

Server assertions cover eight wrench and eight normal-break placement cycles,
real loot, inventory/upgrades, energy, infusion, side/ejector/redstone/name data,
NBT save/load, exact coal-to-carbon conservation, a powered real AE2 Pattern Provider
delivering a processing input, and its actual conversion.

No full Cartesian coverage; no automated client JEI discovery/catalyst/recipe/GUI or
rendering verification; no full crafting CPU job, chemical-key return to ME storage,
separate cold-process restart, explosion behavior or Configurator input emulation.
Installed JEI in a headless server does not validate client integration.
Ownership/security transfer uses the standard machine item/loot path, but the
existing automated fixture does not separately seed/assert ownership/security.
Passing a selected prerelease configuration does not automatically make all
prereleases or dependency combinations supported.
