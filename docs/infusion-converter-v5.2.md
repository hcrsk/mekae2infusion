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
- Local Minecraft screenshots 2026-12-02_11.28.10.png, 11.28.15.png, 11.28.18.png, 11.28.22.png and 11.28.25.png were inspected. Front/side and rear-port views are usable as visual evidence with captions; HUD and waypoints are visible. They do not prove active switching, crafting or persistence.
- Gradle build: BLOCKED before compilation. Java 17 is present. Gradle 8.8 distribution download failed with UnknownHostException in the restricted attempt and IOException: Access is denied in the elevated attempt. No Gradle-built candidate or successful build is claimed.
- The original machine-specific Linux JDK path was removed from gradle.properties so Java 17 can be selected normally on Windows and Linux.

## Build and publication gate

Use JDK 17. To match the tested donor runtime, run:

    ./gradlew --no-daemon build -Pmekanism_version=10.4.16.80

On Windows use gradlew.bat. Keep the existing dependency defaults otherwise unchanged. A successful reobfJar/build, packaged-license inspection, resource comparison against the tested V5.2 JAR, and verification of any rebuilt class differences are required before publishing the PR or a release. The supplied test JAR is a resource-patched original, not a Gradle build produced here.

No PR or release has been published by this release-engineering step. main must remain unchanged.
