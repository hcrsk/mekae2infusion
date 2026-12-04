## AI-assisted contribution and V5.3 update

**Human-led, AI-assisted.** OpenAI ChatGPT/Codex assisted implementation, analysis, documentation and CI. The account owner directed requirements/design and personally tested in game. This update is performed by the AI assistant with the owner's explicit authorization.

V5.3 adds `noOcclusion()` in `ModBlocks.java` (feba8d477c984cbdd6896586efe5f51b821cf33a), fixing missing adjacent opaque faces through the non-cubic model. Collision is unchanged. This supersedes the original resource-only scope below: Java now has this one-line rendering-property change; persistence remains separate.

The owner tested V5.4 (V5.3 plus persistence) and reports correct occlusion after world reload, repeated removal/placement of several machines, retained upgrades and working AE2 autocrafting. Combined V5.4 CI passed: https://github.com/hcrsk/mekae2infusion/actions/runs/47283765688. Its two server tests each perform eight break/place cycles; this is combined-build evidence, not a fresh build of the final visual-only PR head. Original V5.2 evidence is retained below as historical evidence.

---

