# Developing Wither Rose Gold Supplements

Wither, Deep and Creaking Rose Gold in one mod (id `witherrosegold`). Deep and Creaking were separate mods
(`deeprosegold`, `creakingrosegold`) until 2.0.0; their item names stayed the same, only the namespace changed.

## Layout

Same as RGE: one branch per Minecraft version, each with a `neoforge/` and a `fabric/` folder.

| Branch | Minecraft | NeoForge | Fabric API | Java |
|---|---|---|---|---|
| `mc/1.21.11` | 1.21.11 | 21.11.48 | 0.141.6 | 21 |
| `mc/26.1` | 26.1.2 | 26.1.2.125 | 0.155.3 | 25 |
| `mc/26.2` | 26.2 | 26.2.0.66 | 0.161.0 | 25 |
| `mc/26.3` | 26.3 | 26.3.0.100 | 0.165.2 | 25 |
| `mc/26.4` | 26.4 and 26.4.1 (built on 26.4.1) | 26.4.1.4-beta | 0.170.0 | 25 |

```
neoforge/ or fabric/
  src/main/java/net/igobyjake/witherrosegold/
    witherrosegold.java          mod entry point (+ NeoForge damage events / Fabric AFTER_DAMAGE)
    witherrosegoldclient.java    renders the thrown piezoshard
    item/        ModItems (Wither), DeepItems, CreakingItems, ModArmorMaterials, ModToolTiers, BlastToolItem, RoseHoeItem, RoseSlash (when the sword fires), EchoBowItem (Deep Rose Bow), EchoSwordItem (+ effect/EchoCharge, client/EchoChargeProperty: the sheen), EchoPickaxeItem (+ client/EchoPing, EchoPingRenderer, OreColors: the ore ping), ModComponents, PiezoshardItem, creative tab
    resourcepacks/wooden_handles (resources): optional pack, off by default; run tools/gen_wooden_handles.py again after repainting a tool
    item/SetShieldItem, effect/ShieldBlast, client/SupplementShieldRenderer: the shields
    item/ModTrimMaterials: the ingots as armor trims; palettes, icons and data files come from tools/gen_trims.py
    entity/      ModEntities, PiezoshardEntity (the grenade), RoseSlashEntity (the sword's petal slash; drawn by client/RoseSlashRenderer, a copy of Quicreate's sword beam made of petals); the warden's rings of bow and sword are EchoBowItem.ring/rings, vanilla particles only
    effect/      SetBonus         - who wears which set, for all three; the label effects   (same file on both loaders)
                 FullSetEffects   - Wither Rosey: blast protection + zap
                 SonicCounter     - Deepsight: the sonic boom     Deflect - Creaky: hits that do nothing
                 ModEffects       - effects and potions (Deep Vision, Creaking)
    client/      CrystalArmor (armor shine), PulloutShine (tool shine), Echolocation (Deepsight), SneakCreak (Creaky)
    util/        BlastMining      - the 3x3 blast                (same file on both loaders)
                 RoseHoeing       - the hoe's 3x3 tilling and harvesting
                 ModTags
    (Fabric) witherrosegold.java also adds the template to the wither's drops with LootTableEvents.MODIFY
    mixin/       BowZoomMixin (drawing the Deep Rose Bow zooms in), EntityGlowMixin, ServerPlayerSwingMixin (the sword's swing); (Fabric only) LivingEntityMixin - hooks blast protection; Fabric API has no "change damage" event
  src/main/resources/            recipes, tags, models, lang... plain JSON, same on both loaders
                                 (NeoForge also has data/witherrosegold/loot_modifiers/wither_template.json:
                                 "when the wither's loot is rolled, also roll entities/wither_bonus")
  src/gametest/                  automated in-game tests (docs/TESTING.md)
  libs/                          put the RGE jar here to run the game (not committed)
```

Unlike RGE there is no datagen: the resources are plain hand-written JSON (identical on both loaders),
which made porting much simpler.

## Running it from the source

WRG's code doesn't use RGE's classes (only its item names, in recipes), so it compiles without RGE.
To **run** it (`runClient`, `runServer`, GameTests) the RGE jar for the same loader + Minecraft version has
to be in `<loader>/libs/`. `build-all.ps1` does that for you from RGE's `jars` folder; CI builds RGE from
the same-named branch of the RGE repo.

Settings files: NeoForge `config/witherrosegold-local.toml`, Fabric `config/witherrosegold.json`.
Automated in-game tests: `docs/TESTING.md`.
