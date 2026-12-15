package com.vance.tensura_another;

import io.github.manasmods.tensura.entity.projectile.magic.AuraBulletProjectile;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.entity.magic.barrier.BarrierEntity;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.ObjectSelectionHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.*;

public final class Amatsu extends Skill {
    static final String[] MODES = {"perception","law","authority","vector","causal","world","release"};
    static final String[][] OPTIONS = {{"visual","motor","cognitive","linguistic","complete"},
        {"gravity","vitality","kinetic","enhancement","elemental","energy","resistance"},
        {"liberation","hijack","reversal","severance","repulsion"},{"reflection","momentum","attraction","redirection"},
        {"negation","vitality_reversal","transference","state_reversal"},{"hostile","selective","universal","allied"},
        {"field","law","claims","all","one","target","field_law"}};
    public Amatsu() { super(SkillType.ULTIMATE); }
    @Override public ResourceLocation getSkillIcon() { return TensuraAnother.id("textures/skill/ultimate/amatsu_mikaboshi.png"); }
    @Override public void onForgetSkill(ManasSkillInstance i,LivingEntity e) {
        super.onForgetSkill(i,e);
        if(!e.level().isClientSide) { RuntimeLaws.forget(e); HealthHistory.clear(e); StateHistory.clear(e); holds.remove(e); }
    }
    @Override public int getModes(ManasSkillInstance i) { return MODES.length; }
    @Override public String getModeId(ManasSkillInstance i, int m) { return MODES[m]; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int m, boolean reverse) { return Math.floorMod(m+(reverse?-1:1), MODES.length); }
    @Override public double getDefaultAcquiringMagiculeCost() { return 0; }
    @Override public boolean canIgnoreCoolDown(ManasSkillInstance i, LivingEntity e, int m) { return e.isShiftKeyDown() || m==6; }
    @Override protected boolean canActivateInRaceLimit(ManasSkillInstance i, int mode) { return mode==2; }
    @Override public boolean canScroll(ManasSkillInstance i,LivingEntity e,int m) { return m==5 || m==6; }
    @Override public void onScroll(ManasSkillInstance i,LivingEntity e,double delta,int mode) {
        if(e.level().isClientSide || delta==0 || !Double.isFinite(delta)) return;
        if(mode==5) {
            int radius=Math.clamp(i.getOrCreateTag().getInt("radius")+(delta>0?1:-1),0,3);
            i.getOrCreateTag().putInt("radius",radius); i.markDirty();
            if(e instanceof Player p) p.displayClientMessage(Component.translatable("tensura_another.radius",16<<radius),true);
            return;
        }
        if(mode!=6) return;
        int pref=Math.floorMod(Defense.preference(i).ordinal()+(delta>0?1:-1),4);
        i.getOrCreateTag().putInt("preference",pref); i.markDirty(); tell(e,"pref."+pref);
    }
    private record Hold(ManasSkillInstance instance, ServerLevel level, int slot, int mode, int option, long until) {}
    private static final Map<LivingEntity, Hold> holds = new WeakHashMap<>();

    @Override public boolean onHeld(ManasSkillInstance i, LivingEntity e, int ticks, int mode) {
        var hold = holds.get(e);
        if (hold == null || hold.mode() != mode || hold.instance() != i) return false;
        if (SkillAPI.getSkillsFrom(e).getHeldSkills().stream().noneMatch(ticking ->
            ticking.matches(this, mode, hold.slot()) && ticking.getDuration() == ticks + 1)) return false;
        if (e.level() != hold.level() || !e.isAlive() || e.isShiftKeyDown() || e.level().getGameTime() >= hold.until()
            || !SlotValidation.matches(e, i, hold.slot(), mode) || !InversionRegion.permitsAmatsu(e, mode)) {
            holds.remove(e);
            return false;
        }
        if (mode == 3) {
            if (ticks > 0 && ticks % 4 == 0) vector(e, hold.option(), true);
            return true;
        }
        if(ticks<16) return true;
        holds.remove(e);
        int radius=i.isMastered(e)?128:64;
        var list=e.level().getEntitiesOfClass(LivingEntity.class,e.getBoundingBox().inflate(radius),
            t->e.distanceToSqr(t)<=radius*radius && Sakanade.eligible(e,t) && e.hasLineOfSight(t));
        list.sort(Comparator.<LivingEntity>comparingDouble(e::distanceToSqr).thenComparing(Entity::getUUID));
        int applied=0;
        for(var target:list.subList(0,Math.min(32,list.size()))) if(perceive(e,target,hold.option())) applied++;
        if (applied > 0) {
            i.addMasteryPoint(e);
            i.setCoolDown(5, 0);
            InversionCue.emit(InversionCue.Art.PERCEPTION, e, 0);
        }
        return false;
    }
    @Override public void onRelease(ManasSkillInstance i, LivingEntity e, int ticks, int slot, int mode) {
        var hold = holds.get(e);
        if (hold != null && hold.instance() == i && hold.slot() == slot && hold.mode() == mode) holds.remove(e);
    }

    static void endHold(LivingEntity caster) {
        holds.remove(caster);
    }
    static int selection(ManasSkillInstance i, int m) { return Math.floorMod(i.getOrCreateTag().getInt(MODES[m]),OPTIONS[m].length); }
    static void tell(LivingEntity e,String key) {
        if(e instanceof Player p) p.displayClientMessage(Component.translatable("tensura_another."+key),true);
    }
    @Override public void onPressed(ManasSkillInstance i, LivingEntity e, int slot, int m) {
        if (!(e.level() instanceof ServerLevel level) || m<0 || m>=MODES.length) return;
        endHold(e);
        // ManasCore deduplicates held entries by skill and mode, regardless of slot.
        SkillAPI.getSkillsFrom(e).getHeldSkills().removeIf(ticking -> ticking.getSkill() == this);
        int sub = selection(i,m);
        if (e.isShiftKeyDown()) {
            sub=(sub+1)%OPTIONS[m].length;
            i.getOrCreateTag().putInt(MODES[m],sub); i.markDirty();
            tell(e,"option."+OPTIONS[m][sub]);
            return;
        }
        if(m!=6 && !InversionRegion.permitsAmatsu(e,m)) { tell(e,"failed"); return; }
        if (m == 0 || m == 3) holds.put(e, new Hold(i, level, slot, m, sub, level.getGameTime() + 100));
        boolean done = switch(m) {
            case 0 -> perception(i,e,sub);
            case 1 -> RuntimeLaws.arm(e,sub);
            case 2 -> authority(e,sub);
            case 3 -> vector(e,sub,false);
            case 4 -> switch(sub) { case 0,2 -> RuntimeLaws.armCausal(e,sub); case 1 -> HealthHistory.restore(e); default -> StateHistory.restore(e); };
            case 5 -> RuntimeLaws.field(e,16<<Math.clamp(i.getOrCreateTag().getInt("radius"),0,3),selection(i,1),sub,i.isMastered(e));
            case 6 -> sub==6 ? RuntimeLaws.releaseFieldLaw(e,selection(i,1)) : RuntimeLaws.release(e,sub);
            default -> false;
        };
        if (!done) { tell(e,"failed"); InversionCue.emit(InversionCue.Art.DENIED,e,0); return; }
        if (m!=6) {
            i.setCoolDown(switch(m) {case 2,4 -> 30; case 0,1 -> 5; default -> 2;},m);
            if (m==0 || m==2 || m==3 || m==4 && sub==1) i.addMasteryPoint(e);
        }
        if(m==5 || m==6 && sub==6) RuntimeLaws.describeField(e);
        else tell(e,"option."+OPTIONS[m][sub]);
        if(m!=3) {
            var art=switch(m) {
                case 0 -> InversionCue.Art.PERCEPTION;
                case 1 -> InversionCue.Art.LAW;
                case 2 -> InversionCue.Art.AUTHORITY;
                case 4 -> InversionCue.Art.CAUSAL;
                case 5 -> InversionCue.Art.WORLD;
                default -> InversionCue.Art.RELEASE;
            };
            InversionCue.emit(art,e,m==5?RuntimeLaws.fieldRadius(e):0);
        }
    }
    static boolean pay(LivingEntity e,double cost) {
        double balance=TensuraStorages.getExistenceFrom(e).getMagicule();
        return Double.isFinite(balance) && balance>=0 && !io.github.manasmods.tensura.util.EnergyHelper.isOutOfEnergy(e,0,cost);
    }
    private boolean perception(ManasSkillInstance i,LivingEntity e,int sub) {
        var target=ObjectSelectionHelper.getTargetingEntity(LivingEntity.class,e,i.isMastered(e)?128:64,.75,false,true,false);
        if (!Sakanade.eligible(e,target)) return false;
        return perceive(e,target,sub);
    }
    private boolean perceive(LivingEntity e,LivingEntity target,int sub) {
        if (!InversionRegion.permitsAmatsu(target,0)) return false;
        List<MobEffectInstance> effects=new ArrayList<>();
        if(sub<2 || sub==4) effects.add(new MobEffectInstance(TensuraAnother.SENSE,100,sub==4?2:sub));
        if((sub==2 || sub==4) && target instanceof Mob) effects.add(new MobEffectInstance(TensuraAnother.COGNITION,100));
        if((sub==3 || sub==4) && target instanceof Player) effects.add(new MobEffectInstance(TensuraAnother.LANGUAGE,100));
        effects.removeIf(effect->target.hasEffect(effect.getEffect()) || !target.canBeAffected(effect));
        return Perception.apply(e, target, effects, sub == 0 ? 5000 : 10000, effect -> {
            RuntimeLaws.track(e, target, effect);
            if (effect.getEffect().equals(TensuraAnother.COGNITION) && target instanceof Mob mob) mob.setTarget(null);
        });
    }
    private boolean authority(LivingEntity e,int sub) {
        if(sub==0) {
            var prison=io.github.manasmods.tensura.registry.effect.TensuraMobEffects.getReference(io.github.manasmods.tensura.registry.effect.TensuraMobEffects.INFINITE_IMPRISONMENT);
            var effect = e.getEffect(prison);
            return effect != null && StateHistory.removeRestriction(e, effect);
        }
        if(sub==2 || sub==3) return StateHistory.restriction(e,sub);
        if(sub==4) return RuntimeLaws.repel(e);
        var field = near(e, BarrierEntity.class, 32, candidate -> Authorities.supported(candidate)
                && InversionRegion.permitsAmatsu(candidate, 2) && Authorities.available(candidate, e));
        if (field == null) return RuntimeLaws.claimField(e);
        if (!pay(e, 150000)) return false;
        Authorities.hijack(field, e);
        return true;
    }
    static <T extends Entity> T near(LivingEntity e,Class<T> type,int range,java.util.function.Predicate<T> valid) {
        return e.level().getEntitiesOfClass(type,e.getBoundingBox().inflate(range),p->e.distanceToSqr(p)<=range*range && valid.test(p))
            .stream().min(Comparator.<T>comparingDouble(e::distanceToSqr).thenComparing(Entity::getUUID)).orElse(null);
    }
    static boolean supported(Projectile p) {
        return (p.getType()==EntityType.ARROW || p.getType()==EntityType.SPECTRAL_ARROW || p.getType()==EntityType.POTION || p instanceof AuraBulletProjectile || p instanceof io.github.manasmods.tensura.entity.projectile.magic.ReflectorEchoProjectile || p instanceof io.github.manasmods.tensura.entity.projectile.magic.FireBallProjectile) && p.getDeltaMovement().lengthSqr()>.0001;
    }
    enum VectorMode { REFLECTION, MOMENTUM, ATTRACTION, REDIRECTION }

    private boolean vector(LivingEntity e, int sub, boolean interception) {
        var p = near(e, Projectile.class, 16, x -> supported(x) && InversionRegion.permitsAmatsu(x, 3)
            && x.getOwner() instanceof LivingEntity owner && Sakanade.eligible(e, owner)
            && (!interception || approaches(e, x)));
        if(p==null) return false;
        var v=p.getDeltaMovement();
        var direction=switch(sub) {
            case 0,1 -> v.reverse();
            case 2 -> e.getEyePosition().subtract(p.position()).normalize().scale(v.length());
            default -> e.getLookAngle().scale(v.length());
        };
        if(!pay(e,5000)) return false;
        return redirect(e,p,direction,VectorMode.values()[sub]);
    }
    private static boolean approaches(LivingEntity target, Projectile projectile) {
        if (Provenance.protects(projectile, target)) return false;
        var start = projectile.position();
        var contact = target.getBoundingBox().inflate(.45).clip(start, start.add(projectile.getDeltaMovement().scale(5)));
        if (contact.isEmpty()) return false;
        var ray = new net.minecraft.world.level.ClipContext(start, contact.get(),
            net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, projectile);
        return target.level().clip(ray).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    static boolean redirect(LivingEntity e,Projectile p,net.minecraft.world.phys.Vec3 direction,VectorMode mode) {
        if(!Provenance.transform(p,e.getUUID())) { p.discard(); return true; }
        if (mode != VectorMode.MOMENTUM) {
            if (p instanceof io.github.manasmods.tensura.entity.projectile.TensuraFlyingProjectile spell) {
                boolean seeksTarget = spell.getHomingTarget() != null
                    || spell instanceof io.github.manasmods.tensura.entity.projectile.magic.ReflectorEchoProjectile;
                spell.setHomingTarget(mode == VectorMode.REFLECTION && seeksTarget ? p.getOwner() : null);
            }
            p.setOwner(e);
        }
        p.setDeltaMovement(direction); p.hurtMarked=true;
        InversionCue.emit(InversionCue.Art.VECTOR,p,0);
        return true;
    }
}
