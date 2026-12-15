package com.vance.tensura_another.verification;
import com.vance.tensura_another.TensuraAnother;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
@Mod("networkprobe")
@EventBusSubscriber(modid="networkprobe")
public class NetworkProbe {
    private static boolean prepared,applied,fieldTest;
    private static io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity rain;
    private static net.minecraft.world.entity.LivingEntity rainOwner;
    private static int logoutAt;
    private static boolean disconnected, restored;
    private static void claim(net.minecraft.server.level.ServerPlayer who, boolean master) {
        var skill=TensuraAnother.AMATSU.get();
        who.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
        var funds=TensuraStorages.getExistenceFrom(who);
        funds.setMagicule(3000000);
        var skills=SkillAPI.getSkillsFrom(who);
        if(skills.getSkill(skill).isEmpty()) skills.learnSkill(skill);
        var instance=skills.getSkill(skill).orElseThrow();
        instance.setMastery(master ? instance.getMaxMastery() : 0);
        instance.getOrCreateTag().putInt("authority",1);instance.setCoolDown(0,2);
        TensuraStorages.getAbilityFrom(who).setAbilitySlot(0,skill,2);
        skills.startHoldSkill(skill.getRegistryName(),0,2);
        if(rain.getOwner()!=who) throw new AssertionError("rain claim by "+who.getScoreboardName());
    }
    private static void explosionFlash(net.minecraft.server.level.ServerPlayer caster,net.minecraft.server.level.ServerPlayer bystander) {
        var level=caster.serverLevel();
        var ultimate=TensuraAnother.AMATSU.get();
        var skills=SkillAPI.getSkillsFrom(caster);skills.learnSkill(ultimate);
        var instance=skills.getSkill(ultimate).orElseThrow();
        instance.getOrCreateTag().putInt("preference",3);
        bystander.teleportTo(level,caster.getX()+1,caster.getY(),caster.getZ(),180,0);
        var source=net.minecraft.world.entity.EntityType.COW.create(level);
        source.moveTo(caster.position().add(8,0,0));level.addFreshEntity(source);
        var arrow=new net.minecraft.world.entity.projectile.Arrow(level,source,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);
        arrow.setPos(caster.getEyePosition().add(0,0,1));arrow.setDeltaMovement(0,0,-.5);level.addFreshEntity(arrow);
        var slots=TensuraStorages.getAbilityFrom(caster);slots.setAbilitySlot(0,ultimate,3);
        skills.startHoldSkill(ultimate.getRegistryName(),0,3);
        if(arrow.getOwner()!=caster) throw new AssertionError("server slot failed to reflect arrow");
        var mine=new io.github.manasmods.tensura.entity.magic.misc.MagicLandmineEntity(level,caster.getX(),caster.getY(),caster.getZ(),source);
        mine.setExplosionType(io.github.manasmods.tensura.entity.magic.misc.MagicLandmineEntity.ExplosionType.MAGIC_FULL);
        mine.setRadius(6);mine.setDamage(1);mine.setLimitedGriefing(true);level.addFreshEntity(mine);
        mine.hurt(level.damageSources().arrow(arrow,caster),2);
        var field=level.getEntitiesOfClass(io.github.manasmods.tensura.entity.magic.field.MagicExplosion.class,caster.getBoundingBox().inflate(8)).getFirst();
        var beforeShake=TensuraStorages.getEffectFrom(caster).getCameraShakeDuration();
        for(int i=0;i<4;i++) field.tick();
        var flash=io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(io.github.manasmods.tensura.registry.effect.TensuraMobEffects.FLASHED_BLINDNESS);
        if(caster.hasEffect(flash) || !bystander.hasEffect(flash)) throw new AssertionError("incorrect flash recipients");
        if(TensuraStorages.getEffectFrom(caster).getCameraShakeDuration()!=beforeShake || TensuraStorages.getEffectFrom(bystander).getCameraShakeDuration()<=0) throw new AssertionError("incorrect shake recipients");
        System.out.println("MP-SHAKE native camera shake reaches bystander and preserves protected player state");
        System.out.println("MP-FLASH marked mine field blinds independent player and spares its protected player");
        field.discard();arrow.discard();
        checkFireBallShake(caster,bystander,source);
        source.discard();
    }
    private static void checkFireBallShake(net.minecraft.server.level.ServerPlayer reflector,
                                            net.minecraft.server.level.ServerPlayer control,
                                            net.minecraft.world.entity.LivingEntity source) {
        var level=reflector.serverLevel();
        var fire=io.github.manasmods.tensura.registry.magic.AspectualMagics.FIRE_BALL.get();
        source.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(1000000);
        TensuraStorages.getExistenceFrom(source).setMagicule(500000);
        var spell=new io.github.manasmods.tensura.ability.TensuraSkillInstance(fire);
        fire.onRelease(spell,source,10000,0,0);
        var ball=level.getEntitiesOfClass(io.github.manasmods.tensura.entity.projectile.magic.FireBallProjectile.class,
            source.getBoundingBox().inflate(8),p->p.getOwner()==source).getFirst();
        var origin=reflector.getEyePosition().add(0,0,.6);
        ball.setPos(origin);
        ball.setExplosionRadius(6);
        var ultimate=TensuraAnother.AMATSU.get();
        var skills=SkillAPI.getSkillsFrom(reflector);
        skills.getSkill(ultimate).orElseThrow().setCoolDown(0,3);
        skills.startHoldSkill(ultimate.getRegistryName(),0,3);
        if(ball.getOwner()!=reflector) throw new AssertionError("Fire Ball was not reflected");
        var protectedStorage=TensuraStorages.getEffectFrom(reflector);
        var controlStorage=TensuraStorages.getEffectFrom(control);
        protectedStorage.setCameraShakeDuration(2);
        controlStorage.setCameraShakeDuration(0);
        boolean invulnerable=control.getAbilities().invulnerable;
        control.getAbilities().invulnerable=true;
        try {
            ball.onExplosion(origin.x,origin.y,origin.z);
            if(protectedStorage.getCameraShakeDuration()!=2 || controlStorage.getCameraShakeDuration()<=0)
                throw new AssertionError("incorrect reflected Fire Ball shake recipients");
            System.out.println("MP-FIRE-BALL reflected native explosion preserves reflector shake and reaches adjacent player");
        } finally {
            control.getAbilities().invulnerable=invulnerable;
            ball.discard();
        }
    }

    private static void checkPossession(net.minecraft.server.level.ServerPlayer attacker) {
        var level=attacker.serverLevel();
        var victim=net.minecraft.world.entity.EntityType.COW.create(level);
        victim.moveTo(attacker.position().add(0,0,4));
        victim.setNoAi(true);
        level.addFreshEntity(victim);
        var victimAccount=TensuraStorages.getExistenceFrom(victim);
        victim.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        victimAccount.setMagicule(1000000);
        victimAccount.setSpiritualHealth(.001);
        victim.setHealth(.01f);
        var victimSkills=SkillAPI.getSkillsFrom(victim);
        var ultimate=TensuraAnother.AMATSU.get();
        if(!victimSkills.learnSkill(ultimate)) throw new AssertionError("Possession victim Ultimate");
        var original=victimSkills.getSkill(ultimate).orElseThrow();
        original.setMastery(original.getMaxMastery());

        var skills=SkillAPI.getSkillsFrom(attacker);
        skills.forgetSkill(ultimate);
        var possession=io.github.manasmods.tensura.registry.skill.IntrinsicSkills.POSSESSION.get();
        if(!skills.learnSkill(possession)) throw new AssertionError("native Possession acquisition");
        var possessionInstance=skills.getSkill(possession).orElseThrow();
        var casterAccount=TensuraStorages.getExistenceFrom(attacker);
        casterAccount.setSpiritualForm(true);
        attacker.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,victim.getEyePosition());
        TensuraStorages.getAbilityFrom(attacker).setAbilitySlot(0,possession,0);
        var start=attacker.position();
        double magicules=victimAccount.getMagicule();
        skills.startHoldSkill(possession.getRegistryName(),0,0);
        if(!victim.isAlive() || !casterAccount.isSpiritualForm() || !attacker.position().equals(start)
            || victimSkills.getSkill(ultimate).orElseThrow()!=original || skills.getSkill(ultimate).isPresent()
            || victimAccount.getMagicule()!=magicules-50000)
            throw new AssertionError("Possession protection did not preserve body and inventories"
                +" alive="+victim.isAlive()+" spectral="+casterAccount.isSpiritualForm()
                +" same_position="+attacker.position().equals(start)+" paid="+(magicules-victimAccount.getMagicule()));
        System.out.println("MP-POSSESSION-STOP native slot veto preserves victim and denies acquisition for 50000");
        original.getOrCreateTag().putInt("preference",3);
        possessionInstance.setCoolDown(0,0);
        skills.startHoldSkill(possession.getRegistryName(),0,0);
        var copied=skills.getSkill(ultimate).orElseThrow(()->new AssertionError("Manual did not permit native Ultimate copy"));
        if(casterAccount.isSpiritualForm() || attacker.position().equals(start) || victim.isAlive()
            || !copied.isTemporarySkill() || victimSkills.getSkill(ultimate).orElseThrow()!=original)
            throw new AssertionError("native Possession downstream control mismatch temporary="+copied.isTemporarySkill()
                +" remaining victim="+victim.isAlive());
        System.out.println("MP-POSSESSION-CONTROL native Manual case changes body, kills mob and grants distinct temporary Ultimate");
        victim.discard();
    }

    private static boolean playerPossessionTested;

    private static void checkPlayerPossession(net.minecraft.server.level.ServerPlayer attacker,
                                              net.minecraft.server.level.ServerPlayer victim) {
        var level=attacker.serverLevel();
        for(int z=0;z<=7;z++) level.setBlockAndUpdate(new BlockPos(0,89,z),Blocks.STONE.defaultBlockState());
        attacker.teleportTo(level,.5,90,.5,0,0);
        victim.teleportTo(level,.5,90,4.5,180,0);
        for(var fighter:java.util.List.of(attacker,victim)) {
            fighter.setInvulnerable(false);
            fighter.getAbilities().invulnerable=false;
            fighter.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            fighter.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
            fighter.getAttribute(TensuraAttributes.MAX_SPIRITUAL_HEALTH).setBaseValue(100);
            TensuraStorages.getExistenceFrom(fighter).setMagicule(1000000);
        }
        var victimAccount=TensuraStorages.getExistenceFrom(victim);
        var attackerAccount=TensuraStorages.getExistenceFrom(attacker);
        victimAccount.setSpiritualForm(false);attackerAccount.setSpiritualForm(true);
        victim.getAbilities().mayfly=false;victim.getAbilities().flying=false;
        victim.setHealth(.1f);victimAccount.setSpiritualHealth(.1);
        var victimSkills=SkillAPI.getSkillsFrom(victim);
        var attackerSkills=SkillAPI.getSkillsFrom(attacker);
        var ultimate=TensuraAnother.AMATSU.get();
        if(!victimSkills.learnSkill(ultimate)) throw new AssertionError("player victim failed to acquire Amatsu");
        var permanent=victimSkills.getSkill(ultimate).orElseThrow();
        permanent.setMastery(permanent.getMaxMastery());
        var telepathy=io.github.manasmods.tensura.registry.skill.CommonSkills.TELEPATHY.get();
        var temporary=new io.github.manasmods.tensura.ability.TensuraSkillInstance(telepathy);
        temporary.setRemoveTime(600);
        if(!victimSkills.learnSkill(temporary,null)) throw new AssertionError("could not seed temporary control skill");
        var possession=io.github.manasmods.tensura.registry.skill.IntrinsicSkills.POSSESSION.get();
        if(!attackerSkills.learnSkill(possession)) throw new AssertionError("player attacker failed to acquire Possession");
        var instance=attackerSkills.getSkill(possession).orElseThrow();
        TensuraStorages.getAbilityFrom(attacker).setAbilitySlot(0,possession,0);
        attacker.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,victim.getEyePosition());
        var config=io.github.manasmods.tensura.ability.skill.intrinsic.PossessionSkill.CONFIG;
        var nativeTarget=io.github.manasmods.tensura.util.ObjectSelectionHelper.getTargetingEntity(attacker,config.range,false);
        if(nativeTarget!=victim) throw new AssertionError("native possession ray did not select victim: "+nativeTarget);
        if(!io.github.manasmods.tensura.ability.skill.intrinsic.PossessionSkill.canPossess(victim,attacker,possession,
            config.resistanceMultiplier,config.hpMultiplier,config.shpMultiplier,config.epMultiplier,true))
            throw new AssertionError("native possession prerequisites rejected prepared player");
        var start=attacker.position();
        double reserve=victimAccount.getMagicule();
        attackerSkills.startHoldSkill(possession.getRegistryName(),0,0);
        if(victimAccount.isSpiritualForm() || victim.getAbilities().mayfly || victim.getAbilities().flying
            || !attackerAccount.isSpiritualForm() || !attacker.position().equals(start)
            || victimSkills.getSkill(ultimate).orElseThrow()!=permanent
            || victimSkills.getSkill(telepathy).orElseThrow()!=temporary
            || attackerSkills.getSkill(telepathy).isPresent() || attackerSkills.getSkill(ultimate).isPresent()
            || victimAccount.getMagicule()!=reserve-50000)
            throw new AssertionError("blocked player possession outcome mismatch, debit="+(reserve-victimAccount.getMagicule()));
        System.out.println("MP-PLAYER-POSSESSION-STOP paid veto preserves player body, flight and both skill inventories");
        permanent.getOrCreateTag().putInt("preference",3);
        var server=level.getServer();
        boolean priorPvp=server.isPvpAllowed();
        server.setPvpAllowed(false);
        try {
            instance.setCoolDown(0,0);
            attackerSkills.startHoldSkill(possession.getRegistryName(),0,0);
            if(victimAccount.isSpiritualForm() || victim.getAbilities().mayfly || victim.getAbilities().flying
                || !attackerAccount.isSpiritualForm() || !attacker.position().equals(start)
                || victimSkills.getSkill(telepathy).orElse(null)!=temporary || attackerSkills.getSkill(telepathy).isPresent()
                || victimAccount.getMagicule()!=reserve-50000)
                throw new AssertionError("PvP disabled allowed player possession consequences");
            System.out.println("MP-PLAYER-POSSESSION-PVP PvP disabled vetoes body and skill changes without charge");
        } finally {
            server.setPvpAllowed(priorPvp);
        }
        var scoreboard=server.getScoreboard();
        var noFriendlyFire=scoreboard.addPlayerTeam("possession_no_friendly_fire");
        noFriendlyFire.setAllowFriendlyFire(false);
        scoreboard.addPlayerToTeam(attacker.getScoreboardName(),noFriendlyFire);
        scoreboard.addPlayerToTeam(victim.getScoreboardName(),noFriendlyFire);
        try {
            instance.setCoolDown(0,0);
            attackerSkills.startHoldSkill(possession.getRegistryName(),0,0);
            if(victimAccount.isSpiritualForm() || victim.getAbilities().mayfly || victim.getAbilities().flying
                || !attackerAccount.isSpiritualForm() || !attacker.position().equals(start)
                || victimSkills.getSkill(telepathy).orElse(null)!=temporary || attackerSkills.getSkill(telepathy).isPresent()
                || victimAccount.getMagicule()!=reserve-50000)
                throw new AssertionError("team friendly-fire rule allowed player possession consequences");
            System.out.println("MP-PLAYER-POSSESSION-TEAM team friendly-fire rule vetoes body and skill changes without charge");
        } finally {
            scoreboard.removePlayerTeam(noFriendlyFire);
        }
        instance.setCoolDown(0,0);
        attackerSkills.startHoldSkill(possession.getRegistryName(),0,0);
        var received=attackerSkills.getSkill(telepathy).orElseThrow(()->new AssertionError("Manual player possession failed to transfer temporary skill"));
        if(!victim.isAlive() || !victimAccount.isSpiritualForm() || !victim.getAbilities().mayfly || !victim.getAbilities().flying
            || attackerAccount.isSpiritualForm() || attacker.position().equals(start)
            || victimSkills.getSkill(telepathy).isPresent() || !received.isTemporarySkill() || received==temporary
            || victimSkills.getSkill(ultimate).orElseThrow()!=permanent || attackerSkills.getSkill(ultimate).isPresent()
            || victimAccount.getMagicule()!=reserve-50000)
            throw new AssertionError("Manual player possession state mismatch");
        System.out.println("MP-PLAYER-POSSESSION-CONTROL victim becomes spectral and loses temporary Telepathy; attacker receives separate copy; permanent Amatsu stays");
    }

    private static boolean playerRobberyTested;

    private static void checkPlayerRobbery(net.minecraft.server.level.ServerPlayer attacker,
                                           net.minecraft.server.level.ServerPlayer victim) {
        var level=attacker.serverLevel();
        var server=level.getServer();
        attacker.teleportTo(level,.5,90,.5,0,0);
        victim.teleportTo(level,.5,90,4.5,180,0);
        for (var player : java.util.List.of(attacker,victim)) {
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.setInvulnerable(false);
            player.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(player==attacker ? 2000000 : 4000000);
            var funds=TensuraStorages.getExistenceFrom(player);
            funds.setEP(player==attacker ? 2000000 : 4000000);
            funds.setMagicule(1000000);
        }
        var attackerSkills=SkillAPI.getSkillsFrom(attacker);
        var victimSkills=SkillAPI.getSkillsFrom(victim);
        var usurper=io.github.manasmods.tensura.registry.skill.UniqueSkills.USURPER.get();
        var ultimate=TensuraAnother.AMATSU.get();
        var telepathy=io.github.manasmods.tensura.registry.skill.CommonSkills.TELEPATHY.get();
        if(!attackerSkills.learnSkill(usurper) || !victimSkills.learnSkill(ultimate) || !victimSkills.learnSkill(telepathy))
            throw new AssertionError("Usurper participants failed native acquisition");
        var robbery=attackerSkills.getSkill(usurper).orElseThrow();
        var original=victimSkills.getSkill(telepathy).orElseThrow();
        var defender=victimSkills.getSkill(ultimate).orElseThrow();
        defender.setMastery(defender.getMaxMastery());
        victim.getAbilities().invulnerable=false;
        attacker.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,victim.getEyePosition());
        if(io.github.manasmods.tensura.util.ObjectSelectionHelper.getTargetingEntity(attacker,10,false)!=victim
            || io.github.manasmods.tensura.util.EnergyHelper.getMaxEP(attacker)>=io.github.manasmods.tensura.util.EnergyHelper.getMaxEP(victim))
            throw new AssertionError("native Rob target or EP prerequisite missing");
        TensuraStorages.getAbilityFrom(attacker).setAbilitySlot(0,usurper,0);
        var funds=TensuraStorages.getExistenceFrom(victim);
        double reserve=funds.getMagicule();
        var configs=io.github.manasmods.manascore.config.ConfigRegistry.getConfig(
            io.github.manasmods.tensura.config.ability.skill.UniqueSkillConfig.class);
        var config=((io.github.manasmods.tensura.config.ability.skill.UniqueSkillConfig)configs).Usurper;
        var theft=level.getGameRules().getRule(io.github.manasmods.tensura.world.TensuraGameRules.SKILL_STEAL);
        double priorChance=config.robSuccess;
        boolean priorTheft=theft.get();
        boolean priorPvp=server.isPvpAllowed();
        Runnable cast=()->{
            robbery.setCoolDown(0,0);
            if(!attackerSkills.startHoldSkill(usurper.getRegistryName(),0,0))
                throw new AssertionError("native Usurper slot did not dispatch");
        };
        try {
            config.robSuccess=100;
            theft.set(true,server);
            cast.run();
            if(victimSkills.getSkill(telepathy).orElse(null)!=original || attackerSkills.getSkill(telepathy).isPresent()
                || funds.getMagicule()!=reserve-25000)
                throw new AssertionError("native Rob failed paid defense, debit="+(reserve-funds.getMagicule()));
            System.out.println("MP-ROBBERY-DEFENSE native Usurper stopped before skill removal and grant");
            defender.getOrCreateTag().putInt("preference",3);
            server.setPvpAllowed(false);
            cast.run();
            if(victimSkills.getSkill(telepathy).orElse(null)!=original || attackerSkills.getSkill(telepathy).isPresent()
                || funds.getMagicule()!=reserve-25000)
                throw new AssertionError("PvP disabled allowed Usurper to transfer permanent Telepathy");
            System.out.println("MP-ROBBERY-PVP native Rob denied by PvP policy at zero defensive cost");
            theft.set(false,server);
            cast.run();
            if(victimSkills.getSkill(telepathy).orElse(null)!=original || attackerSkills.getSkill(telepathy).isEmpty()
                || funds.getMagicule()!=reserve-25000)
                throw new AssertionError("copy-only Rob did not preserve the original skill and grant a copy");
            System.out.println("MP-ROBBERY-COPY copy-only native Rob retains original skill with PvP disabled");
            attackerSkills.forgetSkill(telepathy);
            theft.set(true,server);
            server.setPvpAllowed(true);
            var scoreboard=server.getScoreboard();
            var team=scoreboard.addPlayerTeam("usurper_no_friendly_fire");
            team.setAllowFriendlyFire(false);
            scoreboard.addPlayerToTeam(attacker.getScoreboardName(),team);
            scoreboard.addPlayerToTeam(victim.getScoreboardName(),team);
            try {
                cast.run();
                if(victimSkills.getSkill(telepathy).orElse(null)!=original || attackerSkills.getSkill(telepathy).isPresent()
                    || funds.getMagicule()!=reserve-25000)
                    throw new AssertionError("team policy allowed Usurper to transfer permanent Telepathy");
                System.out.println("MP-ROBBERY-TEAM native Rob denied by team policy at zero defensive cost");
            } finally {
                scoreboard.removePlayerTeam(team);
            }
            cast.run();
            var received=attackerSkills.getSkill(telepathy).orElseThrow();
            if(victimSkills.getSkill(telepathy).isPresent() || received==original || received.isTemporarySkill()
                || victimSkills.getSkill(ultimate).orElse(null)!=defender || attackerSkills.getSkill(ultimate).isPresent()
                || funds.getMagicule()!=reserve-25000)
                throw new AssertionError("unrestricted Manual control did not match native transfer");
            System.out.println("MP-ROBBERY-CONTROL native Rob moves permanent Telepathy while excluding Amatsu");
        } finally {
            config.robSuccess=priorChance;
            theft.set(priorTheft,server);
            server.setPvpAllowed(priorPvp);
        }
    }

    private static boolean holyFieldTested;

    private static void checkHolyField(net.minecraft.server.level.ServerPlayer claimant,
                                       net.minecraft.server.level.ServerPlayer other) {
        var level = claimant.serverLevel();
        var server = level.getServer();
        for (var player : java.util.List.of(claimant, other)) {
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.getAbilities().invulnerable = false;
            player.removeAllEffects();
        }
        claimant.teleportTo(level, .5, 90, .5, 0, 0);
        other.teleportTo(level, 1.5, 90, .5, 0, 0);
        var original = net.minecraft.world.entity.EntityType.COW.create(level);
        original.moveTo(3.5, 90, .5);
        level.addFreshEntity(original);
        var skill = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(claimant);
        if (!skills.learnSkill(skill)) throw new AssertionError("Holy Field claimant acquisition");
        var instance = skills.getSkill(skill).orElseThrow();
        claimant.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(2000000);
        TensuraStorages.getExistenceFrom(claimant).setMagicule(1000000);
        instance.getOrCreateTag().putInt("authority", 1);
        var field = new io.github.manasmods.tensura.entity.magic.barrier.HolyFieldEntity(level, original);
        field.setPos(.5, 90, .5);
        field.setSize(5);
        field.setTickEachHit(1);
        field.setLife(200);
        level.addFreshEntity(field);
        var suppression = io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(
                io.github.manasmods.tensura.registry.effect.TensuraMobEffects.ANTI_MAGIC);
        TensuraStorages.getAbilityFrom(claimant).setAbilitySlot(0, skill, 2);
        boolean priorPvp = server.isPvpAllowed();
        try {
            server.setPvpAllowed(false);
            if (!skills.startHoldSkill(skill.getRegistryName(), 0, 2) || field.getOwner() != claimant)
                throw new AssertionError("connected Holy Field Hijack failed");
            field.tick();
            if (claimant.hasEffect(suppression) || other.hasEffect(suppression) || !original.hasEffect(suppression))
                throw new AssertionError("claimed Holy Field ignored disabled PvP or native mob control");
            System.out.println("MP-HOLY-PVP-OFF connected Hijack spares both players and suppresses the original mob controller");
            server.setPvpAllowed(true);
            field.tick();
            if (claimant.hasEffect(suppression) || !other.hasEffect(suppression))
                throw new AssertionError("claimed Holy Field failed unrestricted player suppression");
            System.out.println("MP-HOLY-PVP-ON native suppression reaches the independent player");
            instance.getOrCreateTag().putInt("release", 2);
            TensuraStorages.getAbilityFrom(claimant).setAbilitySlot(0, skill, 6);
            skills.startHoldSkill(skill.getRegistryName(), 0, 6);
            if (field.getOwner() != original) throw new AssertionError("connected Release did not restore original controller");
            System.out.println("MP-HOLY-DONE Release restores the native owner");
        } finally {
            server.setPvpAllowed(priorPvp);
            field.discard();
            original.discard();
        }
    }

    private static void checkOptInUltimateTransfer(net.minecraft.server.level.ServerPlayer victim,
                                                   net.minecraft.server.level.ServerPlayer attacker) {
        var server = victim.serverLevel().getServer();
        var skill = TensuraAnother.AMATSU.get();
        var owner = SkillAPI.getSkillsFrom(victim);
        var recipient = SkillAPI.getSkillsFrom(attacker);
        var held = owner.getSkill(skill).orElseThrow();
        held.setMastery(held.getMaxMastery());
        var bank = TensuraStorages.getExistenceFrom(victim);
        double balance = bank.getMagicule();
        boolean oldPvp = server.isPvpAllowed();
        attacker.removeAllEffects();
        victim.removeAllEffects();
        try {
            held.getOrCreateTag().putInt("preference", 3);
            server.setPvpAllowed(false);
            if (!com.vance.tensura_another.Defense.blocksSkillTransfer(victim, attacker, true)
                    || owner.getSkill(skill).orElseThrow() != held || recipient.getSkill(skill).isPresent()
                    || bank.getMagicule() != balance) throw new AssertionError("external Ultimate theft with PvP disabled");
            if (com.vance.tensura_another.Defense.blocksSkillTransfer(victim, attacker, false)
                    || !recipient.learnSkill(skill) || owner.getSkill(skill).orElseThrow() != held)
                throw new AssertionError("external copy-only transfer with PvP disabled");
            recipient.forgetSkill(recipient.getSkill(skill).orElseThrow());
            System.out.println("MP-ULTIMATE-PVP-OFF direct permanent theft is vetoed at no cost while the copy path can proceed");

            server.setPvpAllowed(true);
            held.getOrCreateTag().putInt("preference", 0);
            if (!com.vance.tensura_another.Defense.blocksSkillTransfer(victim, attacker, true)
                    || owner.getSkill(skill).orElseThrow() != held || recipient.getSkill(skill).isPresent()
                    || bank.getMagicule() != balance - 25000) throw new AssertionError("external Ultimate theft paid veto");
            System.out.println("MP-ULTIMATE-DEFENDED connected defender's native permanent skill survives the opted-in writer");

            held.getOrCreateTag().putInt("preference", 3);
            if (com.vance.tensura_another.Defense.blocksSkillTransfer(victim, attacker, true) || !recipient.learnSkill(skill))
                throw new AssertionError("external Ultimate theft Manual grant");
            owner.forgetSkill(held);
            if (owner.getSkill(skill).isPresent() || recipient.getSkill(skill).filter(instance -> !instance.isTemporarySkill()).isEmpty()
                    || bank.getMagicule() != balance - 25000) throw new AssertionError("external Ultimate theft Manual outcome");
            System.out.println("MP-ULTIMATE-DONE unrestricted Manual writer moves the permanent Ultimate");
        } finally { server.setPvpAllowed(oldPvp); }
    }

    private static void checkMimicCoinPull(net.minecraft.server.level.ServerPlayer victim) {
        var level = victim.serverLevel();
        var entityId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("trbeyond", "stellar_mimic_boss");
        var entityType = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElseThrow();
        var mimic = (net.minecraft.world.entity.Mob) entityType.create(level);
        mimic.moveTo(4.5, 90, 0.5);
        level.addFreshEntity(mimic);
        victim.teleportTo(level, 4.5, 90, 4.5, 0, 0);
        victim.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20000);
        victim.setHealth(victim.getMaxHealth());
        victim.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(4000000);
        var bank = TensuraStorages.getExistenceFrom(victim);
        bank.setMagicule(3000000);
        double before = bank.getMagicule();
        var skill = TensuraAnother.AMATSU.get();
        var skills = SkillAPI.getSkillsFrom(victim);
        var instance = skills.getSkill(skill).orElseThrow();
        instance.getOrCreateTag().putInt("preference", 3);
        instance.getOrCreateTag().putInt("causal", 3);
        TensuraStorages.getAbilityFrom(victim).setAbilitySlot(0, skill, 4);
        var silverId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tensura", "silver_coin");
        var silver = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(silverId).orElseThrow();
        var coins = new net.minecraft.world.item.ItemStack(silver, 3);
        victim.getInventory().setItem(8, coins);
        var home = victim.position();
        try {
            var type = mimic.getClass();
            type.getMethod("setAttackId", int.class).invoke(mimic, 7);
            var ticks = type.getDeclaredField("attackTicks");
            ticks.setAccessible(true);
            ticks.setInt(mimic, 64);
            mimic.setTarget(victim);
            mimic.aiStep();
            if (victim.position().equals(home) || coins.getCount() != 2)
                throw new AssertionError("TRBeyond did not perform the native coin-drain teleport");
            if (!skills.startHoldSkill(skill.getRegistryName(), 0, 4) || !victim.position().equals(home)
                    || coins.getCount() != 2 || bank.getMagicule() != before - 250000)
                throw new AssertionError("reversing the TRBeyond teleport did not preserve the independent coin drain");
            System.out.println("MP-MIMIC-DONE connected player rewinds the native coin-drain pull while the coin loss stays committed");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("TRBeyond fixture could not arm the native attack", failure);
        } finally { mimic.discard(); }
    }

    private static net.minecraft.world.entity.vehicle.Boat testBoat;
    private static int boatCastAt;
    private static boolean boatCast;
    private static void checkBoatMotor(net.minecraft.server.level.ServerPlayer caster,
                                       net.minecraft.server.level.ServerPlayer target) {
        var level = caster.serverLevel();
        if (testBoat == null) {
            caster.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            target.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            target.setInvulnerable(false);
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 6; z++) {
                    level.setBlockAndUpdate(new BlockPos(x, 89, z), Blocks.STONE.defaultBlockState());
                }
            }
            caster.teleportTo(level, .5, 90, .5, 0, 0);
            target.teleportTo(level, .5, 90, 4.5, 0, 0);
            testBoat = new net.minecraft.world.entity.vehicle.Boat(level, .5, 90, 4.5);
            level.addFreshEntity(testBoat);
            if (!target.startRiding(testBoat, true)) throw new AssertionError("boat fixture mount failed");
            boatCastAt = level.getServer().getTickCount() + 35;
            return;
        }
        if (boatCast || level.getServer().getTickCount() < boatCastAt) return;
        boatCast = true;
        var skill = TensuraAnother.SAKANADE.get();
        var skills = SkillAPI.getSkillsFrom(caster);
        caster.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(1000000);
        var bank = TensuraStorages.getExistenceFrom(caster);
        bank.setMagicule(500000);
        if (!skills.learnSkill(skill)) throw new AssertionError("boat fixture Sakanade acquisition failed");
        skills.getSkill(skill).orElseThrow().getOrCreateTag().putInt("sensory", 1);
        TensuraStorages.getAbilityFrom(caster).setAbilitySlot(0, skill, 0);
        caster.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        if (!skills.startHoldSkill(skill.getRegistryName(), 0, 0) || !target.hasEffect(TensuraAnother.SENSE))
            throw new AssertionError("native Motor did not affect mounted target");
        System.out.println("MP-BOAT-CAST native Motor reached mounted player");
    }

    private static int evolutionStage, liftTicks; private static double startY,topY,initialFunds;
    private static void connectedEvolution(net.minecraft.server.level.ServerPlayer player) {
        var level = player.serverLevel();
        var skills = SkillAPI.getSkillsFrom(player);
        var slots = TensuraStorages.getAbilityFrom(player);
        var sakanade = TensuraAnother.SAKANADE.get();
        var amatsu = TensuraAnother.AMATSU.get();
        if (evolutionStage == 0) {
            if (skills.getSkill(sakanade).isPresent() || skills.getSkill(amatsu).isPresent())
                throw new AssertionError("expected fresh player");
            player.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(3_000_000);
            TensuraStorages.getExistenceFrom(player).setMagicule(2_500_000);
            level.setBlockAndUpdate(new BlockPos(0, 249, 0), Blocks.STONE.defaultBlockState());
            player.teleportTo(level, .5, 250, .5, 0, 0);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SPYGLASS));
            player.inventoryMenu.broadcastChanges();
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 1200));
            System.out.println("MP-EVOLUTION prepared spyglass, Blindness and capacity");
            evolutionStage++;
        } else if (evolutionStage == 1 && skills.getSkill(sakanade).isPresent()) {
            var learned = skills.getSkill(sakanade).orElseThrow();
            if (learned.isTemporarySkill()) throw new AssertionError("expected permanent Sakanade");
            player.removeEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
            learned.setMastery(learned.getMaxMastery());
            learned.markDirty();
            TensuraStorages.getExistenceFrom(player).setMagicule(2_500_000);
            var evoker = net.minecraft.world.entity.EntityType.EVOKER.create(level);
            var vex = net.minecraft.world.entity.EntityType.VEX.create(level);
            evoker.setNoAi(true);
            evoker.moveTo(8, 250, 1.5);
            level.addFreshEntity(evoker);
            vex.setNoAi(true);
            vex.setNoGravity(true);
            vex.moveTo(.5, 251, 4.5);
            level.addFreshEntity(vex);
            vex.setOwner(evoker);
            vex.setTarget(player);
            slots.setAbilitySlot(0, sakanade, 1);
            slots.markDirty();
            System.out.println("MP-EVOLUTION acquired permanent Sakanade by connected spyglass interaction");
            evolutionStage++;
        } else if (evolutionStage == 2 && skills.getSkill(amatsu).isPresent()) {
            if (skills.getSkill(sakanade).isPresent()) throw new AssertionError("retained precursor");
            slots.setAbilitySlot(0, amatsu, 0);
            slots.markDirty();
            System.out.println("MP-EVOLUTION connected Cognitive cast evolved and consumed only the precursor");
            evolutionStage++;
        } else if (evolutionStage == 3 && slots.getAbilitySlot(0).getSkill() == amatsu && slots.getAbilitySlot(0).getMode() == 1) {
            if (player.getInventory().countItem(net.minecraft.world.item.Items.SPYGLASS) != 1)
                throw new AssertionError("acquisition and evolution changed the spyglass count");
            System.out.println("MP-EVOLUTION client paged the evolved native Amatsu slot");
            startY=topY=player.getY();
            initialFunds=TensuraStorages.getExistenceFrom(player).getMagicule();
            evolutionStage++;
        } else if (evolutionStage==4 && player.hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION)) {
            System.out.println("MP-LIFT active y="+player.getY()+" deltaMP="+(initialFunds-TensuraStorages.getExistenceFrom(player).getMagicule())+" flying="+player.getAbilities().flying+" mayfly="+player.getAbilities().mayfly);
            evolutionStage++;
        } else if (evolutionStage==5) {
            topY=Math.max(topY,player.getY());
            if (++liftTicks%25==0) System.out.println("MP-LIFT tick="+liftTicks+" height="+(player.getY()-startY)+" active="+player.hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION));
            if (liftTicks>=165) {
                if (topY-startY<10 || player.hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION) || !player.isAlive()) throw new AssertionError("gravity outcome");
                System.out.println("MP-EVOLUTION-DONE gravity peak="+(topY-startY)+" landed="+player.onGround()+" connected="+player.connection.isAcceptingMessages());
                evolutionStage++;
            }
        }
    }

    private static int rejoinTick;
    private static net.minecraft.server.level.ServerPlayer beforeDeath;
    private static void rejoin(net.minecraft.server.level.ServerPlayer player) {
        int t=++rejoinTick;
        if(t<40) return;
        if(t==40 || t==100 || t==160 || (t>=190 && player!=beforeDeath && player.isAlive())) {
            var instance=SkillAPI.getSkillsFrom(player).getSkill(TensuraAnother.SAKANADE.get()).orElseThrow();
            System.out.println("MP-REJOIN tick="+t+" mastery="+instance.getMastery()+" dimension="+player.level().dimension().location()+" temporary="+instance.isTemporarySkill());
            if(instance.getMastery()!=Double.parseDouble(System.getProperty("inversion.rejoin")) || instance.isTemporarySkill())throw new AssertionError("rejoined mastery");
            if(t>=190) {System.out.println("MP-REJOIN-DONE respawned with retained Sakanade");rejoinTick=-10000;return;}
            if(t==160) {
                beforeDeath=player;
                player.kill();
                System.out.println("MP-REJOIN death control dead="+player.isDeadOrDying());
                return;
            }
            var next=t==40?player.serverLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER):player.serverLevel().getServer().overworld();
            next.getChunk(0,0);
            next.setBlockAndUpdate(new BlockPos(4,89,4),Blocks.STONE.defaultBlockState());
            for(int j=90;j<=92;j++)next.setBlockAndUpdate(new BlockPos(4,j,4),Blocks.AIR.defaultBlockState());
            player.teleportTo(next,4.5,90,4.5,0,0);
        }
        if(t>320)throw new AssertionError("no native respawn observed");
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        var list=event.getServer().getPlayerList();
        var caster=list.getPlayerByName("SakanadeCaster");
        var target=list.getPlayerByName("InversionTarget");
        if (System.getProperty("inversion.rejoin")!=null) {
            if(caster!=null)rejoin(caster);
            return;
        }
        if (Boolean.getBoolean("inversion.connectedEvolution")) {
            if (caster != null && caster.tickCount > 40) connectedEvolution(caster);
            return;
        }
        if (Boolean.getBoolean("inversion.boatMotor")) {
            if (caster != null && target != null) checkBoatMotor(caster, target);
            return;
        }
        if (Boolean.getBoolean("inversion.holyField")) {
            if (!holyFieldTested && caster != null && target != null) {
                holyFieldTested = true;
                checkHolyField(caster, target);
                if (Boolean.getBoolean("inversion.optInUltimateTransfer")) checkOptInUltimateTransfer(caster, target);
                if (Boolean.getBoolean("inversion.trbeyondCoinPull")) checkMimicCoinPull(target);
            }
            return;
        }
        if(Boolean.getBoolean("inversion.playerRobbery")) {
            if(!playerRobberyTested && caster!=null && target!=null) {
                playerRobberyTested=true;
                checkPlayerRobbery(caster,target);
            }
            return;
        }
        if(Boolean.getBoolean("inversion.playerPossession")) {
            if(!playerPossessionTested && caster!=null && target!=null) {
                playerPossessionTested=true;
                checkPlayerPossession(caster,target);
            }
            return;
        }
        if(disconnected && !restored && caster!=null && target==null) {
            if(rain.getOwner()!=caster) throw new AssertionError("disconnect lost earlier rain claim");
            System.out.println("MP-LOGOUT earlier connected claimant regained native rain");
            var active=SkillAPI.getSkillsFrom(caster).getSkill(TensuraAnother.AMATSU.get()).orElseThrow();
            active.getOrCreateTag().putInt("release",2);
            TensuraStorages.getAbilityFrom(caster).setAbilitySlot(0,TensuraAnother.AMATSU.get(),6);
            SkillAPI.getSkillsFrom(caster).startHoldSkill(TensuraAnother.AMATSU.get().getRegistryName(),0,6);
            if(rain.getOwner()!=rainOwner) throw new AssertionError("release failed after disconnect");
            System.out.println("MP-PROGRESS saved="+SkillAPI.getSkillsFrom(caster).getSkill(TensuraAnother.SAKANADE.get()).orElseThrow().getMastery());
            System.out.println("MP-RESTORED original foreign controller restored after remaining claim released");
            restored=true;rain.discard();rainOwner.discard();
            checkPossession(caster);
        }
        if(caster==null || target==null) return;
        if(logoutAt>0 && !disconnected && event.getServer().getTickCount()>=logoutAt) {
            var level=caster.serverLevel();
            rainOwner=net.minecraft.world.entity.EntityType.COW.create(level);
            rainOwner.moveTo(caster.position().add(2,0,0));level.addFreshEntity(rainOwner);
            rain=new io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity(level,rainOwner);
            rain.setSize(6);rain.setLife(500);rain.setPos(caster.position().add(0,3,0));level.addFreshEntity(rain);
            claim(caster,false);claim(target,true);
            disconnected=true;
            target.connection.disconnect(net.minecraft.network.chat.Component.literal("Inversion test completed"));
            return;
        }
        if(!prepared) {
            var lv=caster.serverLevel();
            for(int x=-2;x<=2;x++) for(int z=-2;z<=8;z++) lv.setBlockAndUpdate(new BlockPos(x,89,z),Blocks.STONE.defaultBlockState());
            caster.teleportTo(lv,0.5,90,0.5,0,0);
            target.teleportTo(lv,0.5,90,5.5,180,0);
            caster.getAttribute(TensuraAttributes.MAX_MAGICULE).setBaseValue(200000);
            var energy=TensuraStorages.getExistenceFrom(caster);energy.setMagicule(150000);
            var skill=TensuraAnother.SAKANADE.get(); SkillAPI.getSkillsFrom(caster).learnSkill(skill);
            SkillAPI.getSkillsFrom(caster).getSkill(skill).orElseThrow().getOrCreateTag().putInt("sensory",0);
            var storage=TensuraStorages.getAbilityFrom(caster);storage.setAbilitySlot(0,skill,0);storage.markDirty();
            System.out.println("MP-PROGRESS start="+SkillAPI.getSkillsFrom(caster).getSkill(skill).orElseThrow().getMastery());
            System.out.println("MP-READY two connected players; caster owns and slots Sakanade");
            prepared=true;
        }
        if(!fieldTest && target.hasEffect(TensuraAnother.SENSE) && target.getEffect(TensuraAnother.SENSE).getAmplifier()==1) {
            fieldTest=true;explosionFlash(caster,target);logoutAt=event.getServer().getTickCount()+30;
        }
        if(!applied && target.hasEffect(TensuraAnother.SENSE)) {
            System.out.println("MP-PROGRESS after="+SkillAPI.getSkillsFrom(caster).getSkill(TensuraAnother.SAKANADE.get()).orElseThrow().getMastery());
            applied=true; System.out.println("MP-APPLIED sensory amplifier="+target.getEffect(TensuraAnother.SENSE).getAmplifier()+" caster="+caster.hasEffect(TensuraAnother.SENSE));
        } else if(applied && !target.hasEffect(TensuraAnother.SENSE)) {
            System.out.println("MP-EXPIRED server cleared target effect"); applied=false;
        }
    }
}
