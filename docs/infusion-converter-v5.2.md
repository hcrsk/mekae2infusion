# Infusion Converter V5.2

This patch replaces the converter visual resources with the user-approved V5.2 design. Java sources, recipes, tank behavior, automation and persistence code are unchanged. The gauge is decorative; it does not display live tank fill.

## Provenance and license

Donor release: [Mekanism v1.20.1-10.4.16.80](https://github.com/mekanism/Mekanism/releases/tag/v1.20.1-10.4.16.80), commit 95b03e838aa94128596db42154a1527048372999. All seven donor PNGs match the pinned source bytes. The three donor model JSON files match the pinned source after JSON parsing (packaging changes whitespace). Model credits identify CyanideX; upstream also credits CyanideX and Ridanisaurus for artwork.

The pinned source declares MIT in LICENSE and README. No additional license or notice file was found in the complete src/main/resources tree (2,108 entries). Full donor MIT text and credits are packaged under META-INF/LICENSE-Mekanism.txt and META-INF/NOTICE-Mekanism.txt. See mekanism-provenance.json and v5.2-resource-operations.json.

The adaptation reflects the Oxidizer model, repairs eight UV mappings, removes side gauges, adds a front gauge from Infuser texels and a shortened Factory rear connector with its LED. The two-pixel front activity indicator uses native Infuser texels. No design changes were made during release engineering.

## Verification

- Independently compared the original uploaded-bundle JAR and installed V5.2 JAR: all 13 classes are byte-identical; class lists match; no entries removed; only two existing visual entries changed and nine visual entries added.
- Original SHA-256: 380636156a765505dda42e62bde7b53aff435fac0ea997ee283cf4accb77b0a6.
- Tested V5.2 SHA-256: ce7df57df04b4efc70a314d432b8e261dd059dba2af72c498fc76d631d152852.
- The source overlay ZIP SHA-256 is 6b1b26ce03aa529aa179670e6b9e31261f6aaad9f75328d9bb96fe2c754983ff. Its twelve resource files were copied exactly, including the unchanged item-model reference.
- User reports that in-game visual, autocraft regression and persistence tests passed. These were not re-executed by the release engineer.
- Before/after preview: rendered directly from the original JAR and verified CI JAR resources, using the same camera and lighting. This is a software preview, not an in-game screenshot, and contains no player coordinates or base markers.
- Gradle build: PASS on 2026-12-02. [GitHub Actions run 46849708385](https://github.com/hcrsk/mekae2infusion/actions/runs/46849708385) completed successfully using Temurin JDK 17.0.21.1 and Gradle Wrapper 8.8. Both `build` and `reobfJar` succeeded for source commit `83126a5075cf7083268bc14dfe38da2f2d0eae3c`, with `-Pmekanism_version=10.4.16.80`.
- The rebuilt JAR SHA-256 is `186b7830e442476bc2b5a4a7a1cebf99424ed10f6512b8e00155615a2686ced5`. All 13 classes and all 15 files under `assets/` are byte-for-byte identical to the tested V5.2 JAR; there are no compiler differences. No entries were removed. The only other changes are the build timestamp in `META-INF/MANIFEST.MF` and the added Mekanism license and notice.
- The [CI artifact](https://github.com/hcrsk/mekae2infusion/actions/runs/46849708385/artifacts/15588393140) contains the reobfuscated JAR, build log, resource/class hashes and class disassembly. GitHub retention ends on 2027-01-01. Artifact ZIP SHA-256: `ac03195e257631ccfdf197cc3567cbab5c356269c41372b588c0c8916f0441d1` (verified after download against GitHub's digest).
- There are no automated Java test sources. The successful build does not replace the user-confirmed in-game tests listed above.
- The original machine-specific Linux JDK path was removed from gradle.properties so Java 17 can be selected normally on Windows and Linux.

## Build and review

Use JDK 17. To match the tested donor runtime, run:

    ./gradlew --no-daemon clean build reobfJar -Pmekanism_version=10.4.16.80

On Windows use `gradlew.bat`. Keep the existing dependency defaults otherwise unchanged.

The build, reobfuscation, packaged-license inspection, resource comparison and class comparison have passed. CI is isolated on `ci/infusion-v5.2-83126a5`; its workflow is not part of this visual patch. The follow-up commit updates documentation and adds the preview only, so the built Java sources and packaged resources remain unchanged. No release is published by this change.

## Before / after

![Original 0.1.0 and V5.2, front and rear views](images/infusion-converter-before-after.png)

Left: original 0.1.0 JAR. Right: verified V5.2 CI JAR. Both use Mekanism 1.20.1-10.4.16.80 resources where referenced. The preview renders the inactive model from packaged resources with equal framing and lighting; it is not evidence of runtime lighting, animation, crafting or persistence.
