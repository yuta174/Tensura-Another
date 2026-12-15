package com.vance.tensura_another.verification;
import com.vance.tensura_another.TensuraAnother;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@Mod("skillprobe")
@EventBusSubscriber(modid="skillprobe")
public class SkillProbe {
    public SkillProbe() {}
    static void check(boolean pass, String message) {
        if (!pass) throw new AssertionError(message);
        System.out.println("SKILL-PASS " + message);
    }
    private static void cast(net.minecraft.world.entity.LivingEntity entity,int mode,String key,int option) {
        var ultimate=TensuraAnother.AMATSU.get();
        var skills=SkillAPI.getSkillsFrom(entity);
        var instance=skills.getSkill(ultimate).orElseThrow();
        instance.getOrCreateTag().putInt(key,option);
        instance.setCoolDown(0,mode);
        TensuraStorages.getAbilityFrom(entity).setAbilitySlot(0,ultimate,mode);
        skills.startHoldSkill(ultimate.getRegistryName(),0,mode);
    }
    private static boolean rises(net.minecraft.world.entity.LivingEntity target) {
        target.setDeltaMovement(0,0,0);
        com.vance.tensura_another.RuntimeLaws.gravity(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(target));
        return target.getDeltaMovement().y>0;
    }
    private static void verifyMotorRoutes(net.minecraft.server.level.ServerLevel level) {
        var source = EntityType.ZOMBIE.create(level);
        var mob = EntityType.ZOMBIE.create(level);
        for (int x = 8; x <= 14; x++) {
            for (int z = 0; z <= 15; z++) {
                level.setBlockAndUpdate(new net.minecraft.core.BlockPos(x, 89, z),
                    net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            }
        }
        source.moveTo(11.5, 90, 3.5, 0, 0);
        mob.moveTo(11.5, 90, 7.5, 180, 0);
        level.addFreshEntity(source);
        level.addFreshEntity(mob);
        mob.setOnGround(true);
        mob.setTarget(source);
        source.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(500000);
        TensuraStorages.getExistenceFrom(source).setMagicule(500000);
        var skill = TensuraAnother.SAKANADE.get();
        var skills = SkillAPI.getSkillsFrom(source);
        check(skills.learnSkill(skill), "motor route caster learns Sakanade");
        var instance = skills.getSkill(skill).orElseThrow();
        TensuraStorages.getAbilityFrom(source).setAbilitySlot(0, skill, 0);
        source.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, mob.getEyePosition());
        var navigation = mob.getNavigation();
        check(navigation.moveTo(11.5, 90, 3.5, 1), "native navigation can approach the target on the test platform");
        var original = navigation.getPath();
        skills.startHoldSkill(skill.getRegistryName(), 0, 0);
        System.out.println("ROUTE effect="+mob.hasEffect(TensuraAnother.SENSE)+" samePath="+(navigation.getPath()==original)+" mastery="+instance.getMastery()+" funds="+TensuraStorages.getExistenceFrom(source).getMagicule());
        check(mob.hasEffect(TensuraAnother.SENSE) && navigation.getPath() == original,
            "Visual inversion does not interrupt the mob's original route");
        mob.removeEffect(TensuraAnother.SENSE);
        instance.setCoolDown(0, 0);
        instance.getOrCreateTag().putInt("sensory", 1);
        skills.startHoldSkill(skill.getRegistryName(), 0, 0);
        check(mob.hasEffect(TensuraAnother.SENSE), "native Motor cast reaches the mob");
        mob.tickCount = 5;
        var pulse = new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(mob);
        com.vance.tensura_another.Perception.movement(pulse);
        var retreat = navigation.getPath();
        check(retreat != null && retreat != original && retreat.getTarget().getZ() > mob.getZ(),
            "Motor sends the mob away from its real target");
        mob.removeEffect(TensuraAnother.SENSE);
        com.vance.tensura_another.Perception.movement(pulse);
        check(navigation.getPath() == null && mob.getTarget() == source, "Motor removal clears its route and preserves target identity");
        mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(TensuraAnother.SENSE, 60, 1), source);
        com.vance.tensura_another.Perception.movement(pulse);
        check(navigation.getPath() != null && navigation.moveTo(11.5, 90, 3.5, 1),
            "AI can replace the retreat with a legitimate newer route");
        var replacement = navigation.getPath();
        mob.removeEffect(TensuraAnother.SENSE);
        com.vance.tensura_another.Perception.movement(pulse);
        check(navigation.getPath() == replacement, "cleanup preserves the newer native route");
        mob.discard();
        source.discard();
    }

    private static boolean restartDone;
    @SubscribeEvent public static void restart(net.neoforged.neoforge.event.tick.ServerTickEvent.Post tick) {
        String phase=System.getProperty("inversion.restart","");
        if(phase.isEmpty() || restartDone || tick.getServer().getTickCount()%10!=0 || tick.getServer().getTickCount()<40) return;
        var level=tick.getServer().overworld();
        var box=new net.minecraft.world.phys.AABB(0,180,0,16,240,16);
        var mob=EntityType.COW;
        if(phase.equals("write")) {
            var owner=mob.create(level);var target=mob.create(level);
            owner.moveTo(4,210,4);target.moveTo(5,210,4);
            for(var e:java.util.List.of(owner,target)) {
                e.setNoAi(true);e.setPersistenceRequired();level.addFreshEntity(e);
            }
            owner.addTag("inversion_restart_owner");target.addTag("inversion_restart_target");
            owner.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
            TensuraStorages.getExistenceFrom(owner).setMagicule(1500000);
            SkillAPI.getSkillsFrom(owner).learnSkill(TensuraAnother.AMATSU.get());
            var learner=SkillAPI.getSkillsFrom(target);
            var precursor=TensuraAnother.SAKANADE.get();
            target.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(500000);
            TensuraStorages.getExistenceFrom(target).setMagicule(500000);
            check(learner.learnSkill(precursor),"persistence fixture learns Sakanade");
            var learnedPrecursor=learner.getSkill(precursor).orElseThrow();
            var victim=EntityType.ZOMBIE.create(level);
            victim.setNoAi(true); victim.moveTo(5,210,9);level.addFreshEntity(victim);
            target.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,victim.getEyePosition());
            TensuraStorages.getAbilityFrom(target).setAbilitySlot(0,precursor,0);
            check(learnedPrecursor.getMastery()==0 && learner.startHoldSkill(precursor.getRegistryName(),0,0)
                && victim.hasEffect(TensuraAnother.SENSE) && learnedPrecursor.getMastery()==1,
                "mob earns one native Sakanade point before restart");
            victim.discard();
            cast(owner,5,"world",2);
            com.vance.tensura_another.RuntimeLaws.update(tick);
            check(rises(target),"before restart the identified target has active Gravity");
            owner.setNoGravity(true);target.setNoGravity(true);target.setDeltaMovement(0,0,0);
        } else {
            var cows=level.getEntitiesOfClass(net.minecraft.world.entity.animal.Cow.class,box);
            var owner=cows.stream().filter(e->e.getTags().contains("inversion_restart_owner")).findFirst().orElse(null);
            var target=cows.stream().filter(e->e.getTags().contains("inversion_restart_target")).findFirst().orElse(null);
            if(owner==null || target==null) return;
            check(SkillAPI.getSkillsFrom(owner).getSkill(TensuraAnother.AMATSU.get()).isPresent(),"native Ultimate persists across process restart");
            check(SkillAPI.getSkillsFrom(target).getSkill(TensuraAnother.SAKANADE.get()).orElseThrow().getMastery()==1,
                "saved mob retains one earned Sakanade point through process restart");
            target.setNoGravity(false);
            check(!rises(target),"reloaded field target has no stale Gravity");
            cast(owner,5,"world",2);com.vance.tensura_another.RuntimeLaws.update(tick);
            check(rises(target),"same saved controller can reopen field after restart");
        }
        restartDone=true;System.out.println("RESTART-DONE "+phase);
    }
    private static boolean ricochetDone;
    @SubscribeEvent public static void runRicochet(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) throws Exception {
        boolean asmodeus = Boolean.getBoolean("inversion.nightmareAsmodeus");
        boolean time = Boolean.getBoolean("inversion.nightmareTimeStop");
        if ((!asmodeus && !time && !Boolean.getBoolean("inversion.nightmareBouncingBullet")) || ricochetDone
                || event.getServer().getTickCount() < 40) return;
        ricochetDone = true;
        var level = event.getServer().overworld();
        if (time) verifyNightmareTimeStop(event);
        else if (asmodeus) verifyAsmodeusDrain(level);
        else if (Boolean.getBoolean("inversion.nightmareRicochetPvp")) verifyNightmareRicochetPvp(level);
        else verifyNightmareBouncingBullet(level);
        System.out.println("SKILL-PROBE-DONE");
    }

    private static void verifyWorldLoad(net.minecraft.server.level.ServerLevel level) {
        var ultimate = TensuraAnother.AMATSU.get();
        var server = level.getServer();
        var pulse = new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(() -> true, server);
        var anchor = EntityType.COW.create(level);
        var challenger = EntityType.COW.create(level);
        anchor.moveTo(4.5, 200, 4.5);
        challenger.moveTo(4.5, 200, 7.5);
        for (var actor : java.util.List.of(anchor, challenger)) {
            level.addFreshEntity(actor);
            actor.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
            TensuraStorages.getExistenceFrom(actor).setMagicule(3000000);
            check(SkillAPI.getSkillsFrom(actor).learnSkill(ultimate), "World claim fixture acquires Ultimate");
        }
        var claim = SkillAPI.getSkillsFrom(challenger).getSkill(ultimate).orElseThrow();
        claim.setMastery(claim.getMaxMastery());
        var anchorSkill = SkillAPI.getSkillsFrom(anchor).getSkill(ultimate).orElseThrow();
        anchorSkill.getOrCreateTag().putInt("world", 2);
        cast(anchor, 5, "law", 0);
        com.vance.tensura_another.RuntimeLaws.update(pulse);
        check(rises(challenger), "initial World membership reaches the claimant");
        var region = new io.github.manasmods.tensura.storage.restriction.template.WorldRestrictionInstance(
            anchor.blockPosition(), anchor.blockPosition(), level.dimension());
        region.addBannedAbility(ultimate, 5);
        var regions = TensuraStorages.getWorldRestrictionFrom(server.overworld());
        var account = TensuraStorages.getExistenceFrom(challenger);
        double reserve = account.getMagicule();
        regions.addRestriction("world_claim_probe", region);
        try {
            cast(challenger, 2, "authority", 1);
            check(account.getMagicule() == reserve && !rises(challenger),
                "World-banned anchor denies Hijack before the next field scan and without payment");
        } finally {
            regions.removeRestriction("world_claim_probe");
        }
        cast(challenger, 2, "authority", 1);
        check(account.getMagicule() == reserve - 150000 && !rises(challenger),
            "same native Hijack succeeds once World is allowed again");
        cast(challenger, 6, "release", 2);
        check(rises(challenger), "Release of claim restores original field targeting");
        cast(anchor, 6, "release", 6);
        check(!rises(challenger), "releasing the selected final law immediately closes the field");
        cast(anchor, 5, "law", 0);
        com.vance.tensura_another.RuntimeLaws.update(pulse);
        check(rises(challenger), "anchor can reopen a field after final-law release");
        challenger.discard();
        cast(anchor, 6, "release", 0);

        var residents = new java.util.ArrayList<LivingEntity>();
        var anchors = new java.util.ArrayList<LivingEntity>();
        anchors.add(anchor);
        try {
            anchorSkill.getOrCreateTag().putInt("radius", 3);
            for (int n = 0; n < 320; n++) {
                var cow = EntityType.COW.create(level);
                cow.moveTo((n % 16) + .5, 203 + n / 256, (n / 16 % 16) + .5);
                cow.setNoAi(true);
                level.addFreshEntity(cow);
                residents.add(cow);
            }
            cast(anchor, 5, "law", 0);
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            check(residents.stream().filter(SkillProbe::rises).count() == 256,
                "single radius-128 field enforces its 256-entity limit in a 320-mob crowd");
            for (int n = 1; n <= 32; n++) {
                var extra = EntityType.COW.create(level);
                extra.moveTo(5.5 + n % 4, 201, 5.5 + n / 4);
                extra.setNoAi(true);
                level.addFreshEntity(extra);
                extra.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
                var funds = TensuraStorages.getExistenceFrom(extra);
                funds.setMagicule(3000000);
                var extraSkills = SkillAPI.getSkillsFrom(extra);
                if (!extraSkills.learnSkill(ultimate)) throw new AssertionError("crowd caster acquisition");
                var stored = extraSkills.getSkill(ultimate).orElseThrow();
                stored.getOrCreateTag().putInt("world", 2);
                stored.getOrCreateTag().putInt("radius", 3);
                double before = funds.getMagicule();
                cast(extra, 5, "law", 0);
                if (funds.getMagicule() != before - (n == 32 ? 0 : 100000))
                    throw new AssertionError("wrong field allocation cost at active field index " + n);
                anchors.add(extra);
            }
            check(anchors.size() == 33, "32 active fields accept the normal cost and deny a 33rd for free");
            var samples = new long[100];
            for (int n = -20; n < samples.length; n++) {
                long start = System.nanoTime();
                com.vance.tensura_another.RuntimeLaws.update(pulse);
                if (n >= 0) samples[n] = System.nanoTime() - start;
            }
            java.util.Arrays.sort(samples);
            System.out.println("WORLD-LOAD 32 overlapping radius-128 fields, 320 test mobs, 20 warmups, "
                + "100 synchronous updates: median_ns=" + samples[49] + " p95_ns=" + samples[94]);
            check(residents.stream().anyMatch(SkillProbe::rises), "overlapping fields still apply Gravity with a full field budget");
            for (var owner : anchors) cast(owner, 6, "release", 0);
            check(residents.stream().noneMatch(SkillProbe::rises), "releasing all anchors disables all cached field memberships immediately");
        } finally {
            residents.forEach(LivingEntity::discard);
            anchors.forEach(LivingEntity::discard);
        }
    }

    private static void verifyPerceptionCost(net.minecraft.server.level.ServerLevel level) {
        var caster = EntityType.ZOMBIE.create(level);
        var target = EntityType.COW.create(level);
        caster.moveTo(5.5, 210, 5.5, 0, 0);
        target.moveTo(5.5, 210, 9.5, 180, 0);
        level.addFreshEntity(caster);
        level.addFreshEntity(target);
        caster.setNoAi(true);
        target.setNoAi(true);
        caster.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        var skills = SkillAPI.getSkillsFrom(caster);
        var unique = TensuraAnother.SAKANADE.get();
        var ultimate = TensuraAnother.AMATSU.get();
        var bank = TensuraStorages.getExistenceFrom(caster);
        caster.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
        bank.setMagicule(2000000);
        check(skills.learnSkill(unique) && skills.learnSkill(ultimate), "perception fixture acquires native Unique and Ultimate");
        var instance = skills.getSkill(unique).orElseThrow();
        var slots = TensuraStorages.getAbilityFrom(caster);
        double start = bank.getMagicule();
        double initialMastery = instance.getMastery();
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        var canceled = net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY;
        var callbackCount = new int[1];
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable> veto = event -> {
            if (event.getEntity() != target || !event.getEffectInstance().is(TensuraAnother.SENSE)) return;
            callbackCount[0]++;
            if (callbackCount[0] == 1) {
                bank.setMagicule(bank.getMagicule() - 123);
                unique.onPressed(instance, caster, 0, 0);
            }
            event.setResult(canceled);
        };
        slots.setAbilitySlot(0, unique, 0);
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.class, veto);
        try {
            skills.startHoldSkill(unique.getRegistryName(), 0, 0);
            check(callbackCount[0] == 1 && bank.getMagicule() == start - 123 && !target.hasEffect(TensuraAnother.SENSE)
                && instance.getMastery() == initialMastery,
                "Sakanade veto restores its cast debit, retains independent debit, and blocks recursive cast");
        } finally { bus.unregister(veto); }
        skills.startHoldSkill(unique.getRegistryName(), 0, 0);
        check(target.hasEffect(TensuraAnother.SENSE) && bank.getMagicule() == start - 5123,
            "Sakanade successful control applies Visual for one charge");
        target.removeEffect(TensuraAnother.SENSE);

        var targetSkills = SkillAPI.getSkillsFrom(target);
        check(targetSkills.learnSkill(ultimate), "perception control target owns intrinsic immunity");
        double immunityBalance = bank.getMagicule();
        cast(caster, 0, "perception", 4);
        check(bank.getMagicule() == immunityBalance && !target.hasEffect(TensuraAnother.SENSE)
            && !target.hasEffect(TensuraAnother.COGNITION), "Complete canceled by Inversion Immunity costs zero");
        targetSkills.forgetSkill(ultimate);

        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable> senseVeto = event -> {
            if (event.getEntity() == target && event.getEffectInstance().is(TensuraAnother.SENSE)) event.setResult(canceled);
        };
        target.setTarget(caster);
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.class, senseVeto);
        try {
            cast(caster, 0, "perception", 4);
            check(bank.getMagicule() == immunityBalance - 10000 && !target.hasEffect(TensuraAnother.SENSE)
                && target.hasEffect(TensuraAnother.COGNITION) && target.getTarget() == null,
                "partial Complete conversion spends once and applies Cognitive despite a Visual or Motor veto");
        } finally { bus.unregister(senseVeto); }
        caster.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        var cognition = target.getEffect(TensuraAnother.COGNITION);
        double existingBalance = bank.getMagicule();
        cast(caster, 0, "perception", 2);
        check(bank.getMagicule() == existingBalance && target.getEffect(TensuraAnother.COGNITION) == cognition,
            "a duplicate cast preserves the exact existing effect at zero extra cost");
        var removals = new int[1];
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove> releaseVeto = event -> {
            if (event.getEntity() != target || !event.getEffect().equals(TensuraAnother.COGNITION)) return;
            removals[0]++;
            if (removals[0] == 1) cast(caster, 6, "release", 4);
            event.setCanceled(true);
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove.class, releaseVeto);
        try {
            cast(caster, 6, "release", 4);
            check(removals[0] == 1 && target.getEffect(TensuraAnother.COGNITION) == cognition,
                "vetoed Release One keeps the tracked effect and bounds recursive removal");
        } finally { bus.unregister(releaseVeto); }
        cast(caster, 6, "release", 4);
        check(!target.hasEffect(TensuraAnother.COGNITION) && bank.getMagicule() == existingBalance,
            "retrying Release One after a veto removes the original effect without payment");

        cast(caster, 0, "perception", 0);
        var initialSense = target.getEffect(TensuraAnother.SENSE);
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove> replaceOnRemove = event -> {
            if (event.getEntity() == target && event.getEffect().equals(TensuraAnother.SENSE)) {
                target.forceAddEffect(new net.minecraft.world.effect.MobEffectInstance(TensuraAnother.SENSE, 240, 2), null);
            }
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove.class, replaceOnRemove);
        try {
            cast(caster, 6, "release", 3);
            var replacement = target.getEffect(TensuraAnother.SENSE);
            check(initialSense != null && replacement != null && replacement != initialSense && replacement.getAmplifier() == 2,
                "Release All preserves an independent replacement installed during the native callback");
        } finally { bus.unregister(replaceOnRemove); }
        target.removeEffect(TensuraAnother.SENSE);

        bank.setMagicule(1000);
        cast(caster, 0, "perception", 0);
        check(bank.getMagicule() == 1000 && !target.hasEffect(TensuraAnother.SENSE),
            "insufficient cash leaves the target and current magicules unchanged");
        bank.setMagicule(99_999_999_999d);
        check(bank.getMagicule() == Integer.MAX_VALUE, "large current magicule request reaches the observed native cap");
        cast(caster, 0, "perception", 0);
        check(bank.getMagicule() == Integer.MAX_VALUE - 5000d && target.hasEffect(TensuraAnother.SENSE),
            "successful perception at the native current magicule cap charges exactly 5000");
        cast(caster, 6, "release", 3);

        var rejectedAreaTarget = EntityType.ZOMBIE.create(level);
        rejectedAreaTarget.moveTo(6.5, 210, 7.5);
        rejectedAreaTarget.setNoAi(true);
        level.addFreshEntity(rejectedAreaTarget);
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable> areaVeto = event -> {
            if (event.getEntity() == rejectedAreaTarget && event.getEffectInstance().is(TensuraAnother.SENSE)) event.setResult(canceled);
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.class, areaVeto);
        try {
            caster.setYRot(180);
            double areaBalance = bank.getMagicule();
            cast(caster, 0, "perception", 0);
            var timer = nativeHold(caster, 0);
            while (timer.getDuration() <= 16 && timer.tick(skills, caster)) {
                // Exercise the native held callback through ManasCore's actual timer.
            }
            check(target.hasEffect(TensuraAnother.SENSE) && !rejectedAreaTarget.hasEffect(TensuraAnother.SENSE)
                && bank.getMagicule() == areaBalance - 5000, "held area cast charges only for the successful target");
        } finally {
            bus.unregister(areaVeto);
            rejectedAreaTarget.discard();
            target.discard();
            caster.discard();
        }
    }

    private static io.github.manasmods.manascore.skill.impl.TickingSkill nativeHold(LivingEntity caster, int mode) {
        return SkillAPI.getSkillsFrom(caster).getHeldSkills().stream()
            .filter(timer -> timer.matches(TensuraAnother.AMATSU.get(), mode)).findFirst().orElseThrow();
    }

    private static void verifyHeldVector(net.minecraft.server.level.ServerLevel level) throws ReflectiveOperationException {
        var player = ricochetPlayer(level, "VectorHolder");
        var attacker = EntityType.ZOMBIE.create(level);
        // ServerStarted can run before non-spawn chunks track entities.
        var spawnChunk = new net.minecraft.world.level.ChunkPos(level.getSharedSpawnPos());
        int x = spawnChunk.getBlockX(7);
        int z = spawnChunk.getBlockZ(7);
        for (int dz = 0; dz <= 6; dz++) {
            level.setBlockAndUpdate(new net.minecraft.core.BlockPos(x, 201, z + dz),
                    net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        }
        player.moveTo(x + .5, 200, z + .5);
        attacker.moveTo(x + .5, 200, z + 6.5);
        level.addFreshEntity(attacker);
        var ultimate = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(player);
        var funds = TensuraStorages.getExistenceFrom(player);
        player.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        funds.setMagicule(1000000);
        check(skills.learnSkill(ultimate), "held Vector player learns native Ultimate");
        var instance = skills.getSkill(ultimate).orElseThrow();
        var slots = TensuraStorages.getAbilityFrom(player);
        slots.setAbilitySlot(0, ultimate, 3);
        slots.setAbilitySlot(1, ultimate, 3);

        java.util.function.BiFunction<Double, Double, net.minecraft.world.entity.projectile.Arrow> arrow = (distance, speed) -> {
            var projectile = EntityType.ARROW.create(level);
            projectile.setPos(player.getX(), player.getY() + 1, player.getZ() + distance);
            projectile.setDeltaMovement(0, 0, speed);
            projectile.setOwner(attacker);
            level.addFreshEntity(projectile);
            return projectile;
        };

        double before = funds.getMagicule();
        check(skills.startHoldSkill(ultimate.getRegistryName(), 0, 3), "native Vector press starts hold with empty space");
        var timer = nativeHold(player, 3);
        var leaving = arrow.apply(1d, 1d);
        var incoming = arrow.apply(4d, -1d);
        check(timer.tick(skills, player) && funds.getMagicule() == before && incoming.getOwner() == attacker,
            "first held tick spends nothing and does not duplicate the immediate pulse");
        var area = player.getBoundingBox().inflate(16);
        var originalItems = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area)
                .stream().map(item -> item.getUUID()).collect(java.util.stream.Collectors.toSet());
        while (timer.getDuration() < 5) timer.tick(skills, player);
        check(funds.getMagicule() == before - 5000 && incoming.getOwner() == player && incoming.getDeltaMovement().z > 0
            && leaving.getOwner() == attacker && leaving.getDeltaMovement().z == 1,
            "held Vector redirects the approaching arrow and leaves the closer outbound arrow alone");
        var arrows = level.getEntitiesOfClass(net.minecraft.world.entity.projectile.Arrow.class, area);
        var items = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area);
        check(arrows.size() == 2 && arrows.contains(incoming) && arrows.contains(leaving)
                && items.stream().map(item -> item.getUUID()).collect(java.util.stream.Collectors.toSet()).equals(originalItems),
                "interception preserves both original arrows and creates no dropped item");
        incoming.discard();
        leaving.discard();
        var wall = new net.minecraft.core.BlockPos(x, 201, z + 2);
        level.setBlockAndUpdate(wall, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var hidden = arrow.apply(4d, -1d);
        while (timer.getDuration() < 9) timer.tick(skills, player);
        check(hidden.getOwner() == attacker && funds.getMagicule() == before - 5000,
            "solid terrain prevents the stance from intercepting through it");
        level.removeBlock(wall, false);
        while (timer.getDuration() < 13) timer.tick(skills, player);
        check(hidden.getOwner() == player && funds.getMagicule() == before - 10000,
            "same trajectory becomes eligible when the obstacle is removed");
        hidden.discard();

        slots.setAbilitySlot(0, ultimate, 0);
        var afterPage = arrow.apply(3d, -1d);
        check(!timer.tick(skills, player) && afterPage.getOwner() == attacker && funds.getMagicule() == before - 10000,
            "paging away invalidates the old native hold without redirect or payment");
        slots.setAbilitySlot(0, ultimate, 3);
        check(!timer.tick(skills, player), "paging back cannot revive the interrupted timer");
        afterPage.discard();

        instance.setCoolDown(0, 3);
        check(skills.startHoldSkill(ultimate.getRegistryName(), 1, 3), "second slot can open a new Vector hold");
        var fresh = nativeHold(player, 3);
        check(fresh != timer && fresh.getKeyNumber() == 1 && fresh.getDuration() == 0,
            "native timer is recreated for the new slot");
        skills.handleSkillRelease(instance, 0, 3, false);
        check(skills.getHeldSkills().contains(fresh) && fresh.tick(skills, player),
            "old slot release leaves the current held slot active");
        var afterRelease = arrow.apply(3d, -1d);
        skills.handleSkillRelease(instance, 1, 3, false);
        check(!skills.getHeldSkills().contains(fresh) && !fresh.tick(skills, player)
            && afterRelease.getOwner() == attacker && funds.getMagicule() == before - 10000,
            "release of the originating slot prevents any later modification or charge");
        afterRelease.discard();
        player.discard();
        attacker.discard();
    }

    @SubscribeEvent public static void start(ServerStartedEvent event) throws Exception {
        var level = event.getServer().overworld();
        if(System.getProperty("inversion.restart")!=null) { level.setChunkForced(0,0,true); return; }
        level.getChunk(0,0);
        if (Boolean.getBoolean("inversion.nightmareBouncingBullet") || Boolean.getBoolean("inversion.nightmareAsmodeus")
                || Boolean.getBoolean("inversion.nightmareTimeStop")) return;
        if (Boolean.getBoolean("inversion.gravityLift")) {
            var player=ricochetPlayer(level,"LiftControl");
            player.setNoGravity(false);
            player.moveTo(5,200,5);
            var skill=TensuraAnother.AMATSU.get();
            player.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
            var funds=TensuraStorages.getExistenceFrom(player);
            funds.setMagicule(1000000);
            var storage=SkillAPI.getSkillsFrom(player);
            check(storage.learnSkill(skill),"Gravity fixture native acquisition");
            var lev=net.minecraft.world.effect.MobEffects.LEVITATION;
            funds.setMagicule(24999);
            cast(player,1,"law",0);
            rises(player);
            check(!player.hasEffect(lev) && funds.getMagicule()==24999,"24999 does not pay or lift");
            funds.setMagicule(25000);
            cast(player,1,"law",0);
            check(funds.getMagicule()==0,"Gravity debits exactly 25000 before regeneration");
            check(!rises(player) && player.hasEffect(lev) && player.getEffect(lev).getAmplifier()==5,"native player pulse without a simultaneous velocity push");
            var original=player.getEffect(lev);
            rises(player);
            check(player.getEffect(lev)==original && funds.getMagicule()==0,"sustain reuses pulse without more payment");
            cast(player,6,"release",1); rises(player);
            check(!player.hasEffect(lev),"personal release removes the exact Gravity pulse");
            var foreign=new net.minecraft.world.effect.MobEffectInstance(lev,120,2);
            check(player.addEffect(foreign),"independent Levitation applied");
            funds.setMagicule(50000);cast(player,1,"law",0);rises(player);
            check(player.getEffect(lev)==foreign && foreign.getDuration()==120,"Gravity preserves independent Levitation");
            cast(player,6,"release",1);rises(player);
            check(player.getEffect(lev)==foreign,"release leaves independent Levitation intact");
            player.removeEffect(lev);cast(player,1,"law",0);rises(player);
            check(player.hasEffect(lev),"second funded Gravity pulse");
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(lev,150,7));
            cast(player,6,"release",1);rises(player);
            check(player.hasEffect(lev) && player.getEffect(lev).getAmplifier()==7,"release preserves stronger merged Levitation");
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.heldVector")) {
            verifyHeldVector(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.perceptionCost")) {
            verifyPerceptionCost(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.worldLoad")) {
            verifyWorldLoad(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.nightmareSeal")) {
            verifyNightmareSeal(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.realPlunder")) {
            verifyRealPlunder(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.arcaneDragonFreeze")) {
            verifyArcaneDragonFreeze(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.luminousDisintegration")) {
            verifyLuminousDisintegration(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.luminousEmbrace")) {
            verifyLuminousEmbrace(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.rangedBarrier")) {
            verifyPhysicalBarrier(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.tantalusHarvest")) {
            verifyTantalusHarvest(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.soulExecutions")) {
            verifyNightmareSoulExecutions(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.nativeDominate")) {
            verifyNativeDominate(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.syntheticMammon")) {
            verifySyntheticMammon(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        if (Boolean.getBoolean("inversion.syntheticMammonPvp")) {
            verifySyntheticMammonPvp(level);
            System.out.println("SKILL-PROBE-DONE");
            return;
        }
        verifyAntiSkillTouch(level);
        verifySuppressor(level);
        verifyMotorRoutes(level);
        var actor = EntityType.ZOMBIE.create(level);
        var foe = EntityType.ZOMBIE.create(level);
        actor.moveTo(1, 90, 1, 0, 0);
        foe.moveTo(1, 90, 5, 180, 0);
        level.addFreshEntity(actor);
        level.addFreshEntity(foe);
        var energy = TensuraStorages.getExistenceFrom(actor);
        actor.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(200000);
        energy.setMagicule(200000);
        var skills = SkillAPI.getSkillsFrom(actor);
        var s = TensuraAnother.SAKANADE.get();
        check(skills.learnSkill(s), "native Sakanade acquisition");
        var instance = skills.getSkill(s).orElseThrow();
        var ability = TensuraStorages.getAbilityFrom(actor);
        ability.setAbilitySlot(0, s, 1);
        var slot = ability.getAbilitySlot(0);
        check(slot.getSkill()==s && slot.getMode()==1, "native slot and mode");
        foe.setTarget(actor);
        check(foe.getTarget()==actor, "control acquires hostile target");
        double before = energy.getMagicule();
        check(skills.startHoldSkill(s.getRegistryName(),0,slot.getMode()), "native activation dispatch");
        check(foe.hasEffect(TensuraAnother.COGNITION) && foe.getTarget()==null, "cognitive cast changes acquired target");
        check(energy.getMagicule()==before-10000,"current energy debited once");
        check(instance.getMastery()==1,"native Cognitive successful cast awards exactly one base mastery point");
        foe.setTarget(actor);
        check(foe.getTarget()==null,"reacquisition blocked during inversion");
        check(!skills.startHoldSkill(s.getRegistryName(),0,1) && energy.getMagicule()==before-10000,"cooldown blocks repeat");
        check(instance.getMastery()==1,"cooldown rejection leaves mastery unchanged");
        foe.setNoGravity(true); foe.setInvulnerable(true);
        while (foe.hasEffect(TensuraAnother.COGNITION)) foe.tick();
        foe.setTarget(actor);
        check(foe.getTarget()==actor,"recognition restored after expiry");
        foe.setInvulnerable(false); foe.moveTo(1,90,5,180,0);
        var ultimate=TensuraAnother.AMATSU.get();
        actor.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        energy.setMagicule(2000000);
        check(skills.learnSkill(ultimate),"native Ultimate acquisition");
        var u=skills.getSkill(ultimate).orElseThrow();
        check(u.getModes()==7 && ultimate.getType()==io.github.manasmods.tensura.ability.skill.Skill.SkillType.ULTIMATE,"Ultimate classification and seven modes");
        check(u.is(io.github.manasmods.tensura.data.TensuraSkillTags.ULTIMATE_SKILLS) && u.is(io.github.manasmods.tensura.data.TensuraSkillTags.SKILLS),"Ultimate recognized by native skill tags");
        var rain=new io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity(level,foe);
        rain.setSize(6); rain.setTickEachHit(1); rain.setPos(actor.position().add(0,4,2)); rain.setLife(500); rain.setDamage(3);
        level.addFreshEntity(rain);
        actor.setHealth(10); foe.setHealth(10);
        actor.setTarget(foe); foe.setTarget(actor);
        System.out.println("RAIN-STATE owner="+rain.getOwner()+" hp="+actor.getHealth()+","+foe.getHealth()+" max="+actor.getMaxHealth()+","+foe.getMaxHealth()+" alive="+actor.isAlive()+","+foe.isAlive()+" allies="+foe.isAlliedTo(actor)+" aim="+actor.getTarget()+" candidates="+rain.canHitEntity(actor)+","+rain.canHitEntity(foe));
        check(rain.getOwner()==foe && !rain.canHitEntity(actor) && rain.canHitEntity(foe),"foreign controller determines original healing eligibility");
        rain.tick();
        check(actor.getHealth()==10 && foe.getHealth()==13,"native rain heals original owner");
        u.getOrCreateTag().putInt("authority",1);
        ability.setAbilitySlot(0,ultimate,2);
        check(skills.startHoldSkill(ultimate.getRegistryName(),0,2),"native hijack activation");
        check(rain.getOwner()==actor && rain.canHitEntity(actor) && !rain.canHitEntity(foe),"same Healing Rain changes effective controller and beneficiaries");
        rain.tick();
        check(actor.getHealth()==13 && foe.getHealth()==13,"native rain heals new controller and excludes former owner");
        u.getOrCreateTag().putInt("release",2);
        ability.setAbilitySlot(0,ultimate,6);
        skills.startHoldSkill(ultimate.getRegistryName(),0,6);
        check(rain.getOwner()==foe && rain.canHitEntity(foe) && !rain.canHitEntity(actor),"release restores foreign healing eligibility");
        rain.tick();
        check(actor.getHealth()==13 && foe.getHealth()==16,"released rain resumes healing original owner");
        rain.discard();
        var arrow=new net.minecraft.world.entity.projectile.Arrow(level,foe,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
        arrow.setPos(actor.position().add(0,1,2)); arrow.setDeltaMovement(0,0,-1); level.addFreshEntity(arrow);
        ability.setAbilitySlot(0,ultimate,3);
        check(skills.startHoldSkill(ultimate.getRegistryName(),0,3) && arrow.getOwner()==actor && arrow.getDeltaMovement().z>0,"native vector preserves projectile and reverses velocity and owner");
        u.getOrCreateTag().putInt("preference",3);
        float health=actor.getHealth();
        actor.invulnerableTime=0; actor.hurt(level.damageSources().arrow(arrow,actor),3);
        check(actor.getHealth()==health,"reflected direct damage exempt");
        var independent=new net.minecraft.world.entity.projectile.Arrow(level,foe,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
        actor.hurt(level.damageSources().arrow(independent,foe),3);
        System.out.println("DAMAGE-STATE received="+(health-actor.getHealth()));
        check(actor.getHealth()<health,"independent arrow damage committed");
        float first=actor.getHealth();
        actor.heal((health-first)*0.5f);
        float healed=actor.getHealth();
        actor.invulnerableTime=0; actor.hurt(level.damageSources().mobAttack(foe),2);
        check(actor.getHealth()<healed,"second independent loss");
        u.getOrCreateTag().putInt("causal",1);
        ability.setAbilitySlot(0,ultimate,4);
        skills.startHoldSkill(ultimate.getRegistryName(),0,4);
        check(Math.abs(actor.getHealth()-healed)<0.001,"causal reversal restores just the latest committed hit");
        u.setCoolDown(0,4);
        skills.startHoldSkill(ultimate.getRegistryName(),0,4);
        System.out.println("CAUSAL-STATE baseline="+health+" hit1="+first+" healed="+healed+" restored="+actor.getHealth()+" mp="+energy.getMagicule());
        check(Math.abs(actor.getHealth()-health)<0.001,"earlier restoration subtracts ordinary healing");
        before=energy.getMagicule();
        u.setCoolDown(0,4);
        skills.startHoldSkill(ultimate.getRegistryName(),0,4);
        check(energy.getMagicule()==before,"spent causal records cannot charge or restore again");
        // A native potion thrown against a block creates the cloud in ThrownPotion.makeAreaOfEffectCloud.
        foe.moveTo(actor.getX()+1,actor.getY(),actor.getZ(),0,0);
        var potion=new net.minecraft.world.entity.projectile.ThrownPotion(level,foe);
        potion.setItem(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.LINGERING_POTION,
            net.minecraft.world.item.alchemy.Potions.WEAKNESS));
        potion.setPos(actor.position().add(0,1,1)); potion.setDeltaMovement(0,0,-.4); level.addFreshEntity(potion);
        var defenderSkills=SkillAPI.getSkillsFrom(foe);
        foe.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        var counter=io.github.manasmods.tensura.registry.skill.UniqueSkills.REFLECTOR.get();
        check(defenderSkills.learnSkill(counter),"opponent learns native Reflector");
        var counterInstance=defenderSkills.getSkill(counter).orElseThrow();
        TensuraStorages.getAbilityFrom(foe).setAbilitySlot(0,counter,1);
        defenderSkills.startHoldSkill(counter.getRegistryName(),0,1);
        check(io.github.manasmods.tensura.ability.skill.unique.ReflectorSkill.hasFullCounter(foe),"held native Full Counter armed");
        actor.invulnerableTime=7; float beforeCounter=actor.getHealth();
        boolean passed=counter.onBeingDamaged(counterInstance,foe,level.damageSources().arrow(arrow,actor),4);
        check(!passed && actor.getHealth()==beforeCounter && actor.invulnerableTime==7,"native Full Counter consumes reflected hit without resetting wielder immunity frames or health");
        counterInstance.setCoolDown(0,1); defenderSkills.startHoldSkill(counter.getRegistryName(),0,1);
        var controlArrow=new net.minecraft.world.entity.projectile.Arrow(level,actor,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
        counter.onBeingDamaged(counterInstance,foe,level.damageSources().arrow(controlArrow,actor),4);
        check(actor.getHealth()<beforeCounter,"independent projectile from same owner receives real Full Counter damage");
        defenderSkills.forgetSkill(counter);
        arrow.discard();
        ability.setAbilitySlot(0,ultimate,3);
        u.setCoolDown(0,3); skills.startHoldSkill(ultimate.getRegistryName(),0,3);
        check(potion.getOwner()==actor,"vector transferred exact potion");
        var impact=net.minecraft.world.entity.projectile.ThrownPotion.class.getDeclaredMethod("onHit",net.minecraft.world.phys.HitResult.class);
        impact.setAccessible(true);
        impact.invoke(potion,new net.minecraft.world.phys.BlockHitResult(potion.position(),net.minecraft.core.Direction.UP,potion.blockPosition(),false));
        var cloud=level.getEntitiesOfClass(net.minecraft.world.entity.AreaEffectCloud.class,actor.getBoundingBox().inflate(5)).getFirst();
        check(com.vance.tensura_another.Provenance.protects(cloud,actor),"actual spawned cloud inherited transformed branch");
        cloud.setPos(actor.position()); cloud.setWaitTime(0); cloud.setRadius(4);
        for(int ticks=0;ticks<10;ticks++) cloud.tick();
        check(!actor.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS) && foe.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"native lingering field debuffs bystander and exempts wielder");
        var funds=TensuraStorages.getExistenceFrom(actor);
        double preDrain=funds.getMagicule();
        check(!io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor,cloud,25,false,io.github.manasmods.tensura.util.EnergyHelper.DrainType.MAGICULE,io.github.manasmods.tensura.util.EnergyHelper.GainType.NONE)
            && funds.getMagicule()==preDrain,"native drain naming marked cloud as direct source leaves wielder balance intact");
        check(io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor,foe,25,false,io.github.manasmods.tensura.util.EnergyHelper.DrainType.MAGICULE,io.github.manasmods.tensura.util.EnergyHelper.GainType.NONE)
            && funds.getMagicule()==preDrain-25,"independent opponent drain succeeds same tick");
        var snapshot=cloud.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        var loaded=EntityType.AREA_EFFECT_CLOUD.create(level); loaded.load(snapshot);
        check(com.vance.tensura_another.Provenance.protects(loaded,actor),"cloud protection survives entity serialization");
        cloud.discard();
        var eFoe=TensuraStorages.getExistenceFrom(foe);
        u.getOrCreateTag().putInt("law",5); ability.setAbilitySlot(0,ultimate,1);
        skills.startHoldSkill(ultimate.getRegistryName(),0,1); energy.setMagicule(1000); eFoe.setMagicule(500);
        boolean nativeDrain=io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor,foe,30.25,false,
            io.github.manasmods.tensura.util.EnergyHelper.DrainType.MAGICULE,io.github.manasmods.tensura.util.EnergyHelper.GainType.NORMAL);
        check(!nativeDrain && energy.getMagicule()==1030.25 && eFoe.getMagicule()==469.75,"fractional native energy transaction reversed exactly");
        double capped=io.github.manasmods.tensura.util.EnergyHelper.getMaxMagicule(actor);
        energy.setMagicule(capped); before=eFoe.getMagicule();
        io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor,foe,1e20,false,
            io.github.manasmods.tensura.util.EnergyHelper.DrainType.MAGICULE,io.github.manasmods.tensura.util.EnergyHelper.GainType.NORMAL);
        check(eFoe.getMagicule()==before && energy.getMagicule()==capped,"recipient at capacity does not mint or debit");
        actor.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA).setBaseValue(2000);
        foe.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA).setBaseValue(2000);
        energy.setAura(400);
        eFoe.setAura(600);
        var auraDrain = io.github.manasmods.tensura.util.EnergyHelper.DrainType.AURA;
        var epDrain = io.github.manasmods.tensura.util.EnergyHelper.DrainType.EP;
        var normalGain = io.github.manasmods.tensura.util.EnergyHelper.GainType.NORMAL;
        var overflowGain = io.github.manasmods.tensura.util.EnergyHelper.GainType.NORMAL_EXCEED_MAX;
        var noCredit = io.github.manasmods.tensura.util.EnergyHelper.GainType.NONE;
        check(!io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor, foe, 0.125, true, auraDrain, normalGain)
                        && energy.getAura() == 450 && eFoe.getAura() == 550,
                "percentage aura drain reverses through the shared native writer");
        energy.setMagicule(800);
        eFoe.setMagicule(300);
        check(!io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor, foe, 25, false, epDrain, normalGain)
                        && energy.getAura() == 475 && eFoe.getAura() == 525
                        && energy.getMagicule() == 825 && eFoe.getMagicule() == 275,
                "flat EP drain reverses the native amount separately in both pools");
        check(!io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor, foe, 100, false, epDrain, noCredit)
                        && energy.getAura() == 475 && eFoe.getAura() == 525
                        && energy.getMagicule() == 825 && eFoe.getMagicule() == 275,
                "no-gain hostile drain leaves both pools intact without creating a transfer");
        double auraLimit = io.github.manasmods.tensura.util.EnergyHelper.getMaxAura(actor);
        energy.setAura(auraLimit - 10);
        check(!io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor, foe, 100, false, auraDrain, overflowGain)
                        && energy.getAura() == auraLimit && eFoe.getAura() == 515,
                "reversed overflow drain conserves aura at the Amatsu wielder's capacity");
        double nativeAuraCapacity = actor.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA)
                .getBaseValue();
        double nativeMagiculeCapacity = actor.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                .getBaseValue();
        double attackerAuraCapacity = foe.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA)
                .getBaseValue();
        double attackerMagiculeCapacity = foe.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                .getBaseValue();
        for (var permanent : java.util.List.of(io.github.manasmods.tensura.util.EnergyHelper.DrainType.MAX_AURA,
                io.github.manasmods.tensura.util.EnergyHelper.DrainType.MAX_MAGICULE,
                io.github.manasmods.tensura.util.EnergyHelper.DrainType.MAX_EP)) {
            boolean nativeWrite = io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor, foe, 100, false, permanent,
                    io.github.manasmods.tensura.util.EnergyHelper.GainType.MAX);
            check(!nativeWrite && actor.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA)
                            .getBaseValue() == nativeAuraCapacity
                            && actor.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                            .getBaseValue() == nativeMagiculeCapacity
                            && foe.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA)
                            .getBaseValue() == attackerAuraCapacity
                            && foe.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                            .getBaseValue() == attackerMagiculeCapacity,
                    "Energy Reversal stops " + permanent + " without transferring permanent capacity");
        }
        energy.setMagicule(2000000);
        u.getOrCreateTag().putInt("release",3); ability.setAbilitySlot(0,ultimate,6); skills.startHoldSkill(ultimate.getRegistryName(),0,6);
        actor.moveTo(1,90,1,0,0); foe.moveTo(1,90,5,180,0);
        var prison=io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(io.github.manasmods.tensura.registry.effect.TensuraMobEffects.INFINITE_IMPRISONMENT);
        u.getOrCreateTag().putInt("preference",0);
        var oldBalance=energy.getMagicule();
        var spell=new net.minecraft.world.effect.MobEffectInstance(prison,100);
        actor.addEffect(spell,foe);
        check(!actor.hasEffect(prison) && energy.getMagicule()==oldBalance-25000,"automatic seal defense independent of selected mode");
        u.getOrCreateTag().putInt("preference",3);
        check(actor.addEffect(new net.minecraft.world.effect.MobEffectInstance(prison,100),foe),"Manual allows independent seal control");
        u.getOrCreateTag().putInt("authority",0); u.setCoolDown(0,2); ability.setAbilitySlot(0,ultimate,2);
        var liberationEffect = actor.getEffect(prison);
        double liberationFunds = energy.getMagicule();
        var effectBus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove> liberationVeto = removal -> {
            if (removal.getEntity() == actor && removal.getEffect().equals(prison)) removal.setCanceled(true);
        };
        effectBus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove.class, liberationVeto);
        try {
            skills.startHoldSkill(ultimate.getRegistryName(),0,2);
            check(actor.getEffect(prison) == liberationEffect && energy.getMagicule() == liberationFunds,
                    "vetoed Liberation preserves the original prison and all magicules");
        } finally { effectBus.unregister(liberationVeto); }
        var removalCalls = new int[1];
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove> nestedLiberation = removal -> {
            if (removal.getEntity() == actor && removal.getEffect().equals(prison)) {
                removalCalls[0]++;
                ultimate.onPressed(u, actor, 0, 2);
            }
        };
        effectBus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove.class, nestedLiberation);
        try {
            skills.startHoldSkill(ultimate.getRegistryName(),0,2);
            check(!actor.hasEffect(prison) && energy.getMagicule() == liberationFunds - 25000 && removalCalls[0] == 1,
                    "Liberation executes while imprisoned with one charge and no reentrant removal");
        } finally { effectBus.unregister(nestedLiberation); }
        energy.setMagicule(2000000);
        u.getOrCreateTag().putInt("law",0);u.getOrCreateTag().putInt("radius",3);u.getOrCreateTag().putInt("world",2);
        ability.setAbilitySlot(0,ultimate,5);
        check(skills.startHoldSkill(ultimate.getRegistryName(),0,5),"native activation starts 128-block Universal field");
        ability.setAbilitySlot(0,ultimate,2);
        java.util.List<net.minecraft.world.entity.animal.Cow> herd=new java.util.ArrayList<>();
        for(int n=0;n<64;n++) {
            var cow=EntityType.COW.create(level); cow.moveTo(1+n%8,100,1+n/8,0,0); level.addFreshEntity(cow); herd.add(cow);
        }
        var pulse=new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,event.getServer());
        long[] nanos=new long[100];
        for(int n=-20;n<100;n++) {
            long t=System.nanoTime(); com.vance.tensura_another.RuntimeLaws.update(pulse);
            if(n>=0)nanos[n]=System.nanoTime()-t;
        }
        java.util.Arrays.sort(nanos);
        var cow=herd.getFirst(); cow.setDeltaMovement(0,0,0);
        com.vance.tensura_another.RuntimeLaws.gravity(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(cow));
        check(cow.getDeltaMovement().y>0,"maintained gravity affects field member while authority mode is selected");
        System.out.println("FIELD-BENCH 64 added cows, one radius-128 field, 20 warmups, 100 synchronous dispatches; median ns="+nanos[49]+" p95 ns="+nanos[94]);
        cow.setHealth(4); cow.invulnerableTime=0;
        cast(actor,5,"law",1);
        cow.hurt(level.damageSources().generic(),2);
        check(rises(cow) && cow.getHealth()<4,"unmastered World rejects a second law and retains gravity");
        u.setMastery(u.getMaxMastery());
        before=energy.getMagicule();
        cast(actor,5,"law",1);cast(actor,5,"law",1);
        cow.setHealth(4);cow.invulnerableTime=0;cow.hurt(level.damageSources().generic(),2);
        check(rises(cow) && cow.getHealth()==6 && energy.getMagicule()==before,"mastered World adds Vitality once alongside Gravity without a second opening charge");
        cast(actor,5,"law",4);cast(actor,5,"law",5);
        cast(actor,6,"release",6); // Energy was the rejected fourth law
        cast(actor,5,"law",1);cast(actor,6,"release",6); // Remove Vitality alone
        cow.setHealth(6);cow.invulnerableTime=0;cow.hurt(level.damageSources().generic(),2);
        check(cow.getHealth()<6 && rises(cow),"selected field law release removes Vitality while Gravity stays active");
        cow.setHealth(4);cow.invulnerableTime=0;cow.hurt(level.damageSources().onFire(),2);
        check(cow.getHealth()==6,"third law Elemental remains active after releasing Vitality");
        cast(actor,6,"release",1); // End the earlier personal Energy law before testing field membership.
        u.setMastery(0);
        var firstClaimant=EntityType.ZOMBIE.create(level); var last=EntityType.ZOMBIE.create(level);
        var anchorEP=energy.getEP(); energy.setEP(12000); energy.setMagicule(12000);
        for(var claimant:java.util.List.of(firstClaimant,last)) {
            claimant.moveTo(actor.position().add(3,0,1));level.addFreshEntity(claimant);
            claimant.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
            var account=TensuraStorages.getExistenceFrom(claimant);
            account.setEP(claimant==firstClaimant?10000:2000000000);account.setMagicule(2000000);
            SkillAPI.getSkillsFrom(claimant).learnSkill(ultimate);
            if(claimant==last) { var master=SkillAPI.getSkillsFrom(last).getSkill(ultimate).orElseThrow(); master.setMastery(master.getMaxMastery()); }
        }
        var anchorRegions = TensuraStorages.getWorldRestrictionFrom(level);
        var anchorZone = new io.github.manasmods.tensura.storage.restriction.template.WorldRestrictionInstance(
                actor.blockPosition().offset(-1, -1, -1), actor.blockPosition().offset(1, 2, 1), level.dimension());
        anchorZone.addBannedAbility(ultimate, 2);
        var claimantBank = TensuraStorages.getExistenceFrom(firstClaimant);
        double claimFunds = claimantBank.getMagicule();
        anchorRegions.addRestriction("invertedanchorprobe", anchorZone);
        try {
            cast(firstClaimant, 2, "authority", 1);
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            check(claimantBank.getMagicule() == claimFunds && rises(firstClaimant) && !rises(actor),
                    "Authority ban at the anchor blocks theft and lets the owner's World continue");
        } finally { anchorRegions.removeRestriction("invertedanchorprobe"); }
        cast(firstClaimant,2,"authority",1);com.vance.tensura_another.RuntimeLaws.update(pulse);
        System.out.println("CLAIM-STATE EP="+energy.getEP()+","+TensuraStorages.getExistenceFrom(firstClaimant).getEP()+" balance="+TensuraStorages.getExistenceFrom(firstClaimant).getMagicule()+" rising(old,first,last)="+rises(actor)+","+rises(firstClaimant)+","+rises(last)+" old="+actor.position()+" mid="+firstClaimant.position()+" power="+u.isMastered(actor));
        check(!rises(firstClaimant) && rises(actor) && rises(last),"first field Hijack changes actual gravity exemptions");
        cast(last,2,"authority",1);com.vance.tensura_another.RuntimeLaws.update(pulse);
        check(!rises(last) && rises(firstClaimant) && rises(actor),"second field Hijack transfers effective control again");
        cast(last,6,"release",2);com.vance.tensura_another.RuntimeLaws.update(pulse);
        check(rises(last) && !rises(firstClaimant) && rises(actor),"newest claimant release restores preceding valid controller");
        anchorRegions.addRestriction("invertedanchorprobe", anchorZone);
        try {
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            check(!rises(actor) && rises(firstClaimant), "an Authority ban terminates an existing World lease at its anchor");
        } finally { anchorRegions.removeRestriction("invertedanchorprobe"); }
        com.vance.tensura_another.RuntimeLaws.update(pulse);
        check(!rises(actor) && rises(firstClaimant), "removing the anchor ban does not revive the terminated claim");
        cast(firstClaimant,2,"authority",1);
        cast(last,2,"authority",1);firstClaimant.discard();com.vance.tensura_another.RuntimeLaws.update(pulse);
        check(!rises(last) && rises(actor),"unloading displaced claimant preserves current controller");
        last.discard();com.vance.tensura_another.RuntimeLaws.update(pulse);
        check(!rises(actor) && rises(cow),"unloading final claimant restores original controller");
        energy.setEP(anchorEP);
        ability.setAbilitySlot(0,ultimate,6);u.getOrCreateTag().putInt("release",0);
        skills.startHoldSkill(ultimate.getRegistryName(),0,6);
        cow.setDeltaMovement(0,0,0);com.vance.tensura_another.RuntimeLaws.gravity(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(cow));
        check(cow.getDeltaMovement().y==0,"owned field release stops gravity immediately");
        herd.forEach(net.minecraft.world.entity.Entity::discard);
        // Verify both native Merciless paths with a vulnerable control next to the protected subject.
        u.getOrCreateTag().putInt("preference",0);
        var foreign=SkillAPI.getSkillsFrom(foe);
        var merciless=io.github.manasmods.tensura.registry.skill.UniqueSkills.MERCILESS.get();
        foe.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        eFoe.setMagicule(1000000);
        check(foreign.learnSkill(merciless),"Merciless attacker learned native skill");
        var enemySlots=TensuraStorages.getAbilityFrom(foe);
        enemySlots.setAbilitySlot(0,merciless,0);
        var control=EntityType.COW.create(level);control.moveTo(2,90,3,0,0);level.addFreshEntity(control);
        actor.setHealth(1);control.setHealth(1);actor.invulnerableTime=0;control.invulnerableTime=0;
        var soulBefore=energy.getSoulPoints();var spiritBefore=energy.getSpiritualHealth();before=energy.getMagicule();
        foreign.startHoldSkill(merciless.getRegistryName(),0,0);
        foreign.getSkill(merciless).orElseThrow().onHeld(foe,20,0);
        check(actor.isAlive() && actor.getHealth()==1 && energy.getSoulPoints()==soulBefore && energy.getSpiritualHealth()==spiritBefore && energy.getMagicule()==before-50000,
            "held Merciless intercept preserves life, soul points and spiritual health");
        check(!control.isAlive(),"held Merciless kills independent low-health control");
        control.discard();
        var drainEffect=io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(io.github.manasmods.tensura.registry.effect.TensuraMobEffects.SOUL_DRAIN);
        var second=EntityType.COW.create(level);second.moveTo(2,90,3,0,0);level.addFreshEntity(second);
        enemySlots.setAbilitySlot(0,merciless,1);
        actor.setHealth(20); before=energy.getMagicule();
        var strike=level.damageSources().mobAttack(foe);
        merciless.onDamageEntity(foreign.getSkill(merciless).orElseThrow(),foe,actor,strike,io.github.manasmods.manascore.network.api.util.Changeable.of(1f));
        merciless.onDamageEntity(foreign.getSkill(merciless).orElseThrow(),foe,second,strike,io.github.manasmods.manascore.network.api.util.Changeable.of(1f));
        check(!actor.hasEffect(drainEffect) && energy.getMagicule()==before-25000 && second.hasEffect(drainEffect),"slotted Merciless callback blocks sourced soul drain and independent control receives it");
        second.discard();
        // Native vector, passive replacement carrier, and a vanilla crystal detonation.
        var enemyWallet=TensuraStorages.getExistenceFrom(foe);
        enemyWallet.setMagicule(2000000);
        check(foreign.learnSkill(ultimate),"second independent Ultimate wielder acquires skill");
        var enemyUltimate=foreign.getSkill(ultimate).orElseThrow();
        enemyUltimate.setMastery(enemyUltimate.getMaxMastery());
        enemyUltimate.getOrCreateTag().putInt("preference",2);
        u.getOrCreateTag().putInt("preference",3);energy.setMagicule(200000);
        var incoming=new net.minecraft.world.entity.projectile.Arrow(level,foe,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
        incoming.setPos(actor.position().add(0,1,1));incoming.setDeltaMovement(0,0,-.8);level.addFreshEntity(incoming);
        ability.setAbilitySlot(0,ultimate,3);u.setCoolDown(0,3);skills.startHoldSkill(ultimate.getRegistryName(),0,3);
        check(incoming.getOwner()==actor,"marked branch starts from real vector dispatch");
        foe.invulnerableTime=0;
        foe.hurt(level.damageSources().arrow(incoming,actor),3);
        var echoes=level.getEntitiesOfClass(io.github.manasmods.tensura.entity.projectile.magic.ReflectorEchoProjectile.class,foe.getBoundingBox().inflate(5));
        check(echoes.size()==1,"passive Retaliation spawns exactly one native Echo");
        var echo=echoes.getFirst();
        check(com.vance.tensura_another.Provenance.protects(echo,actor) && com.vance.tensura_another.Provenance.protects(echo,foe),"counter projectile inherits protected relation and adds responder");
        var crystal=EntityType.END_CRYSTAL.create(level);crystal.moveTo(actor.getX()+2,actor.getY(),actor.getZ(),0,0);level.addFreshEntity(crystal);
        actor.setHealth(20);actor.setDeltaMovement(0,0,0);actor.invulnerableTime=0;
        crystal.hurt(echo.getDamageSource(),2);
        check(crystal.isRemoved() && actor.getHealth()==20 && actor.getDeltaMovement().lengthSqr()==0,"native crystal explosion protects health and knockback on recognized descendant");
        foe.setHealth(10);actor.invulnerableTime=0;
        actor.hurt(level.damageSources().mobAttack(foe),3);
        check(actor.getHealth()<20,"independent same-tick opponent attack remains harmful under Manual");
        echo.discard();incoming.discard();
        actor.moveTo(4,205,4,0,0);foe.moveTo(4,205,12,180,0);
        var mineOwner=EntityType.COW.create(level);
        mineOwner.moveTo(actor.position().add(6,0,0));level.addFreshEntity(mineOwner);
        var victim=EntityType.COW.create(level);
        victim.moveTo(actor.position().add(1,0,0));level.addFreshEntity(victim);
        foreign.forgetSkill(ultimate);
        foreign.learnSkill(counter);var reflector=foreign.getSkill(counter).orElseThrow();
        reflector.setCoolDown(60,1); // Isolate Retaliation from native Full Counter interception.
        enemySlots.setAbilitySlot(0,counter,0);
        reflector.getOrCreateTag().putFloat("echo",4);
        foreign.startHoldSkill(counter.getRegistryName(),0,0);
        var spellShot=level.getEntitiesOfClass(io.github.manasmods.tensura.entity.projectile.magic.ReflectorEchoProjectile.class,
            foe.getBoundingBox().inflate(8),p->p.getOwner()==foe).getFirst();
        for(int i=0;i<2;i++) spellShot.tick();
        check(!com.vance.tensura_another.Provenance.protects(spellShot,foe),"native Echo cast before acquisition has no retroactive exemption");
        foreign.learnSkill(ultimate);enemyUltimate=foreign.getSkill(ultimate).orElseThrow();
        enemyUltimate.setMastery(enemyUltimate.getMaxMastery());enemyUltimate.getOrCreateTag().putInt("preference",2);
        // The responder has another ability selected when the reflected attack lands.
        actor.setHealth(20);foe.setHealth(20);actor.invulnerableTime=0;foe.invulnerableTime=0;
        cast(actor,3,"vector",0);
        check(spellShot.getOwner()==actor,"Vector takes control of a native magical Echo");
        double beforeReply=enemyWallet.getMagicule();
        for(int i=0;i<14 && !spellShot.isRemoved();i++) spellShot.tick();
        var replies=level.getEntitiesOfClass(io.github.manasmods.tensura.entity.projectile.magic.ReflectorEchoProjectile.class,
            foe.getBoundingBox().inflate(6),p->p!=spellShot && p.getOwner()==foe);
        System.out.println("NATIVE-FLIGHT replies="+replies.size()+" hp="+foe.getHealth()+" ep="+enemyWallet.getEP()+" funds="+enemyWallet.getMagicule()+" pos="+spellShot.position()+" velocity="+spellShot.getDeltaMovement()+" damage="+spellShot.getDamage());
        check(replies.size()==1,"native magical impact produces exactly one passive retaliation projectile");
        check(enemyWallet.getMagicule()==beforeReply-5000,"piercing projectile repeated contact charges the defender once");
        var reply=replies.getFirst();
        var mine=new io.github.manasmods.tensura.entity.magic.misc.MagicLandmineEntity(level,actor.getX(),actor.getEyeY()-.2,actor.getZ()+4,mineOwner);
        mine.setExplosionType(io.github.manasmods.tensura.entity.magic.misc.MagicLandmineEntity.ExplosionType.MAGIC_FULL);
        mine.setRadius(4);mine.setDamage(20);mine.setLimitedGriefing(true);level.addFreshEntity(mine);
        for(int i=0;i<12 && !mine.isRemoved() && !reply.isRemoved();i++) reply.tick();
        System.out.println("FLIGHT-STATE mine="+mine.position()+" removed="+mine.isRemoved()+" echo="+reply.position()+" removed="+reply.isRemoved());
        var waves=level.getEntitiesOfClass(io.github.manasmods.tensura.entity.magic.field.MagicExplosion.class,actor.getBoundingBox().inflate(8));
        check(mine.isRemoved() && waves.size()==1,"retaliation impact detonates third-party mine and spawns a native field");
        var wave=waves.getFirst();
        check(wave.getOwner()==mineOwner && com.vance.tensura_another.Provenance.protects(wave,actor)
            && com.vance.tensura_another.Provenance.protects(wave,foe),"native field preserves foreign owner and both protected participants");
        actor.setHealth(20);victim.setHealth(10);actor.invulnerableTime=0;victim.invulnerableTime=0;
        actor.setDeltaMovement(0,0,0);actor.moveTo(mine.position().add(10,0,0));
        wave.tick();
        actor.moveTo(mine.position());victim.moveTo(mine.position().add(.25,0,.25));victim.setHealth(10);victim.invulnerableTime=0;
        for(int n=0;n<4;n++) wave.tick();
        check(actor.getHealth()==20 && victim.getHealth()<10,"native lingering field harms control after wielder enters protected branch");
        check(actor.getDeltaMovement().lengthSqr()==0,"entering marked MagicExplosion leaves wielder velocity unchanged");
        double protectedFunds=energy.getMagicule();
        var drainType=io.github.manasmods.tensura.util.EnergyHelper.DrainType.MAGICULE;
        var noGain=io.github.manasmods.tensura.util.EnergyHelper.GainType.NONE;
        check(!io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(actor,wave,20,false,drainType,noGain)
            && energy.getMagicule()==protectedFunds,"source-bearing drain on actual retaliation field is vetoed for wielder");
        var changingAlly=EntityType.COW.create(level);
        changingAlly.moveTo(mine.position());level.addFreshEntity(changingAlly);
        var allyWallet=TensuraStorages.getExistenceFrom(changingAlly);
        allyWallet.setMagicule(100);allyWallet.setTemporaryOwner(actor.getUUID());
        check(!io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(changingAlly,wave,20,false,drainType,noGain)
            && allyWallet.getMagicule()==100,"subordinate acquired after launch inherits field protection");
        allyWallet.setTemporaryOwner(mineOwner.getUUID());
        check(io.github.manasmods.tensura.util.EnergyHelper.drainEnergy(changingAlly,wave,20,false,drainType,noGain)
            && allyWallet.getMagicule()==80,"same delayed field drains former subordinate after allegiance changes");
        changingAlly.discard();
        reflector.setCoolDown(0,0);reflector.getOrCreateTag().putFloat("echo",4);
        foe.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,actor.getEyePosition());
        foreign.startHoldSkill(counter.getRegistryName(),0,0);
        var independentShot=level.getEntitiesOfClass(io.github.manasmods.tensura.entity.projectile.magic.ReflectorEchoProjectile.class,
            foe.getBoundingBox().inflate(8),p->p!=reply && p!=spellShot && p.getOwner()==foe).getFirst();
        check(com.vance.tensura_another.Provenance.protects(independentShot,foe) && !com.vance.tensura_another.Provenance.protects(independentShot,actor),
            "post-acquisition native cast starts an independent protected root for its own caster");
        actor.invulnerableTime=0;
        for(int i=0;i<10 && actor.getHealth()==20 && !independentShot.isRemoved();i++) independentShot.tick();
        check(actor.getHealth()<20,"same owner and skill can still hit wielder independently in the same server tick");
        wave.discard();mineOwner.discard();victim.discard();reply.discard();spellShot.discard();

        skills.forgetSkill(ultimate);
        check(com.vance.tensura_another.Provenance.protects(loaded,actor),"delayed protection persists after skill loss");
        var player=net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.moveTo(1.5,250,1.5,0,0); level.getChunk(0,0);
        player.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(3000000);
        var wallet=TensuraStorages.getExistenceFrom(player); wallet.setEP(2200000);
        var playerSkills=SkillAPI.getSkillsFrom(player);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SPYGLASS));
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS,100));
        player.setShiftKeyDown(true);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem(player,net.minecraft.world.InteractionHand.MAIN_HAND));
        var learned=playerSkills.getSkill(s).orElseThrow();
        check(!learned.isTemporarySkill(),"spyglass interaction grants permanent native Unique to server player fixture");
        player.removeEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
        player.setShiftKeyDown(false);
        learned.setMastery(learned.getMaxMastery()); learned.markDirty(); wallet.setEP(2500000);
        var evoker=EntityType.EVOKER.create(level); evoker.moveTo(8,250,1.5,0,0); level.addFreshEntity(evoker);
        var vex=EntityType.VEX.create(level); vex.moveTo(1.5,251,5.5,0,0); level.addFreshEntity(vex);
        player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,vex.getEyePosition());
        vex.setOwner(evoker); vex.setTarget(player);
        TensuraStorages.getAbilityFrom(player).setAbilitySlot(0,s,1);
        check(!playerSkills.startHoldSkill(s.getRegistryName(),0,2),"server rejects mismatched mode on a player slot");
        check(!playerSkills.startHoldSkill(s.getRegistryName(),9000,1),"server rejects out-of-range player slot");
        wallet.setEP(2000000);
        wallet.setMagicule(1500000);
        java.util.function.Consumer<String> notYet=reason->{
            learned.setCoolDown(0,1);
            check(playerSkills.startHoldSkill(s.getRegistryName(),0,1) && playerSkills.getSkill(ultimate).isEmpty() && playerSkills.getSkill(s).orElse(null)==learned && vex.hasEffect(TensuraAnother.COGNITION),"fixture negative Cognitive fallback: "+reason);
            vex.removeEffect(TensuraAnother.COGNITION);vex.setTarget(player);
            learned.setCoolDown(0,1);
        };
        learned.setMastery(999);notYet.accept("999 mastery");
        learned.setMastery(1000);wallet.setEP(1999999);notYet.accept("1999999 EP");
        wallet.setEP(2000000);vex.setOwner(null);notYet.accept("missing Evoker");
        vex.setOwner(evoker);vex.setTarget(null);notYet.accept("Vex not targeting caster");
        evoker.setHealth(0);notYet.accept("dead Evoker");evoker.setHealth(20);
        wallet.setEP(2000000);
        check(learned.isMastered(player) && wallet.getEP()==2000000 && evoker.isAlive() && vex.getTarget()==player,"fixture positive at exact mastery and EP thresholds");
        System.out.println("EVOLUTION-STATE ep="+wallet.getEP()+" mastery="+learned.isMastered(player)+" owner="+vex.getOwner()+" aggro="+(vex.getTarget()==player)+" aimed="+io.github.manasmods.tensura.util.ObjectSelectionHelper.getTargetingEntity(net.minecraft.world.entity.LivingEntity.class,player,40,.75,false,true,false)+" dispatch="+playerSkills.startHoldSkill(s.getRegistryName(),0,1));
        check(playerSkills.getSkill(ultimate).isPresent() && playerSkills.getSkill(s).isEmpty(),"mastered native cast against evoker-owned hostile vex evolves and removes only predecessor");
        player.setShiftKeyDown(true);
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS,100));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem(player,net.minecraft.world.InteractionHand.MAIN_HAND));
        check(playerSkills.getSkill(ultimate).isPresent() && playerSkills.getSkill(s).isEmpty(),"spyglass after awakening cannot reacquire precursor");
        player.setShiftKeyDown(false);player.removeEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
        evoker.discard(); vex.discard();
        // Exercise a native Predator cast and its real living-target hit callback with a lethal control.
        var predatorUser=EntityType.ZOMBIE.create(level);
        predatorUser.moveTo(3,150,2,0,0); level.addFreshEntity(predatorUser);
        predatorUser.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        var predatorBank=TensuraStorages.getExistenceFrom(predatorUser); predatorBank.setMagicule(500000);
        var predatorSkills=SkillAPI.getSkillsFrom(predatorUser);
        var predator=io.github.manasmods.tensura.registry.skill.UniqueSkills.PREDATOR.get();
        var copyable=io.github.manasmods.tensura.registry.skill.CommonSkills.TELEPATHY.get();
        check(predatorSkills.learnSkill(predator),"attacker acquires native Predator");
        TensuraStorages.getAbilityFrom(predatorUser).setAbilitySlot(0,predator,0);
        predatorSkills.startHoldSkill(predator.getRegistryName(),0,0);
        var mist=level.getEntitiesOfClass(io.github.manasmods.tensura.entity.magic.beam.PredatorMistProjectile.class,predatorUser.getBoundingBox().inflate(8)).getFirst();
        var hit=io.github.manasmods.tensura.entity.magic.beam.PredatorMistProjectile.class.getDeclaredMethod("hitEntity",net.minecraft.world.entity.Entity.class,io.github.manasmods.manascore.skill.api.EntityEvents.ProjectileHitResult.class);
        hit.setAccessible(true);
        var markedVictim=EntityType.COW.create(level);markedVictim.moveTo(3,150,4,0,0);level.addFreshEntity(markedVictim);
        markedVictim.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        var markedSkills=SkillAPI.getSkillsFrom(markedVictim);
        var markedAccount=TensuraStorages.getExistenceFrom(markedVictim);markedAccount.setMagicule(2000000);
        check(markedSkills.learnSkill(ultimate) && markedSkills.learnSkill(copyable),"protected Predator target holds Ultimate and eligible common skill");
        markedVictim.setHealth(.01f);
        check(!(boolean)hit.invoke(mist,markedVictim,io.github.manasmods.manascore.skill.api.EntityEvents.ProjectileHitResult.DEFAULT)
            && markedVictim.isAlive() && markedSkills.getSkill(ultimate).isPresent() && markedSkills.getSkill(copyable).isPresent()
            && predatorSkills.getSkill(copyable).isEmpty() && predatorSkills.getSkill(ultimate).isEmpty(),"actual Predator hit veto preserves victim and attacker skill inventories");
        markedSkills.getSkill(ultimate).orElseThrow().getOrCreateTag().putInt("preference",3);markedVictim.invulnerableTime=0;
        boolean controlHit=(boolean)hit.invoke(mist,markedVictim,io.github.manasmods.manascore.skill.api.EntityEvents.ProjectileHitResult.DEFAULT);
        System.out.println("PREDATOR-CONTROL hit="+controlHit+" health="+markedVictim.getHealth()+" learned="+predatorSkills.getSkill(copyable).isPresent());
        check(controlHit && !markedVictim.isAlive() && predatorSkills.getSkill(copyable).isPresent() && predatorSkills.getSkill(ultimate).isEmpty(),"Manual control permits native lethal predation and common skill grant; Ultimate filtered");
        predatorUser.discard();markedVictim.discard();mist.discard();
        var traveler=EntityType.COW.create(level);
        traveler.moveTo(3.5,220,3.5);level.addFreshEntity(traveler);
        traveler.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        var travelFunds=TensuraStorages.getExistenceFrom(traveler);travelFunds.setMagicule(1500000);
        SkillAPI.getSkillsFrom(traveler).learnSkill(ultimate);
        var stone=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        var from=traveler.blockPosition();var to=from.offset(5,0,0);
        level.setBlockAndUpdate(from.below(),stone);level.setBlockAndUpdate(to.below(),stone);
        var home=traveler.position();
        check(traveler.randomTeleport(to.getX()+.5,220,to.getZ()+.5,false),"native random teleport commits to test platform");
        var away=traveler.position();before=travelFunds.getMagicule();level.setBlockAndUpdate(from,stone);
        cast(traveler,4,"causal",3);
        check(traveler.position().equals(away) && travelFunds.getMagicule()==before,"obstructed causal destination rejects restoration without charge");
        level.removeBlock(from,false);
        cast(traveler,4,"causal",3);
        check(traveler.position().equals(home) && travelFunds.getMagicule()==before-250000,"reopened destination permits one paid State Reversal");
        cast(traveler,4,"causal",3);
        check(travelFunds.getMagicule()==before-250000,"repeat callback cannot spend the used position record");
        check(traveler.randomTeleport(to.getX()+.5,220,to.getZ()+.5,false),"second independent teleport commits");
        traveler.moveTo(traveler.position().add(1,0,0));var newer=traveler.position();
        cast(traveler,4,"causal",3);
        check(traveler.position().equals(newer) && travelFunds.getMagicule()==before-250000,"later movement survives earlier teleport reversal request");
        traveler.discard();
        actor.discard();
        foe.discard();
        var thief=EntityType.ZOMBIE.create(level);
        var subject=EntityType.COW.create(level);
        thief.moveTo(3,210,4);subject.moveTo(4,210,4);level.addFreshEntity(thief);level.addFreshEntity(subject);
        var thiefSkills=SkillAPI.getSkillsFrom(thief);var subjectSkills=SkillAPI.getSkillsFrom(subject);
        var usurper=io.github.manasmods.tensura.registry.skill.UniqueSkills.USURPER.get();
        for(var participant:java.util.List.of(thief,subject)) {
            participant.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
            TensuraStorages.getExistenceFrom(participant).setMagicule(2000000);
        }
        check(thiefSkills.learnSkill(usurper) && subjectSkills.learnSkill(ultimate),"native theft participants acquire skills");
        var robbery=thiefSkills.getSkill(usurper).orElseThrow();
        var defender=subjectSkills.getSkill(ultimate).orElseThrow();
        defender.setMastery(defender.getMaxMastery());
        var bank=TensuraStorages.getExistenceFrom(subject);bank.setMagicule(1000000);
        var theftRule=level.getGameRules().getRule(io.github.manasmods.tensura.world.TensuraGameRules.SKILL_STEAL);
        boolean prior=theftRule.get();
        try {
            theftRule.set(true,event.getServer());
            defender.getOrCreateTag().putInt("preference",3);
            usurper.robRandomSkill(robbery,thief,subject);
            check(subjectSkills.getSkill(ultimate).orElseThrow()==defender && thiefSkills.getSkill(ultimate).isEmpty()
                && bank.getMagicule()==1000000,"Usurper excludes lone Ultimate even on Manual with theft enabled");
            subjectSkills.learnSkill(copyable);
            var original=subjectSkills.getSkill(copyable).orElseThrow();
            double beforeRob=bank.getMagicule();
            defender.getOrCreateTag().putInt("preference",0);
            usurper.robRandomSkill(robbery,thief,subject);
            System.out.println("USURPER bank="+beforeRob+" -> "+bank.getMagicule()+" victim="+subjectSkills.getSkill(copyable).isPresent()+" thief="+thiefSkills.getSkill(copyable).isPresent());
            check(subjectSkills.getSkill(copyable).orElseThrow()==original && thiefSkills.getSkill(copyable).isEmpty()
                && bank.getMagicule()==beforeRob-25000,"Absolute Defense preserves exact victim instance and denies Usurper grant at one cost");
            defender.getOrCreateTag().putInt("preference",3);
            usurper.robRandomSkill(robbery,thief,subject);
            check(subjectSkills.getSkill(copyable).isEmpty() && thiefSkills.getSkill(copyable).isPresent()
                && subjectSkills.getSkill(ultimate).orElseThrow()==defender && bank.getMagicule()==beforeRob-25000,
                "Manual permits actual Usurper transfer of Telepathy and preserves Ultimate");
            thiefSkills.forgetSkill(copyable);
            check(subjectSkills.learnSkill(copyable),"restricted Usurper control funds fresh candidate");
            defender.getOrCreateTag().putInt("preference",0);
            double restrictedBalance=bank.getMagicule();
            var restrictions=TensuraStorages.getWorldRestrictionFrom(event.getServer().overworld());
            var zone=new io.github.manasmods.tensura.storage.restriction.template.WorldRestrictionInstance(
                new net.minecraft.core.BlockPos(3,209,3),new net.minecraft.core.BlockPos(5,212,5),level.dimension());
            zone.addBannedAbility(ultimate,2);
            restrictions.addRestriction("robberyprobe",zone);
            try {
                usurper.robRandomSkill(robbery,thief,subject);
                check(subjectSkills.getSkill(copyable).isEmpty() && thiefSkills.getSkill(copyable).isPresent()
                    && bank.getMagicule()==restrictedBalance,"Authority-banned region permits native Rob without automatic defense charge");
            } finally { restrictions.removeRestriction("robberyprobe"); }
        } finally { theftRule.set(prior,event.getServer());thief.discard();subject.discard(); }
        var alchemist=EntityType.ZOMBIE.create(level);
        var witness=EntityType.ZOMBIE.create(level);
        alchemist.moveTo(8,220,8,0,0);witness.moveTo(8,220,9,0,0);
        level.addFreshEntity(alchemist);level.addFreshEntity(witness);
        alchemist.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        TensuraStorages.getExistenceFrom(alchemist).setMagicule(2000000);
        check(SkillAPI.getSkillsFrom(alchemist).learnSkill(ultimate),"splash defender acquires Amatsu");
        for(var contents:java.util.List.of(net.minecraft.world.item.alchemy.Potions.WEAKNESS,
                net.minecraft.world.item.alchemy.Potions.HEALING,net.minecraft.world.item.alchemy.Potions.HARMING)) {
            var splash=new net.minecraft.world.entity.projectile.ThrownPotion(level,witness);
            splash.setItem(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.SPLASH_POTION,contents));
            splash.setPos(alchemist.position().add(0,0.5,0.5));splash.setDeltaMovement(0,0,-.4);level.addFreshEntity(splash);
            cast(alchemist,3,"vector",0);
            check(splash.getOwner()==alchemist,"Vector transfers splash "+contents.unwrapKey().orElseThrow().location());
            alchemist.setHealth(10);witness.setHealth(10);
            alchemist.invulnerableTime=0;witness.invulnerableTime=0;
            impact.invoke(splash,new net.minecraft.world.phys.BlockHitResult(splash.position(),net.minecraft.core.Direction.UP,splash.blockPosition(),false));
            if(contents.equals(net.minecraft.world.item.alchemy.Potions.WEAKNESS)) {
                check(!alchemist.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS) && witness.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),
                    "splash debuff skips reflector and reaches adjacent control");
                var independentSplash=new net.minecraft.world.entity.projectile.ThrownPotion(level,alchemist);
                independentSplash.setItem(splash.getItem().copy());independentSplash.setPos(splash.position());level.addFreshEntity(independentSplash);
                impact.invoke(independentSplash,new net.minecraft.world.phys.BlockHitResult(splash.position(),net.minecraft.core.Direction.UP,splash.blockPosition(),false));
                check(alchemist.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"independent same-owner splash still debuffs reflector on same tick");
            } else if(contents.equals(net.minecraft.world.item.alchemy.Potions.HEALING)) {
                check(alchemist.getHealth()==10 && witness.getHealth()<10,"instant health splash protects undead reflector and hurts undead control");
            } else {
                check(alchemist.getHealth()>10 && witness.getHealth()>10,"instant harm splash retains beneficial undead healing for both recipients");
            }
        }
        witness.moveTo(8,220,12,0,0);
        alchemist.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,witness.getEyePosition());
        for(int releaseMode:new int[]{4,5,3}) {
            cast(alchemist,0,"perception",4);
            var owned=witness.getEffect(TensuraAnother.SENSE);
            check(owned!=null && witness.hasEffect(TensuraAnother.COGNITION),"Complete establishes two owned effects before Release "+releaseMode);
            witness.addEffect(new net.minecraft.world.effect.MobEffectInstance(TensuraAnother.SENSE,80,4),witness);
            check(witness.getEffect(TensuraAnother.SENSE)==owned && owned.getAmplifier()==4,"native upgrade mutates the existing effect object");
            cast(alchemist,6,"release",releaseMode);
            check(witness.getEffect(TensuraAnother.SENSE)==owned && owned.getAmplifier()==4 && !witness.hasEffect(TensuraAnother.COGNITION),
                "Release "+releaseMode+" preserves stronger foreign replacement and removes owned sibling");
            if(releaseMode==4) {
                cast(alchemist,6,"release",4);
                check(witness.getEffect(TensuraAnother.SENSE)==owned,"second Release One cannot remove upgraded foreign effect");
            }
            witness.removeEffect(TensuraAnother.SENSE);
        }
        cast(alchemist,0,"perception",0);
        var uniqueVisual=witness.getEffect(TensuraAnother.SENSE);
        check(uniqueVisual!=null,"visual inversion exists before redundant application");
        var weaker=new net.minecraft.world.effect.MobEffectInstance(TensuraAnother.SENSE,20,0);
        check(!witness.addEffect(weaker,witness) && witness.getEffect(TensuraAnother.SENSE)==uniqueVisual,
            "shorter equal-strength application makes no change");
        cast(alchemist,6,"release",4);
        check(!witness.hasEffect(TensuraAnother.SENSE),"unchanged owned effect remains releasable");
        // Reuse a funded Amatsu owner but clear effects from the independent splash controls.
        alchemist.removeAllEffects();
        var reserves=TensuraStorages.getExistenceFrom(alchemist);reserves.setMagicule(2000000);
        var slow=net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;
        var blind=net.minecraft.world.effect.MobEffects.BLINDNESS;
        var speed=net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED;
        var slowMark=new net.minecraft.world.effect.MobEffectInstance(slow,180);
        var buff=new net.minecraft.world.effect.MobEffectInstance(speed,160);
        check(alchemist.addEffect(slowMark,witness) && alchemist.addEffect(buff,alchemist),"native effect writers commit hostile slowness and independent speed");
        double stateCost=reserves.getMagicule();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove> veto=ev->{
            if(ev.getEntity()==alchemist && ev.getEffect().equals(slow)) ev.setCanceled(true);
        };
        var bus=net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove.class,veto);
        try {
            cast(alchemist,4,"causal",3);
            check(alchemist.getEffect(slow)==slowMark && reserves.getMagicule()==stateCost,"removal veto preserves exact debuff and current funds");
        } finally {bus.unregister(veto);}
        cast(alchemist,4,"causal",3);
        check(!alchemist.hasEffect(slow) && alchemist.getEffect(speed)==buff && reserves.getMagicule()==stateCost-250000,
            "State Reversal removes the sourced temporary debuff once and keeps unrelated buff");
        cast(alchemist,4,"causal",3);
        check(reserves.getMagicule()==stateCost-250000,"duplicate State Reversal cannot recharge spent ailment");
        alchemist.addEffect(new net.minecraft.world.effect.MobEffectInstance(blind,120),witness);
        alchemist.addEffect(new net.minecraft.world.effect.MobEffectInstance(blind,200,2),witness);
        stateCost=reserves.getMagicule();
        cast(alchemist,4,"causal",3);
        check(alchemist.getEffect(blind).getAmplifier()==2 && reserves.getMagicule()==stateCost,"stronger merged debuff survives original causal record");
        alchemist.removeEffect(blind);
        alchemist.addEffect(new net.minecraft.world.effect.MobEffectInstance(blind,100));
        alchemist.addEffect(new net.minecraft.world.effect.MobEffectInstance(slow,100),alchemist);
        cast(alchemist,4,"causal",3);
        check(alchemist.hasEffect(blind) && alchemist.hasEffect(slow) && reserves.getMagicule()==stateCost,"unsourced and self-sourced conditions create no reversible hostile record");
        alchemist.removeAllEffects();
        alchemist.addEffect(new net.minecraft.world.effect.MobEffectInstance(blind,140),witness);
        alchemist.addEffect(new net.minecraft.world.effect.MobEffectInstance(slow,140),witness);
        reserves.setMagicule(100);
        cast(alchemist,4,"causal",3);
        check(alchemist.hasEffect(blind) && alchemist.hasEffect(slow) && reserves.getMagicule()==100,"insufficient funds preserve both causal records");
        reserves.setMagicule(600000);cast(alchemist,4,"causal",3);
        check(alchemist.hasEffect(blind) && !alchemist.hasEffect(slow) && reserves.getMagicule()==350000,"newest of two same-tick debuffs is consumed first");
        cast(alchemist,4,"causal",3);
        check(!alchemist.hasEffect(blind) && reserves.getMagicule()==100000,"earlier distinct debuff remains individually reversible");
        var nausea = net.minecraft.world.effect.MobEffects.CONFUSION;
        alchemist.addEffect(new net.minecraft.world.effect.MobEffectInstance(nausea, 120), witness);
        reserves.setMagicule(800000);
        cast(alchemist, 4, "causal", 3);
        check(!alchemist.hasEffect(nausea) && reserves.getMagicule() == 550000,
                "State Reversal handles a sourced vanilla ailment outside the former skill list");
        var statusArrow = EntityType.ARROW.create(level);
        statusArrow.setOwner(witness);
        alchemist.addEffect(new net.minecraft.world.effect.MobEffectInstance(nausea, 120), statusArrow);
        cast(alchemist, 4, "causal", 3);
        check(!alchemist.hasEffect(nausea) && reserves.getMagicule() == 300000,
                "State Reversal attributes a projectile-sourced ailment to the real attacker");
        statusArrow.discard();
        alchemist.discard();witness.discard();
        var anchors=new java.util.ArrayList<net.minecraft.world.entity.animal.Cow>();
        for(int n=0;n<2;n++) {
            var owner=EntityType.COW.create(level);owner.moveTo(5,230,4+2*n);level.addFreshEntity(owner);
            owner.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
            TensuraStorages.getExistenceFrom(owner).setMagicule(3000000);
            check(SkillAPI.getSkillsFrom(owner).learnSkill(ultimate),"overlap caster owns native Ultimate");
            var profile=SkillAPI.getSkillsFrom(owner).getSkill(ultimate).orElseThrow();
            profile.getOrCreateTag().putInt("world",2);
            anchors.add(owner);
        }
        anchors.sort(java.util.Comparator.comparing(net.minecraft.world.entity.Entity::getUUID));
        var dominant=anchors.getFirst();var alternate=anchors.getLast();
        var resident=EntityType.COW.create(level);resident.moveTo(5,230,5);level.addFreshEntity(resident);
        for(boolean oppositeOrder:new boolean[]{false,true}) {
            if(oppositeOrder) {cast(dominant,5,"law",1);cast(alternate,5,"law",0);}
            else {cast(alternate,5,"law",0);cast(dominant,5,"law",1);}
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            resident.setHealth(4);resident.invulnerableTime=0;
            resident.hurt(level.damageSources().generic(),2);
            check(!rises(resident) && resident.getHealth()==6,"overlap chooses one Vitality field independently of cast order "+oppositeOrder);
            var firstPos=dominant.position();dominant.moveTo(5,230,50);
            check(rises(resident),"leaving dominant radius exposes other live Gravity immediately");
            dominant.moveTo(firstPos);
            cast(dominant,6,"release",0);
            check(rises(resident),"releasing winning World preserves the other caster's Gravity on the same tick");
            cast(dominant,5,"law",1);
            check(rises(resident),"new field from same anchor cannot reuse previous field's membership");
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            check(!rises(resident),"reopened field competes after next local membership update");
            cast(dominant,6,"release",0);cast(alternate,6,"release",0);
            check(!rises(resident),"releasing both owners leaves no stale Gravity");
        }
        cast(dominant,5,"law",1);
        com.vance.tensura_another.RuntimeLaws.update(pulse);
        var remedy=new io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity(level,resident);
        remedy.setSize(5);remedy.setTickEachHit(1);remedy.setLife(500);remedy.setDamage(3);
        remedy.setPos(resident.position().add(0,4,0));level.addFreshEntity(remedy);
        resident.setHealth(7);resident.invulnerableTime=0;remedy.tick();
        check(resident.getHealth()==4,"foreign Vitality converts a three-point native rain heal to one three-point injury");
        resident.heal(2);
        check(resident.getHealth()==6,"independent unsourced heal in same tick still restores health");
        var relay=new boolean[]{false};
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingHealEvent> flat=ev->{
            if(ev.getEntity()==resident && !relay[0]) {
                relay[0]=true;
                resident.heal(2);
                ev.setAmount(1);
            }
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingHealEvent.class,flat);
        try {
            resident.invulnerableTime=0;remedy.tick();
            check(relay[0] && resident.getHealth()==7,"reentrant independent healing survives while rain reverses only post-event amount");
        } finally {bus.unregister(flat);}
        resident.setHealth(resident.getMaxHealth()-1);resident.invulnerableTime=0;remedy.tick();
        check(resident.getHealth()==resident.getMaxHealth()-2,"rain reversal excludes healing above the recipient capacity");
        cast(dominant,6,"release",0);resident.setHealth(4);remedy.tick();
        check(resident.getHealth()==7,"same native rain resumes normal healing immediately after field release");
        remedy.discard();anchors.forEach(net.minecraft.world.entity.Entity::discard);resident.discard();
        var pyromancer=EntityType.COW.create(level);var reflectorMob=EntityType.COW.create(level);
        var blastControl=EntityType.COW.create(level);
        pyromancer.moveTo(8,235,4,0,0);reflectorMob.moveTo(8,235,8,180,0);blastControl.moveTo(9,235,8,0,0);
        for(var participant:java.util.List.of(pyromancer,reflectorMob,blastControl)) {
            level.addFreshEntity(participant);
            participant.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
            TensuraStorages.getExistenceFrom(participant).setMagicule(3000000);
        }
        var reflectorSkills=SkillAPI.getSkillsFrom(reflectorMob);
        check(reflectorSkills.learnSkill(ultimate),"Fire Ball reflector acquires Ultimate");
        reflectorSkills.getSkill(ultimate).orElseThrow().getOrCreateTag().putInt("preference",3);
        var fire=io.github.manasmods.tensura.registry.magic.AspectualMagics.FIRE_BALL.get();
        java.util.function.Function<net.minecraft.world.entity.LivingEntity,io.github.manasmods.tensura.entity.projectile.magic.FireBallProjectile> nativeBall=owner->{
            var nativeInstance=new io.github.manasmods.tensura.ability.TensuraSkillInstance(fire);
            fire.onRelease(nativeInstance,owner,10000,0,0);
            return level.getEntitiesOfClass(io.github.manasmods.tensura.entity.projectile.magic.FireBallProjectile.class,
                owner.getBoundingBox().inflate(8), candidate->candidate.getOwner()==owner).getFirst();
        };
        var ball=nativeBall.apply(pyromancer);
        float blastSize=ball.getExplosionRadius();int burn=ball.getBurnTicks();
        ball.setHomingTarget(reflectorMob);
        cast(reflectorMob,3,"vector",0);
        check(ball.getOwner()==reflectorMob && ball.getHomingTarget()==pyromancer && ball.getExplosionRadius()==blastSize && ball.getBurnTicks()==burn,
            "native Fire Ball retains blast and burn with owner and homing target transferred");
        reflectorMob.setHealth(10);reflectorMob.invulnerableTime=0;reflectorMob.setDeltaMovement(0,0,0);
        blastControl.setHealth(10);blastControl.invulnerableTime=0;
        ball.onExplosion(8,235,7);
        check(reflectorMob.getHealth()==10 && reflectorMob.getDeltaMovement().lengthSqr()==0 && blastControl.getHealth()<10,
            "native Fire Ball detonation excludes reflector and damages adjacent control");
        var nativeContact=io.github.manasmods.tensura.entity.projectile.TensuraFlyingProjectile.class.getDeclaredMethod(
            "onHitEntity",net.minecraft.world.phys.EntityHitResult.class,io.github.manasmods.manascore.skill.api.EntityEvents.ProjectileHitResult.class);
        nativeContact.setAccessible(true);
        var passedContact=io.github.manasmods.manascore.skill.api.EntityEvents.ProjectileHitResult.DEFAULT;
        ball.setPos(blastControl.getEyePosition());ball.setHitRadius(3);
        reflectorMob.setRemainingFireTicks(0);blastControl.setRemainingFireTicks(0);
        blastControl.setHealth(10);blastControl.invulnerableTime=0;
        nativeContact.invoke(ball,new net.minecraft.world.phys.EntityHitResult(blastControl),passedContact);
        check(reflectorMob.getRemainingFireTicks()==0 && blastControl.getRemainingFireTicks()>0,
            "same native Fire Ball impact burns its direct target and spares reflector in the hit radius");
        ball.discard();
        var unrelated=nativeBall.apply(pyromancer);
        reflectorMob.setHealth(10);reflectorMob.invulnerableTime=0;
        unrelated.onExplosion(8,235,7);
        check(reflectorMob.getHealth()<10,"independent Fire Ball still damages reflector on same server tick");
        unrelated.discard();
        for (int mode=0;mode<4;mode++) {
            var guided=nativeBall.apply(pyromancer);
            guided.setPos(8,239,7);
            guided.setDeltaMovement(0,0,.9);
            guided.setHomingTarget(reflectorMob);
            reflectorMob.setYRot(-90);reflectorMob.setXRot(0);
            cast(reflectorMob,3,"vector",mode);
            var position=guided.position();
            var heading=guided.getDeltaMovement().normalize();
            guided.tick();
            check(!guided.isRemoved() && guided.position().subtract(position).normalize().dot(heading)>.99,
                "Fire Ball follows changed vector through first live tick "+mode);
            if(mode==0) {
                check(guided.getHomingTarget()==pyromancer
                    && guided.getDeltaMovement().dot(pyromancer.position().subtract(guided.position()))>0,
                    "native homing tick steers reflected Fire Ball toward original caster");
            } else if(mode==1) {
                check(guided.getOwner()==pyromancer && guided.getHomingTarget()==reflectorMob
                    && guided.getDeltaMovement().dot(reflectorMob.position().subtract(guided.position()))>0,
                    "Momentum reverses initial movement while native guidance and ownership survive");
            } else {
                guided.tick();
                check(guided.getOwner()==reflectorMob && guided.getHomingTarget()==null
                    && guided.getDeltaMovement().normalize().dot(heading)>.99,
                    "native guidance cannot overwrite Attraction or Redirection heading "+mode);
            }
            guided.discard();
        }
        var flightSource=EntityType.COW.create(level);
        flightSource.moveTo(3.5,247,3.5,0,0);
        flightSource.setNoAi(true);
        level.addFreshEntity(flightSource);
        flightSource.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        TensuraStorages.getExistenceFrom(flightSource).setMagicule(1000000);
        reflectorMob.moveTo(3.5,247,10.5,180,0);
        reflectorMob.setHealth(10);reflectorMob.invulnerableTime=0;reflectorMob.setRemainingFireTicks(0);
        var freeFlight=nativeBall.apply(flightSource);
        freeFlight.setHomingTarget(reflectorMob);
        for(int i=0;i<2 && !freeFlight.isRemoved();i++) freeFlight.tick();
        check(!freeFlight.isRemoved() && freeFlight.getZ()>flightSource.getZ()+2,
            "native Fire Ball travels toward intended reflector before activation");
        cast(reflectorMob,3,"vector",0);
        float flightHealth=flightSource.getHealth();
        check(freeFlight.getOwner()==reflectorMob,"Vector transfers the in-flight Fire Ball");
        for(int i=0;i<12 && !freeFlight.isRemoved();i++) freeFlight.tick();
        check(freeFlight.isRemoved() && flightSource.getHealth()<flightHealth && flightSource.getRemainingFireTicks()>0
            && reflectorMob.getHealth()==10 && reflectorMob.getRemainingFireTicks()==0,
            "native flight hits and burns former caster after reflection without hurting reflector");
        flightSource.discard();
        reflectorMob.moveTo(8,235,8,180,0);
        var secondReflector=EntityType.COW.create(level);
        secondReflector.moveTo(11,235,9);level.addFreshEntity(secondReflector);
        secondReflector.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        TensuraStorages.getExistenceFrom(secondReflector).setMagicule(1200000);
        check(SkillAPI.getSkillsFrom(secondReflector).learnSkill(ultimate),"second Fire Ball reflector learns native Ultimate");
        var contested=nativeBall.apply(pyromancer);
        cast(reflectorMob,3,"vector",0);
        cast(secondReflector,3,"vector",0);
        check(!contested.isRemoved() && contested.getOwner()==secondReflector
            && com.vance.tensura_another.Provenance.protects(contested,reflectorMob)
            && com.vance.tensura_another.Provenance.protects(contested,secondReflector)
            && !com.vance.tensura_another.Provenance.protects(contested,pyromancer),
            "two reflectors transfer one original carrier with scoped protection");
        cast(reflectorMob,3,"vector",0);
        check(contested.isRemoved(),"repeat participant terminates the contested carrier");
        secondReflector.discard();
        var own=nativeBall.apply(reflectorMob);
        check(com.vance.tensura_another.Provenance.protects(own,reflectorMob),"native cast release recognizes wielder's own Fire Ball");
        reflectorSkills.forgetSkill(ultimate);
        reflectorMob.setHealth(10);reflectorMob.invulnerableTime=0;reflectorMob.setDeltaMovement(0,0,0);
        own.onExplosion(8,235,7);
        check(reflectorMob.getHealth()==10 && reflectorMob.getDeltaMovement().lengthSqr()==0,"wielder's own native Fire Ball preserves protection after skill loss");
        own.discard();pyromancer.discard();reflectorMob.discard();blastControl.discard();
        var wardOwner=EntityType.COW.create(level);
        var wardGuest=EntityType.COW.create(level);
        wardOwner.moveTo(4,245,4);wardGuest.moveTo(5,245,4);
        level.addFreshEntity(wardOwner);level.addFreshEntity(wardGuest);
        wardOwner.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
        var wardFunds=TensuraStorages.getExistenceFrom(wardOwner);wardFunds.setMagicule(3000000);
        check(SkillAPI.getSkillsFrom(wardOwner).learnSkill(ultimate),"region caster learns Amatsu");
        SkillAPI.getSkillsFrom(wardOwner).getSkill(ultimate).orElseThrow().getOrCreateTag().putInt("world",2);
        var nativeRegions=TensuraStorages.getWorldRestrictionFrom(event.getServer().overworld());
        var restricted = new io.github.manasmods.tensura.storage.restriction.template.WorldRestrictionInstance(
            new net.minecraft.core.BlockPos(7,244,2),new net.minecraft.core.BlockPos(9,248,6),level.dimension());
        restricted.addBannedAbility(ultimate,5);
        nativeRegions.addRestriction("skillprobe",restricted);
        try {
            cast(wardOwner,5,"law",0);
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            check(rises(wardGuest),"Inverted World affects recipient outside restricted cuboid");
            wardGuest.moveTo(8,245,4);
            check(!rises(wardGuest),"recipient entering World-banned cuboid loses field law before next scan");
            wardGuest.moveTo(5,245,4);
            check(rises(wardGuest),"same field still affects recipient outside the cuboid");
            wardOwner.moveTo(8,245,4);
            check(!rises(wardGuest),"field anchor entering restricted cuboid suppresses cached membership");
            var beforeWard=wardFunds.getMagicule();
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            check(wardFunds.getMagicule()==beforeWard,"restricted field closes before upkeep");
            cast(wardOwner,5,"law",0);
            check(wardFunds.getMagicule()==beforeWard,"banned World mode cannot charge at caster position");
            cast(wardOwner,1,"law",0);
            check(rises(wardOwner) && wardFunds.getMagicule()==beforeWard-25000,"mode-specific World ban still permits the separate Law mode");
            wardOwner.moveTo(4,245,4);
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            check(!rises(wardGuest),"leaving cuboid does not resurrect closed field");
            cast(wardOwner,5,"law",0);
            com.vance.tensura_another.RuntimeLaws.update(pulse);
            check(rises(wardGuest),"explicit field cast resumes after leaving restricted cuboid");
            cast(wardOwner,6,"release",3);
            restricted.addBannedAbility(ultimate,0);
            wardGuest.moveTo(8,245,4);
            wardOwner.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,wardGuest.getEyePosition());
            var perceptionFunds=wardFunds.getMagicule();
            cast(wardOwner,0,"perception",0);
            check(!wardGuest.hasEffect(TensuraAnother.SENSE) && wardFunds.getMagicule()==perceptionFunds,
                "target restriction blocks Perception before payment");
            restricted.removeBannedMode(ultimate,0);
            cast(wardOwner,0,"perception",0);
            check(wardGuest.hasEffect(TensuraAnother.SENSE) && wardFunds.getMagicule()==perceptionFunds-5000,
                "removing Perception restriction restores normal cast while World ban remains");
            cast(wardOwner,6,"release",3);
            wardOwner.moveTo(8.5,245,4.5);
            var homeWard=wardOwner.blockPosition();
            var landing=homeWard.offset(-5,0,0);
            level.setBlockAndUpdate(homeWard.below(),stone);level.setBlockAndUpdate(landing.below(),stone);
            check(wardOwner.randomTeleport(landing.getX()+.5,245,landing.getZ()+.5,false),"native teleport leaves future Causal destination");
            var outsideWard=wardOwner.position();
            var causalFunds=wardFunds.getMagicule();
            restricted.addBannedAbility(ultimate,4);
            cast(wardOwner,4,"causal",3);
            check(wardOwner.position().equals(outsideWard) && wardFunds.getMagicule()==causalFunds,
                "Causal destination ban blocks return without payment");
            restricted.removeBannedMode(ultimate,4);
            cast(wardOwner,4,"causal",3);
            check(wardOwner.blockPosition().equals(homeWard) && wardFunds.getMagicule()==causalFunds-250000,
                "lifting destination ban permits saved return one time");
        } finally {nativeRegions.removeRestriction("skillprobe");wardOwner.discard();wardGuest.discard();}
        var fieldConfig=Class.forName("com.vance.tensura_another.Rules").getDeclaredField("STARTER_SAKANADE");
        fieldConfig.setAccessible(true);
        var odds=(net.neoforged.neoforge.common.ModConfigSpec.DoubleValue)fieldConfig.get(null);
        double previousOdds=odds.get();
        var noUnique=level.getGameRules().getRule(io.github.manasmods.tensura.world.TensuraGameRules.NO_UNIQUE_START);
        boolean previousRule=noUnique.get();
        var players=event.getServer().getPlayerList();
        var profile=new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"StarterRoll");
        var newcomer=new net.neoforged.neoforge.common.util.FakePlayer(level,profile);
        var newcomerData=TensuraStorages.getPlayerDataFrom(newcomer);
        var races=io.github.manasmods.manascore.race.api.RaceAPI.getRaceFrom(newcomer);
        var human=io.github.manasmods.tensura.registry.race.TensuraRaces.HUMAN.get();
        var newSkills=SkillAPI.getSkillsFrom(newcomer);
        var starterDir=event.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR);
        var save=starterDir.resolve(newcomer.getUUID()+".dat");
        try {
            odds.set(100d);noUnique.set(false,event.getServer());
            check(players.load(newcomer).isEmpty(),"new UUID has no saved player data");
            races.setRace(human,false,null);
            newcomerData.setInResetProgress(1);
            var tickNew=new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(newcomer);
            com.vance.tensura_another.StarterSakanade.afterSetup(tickNew);
            check(newSkills.getSkill(s).isEmpty(),"starter waits until Tensura race setup completes");
            java.nio.file.Files.createDirectories(starterDir);
            net.minecraft.nbt.NbtIo.writeCompressed(newcomer.saveWithoutId(new net.minecraft.nbt.CompoundTag()),save);
            var rejoined=new net.neoforged.neoforge.common.util.FakePlayer(level,profile);
            check(players.load(rejoined).isPresent()
                && rejoined.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG)
                    .getBoolean("tensura_another:starter_sakanade_pending"),"pending first roll survives saved reconnect during setup");
            newcomerData.setInResetProgress(0);
            var capacity=newcomer.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE);
            capacity.setBaseValue(5000);
            var starterWallet=TensuraStorages.getExistenceFrom(newcomer);
            starterWallet.setMagicule(3000);
            double maxBefore=capacity.getBaseValue(),currentBefore=starterWallet.getMagicule();
            com.vance.tensura_another.StarterSakanade.afterSetup(tickNew);
            check(newSkills.getSkill(s).filter(learnedSkill->!learnedSkill.isTemporarySkill()).isPresent()
                && capacity.getBaseValue()==maxBefore && starterWallet.getMagicule()==currentBefore,"100 percent starter grants permanent Sakanade for free");
            newSkills.forgetSkill(s);
            com.vance.tensura_another.StarterSakanade.afterSetup(tickNew);
            check(newSkills.getSkill(s).isEmpty(),"spent chance cannot regrant a lost Sakanade");
            net.minecraft.nbt.NbtIo.writeCompressed(newcomer.saveWithoutId(new net.minecraft.nbt.CompoundTag()),save);
            check(players.load(rejoined).isPresent(),"existing player loads saved data");
            com.vance.tensura_another.StarterSakanade.afterSetup(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(rejoined));
            check(SkillAPI.getSkillsFrom(rejoined).getSkill(s).isEmpty(),"saved player cannot reroll on reconnect");

            for (boolean disabledByRule : new boolean[]{false,true}) {
                var starterControl=new net.neoforged.neoforge.common.util.FakePlayer(level,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"StarterControl"));
                odds.set(disabledByRule?100d:0d);noUnique.set(disabledByRule,event.getServer());
                players.load(starterControl);
                io.github.manasmods.manascore.race.api.RaceAPI.getRaceFrom(starterControl).setRace(human,false,null);
                var controlTick=new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(starterControl);
                com.vance.tensura_another.StarterSakanade.afterSetup(controlTick);
                check(SkillAPI.getSkillsFrom(starterControl).getSkill(s).isEmpty(), disabledByRule ? "native no-starter-Unique rule vetoes guaranteed roll" : "zero percent grants no starter");
                odds.set(100d);noUnique.set(false,event.getServer());
                com.vance.tensura_another.StarterSakanade.afterSetup(controlTick);
                check(SkillAPI.getSkillsFrom(control).getSkill(s).isEmpty(),"changing settings cannot reroll spent first chance");
            }
        } finally {
            odds.set(previousOdds);noUnique.set(previousRule,event.getServer());java.nio.file.Files.deleteIfExists(save);
        }
        var defenseTarget=EntityType.COW.create(level);
        var authorityRival=EntityType.COW.create(level);
        defenseTarget.moveTo(4,255,5);authorityRival.moveTo(4,255,9);
        for(var fighter:java.util.List.of(defenseTarget,authorityRival)) {
            level.addFreshEntity(fighter);
            fighter.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(30);
            fighter.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
            TensuraStorages.getExistenceFrom(fighter).setMagicule(1000000);
            check(SkillAPI.getSkillsFrom(fighter).learnSkill(ultimate),"authority opponent acquires permanent Ultimate");
        }
        var option=SkillAPI.getSkillsFrom(defenseTarget).getSkill(ultimate).orElseThrow();
        var defenseFunds=TensuraStorages.getExistenceFrom(defenseTarget);
        defenseFunds.setMagicule(800000);
        defenseTarget.setHealth(18);
        option.getOrCreateTag().putInt("preference",0);
        defenseTarget.hurt(level.damageSources().mobAttack(authorityRival),3);
        check(defenseTarget.getHealth()<18 && defenseFunds.getMagicule()==800000,"lost authority contest commits ordinary damage without defensive charge");
        SkillAPI.getSkillsFrom(authorityRival).forgetSkill(ultimate);
        defenseTarget.setHealth(18);defenseTarget.invulnerableTime=0;
        defenseFunds.setMagicule(1000);
        defenseTarget.hurt(level.damageSources().mobAttack(authorityRival),3);
        check(defenseTarget.getHealth()<18 && defenseFunds.getMagicule()==1000,"unaffordable automatic defense leaves damage and balance to native path");
        defenseFunds.setMagicule(800000);
        defenseTarget.setHealth(18);defenseTarget.invulnerableTime=0;
        var protectionZone=new io.github.manasmods.tensura.storage.restriction.template.WorldRestrictionInstance(
            new net.minecraft.core.BlockPos(3,254,4),new net.minecraft.core.BlockPos(5,257,6),level.dimension());
        protectionZone.addBannedAbility(ultimate,3);
        nativeRegions.addRestriction("defenseprobe",protectionZone);
        try {
            defenseTarget.hurt(level.damageSources().mobAttack(authorityRival),3);
            check(defenseTarget.getHealth()<18 && defenseFunds.getMagicule()==800000,"Vector-banned region blocks automatic damage fallback before charge");
        } finally { nativeRegions.removeRestriction("defenseprobe"); }
        defenseTarget.setHealth(18);defenseTarget.invulnerableTime=0;
        defenseTarget.hurt(level.damageSources().mobAttack(authorityRival),3);
        check(defenseTarget.getHealth()==18 && defenseFunds.getMagicule()==795000,"successful automatic damage defense costs 5000 once");

        for(int preference=0;preference<=1;preference++) {
            option.getOrCreateTag().putInt("preference",preference);
            defenseTarget.setHealth(18);defenseTarget.invulnerableTime=0;
            double budget=defenseFunds.getMagicule();
            var weak=new net.minecraft.world.entity.projectile.Arrow(level,authorityRival,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
            weak.setPos(defenseTarget.getX(),defenseTarget.getY()+.9,defenseTarget.getZ()+1.6);
            weak.setDeltaMovement(0,0,-.5);weak.setBaseDamage(2);level.addFreshEntity(weak);
            for(int i=0;i<8 && !weak.isRemoved() && weak.getOwner()==authorityRival && defenseTarget.getHealth()==18;i++) weak.tick();
            check(preference==0 ? weak.getOwner()==defenseTarget && defenseTarget.getHealth()==18 && defenseFunds.getMagicule()==budget-5000
                : weak.getOwner()==authorityRival && defenseTarget.getHealth()<18 && defenseFunds.getMagicule()==budget,
                "live weak arrow cost and outcome follow Absolute or Efficient preference "+preference);
            weak.discard();
        }
        defenseTarget.setHealth(10);defenseTarget.invulnerableTime=0;
        double emergencyFunds=defenseFunds.getMagicule();
        defenseTarget.hurt(level.damageSources().generic(),100);
        check(defenseTarget.isAlive() && defenseTarget.getHealth()==10 && defenseFunds.getMagicule()==emergencyFunds-500000,
            "lethal independent damage invokes emergency defense at exact one-time cost");
        defenseTarget.invulnerableTime=0;
        defenseTarget.hurt(level.damageSources().generic(),100);
        check(!defenseTarget.isAlive() && defenseFunds.getMagicule()==emergencyFunds-500000,"second lethal hit during emergency cooldown commits without another charge");
        defenseTarget.discard();authorityRival.discard();
        var mindCaster=EntityType.COW.create(level);
        var mindTarget=EntityType.COW.create(level);
        mindCaster.moveTo(4,260,4,0,0);mindTarget.moveTo(4,260,8,180,0);
        for(var fighter:java.util.List.of(mindCaster,mindTarget)) {
            level.addFreshEntity(fighter);
            fighter.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
            fighter.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_SPIRITUAL_HEALTH).setBaseValue(100);
            TensuraStorages.getExistenceFrom(fighter).setMagicule(1000000);
        }
        var mindSkills=SkillAPI.getSkillsFrom(mindTarget);
        check(mindSkills.learnSkill(ultimate),"Mental Crush target learns Amatsu");
        var mindDefense=mindSkills.getSkill(ultimate).orElseThrow();
        var mindBank=TensuraStorages.getExistenceFrom(mindTarget);
        var mentalCrush=io.github.manasmods.tensura.registry.magic.AspectualMagics.MENTAL_CRUSH.get();
        var mindSpell=new io.github.manasmods.tensura.ability.TensuraSkillInstance(mentalCrush);
        var fragile=io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(io.github.manasmods.tensura.registry.effect.TensuraMobEffects.FRAGILITY);
        mindCaster.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,mindTarget.getEyePosition());
        mindBank.setSpiritualHealth(1);
        var beforeSpiritBalance=mindBank.getMagicule();
        float beforeMindHealth=mindTarget.getHealth();
        int soulTotal=mindBank.getSoulPoints();
        mentalCrush.onRelease(mindSpell,mindCaster,10000,0,0);
        check(mindTarget.isAlive() && mindTarget.getHealth()==beforeMindHealth && mindBank.getSpiritualHealth()==1
            && mindBank.getSoulPoints()==soulTotal && mindBank.getMagicule()==beforeSpiritBalance-50000,
            "native Mental Crush is vetoed before direct spiritual subtraction and death");
        check(mindTarget.hasEffect(fragile),"Mental Crush's separate Fragility component still commits");
        var spiritualNull=io.github.manasmods.tensura.registry.skill.ResistanceSkills.SPIRITUAL_ATTACK_NULLIFICATION.get();
        check(mindSkills.learnSkill(spiritualNull),"spiritual nullification control learns native resistance");
        mindSkills.getSkill(spiritualNull).orElseThrow().setToggled(true);
        mindTarget.removeEffect(fragile);
        double nativeNullBalance=mindBank.getMagicule();
        mentalCrush.onRelease(mindSpell,mindCaster,10000,0,0);
        check(mindTarget.isAlive() && mindBank.getSpiritualHealth()==1 && !mindTarget.hasEffect(fragile)
            && mindBank.getMagicule()==nativeNullBalance,
            "pre-existing Spiritual Attack Nullification short-circuits cast without Amatsu charge");
        mindSkills.forgetSkill(spiritualNull);
        mindDefense.getOrCreateTag().putInt("preference",3);
        mindBank.setSpiritualHealth(50);
        var soulCarrier=new net.minecraft.world.entity.projectile.Arrow(level,mindCaster,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
        soulCarrier.setPos(4,260.9,6);soulCarrier.setDeltaMovement(0,0,.5);level.addFreshEntity(soulCarrier);
        cast(mindTarget,3,"vector",0);
        var afterVector=mindBank.getMagicule();
        var spiritualWriter=level.damageSources().arrow(soulCarrier,mindCaster);
        check(!io.github.manasmods.tensura.damage.TensuraDamageHelper.directSpiritualHurt(mindTarget,mindCaster,spiritualWriter,5,0)
            && mindBank.getSpiritualHealth()==50 && mindBank.getMagicule()==afterVector,
            "marked carrier spiritual component is exempt without cost in Manual");
        check(io.github.manasmods.tensura.damage.TensuraDamageHelper.directSpiritualHurt(mindTarget,mindCaster,5,0)
            && mindBank.getSpiritualHealth()==45 && mindBank.getMagicule()==afterVector,
            "same-tick independent direct spiritual writer still commits");
        soulCarrier.discard();
        mindBank.setSpiritualHealth(1);
        mindDefense.getOrCreateTag().putInt("preference",3);
        mentalCrush.onRelease(mindSpell,mindCaster,10000,0,0);
        check(!mindTarget.isAlive() && mindBank.getSpiritualHealth()==0 && mindBank.getMagicule()==afterVector,
            "Manual control confirms actual Mental Crush spiritual depletion and death without another charge");
        mindCaster.discard();mindTarget.discard();
        verifySealReversal(level);

        verifyHolyField(level);
        verifyAcidRain(level);
        verifyDirectUltimateTransfer(level);
        if (Boolean.getBoolean("inversion.trbeyondPull")) verifyStellarMimic(level);
        verifyAuraBullets(level);
        verifyLimitBreaker(level);
        System.out.println("SKILL-PROBE-DONE");
    }

    private static void verifySealReversal(net.minecraft.server.level.ServerLevel level) {
        var wielder = EntityType.COW.create(level);
        var origin = EntityType.COW.create(level);
        wielder.moveTo(4, 281, 4);
        origin.moveTo(4, 281, 9);
        fundAmatsuProbe(level, wielder);
        fundAmatsuProbe(level, origin);

        var amatsu = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(wielder);
        check(skills.learnSkill(amatsu), "seal reversal wielder learns native Amatsu");
        var ability = skills.getSkill(amatsu).orElseThrow();
        ability.getOrCreateTag().putInt("preference", 3);
        var seal = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.INFINITE_IMPRISONMENT);
        var original = new net.minecraft.world.effect.MobEffectInstance(seal, 350);
        check(io.github.manasmods.tensura.effect.template.TensuraMobEffect.addEffect(wielder, original, origin, amatsu, 2),
                "native source writer applies the original sourced prison");
        var balance = TensuraStorages.getExistenceFrom(wielder);
        double before = balance.getMagicule();
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;

        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove> blockRemoval = event -> {
            if (event.getEntity() == wielder && event.getEffect().equals(seal)) event.setCanceled(true);
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove.class, blockRemoval);
        try {
            cast(wielder, 2, "authority", 2);
            check(wielder.getEffect(seal) == original && !origin.hasEffect(seal) && balance.getMagicule() == before,
                    "native removal veto preserves both seal endpoints and all magicules");
        } finally { bus.unregister(blockRemoval); }

        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable> blockApply = event -> {
            if (event.getEntity() == origin && event.getEffectInstance().getEffect().equals(seal))
                event.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.class, blockApply);
        try {
            cast(wielder, 2, "authority", 2);
            check(wielder.getEffect(seal) == original && !origin.hasEffect(seal) && balance.getMagicule() == before,
                    "native application veto preserves the original seal and refunds the attempted transfer");
        } finally { bus.unregister(blockApply); }

        var independent = new net.minecraft.world.effect.MobEffectInstance(seal, 310, 1);
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added> intervening = event -> {
            if (event.getEntity() == origin && event.getEffectInstance() != independent
                    && event.getEffectInstance().getEffect().equals(seal)) {
                origin.addEffect(independent);
                balance.setMagicule(balance.getMagicule() + 500);
            }
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added.class, intervening);
        try {
            cast(wielder, 2, "authority", 2);
            check(wielder.getEffect(seal) == original && origin.getEffect(seal) == independent
                    && independent.getDuration() == 310 && balance.getMagicule() == before + 500,
                    "a competing seal and independent credit survive the failed reflected cast");
        } finally { bus.unregister(intervening); }
        origin.removeEffect(seal);

        var reentries = new int[1];
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove> reenter = event -> {
            if (event.getEntity() == wielder && event.getEffect().equals(seal)) {
                reentries[0]++;
                amatsu.onPressed(ability, wielder, 0, 2);
            }
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove.class, reenter);
        try {
            cast(wielder, 2, "authority", 2);
            var transferred = origin.getEffect(seal);
            check(!wielder.hasEffect(seal) && transferred != null && transferred.getDuration() == 200
                    && balance.getMagicule() == before + 500 - 50000 && reentries[0] == 1,
                    "successful reversal transfers one bounded seal and charges once despite a nested cast");
            var source = (io.github.manasmods.tensura.effect.template.TensuraMobEffectInstance) (Object) transferred;
            check(wielder.getUUID().equals(source.tensura$getSource()), "the reflected seal attributes the new source to Amatsu's wielder");
            cast(wielder, 2, "authority", 2);
            check(balance.getMagicule() == before + 500 - 50000, "repeating the spent reversal incurs no new charge");
            wielder.setYHeadRot(0);
            cast(wielder, 6, "release", 5);
            check(!origin.hasEffect(seal), "Release clears the tracked reflected seal");
        } finally { bus.unregister(reenter); }
        origin.discard();
        wielder.discard();
    }

    private static void verifySuppressor(net.minecraft.server.level.ServerLevel level) {
        var caster = EntityType.COW.create(level);
        var target = EntityType.COW.create(level);
        caster.moveTo(4, 287, 4, 0, 0);
        target.moveTo(4, 287, 9, 0, 0);
        fundAmatsuProbe(level, caster);
        fundAmatsuProbe(level, target);

        var ultimate = TensuraAnother.AMATSU.get();
        var targetSkills = SkillAPI.getSkillsFrom(target);
        check(targetSkills.learnSkill(ultimate), "Suppressor target holds the Ultimate");
        var defense = targetSkills.getSkill(ultimate).orElseThrow();
        defense.setMastery(defense.getMaxMastery());

        var suppressor = io.github.manasmods.tensura.registry.skill.UniqueSkills.SUPPRESSOR.get();
        var casterSkills = SkillAPI.getSkillsFrom(caster);
        check(casterSkills.learnSkill(suppressor), "native Suppressor is acquired");
        var instance = casterSkills.getSkill(suppressor).orElseThrow();
        var slot = TensuraStorages.getAbilityFrom(caster);
        var bank = TensuraStorages.getExistenceFrom(target);
        var blockade = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.SPATIAL_BLOCKADE);
        slot.setAbilitySlot(0, suppressor, 0);

        double funds = bank.getMagicule();
        check(casterSkills.startHoldSkill(suppressor.getRegistryName(), 0, 0)
                && !target.hasEffect(blockade) && bank.getMagicule() == funds - 25000,
                "native Blockade is prevented by Amatsu for one automatic charge");

        defense.getOrCreateTag().putInt("preference", 3);
        funds = bank.getMagicule();
        instance.setCoolDown(0, 0);
        check(casterSkills.startHoldSkill(suppressor.getRegistryName(), 0, 0)
                && target.hasEffect(blockade) && bank.getMagicule() == funds,
                "Manual permits native Spatial Blockade with no defense charge");
        cast(target, 4, "causal", 3);
        check(!target.hasEffect(blockade) && bank.getMagicule() == funds - 250000,
                "State Reversal removes the actual sourced Blockade once");

        var targetHome = target.position();
        var casterHome = caster.position();
        slot.setAbilitySlot(0, suppressor, 1);
        instance.setCoolDown(0, 1);
        check(casterSkills.startHoldSkill(suppressor.getRegistryName(), 0, 1)
                && target.position().equals(casterHome) && caster.position().equals(targetHome),
                "native Suppressor Swap forcibly exchanges the two positions");
        caster.moveTo(7, 287, 9);
        var casterLater = caster.position();
        funds = bank.getMagicule();
        cast(target, 4, "causal", 3);
        check(target.position().equals(targetHome) && caster.position().equals(casterLater)
                && bank.getMagicule() == funds - 250000, "State Reversal returns only the forcibly moved victim");
        cast(target, 4, "causal", 3);
        check(target.position().equals(targetHome) && bank.getMagicule() == funds - 250000,
                "the same forced Swap cannot be rewound twice");

        var expired=new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN,1);
        check(target.addEffect(expired,caster) && !expired.tick(target,()->{}) && expired.getDuration()==0 && target.getEffect(expired.getEffect())==expired,"expired effect is still attached before selection");
        funds=bank.getMagicule();
        cast(target,4,"causal",3);
        check(bank.getMagicule()==funds && target.getEffect(expired.getEffect())==expired,"expired Causal record does not debit or remove the effect");
        target.removeEffect(expired.getEffect());
        var earlier=new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER,100);
        var during=new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN,1);
        check(target.addEffect(earlier,caster) && target.addEffect(during,caster),"independent ailment and callback expiry candidate attached");
        var eventBus=net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        int[] callbacks={0};
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove> expireInCallback=event->{
            if(event.getEntity()==target && event.getEffect().equals(during.getEffect())) {
                callbacks[0]++;
                during.tick(target,()->{});
            }
        };
        eventBus.addListener(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove.class,expireInCallback);
        try { cast(target,4,"causal",3); } finally {eventBus.unregister(expireInCallback);}
        check(callbacks[0]==1 && during.getDuration()==0 && bank.getMagicule()==funds && target.getEffect(during.getEffect())==during && target.getEffect(earlier.getEffect())==earlier,"expiry during native removal callback rejects without debit or collateral removal");
        cast(target,4,"causal",3);
        check(bank.getMagicule()==funds-250000 && !target.hasEffect(earlier.getEffect()),"unrelated active record remains eligible and costs exactly 250000");
        cast(target,4,"causal",3);
        check(bank.getMagicule()==funds-250000,"consumed record cannot recharge");
        target.removeEffect(during.getEffect());
        var wither = new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER, 80);
        var slowDig = new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN, 90);
        check(target.addEffect(wither, caster) && target.addEffect(slowDig, caster), "hostile Wither and Mining Fatigue commit");
        cast(target, 4, "causal", 3);
        check(target.getEffect(net.minecraft.world.effect.MobEffects.WITHER) == wither
                && !target.hasEffect(net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN),
                "State Reversal removes the latest tracked ailment without clearing the earlier effect");
        cast(target, 4, "causal", 3);
        check(!target.hasEffect(net.minecraft.world.effect.MobEffects.WITHER), "the earlier hostile Wither remains independently reversible");
        caster.discard();
        target.discard();
    }

    private static void fundAmatsuProbe(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.LivingEntity participant) {
        level.addFreshEntity(participant);
        participant.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
        participant.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA).setBaseValue(4000000);
        TensuraStorages.getExistenceFrom(participant).setMagicule(3000000);
        TensuraStorages.getExistenceFrom(participant).setAura(3000000);
    }

    private static void verifyLuminousDisintegration(net.minecraft.server.level.ServerLevel level) throws Exception {
        var registry = Class.forName("io.github.manasmods.tensura_neb.registry.NebEntityTypes");
        var holder = (java.util.function.Supplier<?>) registry.getField("LUMINOUS_VALENTINE").get(null);
        var luminous = (LivingEntity) ((EntityType<?>) holder.get()).create(level);
        var claimant = EntityType.COW.create(level);
        var target = EntityType.COW.create(level);
        luminous.moveTo(4.5, 249, 4.5);
        claimant.moveTo(4.5, 250, 7.5);
        var originalPosition = claimant.position();
        target.moveTo(5.5, 249, 7.5);
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        level.setBlockAndUpdate(new net.minecraft.core.BlockPos(4, 248, 7), stone);
        for (var actor : java.util.List.of(luminous, claimant, target)) fundAmatsuProbe(level, actor);
        check(SkillAPI.getSkillsFrom(claimant).learnSkill(TensuraAnother.AMATSU.get()), "Disintegration target learns Amatsu");
        var bank = TensuraStorages.getExistenceFrom(claimant);
        bank.setMagicule(4_000_000);
        var interference = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.MOVEMENT_INTERFERENCE);
        var cast = luminous.getClass().getDeclaredMethod("disintegration", LivingEntity.class);
        cast.setAccessible(true);
        cast.invoke(luminous, claimant);
        var fields = level.getEntitiesOfClass(io.github.manasmods.tensura.entity.magic.barrier.DisintegrationEntity.class,
                claimant.getBoundingBox().inflate(16), field -> field.getOwner() == luminous);
        check(fields.size() == 1, "uploaded NEB Luminous creates her native Disintegration field");
        var field = fields.getFirst();
        var origin = field.position();
        var marker = field.getUUID();
        check(!field.canHitEntity(luminous) && field.canHitEntity(claimant) && field.getDamageSource().getEntity() == luminous,
                "original field exempts Luminous and credits her damage");
        check(claimant.position().equals(origin) && !origin.equals(originalPosition) && claimant.hasEffect(interference),
                "the real boss cast relocates the target and applies its initial movement lock");
        double causalFunds = bank.getMagicule();
        cast(claimant, 4, "causal", 3);
        check(claimant.position().equals(originalPosition) && claimant.hasEffect(interference)
                        && bank.getMagicule() == causalFunds - 250_000,
                "State Reversal rewinds the boss cast's displacement at one charge");
        cast(claimant, 4, "causal", 3);
        check(claimant.position().equals(originalPosition) && !claimant.hasEffect(interference)
                        && bank.getMagicule() == causalFunds - 500_000,
                "State Reversal clears the exact initial movement lock separately");
        cast(claimant, 4, "causal", 3);
        check(bank.getMagicule() == causalFunds - 500_000, "the two initial cast records cannot be replayed");
        double balance = TensuraStorages.getExistenceFrom(claimant).getMagicule();
        cast(claimant, 2, "authority", 1);
        check(!field.canHitEntity(claimant) && field.canHitEntity(luminous)
                        && field.getDamageSource().getEntity() == claimant && field.getDamageSource().getDirectEntity() == field
                        && field.getOwner() == luminous && field.getUUID().equals(marker) && field.position().equals(origin)
                        && TensuraStorages.getExistenceFrom(claimant).getMagicule() == balance - 150000,
                "native claim transfers targeting and damage credit on the exact field");
        cast(claimant, 6, "release", 2);
        check(!field.canHitEntity(luminous) && field.canHitEntity(claimant) && field.getDamageSource().getEntity() == luminous,
                "Release restores native Disintegration ownership and immunity policy");
        var pullStart = origin.add(0.8, 0, 0);
        claimant.moveTo(pullStart);
        double pullFunds = bank.getMagicule();
        field.setAge(19);
        field.tick();
        check(claimant.position().equals(origin) && claimant.hasEffect(interference),
                "the native recurring field commits its own pull and movement lock");
        cast(claimant, 4, "causal", 3);
        check(claimant.position().equals(pullStart) && bank.getMagicule() == pullFunds - 250_000,
                "State Reversal rewinds a committed recurring field pull");
        cast(claimant, 4, "causal", 3);
        check(!claimant.hasEffect(interference) && bank.getMagicule() == pullFunds - 500_000,
                "State Reversal also clears a fresh recurring movement lock");
        field.setAge(39);
        field.tick();
        var independentMove = origin.add(1.2, 0, 0);
        claimant.moveTo(independentMove);
        cast(claimant, 4, "causal", 3);
        check(claimant.position().equals(independentMove) && bank.getMagicule() == pullFunds - 750_000
                        && !claimant.hasEffect(interference),
                "a later position change invalidates the pull record while the fresh lock remains reversible");
        cast(claimant, 2, "authority", 1);
        luminous.moveTo(4.5, 249, 1.5);
        claimant.moveTo(origin.x, origin.y, origin.z);
        target.moveTo(origin.x + 0.5, origin.y, origin.z);
        claimant.invulnerableTime = 0;
        target.invulnerableTime = 0;
        claimant.removeEffect(interference);
        float protectedHealth = claimant.getHealth();
        float exposedHealth = target.getHealth();
        field.setAge(219);
        field.tick();
        check(!claimant.hasEffect(interference) && target.hasEffect(interference)
                        && field.getDamage() == 0 && target.getHealth() == exposedHealth,
                "native NEB field applies its delayed movement lock only to exposed targets"
                        + " (damage parameter " + field.getDamage() + ", target at " + target.position()
                        + ", field bounds " + field.getBoundingBox() + ")");
        // NEB leaves both native damage flags zero. Enable the base entity's damage path as a separate control.
        field.setDamage(1);
        field.setAge(239);
        field.tick();
        check(claimant.getHealth() >= protectedHealth && !claimant.hasEffect(interference)
                        && target.getHealth() < exposedHealth,
                "damage-enabled native Disintegration tick spares the claimant and damages the exposed victim"
                        + " (claimed health " + claimant.getHealth() + ", exposed health " + target.getHealth()
                        + ", age " + field.getAge() + ")");
        field.discard();
        for (var actor : java.util.List.of(luminous, claimant, target)) actor.discard();
    }

    private static void verifyLuminousEmbrace(net.minecraft.server.level.ServerLevel level) throws Exception {
        var registry = Class.forName("io.github.manasmods.tensura_neb.registry.NebEntityTypes");
        var holder = (java.util.function.Supplier<?>) registry.getField("LUMINOUS_VALENTINE").get(null);
        var luminous = (LivingEntity) ((EntityType<?>) holder.get()).create(level);
        var target = EntityType.COW.create(level);
        luminous.moveTo(4, 249, 4);
        target.moveTo(4, 249, 7);
        fundAmatsuProbe(level, luminous);
        fundAmatsuProbe(level, target);
        var source = TensuraStorages.getExistenceFrom(luminous);
        var victim = TensuraStorages.getExistenceFrom(target);
        var effect = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.LUST_EMBRACEMENT);
        var embrace = luminous.getClass().getMethod("embraceDrain", LivingEntity.class);
        source.setMagicule(400_000);
        source.setAura(400_000);
        victim.setMagicule(500_000);
        victim.setAura(500_000);
        embrace.invoke(luminous, target);
        check(target.hasEffect(effect), "uploaded NEB Luminous starts her native Lust Embracement");
        effect.value().applyEffectTick(target, target.getEffect(effect).getAmplifier());
        check(victim.getMagicule() < 500_000 && victim.getAura() < 500_000
                        && source.getMagicule() > 400_000 && source.getAura() > 400_000,
                "the actual delayed Embracement tick drains both pools through Tensura");
        target.removeEffect(effect);
        check(SkillAPI.getSkillsFrom(target).learnSkill(TensuraAnother.AMATSU.get()), "Embracement target learns Amatsu");
        cast(target, 1, "law", 5);
        source.setMagicule(400_000);
        source.setAura(400_000);
        victim.setMagicule(500_000);
        victim.setAura(500_000);
        embrace.invoke(luminous, target);
        effect.value().applyEffectTick(target, target.getEffect(effect).getAmplifier());
        double movedMagicules = victim.getMagicule() - 500_000;
        double movedAura = victim.getAura() - 500_000;
        check(movedMagicules > 0 && movedAura > 0 && 400_000 - source.getMagicule() == movedMagicules
                        && 400_000 - source.getAura() == movedAura,
                "Energy Reversal flips NEB Luminous's delayed drain with both pools conserved"
                        + " (magicules " + movedMagicules + ", aura " + movedAura + ")");
        target.discard();
        luminous.discard();
    }

    private static void verifyAntiSkillTouch(net.minecraft.server.level.ServerLevel level) {
        var attacker = EntityType.COW.create(level);
        var target = EntityType.COW.create(level);
        attacker.moveTo(3, 248, 3);
        target.moveTo(4, 248, 3);
        fundAmatsuProbe(level, attacker);
        fundAmatsuProbe(level, target);
        var antiSkill = io.github.manasmods.tensura.registry.skill.UniqueSkills.ANTI_SKILL.get();
        var nativeInstance = new io.github.manasmods.tensura.ability.TensuraSkillInstance(antiSkill);
        nativeInstance.setToggled(true);
        var amatsu = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(target);
        check(skills.learnSkill(amatsu), "Anti-Skill target learns Amatsu");
        var defense = skills.getSkill(amatsu).orElseThrow();
        var bank = TensuraStorages.getExistenceFrom(target);
        var suppression = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.ANTI_SKILL);
        var confusion = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.CONFUSION);
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(confusion, 100));
        double funds = bank.getMagicule();
        var damage = io.github.manasmods.manascore.network.api.util.Changeable.of(4f);
        antiSkill.onTouchEntity(nativeInstance, attacker, target, level.damageSources().generic(), damage);
        check(bank.getMagicule() == funds && !target.hasEffect(suppression) && target.hasEffect(confusion),
                "an ineligible Anti-Skill touch leaves the defensive balance unchanged");
        boolean meleeAllowed = antiSkill.onTouchEntity(nativeInstance, attacker, target, level.damageSources().mobAttack(attacker), damage);
        check(meleeAllowed && damage.get() == 4 && !target.hasEffect(suppression)
                        && target.hasEffect(confusion) && bank.getMagicule() == funds - 25_000,
                "Anti-Skill defense preserves the tagged effect and normal melee at one charge");
        defense.getOrCreateTag().putInt("preference", 3);
        antiSkill.onTouchEntity(nativeInstance, attacker, target, level.damageSources().mobAttack(attacker), damage);
        check(target.hasEffect(suppression) && !target.hasEffect(confusion) && bank.getMagicule() == funds - 25_000,
                "Manual permits Anti-Skill suppression and its native removal without another charge");
        attacker.discard();
        target.discard();
    }

    private static void verifyTantalusHarvest(net.minecraft.server.level.ServerLevel level) throws Exception {
        var source = ricochetPlayer(level, "TantalusSource");
        source.moveTo(4, 248, 4);
        level.addNewPlayer(source);
        source.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                .setBaseValue(4_000_000);
        var sourceBank = TensuraStorages.getExistenceFrom(source);
        sourceBank.setMagicule(3_000_000);
        sourceBank.setSoulPoints(25_000);
        var victim = EntityType.COW.create(level);
        victim.moveTo(4, 248, 7);
        fundAmatsuProbe(level, victim);
        var victimBank = TensuraStorages.getExistenceFrom(victim);
        victimBank.setPermanentOwner(source.getUUID());
        var amatsu = TensuraAnother.AMATSU.get();
        var copy = io.github.manasmods.tensura.registry.skill.CommonSkills.TELEPATHY.get();
        var skills = SkillAPI.getSkillsFrom(victim);
        check(skills.learnSkill(amatsu) && skills.learnSkill(copy), "Tantalus subordinate learns Amatsu and an eligible skill");
        var defense = skills.getSkill(amatsu).orElseThrow();
        var copyInstance = skills.getSkill(copy).orElseThrow();
        copyInstance.setMastery(0);
        var tantalus = nightmareAbility("UltimateSkills", "TANTALUS");
        var nativeInstance = new io.github.manasmods.tensura.ability.TensuraSkillInstance(tantalus);
        var sourceSkills = SkillAPI.getSkillsFrom(source);
        int ownReward = (int) Math.round(io.github.manasmods.tensura.util.EnergyHelper.getMaxEP(victim) / 1000.0);
        int souls = sourceBank.getSoulPoints();
        double funds = victimBank.getMagicule();
        float health = victim.getHealth();
        tantalus.onPressed(nativeInstance, source, 0, 2);
        check(victim.isAlive() && victim.getHealth() == health && victimBank.getMagicule() == funds - 50_000
                        && sourceBank.getSoulPoints() == souls && sourceSkills.getSkill(copy).isEmpty(),
                "native Soul Destruction pays one defense charge and grants neither souls nor copied skills"
                        + " (health " + victim.getHealth() + ", cost " + (funds - victimBank.getMagicule())
                        + ", souls " + sourceBank.getSoulPoints() + ")");
        defense.getOrCreateTag().putInt("preference", 3);
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent> veto =
                event -> { if (event.getEntity() == victim) event.setCanceled(true); };
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent.class, veto);
        try {
            tantalus.onPressed(nativeInstance, source, 0, 2);
            check(victim.isAlive() && sourceBank.getSoulPoints() == souls && sourceSkills.getSkill(copy).isEmpty(),
                    "an independent veto also prevents Soul Destruction rewards and copying");
        } finally { bus.unregister(veto); }
        var guarded = EntityType.COW.create(level);
        guarded.moveTo(4, 248, 8);
        fundAmatsuProbe(level, guarded);
        var guardedBank = TensuraStorages.getExistenceFrom(guarded);
        guardedBank.setPermanentOwner(source.getUUID());
        var guardedSkills = SkillAPI.getSkillsFrom(guarded);
        var guardedCopy = io.github.manasmods.tensura.registry.skill.CommonSkills.RANGED_BARRIER.get();
        check(guardedSkills.learnSkill(amatsu) && guardedSkills.learnSkill(guardedCopy),
                "a second subordinate can independently contest the same Soul Destruction cast");
        guardedSkills.getSkill(guardedCopy).orElseThrow().setMastery(0);
        double guardedFunds = guardedBank.getMagicule();
        tantalus.onPressed(nativeInstance, source, 0, 2);
        check(victim.isDeadOrDying() && sourceBank.getSoulPoints() > souls && sourceSkills.getSkill(copy).isPresent(),
                "a committed Manual harvest gives the native reward and copies its eligible skill"
                        + " (health " + victim.getHealth() + ", alive " + victim.isAlive()
                        + ", souls " + sourceBank.getSoulPoints() + ", copied " + sourceSkills.getSkill(copy).isPresent() + ")");
        check(guarded.isAlive() && guardedBank.getMagicule() == guardedFunds - 50_000
                        && sourceSkills.getSkill(guardedCopy).isEmpty(),
                "one committed death does not authorize copying from the other subordinate");
        check(sourceBank.getSoulPoints() == souls + ownReward,
                "a mixed cast credits exactly the native reward of the defeated subordinate");
        guarded.discard();
        victim.discard();
        source.discard();
    }

    private static void verifyNightmareSoulExecutions(net.minecraft.server.level.ServerLevel level) throws Exception {
        var caster = EntityType.ZOMBIE.create(level);
        caster.moveTo(4, 248, 4);
        fundAmatsuProbe(level, caster);
        var attack = nightmareAbility("UltimateSkills", "BEELZEBUTH");
        var skills = SkillAPI.getSkillsFrom(caster);
        check(skills.learnSkill(attack), "caster learns Nightmare's native Beelzebuth");
        var instance = skills.getSkill(attack).orElseThrow();
        TensuraStorages.getAbilityFrom(caster).setAbilitySlot(0, attack, 6);
        var target = EntityType.COW.create(level);
        var bystander = EntityType.COW.create(level);
        target.moveTo(4, 248, 7);
        bystander.moveTo(6, 248, 7);
        fundAmatsuProbe(level, target);
        fundAmatsuProbe(level, bystander);
        target.setHealth(1);
        bystander.setHealth(1);
        var targetSkills = SkillAPI.getSkillsFrom(target);
        targetSkills.learnSkill(TensuraAnother.AMATSU.get());
        var protection = targetSkills.getSkill(TensuraAnother.AMATSU.get()).orElseThrow();
        var bank = TensuraStorages.getExistenceFrom(target);
        double funds = bank.getMagicule();
        boolean held = attack.onHeld(instance, caster, 15, 6);
        check(held && target.isAlive() && target.getHealth() == 1 && bank.getMagicule() == funds - 50_000,
                "Beelzebuth Soul Steal contests its lethal native branch at one charge"
                        + " (health " + target.getHealth() + ", cost " + (funds - bank.getMagicule()) + ")");
        check(bystander.isDeadOrDying(), "Soul Steal can still kill an unprotected bystander in the same cast");
        protection.getOrCreateTag().putInt("preference", 3);
        attack.onHeld(instance, caster, 15, 6);
        check(target.isDeadOrDying() && bank.getMagicule() == funds - 50_000,
                "Beelzebuth Soul Steal keeps its native lethal behavior in Manual");
        bystander.discard();
        target.discard();
        caster.discard();
    }

    private static void verifyNativeDominate(net.minecraft.server.level.ServerLevel level) {
        var caster = EntityType.ZOMBIE.create(level);
        var target = EntityType.COW.create(level);
        caster.moveTo(4, 248, 4);
        target.moveTo(4, 248, 7);
        fundAmatsuProbe(level, caster);
        fundAmatsuProbe(level, target);
        var mind = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.MIND_CONTROL);
        var skills = SkillAPI.getSkillsFrom(target);
        check(skills.learnSkill(TensuraAnother.AMATSU.get()), "Dominate target learns Amatsu");
        var defense = skills.getSkill(TensuraAnother.AMATSU.get()).orElseThrow();
        var dominate = io.github.manasmods.tensura.registry.magic.AspectualMagics.DOMINATE.get();
        var instance = new io.github.manasmods.tensura.ability.TensuraSkillInstance(dominate);
        var bank = TensuraStorages.getExistenceFrom(target);
        double funds = bank.getMagicule();
        double limit = io.github.manasmods.tensura.util.EnergyHelper.getMaxEP(target) + 1;
        io.github.manasmods.tensura.ability.magic.aspectual.mental.DominateMagic.dominate(instance, caster, 0, target, 0, 200);
        check(bank.getMagicule() == funds && !target.hasEffect(mind), "an ineligible Dominate costs no defense charge");
        var casterBank = TensuraStorages.getExistenceFrom(caster);
        casterBank.setMagicule(0);
        io.github.manasmods.tensura.ability.magic.aspectual.mental.DominateMagic.dominate(instance, caster, 0, target, limit, 200);
        check(bank.getMagicule() == funds && !target.hasEffect(mind), "an unaffordable Dominate costs no defense charge");
        casterBank.setMagicule(3_000_000);
        io.github.manasmods.tensura.ability.magic.aspectual.mental.DominateMagic.dominate(instance, caster, 0, target, limit, 200);
        check(bank.getTemporaryOwner() == null && !target.hasEffect(mind) && bank.getMagicule() == funds - 25_000,
                "native Dominate preserves ownership and status at one Authority charge");
        defense.getOrCreateTag().putInt("preference", 3);
        io.github.manasmods.tensura.ability.magic.aspectual.mental.DominateMagic.dominate(instance, caster, 0, target, limit, 200);
        check(caster.getUUID().equals(bank.getTemporaryOwner()) && target.hasEffect(mind)
                        && bank.getMagicule() == funds - 25_000,
                "Manual permits native Dominate to set temporary ownership and Mind Control");
        target.discard();
        caster.discard();
    }

    private static void verifySyntheticMammon(net.minecraft.server.level.ServerLevel level) throws Exception {
        var caster = EntityType.ZOMBIE.create(level);
        var target = EntityType.COW.create(level);
        caster.moveTo(4, 248, 4, 0, 0);
        target.moveTo(4, 248, 7);
        fundAmatsuProbe(level, caster);
        fundAmatsuProbe(level, target);
        caster.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                .setBaseValue(20_000_000);
        target.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_SPIRITUAL_HEALTH)
                .setBaseValue(20_000);
        var casterBank = TensuraStorages.getExistenceFrom(caster);
        casterBank.setMagicule(0);
        var ability = nightmareAbility("UltimateSkills", "SYNTHETIC_MAMMON");
        var instance = new io.github.manasmods.tensura.ability.TensuraSkillInstance(ability);
        var bank = TensuraStorages.getExistenceFrom(target);
        var skills = SkillAPI.getSkillsFrom(target);
        check(skills.learnSkill(TensuraAnother.AMATSU.get()), "Synthetic Mammon target learns Amatsu");
        var defense = skills.getSkill(TensuraAnother.AMATSU.get()).orElseThrow();
        var mind = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.MIND_CONTROL);
        double funds = bank.getMagicule();
        ability.onPressed(instance, caster, 0, 0);
        check(bank.getTemporaryOwner() == null && bank.getMagicule() == funds,
                "an unaffordable Overwrite Loyalty costs no defense charge");
        casterBank.setMagicule(10_000_000);
        ability.onPressed(instance, caster, 0, 0);
        check(bank.getTemporaryOwner() == null && !target.hasEffect(mind) && bank.getMagicule() == funds - 25_000,
                "Overwrite Loyalty cannot write temporary ownership or Mind Control after a successful contest"
                        + " (cost " + (funds - bank.getMagicule()) + ")");
        defense.getOrCreateTag().putInt("preference", 3);
        ability.onPressed(instance, caster, 0, 0);
        check(caster.getUUID().equals(bank.getTemporaryOwner()) && target.hasEffect(mind),
                "native Overwrite Loyalty still establishes ownership in Manual");
        bank.setSpiritualHealth(10_000);
        funds = bank.getMagicule();
        defense.getOrCreateTag().putInt("preference", 0);
        ability.onPressed(instance, caster, 0, 1);
        check(target.isAlive() && bank.getSpiritualHealth() == 10_000 && bank.getMagicule() == funds - 50_000,
                "a subordinate can defend against its controller's lethal Soul Plunder"
                        + " (SHP " + bank.getSpiritualHealth() + ", cost " + (funds - bank.getMagicule()) + ")");
        var resistance = io.github.manasmods.tensura.registry.skill.ResistanceSkills.SPIRITUAL_ATTACK_RESISTANCE.get();
        if (skills.getSkill(resistance).isEmpty()) skills.learnSkill(resistance);
        skills.getSkill(resistance).orElseThrow().setMastery(0);
        instance.setCoolDown(0, 1);
        ability.onPressed(instance, caster, 0, 1);
        check(bank.getSpiritualHealth() == 10_000 && bank.getMagicule() == funds - 100_000,
                "Absolute Defense also contests the direct reduced Soul Plunder branch");
        defense.getOrCreateTag().putInt("preference", 1);
        instance.setCoolDown(0, 1);
        ability.onPressed(instance, caster, 0, 1);
        check(bank.getSpiritualHealth() == 5_000 && bank.getMagicule() == funds - 100_000,
                "Efficient permits reduced nonlethal Soul Plunder without a charge"
                        + " (SHP " + bank.getSpiritualHealth() + ", cost " + (funds - bank.getMagicule()) + ")");
        skills.forgetSkill(resistance);
        defense.getOrCreateTag().putInt("preference", 3);
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent> veto =
                event -> { if (event.getEntity() == target) event.setCanceled(true); };
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent.class, veto);
        try {
            instance.setCoolDown(0, 1);
            ability.onPressed(instance, caster, 0, 1);
            check(target.isAlive() && bank.getSpiritualHealth() == 5_000 && bank.getMagicule() == funds - 100_000,
                    "an independent damage veto preserves the subordinate's pre-cast spiritual health");
        } finally { bus.unregister(veto); }
        instance.setCoolDown(0, 1);
        ability.onPressed(instance, caster, 0, 1);
        check(target.isDeadOrDying() && bank.getSpiritualHealth() == 0, "Manual preserves committed Soul Plunder");
        target.discard();

        var unowned = EntityType.COW.create(level);
        unowned.moveTo(4, 248, 7);
        fundAmatsuProbe(level, unowned);
        unowned.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_SPIRITUAL_HEALTH)
                .setBaseValue(20_000);
        var unownedBank = TensuraStorages.getExistenceFrom(unowned);
        unownedBank.setSpiritualHealth(10_000);
        var unownedSkills = SkillAPI.getSkillsFrom(unowned);
        check(unownedSkills.learnSkill(TensuraAnother.AMATSU.get()), "an unowned Steal Life target learns Amatsu");
        var unownedDefense = unownedSkills.getSkill(TensuraAnother.AMATSU.get()).orElseThrow();
        caster.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                .setBaseValue(4_000_000);
        TensuraStorages.getExistenceFrom(caster).setMagicule(3_000_000);
        caster.setShiftKeyDown(true);
        ability.onPressed(instance, caster, 0, 2);
        caster.setShiftKeyDown(false);
        double unownedFunds = unownedBank.getMagicule();
        ability.onPressed(instance, caster, 0, 2);
        check(unownedBank.getSpiritualHealth() == 10_000 && unownedBank.getMagicule() == unownedFunds - 50_000,
                "Steal Life's nonlethal branch uses the same defense for an unowned target");
        unownedDefense.getOrCreateTag().putInt("preference", 3);
        instance.setCoolDown(0, 2);
        ability.onPressed(instance, caster, 0, 2);
        check(unownedBank.getSpiritualHealth() == 7_000 && unownedBank.getMagicule() == unownedFunds - 50_000,
                "Manual preserves Steal Life's direct loss");
        unowned.discard();
        caster.discard();
    }

    private static void verifySyntheticMammonPvp(net.minecraft.server.level.ServerLevel level) throws Exception {
        var caster = ricochetPlayer(level, "MammonCaster");
        var target = ricochetPlayer(level, "MammonTarget");
        caster.moveTo(4, 248, 4, 0, 0);
        target.moveTo(4, 248, 7);
        level.addNewPlayer(caster);
        level.addNewPlayer(target);
        var maxMagicules = io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE;
        caster.getAttribute(maxMagicules).setBaseValue(4_000_000);
        target.getAttribute(maxMagicules).setBaseValue(4_000_000);
        target.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_SPIRITUAL_HEALTH)
                .setBaseValue(20_000);
        TensuraStorages.getExistenceFrom(caster).setMagicule(3_000_000);
        var bank = TensuraStorages.getExistenceFrom(target);
        bank.setMagicule(3_000_000);
        bank.setSpiritualHealth(10_000);
        var ability = nightmareAbility("UltimateSkills", "SYNTHETIC_MAMMON");
        var instance = new io.github.manasmods.tensura.ability.TensuraSkillInstance(ability);
        caster.setShiftKeyDown(true);
        ability.onPressed(instance, caster, 0, 2);
        caster.setShiftKeyDown(false);
        var server = level.getServer();
        boolean pvp = server.isPvpAllowed();
        try {
            server.setPvpAllowed(false);
            ability.onPressed(instance, caster, 0, 2);
            check(target.isAlive() && bank.getSpiritualHealth() == 10_000,
                    "PvP off protects a player without Amatsu from a direct Steal Life write");
            server.setPvpAllowed(true);
            instance.setCoolDown(0, 2);
            ability.onPressed(instance, caster, 0, 2);
            check(target.isAlive() && bank.getSpiritualHealth() == 7_000,
                    "the same Steal Life cast commits its native direct loss with PvP on");
        } finally {
            server.setPvpAllowed(pvp);
            target.discard();
            caster.discard();
        }
    }

    // Create an addon-like subclass without registering a new gameplay entity type.
    private static <T> T foreignField(Class<T> base, net.minecraft.server.level.ServerLevel level, LivingEntity owner) {
        try {
            var ctor = java.util.Arrays.stream(base.getConstructors()).filter(c -> c.getParameterCount() == 2
                    && c.getParameterTypes()[0].isInstance(level) && c.getParameterTypes()[1].isInstance(owner))
                    .findFirst().orElseThrow();
            var descriptor = org.objectweb.asm.Type.getConstructorDescriptor(ctor);
            var parent = org.objectweb.asm.Type.getInternalName(base);
            var writer = new org.objectweb.asm.ClassWriter(0);
            var name = SkillProbe.class.getPackageName().replace('.', '/') + "/Foreign" + base.getSimpleName();
            writer.visit(65, 1, name, null, parent, null);
            var method = writer.visitMethod(1, "<init>", descriptor, null, null);
            method.visitCode();
            for (int i = 0; i < 3; i++) method.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, i);
            method.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL, parent, "<init>", descriptor, false);
            method.visitInsn(org.objectweb.asm.Opcodes.RETURN);
            method.visitMaxs(3, 3);
            method.visitEnd();
            writer.visitEnd();
            var child = java.lang.invoke.MethodHandles.lookup().defineClass(writer.toByteArray());
            return base.cast(child.getConstructor(ctor.getParameterTypes()).newInstance(level, owner));
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError(ex);
        }
    }

    private static void verifyPhysicalBarrier(net.minecraft.server.level.ServerLevel level) {
        var owner = EntityType.COW.create(level);
        var claimant = EntityType.COW.create(level);
        var attacker = EntityType.ZOMBIE.create(level);
        owner.moveTo(4, 249, 4, 0, 0);
        claimant.moveTo(8, 249, 6);
        attacker.moveTo(8, 249, 9);
        for (var actor : java.util.List.of(owner, claimant, attacker)) fundAmatsuProbe(level, actor);
        var ranged = io.github.manasmods.tensura.registry.skill.CommonSkills.RANGED_BARRIER.get();
        var resistance = io.github.manasmods.tensura.registry.skill.ResistanceSkills.PHYSICAL_ATTACK_NULLIFICATION.get();
        var skills = SkillAPI.getSkillsFrom(claimant);
        check(skills.learnSkill(TensuraAnother.AMATSU.get()), "physical barrier claimant learns Amatsu");
        check(skills.getSkill(resistance).isPresent() || skills.learnSkill(resistance),
                "claimant has native Physical Attack Nullification");
        skills.getSkill(resistance).orElseThrow().setToggled(true);
        var foreignHoly = foreignField(io.github.manasmods.tensura.entity.magic.barrier.HolyFieldEntity.class, level, owner);
        var foreignRain = foreignField(io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity.class, level, owner);
        var bank = TensuraStorages.getExistenceFrom(claimant);
        for (var foreign : java.util.List.of(foreignHoly, foreignRain)) {
            foreign.setPos(claimant.position());
            level.addFreshEntity(foreign);
            double before = bank.getMagicule();
            cast(claimant, 2, "authority", 1);
            var instance = skills.getSkill(TensuraAnother.AMATSU.get()).orElseThrow();
            check(foreign.getOwner() == owner && bank.getMagicule() == before && instance.getCoolDown(2) == 0,
                    "unknown " + foreign.getClass().getSuperclass().getSimpleName()
                    + " subclass retains owner without charge or cooldown");
            foreign.discard();
        }
        ranged.onPressed(new io.github.manasmods.tensura.ability.TensuraSkillInstance(ranged), owner, 0, 0);
        var fields = level.getEntitiesOfClass(io.github.manasmods.tensura.entity.magic.barrier.RangedBarrierEntity.class,
                owner.getBoundingBox().inflate(32), field -> field.getOwner() == owner);
        check(fields.size() == 1, "a native Ranged Barrier skill cast creates one physical barrier");
        var field = fields.getFirst();
        var id = field.getUUID();
        var position = field.position();
        var hit = level.damageSources().mobAttack(attacker);
        float health = field.getHealth();
        field.hurt(hit, 4);
        check(field.getHealth() == health - 4, "native barrier uses the original owner's unmodified physical defense");
        double funds = TensuraStorages.getExistenceFrom(claimant).getMagicule();
        cast(claimant, 2, "authority", 1);
        check(TensuraStorages.getExistenceFrom(claimant).getMagicule() == funds - 150000
                        && field.getOwner() == owner && field.getUUID().equals(id) && field.position().equals(position),
                "Authority leases a real physical barrier without changing saved ownership or position");
        health = field.getHealth();
        field.hurt(hit, 4);
        check(field.getHealth() == health,
                "leased physical barrier uses the claimant's native resistance"
                        + " (lost " + (health - field.getHealth()) + ")");
        cast(claimant, 6, "release", 2);
        health = field.getHealth();
        field.hurt(hit, 4);
        check(field.getHealth() == health - 4 && field.getOwner() == owner,
                "Release restores the original barrier's physical resistance policy");
        field.discard();
        for (var actor : java.util.List.of(owner, claimant, attacker)) actor.discard();
    }

    private static void verifyHolyField(net.minecraft.server.level.ServerLevel level) {
        var original = EntityType.COW.create(level);
        var claimant = EntityType.COW.create(level);
        var control = EntityType.COW.create(level);
        original.moveTo(4, 296, 4);
        claimant.moveTo(4, 296, 8);
        control.moveTo(8, 296, 8);
        for (var actor : java.util.List.of(original, claimant, control)) fundAmatsuProbe(level, actor);

        var claimantSkills = SkillAPI.getSkillsFrom(claimant);
        check(claimantSkills.learnSkill(TensuraAnother.AMATSU.get()), "Holy Field claimant has Amatsu");
        claimantSkills.getSkill(TensuraAnother.AMATSU.get()).orElseThrow().getOrCreateTag().putInt("preference", 3);
        var field = new io.github.manasmods.tensura.entity.magic.barrier.HolyFieldEntity(level, original);
        field.setPos(6, 296, 6);
        field.setSize(8);
        field.setTickEachHit(1);
        field.setLife(500);
        level.addFreshEntity(field);
        var magicSeal = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.ANTI_MAGIC);
        field.tick();
        check(field.getOwner() == original && !original.hasEffect(magicSeal) && claimant.hasEffect(magicSeal)
                && control.hasEffect(magicSeal), "unclaimed native Holy Field suppresses foreign targets only");
        claimant.removeAllEffects();
        control.removeAllEffects();

        var bank = TensuraStorages.getExistenceFrom(claimant);
        double funds = bank.getMagicule();
        var fieldId = field.getUUID();
        var anchor = field.position();
        cast(claimant, 2, "authority", 1);
        check(field.getUUID().equals(fieldId) && field.getOwner() == claimant && field.position().equals(anchor)
                && bank.getMagicule() == funds - 150000, "Authority hijacks the existing Holy Field in place and pays once");
        field.tick();
        check(!claimant.hasEffect(magicSeal) && original.hasEffect(magicSeal) && control.hasEffect(magicSeal),
                "claimed Holy Field applies native suppression to its former owner and exempts new controller");
        check(field.canWalkThrough(claimant) && !field.canWalkThrough(original),
                "claimed Holy Field gives traversal priority to the effective controller");
        control.removeAllEffects();
        var regions = TensuraStorages.getWorldRestrictionFrom(level);
        var zone = new io.github.manasmods.tensura.storage.restriction.template.WorldRestrictionInstance(
                control.blockPosition().offset(-1, -1, -1), control.blockPosition().offset(1, 2, 1), level.dimension());
        zone.addBannedAbility(TensuraAnother.AMATSU.get(), 2);
        regions.addRestriction("holyfieldprobe", zone);
        try {
            field.tick();
            check(!control.hasEffect(magicSeal) && field.getOwner() == claimant,
                    "claimed Holy Field respects an Authority-banned recipient region without ending the claim");
        } finally { regions.removeRestriction("holyfieldprobe"); }

        cast(claimant, 6, "release", 2);
        original.removeAllEffects();
        field.tick();
        check(field.getOwner() == original && !original.hasEffect(magicSeal) && claimant.hasEffect(magicSeal),
                "Release Claims restores the original owner and native suppression targets");

        claimant.removeAllEffects();
        control.removeAllEffects();
        var secondSkills = SkillAPI.getSkillsFrom(control);
        check(secondSkills.learnSkill(TensuraAnother.AMATSU.get()), "second Holy Field claimant learns Amatsu");
        var second = secondSkills.getSkill(TensuraAnother.AMATSU.get()).orElseThrow();
        second.setMastery(second.getMaxMastery());
        TensuraStorages.getExistenceFrom(original).setEP(10000);
        bank.setEP(2000000);
        bank.setMagicule(3000000);
        var secondBank = TensuraStorages.getExistenceFrom(control);
        secondBank.setEP(2000000000);
        secondBank.setMagicule(3000000);
        var clock = level.getServer().getWorldData().overworldData();
        long begin = level.getGameTime();
        try {
            cast(claimant, 2, "authority", 1);
            check(field.getOwner() == claimant, "first Holy Field lease restores effective control after a new cast"
                    + " (balance " + bank.getMagicule() + ", EP " + bank.getEP() + ")");
            clock.setGameTime(begin + 50);
            cast(control, 2, "authority", 1);
            check(field.getOwner() == control, "second Holy Field lease displaces the first");
            clock.setGameTime(begin + 200);
            check(field.getOwner() == control, "older lease expiry preserves the newer Holy Field controller");
            clock.setGameTime(begin + 250);
            check(field.getOwner() == original, "final lease expiry restores the original Holy Field owner");
        } finally {
            clock.setGameTime(begin);
        }
        field.discard();
        original.discard();
        claimant.discard();
        control.discard();
    }

    private static void verifyAcidRain(net.minecraft.server.level.ServerLevel level) {
        var original = EntityType.COW.create(level);
        var claimant = EntityType.COW.create(level);
        var bystander = EntityType.COW.create(level);
        original.moveTo(4, 299, 4);
        claimant.moveTo(4, 299, 7);
        bystander.moveTo(7, 299, 4);
        for (var entity : java.util.List.of(original, claimant, bystander)) {
            fundAmatsuProbe(level, entity);
        }
        var amatsu = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(claimant);
        check(skills.learnSkill(amatsu), "Acid Rain claimant learns Amatsu");
        skills.getSkill(amatsu).orElseThrow().getOrCreateTag().putInt("preference", 3);
        var rain = new io.github.manasmods.tensura.entity.magic.barrier.AcidRainEntity(level, original);
        rain.setSize(4);
        rain.setDamage(8);
        rain.setTickEachHit(1);
        rain.setLife(300);
        rain.setFollowOwner(true);
        rain.setPos(original.position());
        level.addFreshEntity(rain);
        var poison = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.FATAL_POISON);
        float originalHealth = original.getHealth();
        float claimantHealth = claimant.getHealth();
        rain.tick();
        var nativeAnchor = rain.position();
        check(rain.getOwner() == original && original.getHealth() == originalHealth
                && claimant.getHealth() < claimantHealth && claimant.hasEffect(poison),
                "unclaimed native Acid Rain harms the claimant and spares the source");
        claimant.removeAllEffects();
        bystander.removeAllEffects();
        bystander.invulnerableTime = 0;
        float independentHealth = bystander.getHealth();
        claimantHealth = claimant.getHealth();

        var bank = TensuraStorages.getExistenceFrom(claimant);
        double funds = bank.getMagicule();
        var id = rain.getUUID();
        cast(claimant, 2, "authority", 1);
        check(rain.getOwner() == claimant && rain.getUUID().equals(id) && bank.getMagicule() == funds - 150000,
                "Authority transfers Acid Rain control without replacing the native field");
        rain.tick();
        check(rain.position().equals(nativeAnchor) && claimant.getHealth() == claimantHealth
                && !claimant.hasEffect(poison) && original.getHealth() < originalHealth && original.hasEffect(poison)
                && bystander.getHealth() < independentHealth && bystander.hasEffect(poison),
                "claimed Acid Rain preserves its anchor and moves native damage and poison permissions");

        original.moveTo(5, 299, 4);
        rain.tick();
        check(rain.getOwner() == claimant && rain.getX() == original.getX() && rain.getX() != claimant.getX(),
                "claimed Acid Rain follows the original moving anchor");
        bystander.removeAllEffects();
        bystander.invulnerableTime = 0;
        independentHealth = bystander.getHealth();
        var regions = TensuraStorages.getWorldRestrictionFrom(level);
        var zone = new io.github.manasmods.tensura.storage.restriction.template.WorldRestrictionInstance(
                bystander.blockPosition().offset(-1, -1, -1), bystander.blockPosition().offset(1, 2, 1), level.dimension());
        zone.addBannedAbility(amatsu, 2);
        regions.addRestriction("acidrainprobe", zone);
        try {
            rain.tick();
            check(bystander.getHealth() == independentHealth && !bystander.hasEffect(poison)
                    && rain.getOwner() == claimant, "claimed Acid Rain respects Authority bans at the recipient");
        } finally { regions.removeRestriction("acidrainprobe"); }

        cast(claimant, 6, "release", 2);
        original.removeAllEffects();
        original.invulnerableTime = 0;
        claimant.invulnerableTime = 0;
        originalHealth = original.getHealth();
        claimantHealth = claimant.getHealth();
        rain.tick();
        check(rain.getOwner() == original && original.getHealth() == originalHealth && !original.hasEffect(poison)
                && claimant.getHealth() < claimantHealth && claimant.hasEffect(poison),
                "releasing Acid Rain returns the original damage exemption on the same carrier");
        rain.discard();
        for (var entity : java.util.List.of(original, claimant, bystander)) entity.discard();
    }

    private static void verifyNightmareBouncingBullet(net.minecraft.server.level.ServerLevel level) throws Exception {
        var shooter = EntityType.COW.create(level);
        var defender = EntityType.COW.create(level);
        shooter.moveTo(4.5, 248, 4.5, 0, 0);
        defender.moveTo(4.5, 248, 8.5, 180, 0);
        for (var entity : java.util.List.of(shooter, defender)) {
            entity.tickCount = 120;
            entity.setNoAi(true);
            entity.setNoGravity(true);
            fundAmatsuProbe(level, entity);
        }
        var amatsu = TensuraAnother.AMATSU.get();
        var casterSkills = SkillAPI.getSkillsFrom(shooter);
        var defenderSkills = SkillAPI.getSkillsFrom(defender);
        check(casterSkills.learnSkill(amatsu) && defenderSkills.learnSkill(amatsu),
                "both Nightmare bullet participants have native Amatsu");
        for (var skills : java.util.List.of(casterSkills, defenderSkills)) {
            skills.getSkill(amatsu).orElseThrow().getOrCreateTag().putInt("preference", 3);
        }
        var bulletType = Class.forName("com.github.hvnbael.trnightmare.entity.projectile.BouncingAuraBulletProjectile");
        var bank = TensuraStorages.getExistenceFrom(defender);
        var breaker = nightmareAbility("UniqueSkills", "BREAKER");
        var abaddon = nightmareAbility("UltimateSkills", "ABADDON");
        var wall = new net.minecraft.core.BlockPos(4, 249, 5);
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        for (var ability : java.util.List.of(breaker, abaddon)) {
            String name = ability.getRegistryName().toString();
            shooter.moveTo(4.5, 248, 4.5, 0, 0);
            defender.moveTo(4.5, 248, 8.5, 180, 0);
            var instance = new io.github.manasmods.tensura.ability.TensuraSkillInstance(ability);
            instance.getOrCreateTag().putInt("PowerScale", 50);
            ability.onRelease(instance, shooter, 100, 0, 0);
            var bullets = level.getEntitiesOfClass(io.github.manasmods.tensura.entity.projectile.magic.AuraBulletProjectile.class,
                    shooter.getBoundingBox().inflate(16), bulletType::isInstance);
            check(bullets.size() >= 2 && bullets.stream().allMatch(bullet -> bullet.getOwner() == shooter
                    && bullet.getDeltaMovement().lengthSqr() > 0
                    && com.vance.tensura_another.Provenance.protects(bullet, shooter)),
                    name + " released volley records its Amatsu owner on each moving carrier");
            var moved = bullets.getFirst();
            var independent = bullets.getLast();
            for (var bullet : bullets) bullet.setPos(10.5, 249, 6.5);
            moved.setPos(4.5, 249.25, 7.5);
            moved.setDeltaMovement(0, 0, 1);
            var id = moved.getUUID();
            double funds = bank.getMagicule();
            cast(defender, 3, "vector", 0);
            check(moved.getOwner() == defender && moved.getUUID().equals(id) && moved.getDeltaMovement().z == -1
                    && independent.getOwner() == shooter && bank.getMagicule() == funds - 5000,
                    name + " Vector reflects one real bullet and preserves the sibling owner");
            level.setBlockAndUpdate(wall, stone);
            level.setBlockAndUpdate(wall.below(), stone);
            float oldDamage = moved.getDamage();
            for (int i = 0; i < 5 && !moved.isRemoved() && moved.getDeltaMovement().z < 0; i++) moved.tick();
            check(!moved.isRemoved() && moved.getOwner() == defender && moved.getUUID().equals(id)
                    && moved.getDeltaMovement().z > 0 && moved.getDamage() > oldDamage
                    && com.vance.tensura_another.Provenance.protects(moved, shooter)
                    && com.vance.tensura_another.Provenance.protects(moved, defender)
                    && !com.vance.tensura_another.Provenance.protects(independent, defender),
                    name + " live wall ricochet preserves both exemptions and leaves its sibling independent"
                            + " (position " + moved.position() + ", movement " + moved.getDeltaMovement()
                            + ", damage " + oldDamage + " to " + moved.getDamage() + ")");
            shooter.moveTo(4.5, 248, 9.5);
            defender.moveTo(8.5, 248, 8.5);
            var control = EntityType.ZOMBIE.create(level);
            control.moveTo(4.5, 248, 12.5);
            control.tickCount = 120;
            control.setNoAi(true);
            control.setNoGravity(true);
            level.addFreshEntity(control);
            shooter.invulnerableTime = 0;
            control.invulnerableTime = 0;
            float casterHealth = shooter.getHealth();
            float controlHealth = control.getHealth();
            for (int i = 0; i < 16 && !moved.isRemoved(); i++) moved.tick();
            check(moved.getZ() > shooter.getZ() && shooter.getHealth() == casterHealth
                            && control.getHealth() < controlHealth,
                    name + " passes the protected shooter and damages the independent target"
                            + " (shooter " + shooter.getHealth() + ", control " + control.getHealth() + ")");
            bullets.forEach(net.minecraft.world.entity.Entity::discard);
            level.removeBlock(wall, false);
            level.removeBlock(wall.below(), false);
            control.discard();
        }
        for (var entity : java.util.List.of(shooter, defender)) entity.discard();
    }

    private static net.minecraft.server.level.ServerPlayer ricochetPlayer(
            net.minecraft.server.level.ServerLevel level, String name) throws ReflectiveOperationException {
        var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), name);
        var server = level.getServer();
        var player = new net.minecraft.server.level.ServerPlayer(server, level, profile,
                net.minecraft.server.level.ClientInformation.createDefault());
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND) {
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet,
                    net.minecraft.network.PacketSendListener listener, boolean flush) {}
        };
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(connection);
        player.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(server, connection, player,
                net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false));
        player.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        // The stand-in joins with normal player combat rules and skips the login grace period.
        var grace = net.minecraft.server.level.ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
        grace.setAccessible(true);
        grace.setInt(player, 0);
        player.tickCount = 120;
        player.setNoGravity(true);
        return player;
    }

    private static void verifyNightmareTimeStop(net.neoforged.neoforge.event.tick.ServerTickEvent.Post tick) throws Exception {
        var level = tick.getServer().overworld();
        var caster = EntityType.COW.create(level);
        var protectedMob = EntityType.COW.create(level);
        var bystander = EntityType.COW.create(level);
        caster.moveTo(4, 248, 4);
        protectedMob.moveTo(4, 248, 6);
        bystander.moveTo(4, 248, 8);
        for (var actor : java.util.List.of(caster, protectedMob, bystander)) fundAmatsuProbe(level, actor);
        var amatsu = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(protectedMob);
        check(skills.learnSkill(amatsu), "Stopped World target learns Amatsu");
        var instance = skills.getSkill(amatsu).orElseThrow();
        var bank = TensuraStorages.getExistenceFrom(protectedMob);
        var timeMagic = Class.forName("com.github.hvnbael.trnightmare.ability.magic.time.TimeMagic");
        var stopWorld = timeMagic.getMethod("stopWorld", net.minecraft.server.level.ServerLevel.class,
                net.minecraft.world.entity.LivingEntity.class, long.class);
        var handler = Class.forName("com.github.hvnbael.trnightmare.event.TimestopHandler");
        var frozen = handler.getMethod("isFrozen", net.minecraft.world.entity.Entity.class);
        var update = handler.getMethod("onServerTick", net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class);

        var chronoLock = timeMagic.getMethod("chronoLock", net.minecraft.server.level.ServerLevel.class,
                LivingEntity.class, LivingEntity.class, long.class);
        var lockControl = EntityType.COW.create(level);
        lockControl.moveTo(4, 248, 11);
        fundAmatsuProbe(level, lockControl);
        double beforeLock = bank.getMagicule();
        protectedMob.setDeltaMovement(0, 0, 1);
        lockControl.setDeltaMovement(0, 0, 1);
        chronoLock.invoke(null, level, caster, protectedMob, 9L);
        chronoLock.invoke(null, level, caster, lockControl, 10L);
        check(!(boolean) frozen.invoke(null, protectedMob) && protectedMob.getDeltaMovement().z == 1
                        && bank.getMagicule() == beforeLock - 25000,
                "native Chrono Lock is rejected before changing motion or committing a targeted freeze");
        check((boolean) frozen.invoke(null, lockControl) && lockControl.getDeltaMovement().lengthSqr() == 0,
                "the same native Chrono Lock still freezes an independent target");
        lockControl.discard();

        stopWorld.invoke(null, level, caster, 1L);
        double funds = bank.getMagicule();
        check(!(boolean) frozen.invoke(null, protectedMob) && (boolean) frozen.invoke(null, bystander)
                        && bank.getMagicule() == funds - 25_000,
                "real Stopped World spares its Amatsu target for one charge while still freezing an independent target");
        protectedMob.setDeltaMovement(0, 0, 1);
        bystander.setDeltaMovement(0, 0, 1);
        update.invoke(null, tick);
        check(protectedMob.getDeltaMovement().z > 0 && bystander.getDeltaMovement().lengthSqr() == 0
                        && bank.getMagicule() == funds - 25_000,
                "native time-stop tick preserves paid movement and freezes the bystander without a second charge");
        instance.getOrCreateTag().putInt("preference", 3);
        check((boolean) frozen.invoke(null, protectedMob) && bank.getMagicule() == funds - 25_000,
                "Manual restores native freeze without spending more");
        instance.getOrCreateTag().putInt("preference", 0);
        var otherCaster = EntityType.COW.create(level);
        otherCaster.moveTo(5, 248, 4);
        fundAmatsuProbe(level, otherCaster);
        stopWorld.invoke(null, level, otherCaster, 2L);
        check(!(boolean) frozen.invoke(null, protectedMob) && bank.getMagicule() == funds - 50_000,
                "a second independent Stopped World pulse has its own single defense charge");
        for (var actor : java.util.List.of(caster, otherCaster, protectedMob, bystander)) actor.discard();
    }

    private static void verifyArcaneDragonFreeze(net.minecraft.server.level.ServerLevel level) throws Exception {
        var registry = Class.forName("com.github.hvnbael.trnightmare.registry.entity.DragonLordRegistration");
        var holder = (java.util.function.Supplier<?>) registry.getField("DRAGON_LORD").get(null);
        var dragon = (net.minecraft.world.entity.Mob) ((EntityType<?>) holder.get()).create(level);
        var type = dragon.getClass();
        var element = Class.forName("com.github.hvnbael.trnightmare.feature.dragonslayer.DragonElement");
        type.getMethod("setElement", element).invoke(dragon, element.getField("ARCANE").get(null));
        dragon.moveTo(6, 248, 6);
        fundAmatsuProbe(level, dragon);
        var defender = ricochetPlayer(level, "ArcaneDefender");
        var control = ricochetPlayer(level, "ArcaneControl");
        defender.moveTo(6, 248, 10);
        control.moveTo(8, 248, 10);
        for (var player : java.util.List.of(defender, control)) level.addNewPlayer(player);
        defender.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                .setBaseValue(4_000_000);
        var bank = TensuraStorages.getExistenceFrom(defender);
        bank.setMagicule(3_000_000);
        var skills = SkillAPI.getSkillsFrom(defender);
        var amatsu = TensuraAnother.AMATSU.get();
        check(skills.learnSkill(amatsu), "Arcane Dragon Lord target learns Amatsu");
        var learned = skills.getSkill(amatsu).orElseThrow();
        learned.setMastery(learned.getMaxMastery());
        dragon.setTarget(defender);
        var activate = type.getDeclaredMethod("tickTimeStop", net.minecraft.server.level.ServerLevel.class);
        activate.setAccessible(true);
        var cooldown = type.getDeclaredField("timeStopCooldown");
        cooldown.setAccessible(true);
        cooldown.setInt(dragon, 0);
        defender.setDeltaMovement(0, 0, 1);
        control.setDeltaMovement(0, 0, 1);
        double funds = bank.getMagicule();
        activate.invoke(dragon, level);
        var frozen = Class.forName("com.github.hvnbael.trnightmare.event.TimestopHandler")
                .getMethod("isFrozen", net.minecraft.world.entity.Entity.class);
        check(!(boolean) frozen.invoke(null, defender) && (boolean) frozen.invoke(null, control)
                        && defender.getDeltaMovement().z == 1 && bank.getMagicule() == funds - 25000
                        && cooldown.getInt(dragon) > 0,
                "the real Arcane Dragon Lord stops the control while Amatsu pays once to keep moving"
                        + " (target " + dragon.getTarget() + ", cooldown " + cooldown.getInt(dragon)
                        + ", spent " + (funds - bank.getMagicule()) + ")");
        defender.discard();
        control.discard();
        dragon.discard();
    }

    private static void verifyAsmodeusDrain(net.minecraft.server.level.ServerLevel level) throws Exception {
        var source = ricochetPlayer(level, "AsmodeusSource");
        source.moveTo(4.5, 248, 4.5);
        level.addNewPlayer(source);
        var target = EntityType.COW.create(level);
        target.moveTo(4.5, 248, 7.5);
        fundAmatsuProbe(level, target);
        for (var attribute : java.util.List.of(
                io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE,
                io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA)) {
            source.getAttribute(attribute).setBaseValue(4_000_000);
        }
        var sourceBank = TensuraStorages.getExistenceFrom(source);
        var targetBank = TensuraStorages.getExistenceFrom(target);
        var effectRegistry = Class.forName("com.github.hvnbael.trnightmare.registry.NightmareMobEffects");
        var effect = (net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>) effectRegistry.getField("ASMODEUS").get(null);
        source.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect, 200), source);
        var writer = (io.github.manasmods.tensura.effect.template.DamageAction) effect.value();

        sourceBank.setAura(200_000);
        sourceBank.setMagicule(200_000);
        targetBank.setAura(400_000);
        targetBank.setMagicule(400_000);
        writer.onPlayerAttack(source, target);
        check(sourceBank.getAura() == 230_000 && sourceBank.getMagicule() == 230_000
                        && targetBank.getAura() == 370_000 && targetBank.getMagicule() == 370_000,
                "native Asmodeus drain takes 30,000 from each current pool without Energy Reversal");

        check(SkillAPI.getSkillsFrom(target).learnSkill(TensuraAnother.AMATSU.get()), "Asmodeus target learns Amatsu");
        cast(target, 1, "law", 5);
        sourceBank.setAura(200_000);
        sourceBank.setMagicule(200_000);
        targetBank.setAura(400_000);
        targetBank.setMagicule(400_000);
        writer.onPlayerAttack(source, target);
        check(sourceBank.getAura() == 170_000 && sourceBank.getMagicule() == 170_000
                        && targetBank.getAura() == 430_000 && targetBank.getMagicule() == 430_000,
                "native Asmodeus drain reverses 30,000 in each current pool under Energy Reversal"
                        + " (source " + sourceBank.getAura() + "/" + sourceBank.getMagicule()
                        + ", target " + targetBank.getAura() + "/" + targetBank.getMagicule() + ")");
        var asmodeus = nightmareAbility("UltimateSkills", "ASMODEUS");
        for (var attribute : java.util.List.of(
                io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE,
                io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA)) {
            source.getAttribute(attribute).setBaseValue(60_000_000);
        }
        sourceBank.setMagicule(40_000_000);
        sourceBank.setAura(40_000_000);
        var sourceSkills = SkillAPI.getSkillsFrom(source);
        check(sourceSkills.learnSkill(asmodeus), "source learns the registered Asmodeus Ultimate");
        var asmodeusInstance = sourceSkills.getSkill(asmodeus).orElseThrow();
        TensuraStorages.getAbilityFrom(source).setAbilitySlot(0, asmodeus, 5);
        var strike = level.damageSources().playerAttack(source);
        var damage = io.github.manasmods.manascore.network.api.util.Changeable.of(4f);
        cast(target, 6, "release", 1);
        targetBank.setAura(400_000);
        targetBank.setMagicule(400_000);
        asmodeus.onDamageEntity(asmodeusInstance, source, target, strike, damage);
        check(targetBank.getAura() < 400_000 && targetBank.getMagicule() < 400_000,
                "native slotted Memory End Requiem writes both energy losses");
        asmodeusInstance.setCoolDown(0, 5);
        cast(target, 1, "law", 5);
        targetBank.setAura(400_000);
        targetBank.setMagicule(400_000);
        asmodeus.onDamageEntity(asmodeusInstance, source, target, strike, damage);
        check(targetBank.getAura() == 400_000 && targetBank.getMagicule() == 400_000 && asmodeusInstance.onCoolDown(5),
                "Energy Reversal vetoes both direct Requiem writes while its native cooldown still applies");

        var mind = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.MIND_CONTROL);
        var amatsu = SkillAPI.getSkillsFrom(target).getSkill(TensuraAnother.AMATSU.get()).orElseThrow();
        target.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_SPIRITUAL_HEALTH)
                .setBaseValue(100);
        source.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        TensuraStorages.getAbilityFrom(source).setAbilitySlot(0, asmodeus, 1);
        amatsu.getOrCreateTag().putInt("preference", 3);
        targetBank.setSpiritualHealth(30.5);
        asmodeus.onHeld(asmodeusInstance, source, 20, 1);
        check(targetBank.getSpiritualHealth() < 30 && target.hasEffect(mind),
                "native held Seduction crosses its spiritual threshold and charms in Manual"
                        + " (spiritual health " + targetBank.getSpiritualHealth() + ", charm " + target.hasEffect(mind) + ")");
        target.removeEffect(mind);
        targetBank.setSpiritualHealth(30.5);
        amatsu.getOrCreateTag().putInt("preference", 0);
        double funds = targetBank.getMagicule();
        asmodeus.onHeld(asmodeusInstance, source, 40, 1);
        check(targetBank.getSpiritualHealth() == 30.5 && !target.hasEffect(mind)
                        && targetBank.getMagicule() == funds - 50_000,
                "spiritual defense blocks direct Seduction loss and its dependent charm at one charge"
                        + " (spiritual health " + targetBank.getSpiritualHealth() + ", charm " + target.hasEffect(mind)
                        + ", cost " + (funds - targetBank.getMagicule()) + ")");
        source.discard();
        target.discard();
    }

    private static void verifyNightmareRicochetPvp(net.minecraft.server.level.ServerLevel level) throws Exception {
        var server = level.getServer();
        boolean initialPvp = server.isPvpAllowed();
        var shooter = ricochetPlayer(level, "RicochetSource");
        var defender = ricochetPlayer(level, "RicochetReflect");
        var control = ricochetPlayer(level, "RicochetControl");
        shooter.moveTo(4.5, 248, 4.5, 0, 0);
        defender.moveTo(4.5, 248, 8.5, 180, 0);
        control.moveTo(4.5, 248, 12.5, 0, 0);
        var amatsu = TensuraAnother.AMATSU.get();
        var wall = new net.minecraft.core.BlockPos(4, 249, 5);
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        var players = java.util.List.of(shooter, defender, control);
        var bank = TensuraStorages.getExistenceFrom(defender);
        var bulletType = Class.forName("com.github.hvnbael.trnightmare.entity.projectile.BouncingAuraBulletProjectile");
        try {
            for (var player : players) {
                level.addNewPlayer(player);
                player.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE)
                        .setBaseValue(4_000_000);
                player.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_AURA)
                        .setBaseValue(4_000_000);
                TensuraStorages.getExistenceFrom(player).setMagicule(3_000_000);
                TensuraStorages.getExistenceFrom(player).setAura(3_000_000);
                player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                player.setHealth(player.getMaxHealth());
            }
            for (var player : java.util.List.of(shooter, defender)) {
                var skills = SkillAPI.getSkillsFrom(player);
                check(skills.learnSkill(amatsu), player.getScoreboardName() + " learns Amatsu in survival");
                skills.getSkill(amatsu).orElseThrow().getOrCreateTag().putInt("preference", 3);
            }
            var breaker = nightmareAbility("UniqueSkills", "BREAKER");
            var abaddon = nightmareAbility("UltimateSkills", "ABADDON");
            for (var ability : java.util.List.of(breaker, abaddon)) {
                String name = ability.getRegistryName().toString();
                shooter.moveTo(4.5, 248, 4.5, 0, 0);
                defender.moveTo(4.5, 248, 8.5, 180, 0);
                control.setHealth(control.getMaxHealth());
                control.invulnerableTime = 0;
                var instance = new io.github.manasmods.tensura.ability.TensuraSkillInstance(ability);
                instance.getOrCreateTag().putInt("PowerScale", 50);
                ability.onRelease(instance, shooter, 100, 0, 0);
                var bullets = level.getEntitiesOfClass(io.github.manasmods.tensura.entity.projectile.magic.AuraBulletProjectile.class,
                        shooter.getBoundingBox().inflate(16), bulletType::isInstance);
                check(bullets.size() >= 2, name + " survival player releases a native volley");
                for (var bullet : bullets) bullet.setPos(10.5, 249, 6.5);
                var subject = bullets.getFirst();
                var sibling = bullets.getLast();
                subject.setPos(4.5, 249.25, 7.5);
                subject.setDeltaMovement(0, 0, 1);
                double funds = bank.getMagicule();
                server.setPvpAllowed(false);
                cast(defender, 3, "vector", 0);
                check(subject.getOwner() == shooter && subject.getDeltaMovement().z == 1 && bank.getMagicule() == funds,
                        name + " PvP off prevents reflection without a charge");
                server.setPvpAllowed(true);
                cast(defender, 3, "vector", 0);
                check(subject.getOwner() == defender && subject.getDeltaMovement().z == -1
                                && bank.getMagicule() == funds - 5000 && sibling.getOwner() == shooter,
                        name + " PvP on transfers only one shot for 5000 magicules");
                level.setBlockAndUpdate(wall, stone);
                level.setBlockAndUpdate(wall.below(), stone);
                for (int i = 0; i < 5 && !subject.isRemoved() && subject.getDeltaMovement().z < 0; i++) subject.tick();
                check(!subject.isRemoved() && subject.getDeltaMovement().z > 0 && subject.getOwner() == defender,
                        name + " reflected survival-player shot ricochets off the wall");
                shooter.moveTo(4.5, 248, 9.5);
                defender.moveTo(8.5, 248, 8.5);
                float sourceHealth = shooter.getHealth();
                float controlHealth = control.getHealth();
                for (int i = 0; i < 16 && !subject.isRemoved(); i++) subject.tick();
                check(subject.getZ() > shooter.getZ() && shooter.getHealth() == sourceHealth
                                && control.getHealth() < controlHealth,
                        name + " PvP ricochet passes the protected caster and damages another player"
                                + " (" + controlHealth + " to " + control.getHealth() + ")");
                bullets.forEach(net.minecraft.world.entity.Entity::discard);
                level.removeBlock(wall, false);
                level.removeBlock(wall.below(), false);
            }
        } finally {
            server.setPvpAllowed(initialPvp);
            for (var player : players) player.discard();
        }
    }

    private static io.github.manasmods.tensura.ability.skill.Skill nightmareAbility(String registry, String field)
            throws ReflectiveOperationException {
        var registryClass = Class.forName("com.github.hvnbael.trnightmare.registry." + registry);
        var holder = (java.util.function.Supplier<?>) registryClass.getField(field).get(null);
        return (io.github.manasmods.tensura.ability.skill.Skill) holder.get();
    }

    private static void verifyNightmareSeal(net.minecraft.server.level.ServerLevel level) throws ReflectiveOperationException {
        // FakePlayer normally denies all player combat. These accounts exercise the disposable world's PvP flag.
        class SealTestPlayer extends net.neoforged.neoforge.common.util.FakePlayer {
            SealTestPlayer(String name) {
                super(level, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), name));
            }

            @Override public boolean canHarmPlayer(net.minecraft.world.entity.player.Player other) {
                return level.getServer().isPvpAllowed();
            }
        }
        var victim = new SealTestPlayer("NightmareTarget");
        var source = new SealTestPlayer("NightmareCaster");
        for (var player : java.util.List.of(victim, source)) {
            player.getAbilities().invulnerable = false;
            player.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(1000000);
            TensuraStorages.getExistenceFrom(player).setMagicule(1000000);
        }
        var amatsu = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(victim);
        check(skills.learnSkill(amatsu), "Nightmare seal victim learns Amatsu");
        var original = skills.getSkill(amatsu).orElseThrow();
        original.setMastery(original.getMaxMastery());
        original.getOrCreateTag().putInt("authority", 3);
        var helper = Class.forName("com.github.hvnbael.trnightmare.util.MemorySkillSealHelper");
        var seal = helper.getMethod("sealSkill", net.minecraft.world.entity.LivingEntity.class,
                net.minecraft.server.level.ServerPlayer.class, io.github.manasmods.manascore.skill.api.ManasSkillInstance.class, long.class);
        var isSealed = helper.getMethod("isSkillSealed", net.minecraft.world.entity.LivingEntity.class,
                net.minecraft.resources.ResourceLocation.class);
        var bank = TensuraStorages.getExistenceFrom(victim);
        double funds = bank.getMagicule();
        var server = level.getServer();
        boolean pvp = server.isPvpAllowed();
        try {
            server.setPvpAllowed(true);
            boolean committed = (boolean) seal.invoke(null, victim, source, original, 20L);
            boolean sealed = (boolean) isSealed.invoke(null, victim, amatsu.getRegistryName());
            check(!committed && skills.getSkill(amatsu).orElse(null) == original
                    && !sealed && bank.getMagicule() == funds - 25000,
                    "Amatsu vetoes real Memory Seal before removal and escrow (commit " + committed
                            + ", escrow " + sealed + ", cost " + (funds - bank.getMagicule()) + ")");
            original.getOrCreateTag().putInt("preference", 3);
            server.setPvpAllowed(false);
            check(!(boolean) seal.invoke(null, victim, source, original, 20L)
                    && skills.getSkill(amatsu).orElseThrow() == original
                    && bank.getMagicule() == funds - 25000, "PvP-off Memory Seal preserves Amatsu at no defensive charge");
            server.setPvpAllowed(true);
            check((boolean) seal.invoke(null, victim, source, original, 20L) && skills.getSkill(amatsu).isEmpty()
                    && (boolean) isSealed.invoke(null, victim, amatsu.getRegistryName())
                    && bank.getMagicule() == funds - 25000, "Manual permits the real Memory Seal and native escrow");

            var clock = server.getWorldData().overworldData();
            long before = level.getGameTime();
            try {
                clock.setGameTime(before + 21);
                helper.getMethod("tickForgottenSkills", net.minecraft.server.level.ServerPlayer.class).invoke(null, victim);
                var restored = skills.getSkill(amatsu).orElseThrow();
                check(!restored.isTemporarySkill() && restored.isMastered(victim)
                        && restored.getOrCreateTag().getInt("authority") == 3
                        && !(boolean) isSealed.invoke(null, victim, amatsu.getRegistryName()),
                        "native Memory Seal expiry restores mastery and settings");
            } finally { clock.setGameTime(before); }
        } finally { server.setPvpAllowed(pvp); }
    }

    private static void verifyRealPlunder(net.minecraft.server.level.ServerLevel level) throws ReflectiveOperationException {
        var target = EntityType.COW.create(level);
        var attacker = EntityType.COW.create(level);
        target.moveTo(4, 96, 6);
        attacker.moveTo(4, 96, 3);
        fundAmatsuProbe(level, target);
        fundAmatsuProbe(level, attacker);
        var amatsu = TensuraAnother.AMATSU.get();
        var usurper = io.github.manasmods.tensura.registry.skill.UniqueSkills.USURPER.get();
        var owner = SkillAPI.getSkillsFrom(target);
        var thief = SkillAPI.getSkillsFrom(attacker);
        check(owner.learnSkill(amatsu) && thief.learnSkill(usurper), "real Plunder participants learn Amatsu and Usurper");
        var held = owner.getSkill(amatsu).orElseThrow();
        held.setMastery(held.getMaxMastery());
        var art = thief.getSkill(usurper).orElseThrow();
        art.setMastery(art.getMaxMastery());
        var configType = Class.forName("com.plunder.tensuraplunder.config.TensuraPlunderConfig");
        var singleton = configType.getDeclaredField("INSTANCE");
        singleton.setAccessible(true);
        var config = singleton.get(null);
        for (String key : java.util.List.of("usurperCanRobUnique", "usurperCanCopyUnique")) {
            var field = configType.getDeclaredField(key);
            field.setAccessible(true);
            field.setBoolean(config, true);
        }
        var chance = configType.getDeclaredField("usurperUniqueCopyChance");
        chance.setAccessible(true);
        chance.setFloat(config, 1.0F);
        var theft = level.getGameRules().getRule(io.github.manasmods.tensura.world.TensuraGameRules.SKILL_STEAL);
        theft.set(true, level.getServer());
        var bank = TensuraStorages.getExistenceFrom(target);
        double funds = bank.getMagicule();
        usurper.copyRandomSkill(art, attacker, target);
        check(owner.getSkill(amatsu).orElseThrow() == held && thief.getSkill(amatsu).isEmpty()
                && bank.getMagicule() == funds - 25000, "real Plunder-equipped Usurper copy is blocked before the grant");
        usurper.robRandomSkill(art, attacker, target);
        check(owner.getSkill(amatsu).orElseThrow() == held && thief.getSkill(amatsu).isEmpty()
                && bank.getMagicule() == funds - 50000, "real Plunder-equipped Usurper theft preserves permanent Amatsu at one cost");
        held.getOrCreateTag().putInt("preference", 3);
        usurper.copyRandomSkill(art, attacker, target);
        check(owner.getSkill(amatsu).orElseThrow() == held && thief.getSkill(amatsu).isPresent()
                && bank.getMagicule() == funds - 50000, "real Plunder copy grants a separate Amatsu instance under Manual");
        thief.forgetSkill(thief.getSkill(amatsu).orElseThrow());
        usurper.robRandomSkill(art, attacker, target);
        check(owner.getSkill(amatsu).isEmpty() && thief.getSkill(amatsu).filter(skill -> !skill.isTemporarySkill()).isPresent()
                && bank.getMagicule() == funds - 50000, "real Plunder theft moves the permanent Ultimate under Manual");
        target.discard();
        attacker.discard();
    }

    private static void verifyDirectUltimateTransfer(net.minecraft.server.level.ServerLevel level) {
        var target = EntityType.COW.create(level);
        var attacker = EntityType.COW.create(level);
        target.moveTo(12, 299, 5);
        attacker.moveTo(12, 299, 9);
        fundAmatsuProbe(level, target);
        fundAmatsuProbe(level, attacker);
        var amatsu = TensuraAnother.AMATSU.get();
        var targetSkills = SkillAPI.getSkillsFrom(target);
        var attackerSkills = SkillAPI.getSkillsFrom(attacker);
        check(targetSkills.learnSkill(amatsu), "independent permanent transfer target holds Amatsu");
        var held = targetSkills.getSkill(amatsu).orElseThrow();
        held.setMastery(held.getMaxMastery());
        var bank = TensuraStorages.getExistenceFrom(target);
        double funds = bank.getMagicule();
        check(!writeForeignTransfer(target, attacker, true)
                && targetSkills.getSkill(amatsu).orElseThrow() == held && attackerSkills.getSkill(amatsu).isEmpty()
                && bank.getMagicule() == funds - 25000,
                "opted-in direct Ultimate theft preserves both inventories and debits one defense");

        held.getOrCreateTag().putInt("preference", 3);
        check(writeForeignTransfer(target, attacker, false) && targetSkills.getSkill(amatsu).orElseThrow() == held
                && attackerSkills.getSkill(amatsu).orElseThrow() != held && bank.getMagicule() == funds - 25000,
                "Manual permits an opted-in copy while the exact permanent original stays with its owner");
        attackerSkills.forgetSkill(attackerSkills.getSkill(amatsu).orElseThrow());
        check(writeForeignTransfer(target, attacker, true) && targetSkills.getSkill(amatsu).isEmpty()
                && attackerSkills.getSkill(amatsu).filter(instance -> !instance.isTemporarySkill()).isPresent()
                && bank.getMagicule() == funds - 25000,
                "Manual permits an opted-in independent writer to move the permanent Ultimate");
        target.discard();
        attacker.discard();
    }

    private static boolean writeForeignTransfer(net.minecraft.world.entity.LivingEntity target,
                                                net.minecraft.world.entity.LivingEntity attacker, boolean steal) {
        var skill = TensuraAnother.AMATSU.get();
        var originalStorage = SkillAPI.getSkillsFrom(target);
        var destination = SkillAPI.getSkillsFrom(attacker);
        var original = originalStorage.getSkill(skill).orElseThrow();
        if (destination.getSkill(skill).isPresent()
                || com.vance.tensura_another.Defense.blocksSkillTransfer(target, attacker, steal)) return false;
        // This fixture mod writes both native inventories directly, outside SKILL_PLUNDER.
        if (!destination.learnSkill(skill)) return false;
        if (steal) originalStorage.forgetSkill(original);
        return true;
    }

    private static void verifyStellarMimic(net.minecraft.server.level.ServerLevel level) throws ReflectiveOperationException {
        var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("trbeyond", "stellar_mimic_boss");
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElseThrow();
        var mimic = (net.minecraft.world.entity.Mob) type.create(level);
        var victim = EntityType.COW.create(level);
        mimic.moveTo(9, 273, 4);
        victim.moveTo(9, 273, 8);
        fundAmatsuProbe(level, mimic);
        fundAmatsuProbe(level, victim);
        victim.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20000);
        victim.setHealth(victim.getMaxHealth());
        var skill = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(victim);
        check(skills.learnSkill(skill), "TRBeyond boss victim owns Amatsu");
        skills.getSkill(skill).orElseThrow().getOrCreateTag().putInt("preference", 3);
        var bank = TensuraStorages.getExistenceFrom(victim);
        double before = bank.getMagicule();
        var home = victim.position();
        var mimicType = mimic.getClass();
        var attackTicks = mimicType.getDeclaredField("attackTicks");
        attackTicks.setAccessible(true);
        var selectAttack = mimicType.getMethod("setAttackId", int.class);
        selectAttack.invoke(mimic, 5);
        attackTicks.setInt(mimic, 39);
        mimic.setTarget(victim);
        mimic.aiStep();
        check(!victim.position().equals(home) && victim.isAlive(), "native Stellar Mimic attack moves the victim");
        cast(victim, 4, "causal", 3);
        check(victim.position().equals(home) && bank.getMagicule() == before - 250000,
                "State Reversal undoes the committed third-party Stellar Mimic pull");
        cast(victim, 4, "causal", 3);
        check(bank.getMagicule() == before - 250000, "the third-party pull record is consumed once");

        selectAttack.invoke(mimic, 0);
        selectAttack.invoke(mimic, 5);
        attackTicks.setInt(mimic, 39);
        mimic.setTarget(victim);
        mimic.aiStep();
        check(!victim.position().equals(home), "Stellar Mimic commits a second independent pull");
        victim.moveTo(12, 273, 8);
        var newer = victim.position();
        cast(victim, 4, "causal", 3);
        check(victim.position().equals(newer) && bank.getMagicule() == before - 250000,
                "later movement prevents replaying the third-party pull");
        victim.discard();
        mimic.discard();
    }

    private static void verifyAuraBullets(net.minecraft.server.level.ServerLevel level) {
        var shooter = EntityType.COW.create(level);
        var defender = EntityType.COW.create(level);
        var bystander = EntityType.COW.create(level);
        shooter.moveTo(10, 292, 3, 0, 0);
        defender.moveTo(10, 292, 8, 180, 0);
        bystander.moveTo(11, 292, 8);
        for (var actor : java.util.List.of(shooter, defender, bystander)) {
            fundAmatsuProbe(level, actor);
            actor.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);
            actor.setHealth(200);
        }

        var ultimate = TensuraAnother.AMATSU.get();
        var defenderSkills = SkillAPI.getSkillsFrom(defender);
        check(defenderSkills.learnSkill(ultimate), "Aura Bullet reflector learns Amatsu");
        defenderSkills.getSkill(ultimate).orElseThrow().getOrCreateTag().putInt("preference", 3);
        for (var art : java.util.List.of(
                io.github.manasmods.tensura.registry.battlewill.ProjectileArts.MAGIC_BULLET.get(),
                io.github.manasmods.tensura.registry.battlewill.ProjectileArts.MAXIMUM_MAGIC_BULLET.get())) {
            String name = art.getRegistryName().toString();
            var bullet = releaseAuraBullet(shooter, art);
            check(bullet.getOwner() == shooter && bullet.getDeltaMovement().z > 0
                    && !com.vance.tensura_another.Provenance.protects(bullet, defender), name + " launches a distinct native projectile");
            var id = bullet.getUUID();
            var velocity = bullet.getDeltaMovement();
            float radius = bullet.getExplosionRadius();
            cast(defender, 3, "vector", 0);
            check(bullet.getUUID().equals(id) && bullet.getOwner() == defender
                    && bullet.getDeltaMovement().equals(velocity.reverse()) && bullet.getExplosionRadius() == radius
                    && com.vance.tensura_another.Provenance.protects(bullet, defender), name + " native Vector reflects the same bullet and preserves blast size");
            defender.invulnerableTime = 0;
            defender.setHealth(10);
            defender.setDeltaMovement(0, 0, 0);
            bystander.invulnerableTime = 0;
            bystander.setHealth(200);
            bullet.onExplosion(10, 292.5, 7.5);
            check(defender.getHealth() == 10 && defender.getDeltaMovement().lengthSqr() == 0
                    && bystander.getHealth() < 200, name + " native detonation exempts reflector health and motion and hits the adjacent control");
            bullet.discard();
            var bank = TensuraStorages.getExistenceFrom(defender);
            defenderSkills.getSkill(ultimate).orElseThrow().getOrCreateTag().putInt("preference", 0);
            bank.setMagicule(3_000_000);
            defender.setHealth(200);
            defender.moveTo(10.5, 292, 8.5);
            var incoming = releaseAuraBullet(shooter, art);
            incoming.setPos(10.5, 292.75, 6.5);
            incoming.setDeltaMovement(0, 0, 1);
            for (int tick = 0; tick < 4 && incoming.getOwner() == shooter && !incoming.isRemoved(); tick++) incoming.tick();
            check(!incoming.isRemoved() && incoming.getOwner() == defender && incoming.getDeltaMovement().z < 0
                            && bank.getMagicule() == 2_995_000 && defender.getHealth() == 200,
                    name + " automatic defense reflects the live projectile before native contact damage"
                            + " (owner " + incoming.getOwner() + ", funds " + bank.getMagicule()
                            + ", health " + defender.getHealth() + ")");
            incoming.discard();
            defenderSkills.getSkill(ultimate).orElseThrow().getOrCreateTag().putInt("preference", 3);
            defender.moveTo(10, 292, 8, 180, 0);

        }
        shooter.discard();
        var ownShooter = EntityType.COW.create(level);
        ownShooter.moveTo(4, 292, 3, 0, 0);
        fundAmatsuProbe(level, ownShooter);
        var shooterSkills = SkillAPI.getSkillsFrom(ownShooter);
        check(shooterSkills.learnSkill(ultimate), "native Aura Bullet shooter learns Amatsu");
        var own = releaseAuraBullet(ownShooter, io.github.manasmods.tensura.registry.battlewill.ProjectileArts.MAGIC_BULLET.get());
        check(com.vance.tensura_another.Provenance.protects(own, ownShooter)
                && !com.vance.tensura_another.Provenance.protects(own, defender), "actual release marks only the owner of an independent Aura Bullet");
        shooterSkills.forgetSkill(shooterSkills.getSkill(ultimate).orElseThrow());
        ownShooter.invulnerableTime = 0;
        ownShooter.setDeltaMovement(0, 0, 0);
        float homeHealth = ownShooter.getHealth();
        own.onExplosion(4, 292.5, 3.5);
        check(com.vance.tensura_another.Provenance.protects(own, ownShooter) && ownShooter.getHealth() == homeHealth
                && ownShooter.getDeltaMovement().lengthSqr() == 0, "released Aura Bullet keeps its original exemption after skill loss"
                + " (health " + homeHealth + " → " + ownShooter.getHealth() + ", velocity " + ownShooter.getDeltaMovement() + ")");
        own.discard();
        ownShooter.discard();
        defender.discard();
        bystander.discard();
    }

    private static io.github.manasmods.tensura.entity.projectile.magic.AuraBulletProjectile releaseAuraBullet(
            net.minecraft.world.entity.LivingEntity shooter, io.github.manasmods.tensura.ability.battlewill.Battlewill art) {
        var instance = new io.github.manasmods.tensura.ability.TensuraSkillInstance(art);
        art.onPressed(instance, shooter, 0, 0);
        int id = instance.getOrCreateTag().getInt("BulletID");
        var bullet = (io.github.manasmods.tensura.entity.projectile.magic.AuraBulletProjectile)
                shooter.level().getEntity(id);
        if (bullet == null) throw new AssertionError("native Battlewill failed to spawn its held bullet");
        int tick = 1;
        while (tick < 1800 && instance.getOrCreateTag().getInt("PowerScale") < 50) {
            if (!art.onHeld(instance, shooter, tick++, 0)) break;
        }
        art.onRelease(instance, shooter, tick, 0, 0);
        if (bullet.isRemoved() || bullet.getExplosionRadius() <= 0)
            throw new AssertionError("native Battlewill did not release an explosive bullet");
        return bullet;
    }

    private static void verifyLimitBreaker(net.minecraft.server.level.ServerLevel level) {
        var fighter = EntityType.COW.create(level);
        var opponent = EntityType.ZOMBIE.create(level);
        var outsider = EntityType.ZOMBIE.create(level);
        fighter.moveTo(8, 306, 8, 0, 0);
        opponent.moveTo(8, 306, 12);
        outsider.moveTo(10, 306, 10);
        for (var entity : java.util.List.of(fighter, opponent, outsider)) {
            entity.setNoAi(true);
            level.addFreshEntity(entity);
        }

        var skill = TensuraAnother.LIMIT_BREAKER.get();
        var skills = SkillAPI.getSkillsFrom(fighter);
        var server = level.getServer();
        String command = "tensura edit ability ";
        String subject = fighter.getStringUUID() + " tensura_another:limit_breaker";
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command + "grant " + subject);
        var instance = skills.getSkill(skill).orElseThrow(() -> new AssertionError("native grant command did not learn Limit Breaker"));
        check(skill.getType() == io.github.manasmods.tensura.ability.skill.Skill.SkillType.UNIQUE
                && instance.is(io.github.manasmods.tensura.data.TensuraSkillTags.SKILLS)
                && instance.getModes() == 1 && !instance.isTemporarySkill(),
                "native grant learns a permanent, tagged Unique with Combat Analysis");

        var bank = TensuraStorages.getExistenceFrom(fighter);
        fighter.getAttribute(io.github.manasmods.tensura.registry.attribute.TensuraAttributes.MAX_MAGICULE).setBaseValue(50000);
        var slots = TensuraStorages.getAbilityFrom(fighter);
        slots.setAbilitySlot(0, skill, 0);
        bank.setMagicule(100);
        skills.startHoldSkill(skill.getRegistryName(), 0, 0);
        check(bank.getMagicule() == 100 && instance.getCoolDown(0) == 0, "insufficient magicules leave Analysis unarmed");
        var melee = level.damageSources().mobAttack(opponent);
        var independent = level.damageSources().mobAttack(outsider);
        var generic = level.damageSources().generic();
        var arrow = new net.minecraft.world.entity.projectile.Arrow(level, opponent,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
        var projectile = level.damageSources().arrow(arrow, opponent);
        // Tensura's native defense can reduce raw damage before Limit Breaker runs.
        float meleeDamage = damageLoss(fighter, melee);
        float independentDamage = damageLoss(fighter, independent);
        float genericDamage = damageLoss(fighter, generic);
        float projectileDamage = damageLoss(fighter, projectile);
        check(meleeDamage > 0 && independentDamage > 0 && genericDamage > 0 && projectileDamage > 0
                && nearDamage(fighter, melee, meleeDamage), "unfunded Analysis learns no damage pattern");

        bank.setMagicule(40000);
        fighter.setXRot(-90);
        skills.startHoldSkill(skill.getRegistryName(), 0, 0);
        check(bank.getMagicule() == 40000 && instance.getCoolDown(0) == 0,
                "missed Analysis ray leaves energy and cooldown untouched (balance " + bank.getMagicule()
                        + ", cooldown " + instance.getCoolDown(0) + ")");
        fighter.setXRot(0);
        check(skills.startHoldSkill(skill.getRegistryName(), 0, 0) && bank.getMagicule() == 35000,
                "native slotted combat analysis pays exactly 5,000 magicules");
        check(!skills.startHoldSkill(skill.getRegistryName(), 0, 0), "native cooldown blocks immediate refocus");
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre> blockHit = event -> {
            if (event.getEntity() == fighter) event.setNewDamage(0);
        };
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre.class, blockHit);
        try {
            check(damageLoss(fighter, melee) == 0, "another defense prevents the hit from costing health");
        } finally {
            bus.unregister(blockHit);
        }
        check(nearDamage(fighter, melee, meleeDamage), "first committed hit lands in full after a zero-damage hit");
        check(nearDamage(fighter, melee, meleeDamage * 0.9F) && nearDamage(fighter, melee, meleeDamage * 0.8F)
                && nearDamage(fighter, melee, meleeDamage * 0.7F) && nearDamage(fighter, melee, meleeDamage * 0.7F),
                "successive committed strikes learn 10, 20 and 30 percent reduction and cap at 30");
        check(nearDamage(fighter, independent, independentDamage) && nearDamage(fighter, generic, genericDamage)
                && nearDamage(fighter, melee, meleeDamage * 0.7F), "other attackers and unsourced damage leave the observed pattern intact");
        var regions = TensuraStorages.getWorldRestrictionFrom(level);
        var zone = new io.github.manasmods.tensura.storage.restriction.template.WorldRestrictionInstance(
                fighter.blockPosition().offset(-1, -1, -1), fighter.blockPosition().offset(1, 2, 1), level.dimension());
        zone.addBannedAbility(skill, 0);
        regions.addRestriction("limitbreakerprobe", zone);
        try {
            check(nearDamage(fighter, melee, meleeDamage), "a native region ban disables active reduction");
        } finally {
            regions.removeRestriction("limitbreakerprobe");
        }
        check(nearDamage(fighter, melee, meleeDamage * 0.7F), "leaving the banned region resumes the original pattern");
        check(nearDamage(fighter, projectile, projectileDamage) && nearDamage(fighter, projectile, projectileDamage * 0.9F)
                && nearDamage(fighter, melee, meleeDamage), "one attacker switching between melee and arrows must be analyzed again");

        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command + "mastery " + subject + " max");
        check(instance.isMastered(fighter), "native mastery command maximizes Limit Breaker");
        instance.setCoolDown(0, 0);
        skills.startHoldSkill(skill.getRegistryName(), 0, 0);
        check(nearDamage(fighter, melee, meleeDamage) && nearDamage(fighter, melee, meleeDamage * 0.9F)
                && nearDamage(fighter, melee, meleeDamage * 0.8F) && nearDamage(fighter, melee, meleeDamage * 0.7F)
                && nearDamage(fighter, melee, meleeDamage * 0.6F) && nearDamage(fighter, melee, meleeDamage * 0.6F),
                "mastered fresh focus resets the pattern and increases its cap to 40 percent");
        var clock = server.getWorldData().overworldData();
        long before = level.getGameTime();
        try {
            clock.setGameTime(before + 299);
            check(nearDamage(fighter, melee, meleeDamage * 0.6F), "mastered focus is active through its final tick");
            clock.setGameTime(before + 300);
            check(nearDamage(fighter, melee, meleeDamage), "expiry removes all reduction at the tick boundary");
        } finally {
            clock.setGameTime(before);
        }
        instance.setCoolDown(0, 0);
        skills.startHoldSkill(skill.getRegistryName(), 0, 0);
        check(nearDamage(fighter, melee, meleeDamage) && nearDamage(fighter, melee, meleeDamage * 0.9F), "refocus starts a new independent pattern");
        skills.forgetSkill(instance);
        check(nearDamage(fighter, melee, meleeDamage), "native skill removal drops active mitigation immediately");
        fighter.discard();
        opponent.discard();
        outsider.discard();
    }

    private static boolean nearDamage(net.minecraft.world.entity.LivingEntity victim,
                                      net.minecraft.world.damagesource.DamageSource source, float expected) {
        float loss = damageLoss(victim, source);
        if (Math.abs(loss - expected) >= 0.001F) {
            System.out.println("Limit Breaker damage control expected " + expected + ", observed " + loss
                    + ", source " + source.getMsgId());
        }
        return loss > 0 && Math.abs(loss - expected) < 0.001F;
    }

    private static float damageLoss(net.minecraft.world.entity.LivingEntity victim, net.minecraft.world.damagesource.DamageSource source) {
        victim.setHealth(victim.getMaxHealth());
        victim.invulnerableTime = 0;
        float before = victim.getHealth();
        return victim.hurt(source, 4) ? before - victim.getHealth() : 0;
    }
}
