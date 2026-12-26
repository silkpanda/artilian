package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.bestiary.BestiaryCatalog;
import com.silkpanda.artilian.boss.BlackoutEntity;
import com.silkpanda.artilian.boss.BossAltarBlockEntity;
import com.silkpanda.artilian.boss.BossSummonItem;
import com.silkpanda.artilian.boss.SpindleEntity;
import com.silkpanda.artilian.boss.TelegraphedAttack;
import com.silkpanda.artilian.enemy.ScreamerEntity;
import com.silkpanda.artilian.enemy.SeraphEntity;
import com.silkpanda.artilian.enemy.ThunderboltEntity;
import com.silkpanda.artilian.pet.NightLionEntity;
import com.silkpanda.artilian.pet.NightWeaverEntity;
import com.silkpanda.artilian.pet.PetElement;
import com.silkpanda.artilian.pet.PetEvolution;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.pet.PetSignatureAbilities;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Phase 11 Stages 3 & 4: Dark Sky Pets, Evolutions, Enemies, The Spindle stalking mini-boss,
 * The Blackout final boss, assets, loot, recipes, and P11-02 kid-safety checks.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class DarkSkyCreaturesAndBossesGameTests {

    @GameTest(template = "empty")
    public static void darkSkyPetsCaptureEvolveAndTriggerKidSafeSignatures(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer owner = helper.makeMockServerPlayerInLevel();
        owner.moveTo(helper.absolutePos(new BlockPos(2, 2, 2)), 0.0F, 0.0F);
        ServerPlayer bystander = helper.makeMockServerPlayerInLevel();
        bystander.moveTo(helper.absolutePos(new BlockPos(4, 2, 2)), 0.0F, 0.0F);

        NightLionEntity lion = ArtilianEntities.NIGHT_LION.get().create(level);
        NightWeaverEntity weaver = ArtilianEntities.NIGHT_WEAVER.get().create(level);
        Zombie hostile = EntityType.ZOMBIE.create(level);
        helper.assertTrue(lion != null && weaver != null && hostile != null, "Failed to instantiate pets or zombie");

        lion.moveTo(helper.absolutePos(new BlockPos(3, 2, 3)), 0.0F, 0.0F);
        weaver.moveTo(helper.absolutePos(new BlockPos(3, 2, 4)), 0.0F, 0.0F);
        hostile.moveTo(helper.absolutePos(new BlockPos(3, 2, 3)), 0.0F, 0.0F);
        lion.setOwner(owner);
        weaver.setOwner(owner);
        level.addFreshEntity(lion);
        level.addFreshEntity(weaver);
        level.addFreshEntity(hostile);

        helper.assertTrue(lion.getPrimaryElement() == PetElement.SHADOW, "Night Lion primary element must be SHADOW");
        helper.assertTrue(lion.getSecondaryElement().orElse(null) == PetElement.ELECTRIC, "Night Lion secondary must be ELECTRIC");
        helper.assertTrue(weaver.getPrimaryElement() == PetElement.SHADOW, "Night Weaver primary element must be SHADOW");
        helper.assertTrue(weaver.getSecondaryElement().orElse(null) == PetElement.NATURE, "Night Weaver secondary must be NATURE");

        helper.assertTrue(PetEvolution.canSpeciesEvolve(lion.getType()), "Night Lion must be evolvable");
        helper.assertTrue(PetEvolution.canSpeciesEvolve(weaver.getType()), "Night Weaver must be evolvable");
        helper.assertTrue("signature.artilian.night_lion".equals(PetSignatureAbilities.getSignatureKey(lion)),
                "Night Lion must have unique signature key");
        helper.assertTrue("signature.artilian.night_weaver".equals(PetSignatureAbilities.getSignatureKey(weaver)),
                "Night Weaver must have unique signature key");

        // Trigger both signatures against the hostile; bystander and sibling pet must remain untouched.
        float bystanderHp = bystander.getHealth();
        float lionHp = lion.getHealth();
        float weaverHp = weaver.getHealth();
        PetSignatureAbilities.triggerSignature(lion, hostile, level);
        PetSignatureAbilities.triggerSignature(weaver, hostile, level);

        helper.assertTrue(hostile.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Night Weaver snare must slow hostile");
        helper.assertTrue(hostile.hasEffect(MobEffects.WEAKNESS), "Night Lion pounce must weaken hostile");
        helper.assertFalse(bystander.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Night Weaver must never snare players");
        helper.assertFalse(bystander.hasEffect(MobEffects.WEAKNESS), "Night Lion must never weaken players");
        helper.assertTrue(bystander.getHealth() == bystanderHp, "Bystander player must take no signature damage");
        helper.assertTrue(lion.getHealth() == lionHp && weaver.getHealth() == weaverHp,
                "Pets must never damage each other with AoE signatures");

        // Verify evolution stat upgrade applies cleanly.
        lion.setPetLevel(PetEvolution.MIN_EVOLUTION_LEVEL);
        lion.setFriendship(PetEvolution.MIN_EVOLUTION_FRIENDSHIP);
        double baseHp = lion.getMaxHealth();
        lion.setEvolved(true);
        PetEvolution.applyEvolutionModifiers(lion);
        helper.assertTrue(lion.getMaxHealth() > baseHp, "Evolved Night Lion must gain health bonus");

        // Verify non-lethal fainting default remains enabled.
        helper.assertTrue(PetService.isNonLethalFaintingEnabled(), "Non-lethal pet fainting must stay enabled");

        lion.discard();
        weaver.discard();
        hostile.discard();
        helper.succeed();
    }

    @GameTest(template = "structure_arena", timeoutTicks = 120)
    public static void darkSkyEnemiesBehaviorsAndScreamerTransform(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer target = CustomTntGameTests.spawnSurvivalPlayer(
                helper, "darksky-enemy-target", new Vec3(5.5, 1.0, 5.5));

        ThunderboltEntity bolt = ArtilianEntities.THUNDERBOLT.get().create(level);
        ScreamerEntity screamer = ArtilianEntities.SCREAMER.get().create(level);
        SeraphEntity seraph = ArtilianEntities.SERAPH.get().create(level);
        helper.assertTrue(bolt != null && screamer != null && seraph != null, "Failed to create Dark Sky enemies");

        helper.assertTrue(bolt.getType().is(ArtilianTags.EntityTypes.DARK_SKY_ENEMIES), "Thunderbolt tag missing");
        helper.assertTrue(screamer.getType().is(ArtilianTags.EntityTypes.DARK_SKY_ENEMIES), "Screamer tag missing");
        helper.assertTrue(seraph.getType().is(ArtilianTags.EntityTypes.DARK_SKY_ENEMIES), "Seraph tag missing");

        bolt.setNoAi(true);
        screamer.setNoAi(true);
        seraph.setNoAi(true);
        bolt.moveTo(helper.absoluteVec(new Vec3(7.5, 1.0, 5.5)));
        screamer.moveTo(helper.absoluteVec(new Vec3(6.5, 1.0, 7.5)));
        seraph.moveTo(helper.absoluteVec(new Vec3(5.5, 1.0, 7.5)));
        level.addFreshEntity(bolt);
        level.addFreshEntity(screamer);
        level.addFreshEntity(seraph);

        helper.runAfterDelay(61, () -> {
            // Thunderbolt ranged bolt hits valid target and respects creative/spectator safety.
            float beforeBolt = target.getHealth();
            helper.assertTrue(bolt.fireLightningBolt(level, target), "Thunderbolt must hit survival target");
            helper.assertTrue(target.getHealth() < beforeBolt, "Thunderbolt bolt must deal damage");
            ServerPlayer creative = helper.makeMockServerPlayerInLevel();
            helper.assertFalse(bolt.fireLightningBolt(level, creative), "Thunderbolt must ignore creative players");

            // Screamer starts nice, refuses melee while nice, transitions over 32 ticks, then screams.
            helper.assertTrue(screamer.getForm() == ScreamerEntity.FORM_NICE, "Screamer must start in NICE form");
            helper.assertFalse(screamer.doHurtTarget(target), "Nice Screamer must not attack");
            screamer.setNoAi(false);
            screamer.triggerTransform();
            helper.assertTrue(screamer.isChanging(), "Screamer must enter CHANGING state");
            for (int i = 0; i < ScreamerEntity.CHANGE_DURATION_TICKS; i++) {
                screamer.tick();
            }
            helper.assertTrue(screamer.isScreaming(), "Screamer must enter SCREAMING form after 32 ticks");

            // Seraph shockwave hits valid target inside 5.5 blocks and grants Darkness.
            seraph.setTarget(target);
            int hits = seraph.triggerRadiantShockwave(level);
            helper.assertTrue(hits >= 1, "Seraph shockwave must hit nearby survival player");
            helper.assertTrue(target.hasEffect(MobEffects.DARKNESS), "Seraph shockwave must apply Darkness");

            bolt.discard();
            screamer.discard();
            seraph.discard();
            CustomTntGameTests.removeTestPlayer(level, target);
            helper.succeed();
        });
    }

    @GameTest(template = "structure_arena")
    public static void spindleStalkingHidesBossBarAndRevealsOnThirdVanish(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(
                helper, "spindle-watcher", new Vec3(9.5, 1.0, 9.5));

        SpindleEntity spindle = ArtilianEntities.SPINDLE.get().create(level);
        helper.assertTrue(spindle != null, "Failed to create SpindleEntity");
        spindle.moveTo(helper.absoluteVec(new Vec3(9.5, 1.0, 15.5)));
        level.addFreshEntity(spindle);
        spindle.startStalking();

        helper.assertTrue(spindle.isStalking(), "Spindle must enter stalking mode");
        helper.assertFalse(spindle.isInBossBarRange(player), "Boss bar MUST stay hidden while Spindle is stalking");

        // Simulate watching Spindle straight-on through 3 vanish cycles.
        for (int vanish = 1; vanish <= SpindleEntity.VANISHES_BEFORE_FIGHT; vanish++) {
            // Re-aim player directly at Spindle's eye height.
            Vec3 eyeTo = spindle.position().add(0.0, spindle.getEyeHeight() * 0.85, 0.0).subtract(player.getEyePosition());
            double horiz = Math.hypot(eyeTo.x, eyeTo.z);
            float yaw = (float) (Math.toDegrees(Math.atan2(-eyeTo.x, eyeTo.z)));
            float pitch = (float) (-Math.toDegrees(Math.atan2(eyeTo.y, horiz)));
            player.setYRot(yaw);
            player.setXRot(pitch);
            player.setYHeadRot(yaw);
            player.yRotO = yaw;
            player.xRotO = pitch;

            Vec3 look = player.getViewVector(1.0F).normalize();
            double dot = look.dot(eyeTo.normalize());
            helper.assertTrue(spindle.isLookedAtBy(player),
                    "Player aimed at Spindle must register as looking (dot=" + dot
                            + ", alive=" + player.isAlive()
                            + ", spec=" + player.isSpectator()
                            + ", los=" + player.hasLineOfSight(spindle)
                            + ", dist=" + Math.sqrt(spindle.distanceToSqr(player)) + ")");
            for (int t = 0; t < SpindleEntity.STARE_TRIGGER_TICKS + SpindleEntity.VANISH_DURATION_TICKS; t++) {
                spindle.tickStalking(level);
            }
            helper.assertTrue(spindle.getVanishCount() == vanish,
                    "Expected vanish count " + vanish + ", got " + spindle.getVanishCount());
        }

        helper.assertTrue(spindle.getStalkState() == SpindleEntity.STATE_REVEALING,
                "Spindle must start REVEALING on the 3rd vanish");
        helper.assertFalse(spindle.isStalking(), "Spindle must no longer be stalking once revealed");
        helper.assertTrue(spindle.isInBossBarRange(player), "Boss bar must appear once Spindle reveals itself");

        for (int t = 0; t < SpindleEntity.REVEAL_DURATION_TICKS; t++) {
            spindle.tickStalking(level);
        }
        helper.assertTrue(spindle.getStalkState() == SpindleEntity.STATE_FIGHTING,
                "Spindle must transition to FIGHTING after reveal clip");

        spindle.discard();
        CustomTntGameTests.removeTestPlayer(level, player);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p11_02_darkSkyBossesAltarSummonTelegraphsPhaseTwoAndZeroGriefing(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BlockPos altarPos = helper.absolutePos(new BlockPos(4, 2, 4));
        BlockPos markerBlockPos = altarPos.offset(1, 0, 0);
        level.setBlockAndUpdate(markerBlockPos, Blocks.GLASS.defaultBlockState());
        level.setBlockAndUpdate(altarPos, ArtilianBlocks.BOSS_ALTAR.get().defaultBlockState());
        BossAltarBlockEntity altar = (BossAltarBlockEntity) level.getBlockEntity(altarPos);
        helper.assertTrue(altar != null, "Missing BossAltarBlockEntity");

        // Summon Spindle via Spindle Effigy on Boss Altar
        ItemStack effigy = new ItemStack(ArtilianItems.SPINDLE_EFFIGY.get());
        helper.assertTrue(altar.trySummon(level, player, effigy, (BossSummonItem) ArtilianItems.SPINDLE_EFFIGY.get()),
                "Spindle Effigy must summon Spindle on Boss Altar");
        for (int i = 0; i < BossAltarBlockEntity.COUNTDOWN_TICKS; i++) {
            BossAltarBlockEntity.serverTick(level, altarPos, level.getBlockState(altarPos), altar);
        }
        List<SpindleEntity> spawnedSpindles = level.getEntitiesOfClass(
                SpindleEntity.class, new net.minecraft.world.phys.AABB(altarPos).inflate(5.0));
        helper.assertTrue(spawnedSpindles.size() == 1, "Altar must spawn exactly 1 Spindle");
        SpindleEntity spindle = spawnedSpindles.get(0);
        helper.assertTrue(spindle.getType().is(ArtilianTags.EntityTypes.BOSSES), "Spindle must be in BOSSES tag");
        helper.assertFalse(spindle.isStalking(), "Altar-summoned Spindle must start revealing/fighting immediately");
        spindle.discard();

        // Summon Blackout via Blackout Core on Boss Altar
        ItemStack core = new ItemStack(ArtilianItems.BLACKOUT_CORE.get());
        helper.assertTrue(altar.trySummon(level, player, core, (BossSummonItem) ArtilianItems.BLACKOUT_CORE.get()),
                "Blackout Core must summon Blackout on Boss Altar");
        for (int i = 0; i < BossAltarBlockEntity.COUNTDOWN_TICKS; i++) {
            BossAltarBlockEntity.serverTick(level, altarPos, level.getBlockState(altarPos), altar);
        }
        List<BlackoutEntity> spawnedBlackouts = level.getEntitiesOfClass(
                BlackoutEntity.class, new net.minecraft.world.phys.AABB(altarPos).inflate(5.0));
        helper.assertTrue(spawnedBlackouts.size() == 1, "Altar must spawn exactly 1 Blackout");
        BlackoutEntity blackout = spawnedBlackouts.get(0);
        helper.assertTrue(blackout.getType().is(ArtilianTags.EntityTypes.BOSSES), "Blackout must be in BOSSES tag");

        // All telegraphs must meet >= 30 tick kid-safe windup minimum
        for (TelegraphedAttack atk : List.of(
                SpindleEntity.MANTIS_CLEAVE, SpindleEntity.HOLLOW_SHRIEK, SpindleEntity.RIBCAGE_SNARE,
                BlackoutEntity.FIST_CATACLYSM, BlackoutEntity.STORM_SURGE,
                BlackoutEntity.FIFTH_ARM_SCORPION_STRIKE, BlackoutEntity.BLACKOUT_TEMPEST)) {
            helper.assertTrue(atk.windupTicks() >= 30,
                    "Boss telegraph " + atk.id() + " windup < 30 ticks: " + atk.windupTicks());
        }

        // Phase 2 Uncovered triggers at <= 50% HP and shifts boss bar to RED
        helper.assertFalse(blackout.isUncovered(), "Blackout must start covered in Phase 1");
        blackout.setHealth(blackout.getMaxHealth() * 0.45F);
        blackout.checkUncovered();
        helper.assertTrue(blackout.isUncovered(), "Blackout must uncover fifth arm at <= 50% HP");
        helper.assertTrue(blackout.getBossEvent().getColor() == BossEvent.BossBarColor.RED,
                "Uncovered Blackout boss bar must shift to RED");

        // Zero block griefing: marker glass block beside altar remains untouched
        helper.assertTrue(level.getBlockState(markerBlockPos).is(Blocks.GLASS),
                "EXPLOITED P11-02: Boss summon or Phase 2 destroyed nearby block");

        blackout.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void darkSkyAssetsLangRecipesLootAndBestiaryComplete(GameTestHelper helper) {
        ClassLoader cl = DarkSkyCreaturesAndBossesGameTests.class.getClassLoader();
        for (String id : List.of(
                "night_lion", "night_lion_evolved",
                "night_weaver", "night_weaver_evolved",
                "thunderbolt", "screamer_nice", "screamer_mad",
                "seraph", "spindle", "blackout")) {
            assertResource(helper, cl, "assets/artilian/geo/entity/" + id + ".geo.json");
            assertResource(helper, cl, "assets/artilian/animations/entity/" + id + ".animation.json");
            assertResource(helper, cl, "assets/artilian/textures/entity/" + id + ".png");
            assertResource(helper, cl, "assets/artilian/textures/entity/" + id + "_glowmask.png");
        }
        for (String itemTex : List.of("spindle_effigy", "spindle_trophy", "blackout_core", "blackout_trophy")) {
            assertResource(helper, cl, "assets/artilian/textures/item/" + itemTex + ".png");
            assertResource(helper, cl, "assets/artilian/models/item/" + itemTex + ".json");
        }
        for (String recipe : List.of("spindle_effigy", "blackout_core")) {
            assertResource(helper, cl, "data/artilian/recipe/" + recipe + ".json");
        }
        for (String mob : List.of("thunderbolt", "screamer", "seraph", "spindle", "blackout")) {
            assertResource(helper, cl, "data/artilian/loot_table/entities/" + mob + ".json");
        }

        JsonObject lang;
        try (InputStream stream = cl.getResourceAsStream("assets/artilian/lang/en_us.json")) {
            helper.assertTrue(stream != null, "Missing en_us.json");
            lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            helper.fail("Failed reading en_us.json: " + e.getMessage());
            return;
        }
        for (String id : List.of("night_lion", "night_weaver", "thunderbolt", "screamer", "seraph", "spindle", "blackout")) {
            helper.assertTrue(BestiaryCatalog.byId(ArtilianMod.id(id)).isPresent(), "Missing Bestiary entry: " + id);
            helper.assertTrue(lang.has("entity.artilian." + id), "Missing entity lang key: " + id);
        }
        helper.succeed();
    }

    private static void assertResource(GameTestHelper helper, ClassLoader cl, String path) {
        try (InputStream s = cl.getResourceAsStream(path)) {
            helper.assertTrue(s != null, "Missing resource: " + path);
        } catch (IOException e) {
            helper.fail("Error checking resource " + path + ": " + e.getMessage());
        }
    }
}
