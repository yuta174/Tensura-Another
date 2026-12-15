package com.vance.tensura_another;

import java.util.*;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import dev.architectury.event.EventResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid=TensuraAnother.ID)
public final class RuntimeLaws {
    record Law(int kind,long until) {}
    private static final class Field {
        final int radius, targeting;
        final UUID selected;
        final List<FieldClaim> claims = new ArrayList<>();
        int mask;

        Field(int radius, int mask, int targeting, UUID selected) {
            this.radius = radius;
            this.mask = mask;
            this.targeting = targeting;
            this.selected = selected;
        }
    }
    record FieldClaim(LivingEntity user,long until) {}
    record Member(LivingEntity anchor,Field field) {}
    record Applied(LivingEntity target,MobEffectInstance instance) {
        boolean stillOwned() {
            return target.getEffect(instance.getEffect()) == instance
                && !((EffectRevision)(Object)instance).tensuraAnother$wasMerged();
        }
    }
    private static final Map<LivingEntity,Law> personal=new WeakHashMap<>();
    private static final Map<LivingEntity,Field> fields=new WeakHashMap<>();
    private static final Map<LivingEntity,Law> negations=new WeakHashMap<>();
    private static final Map<LivingEntity,List<Applied>> tracked=new WeakHashMap<>();
    private static final Map<LivingEntity,List<Member>> members=new WeakHashMap<>();
    static boolean owns(LivingEntity e) { return SkillAPI.getSkillsFrom(e).getSkill(TensuraAnother.AMATSU.get()).isPresent(); }
    static boolean arm(LivingEntity e,int sub) {
        if(!Amatsu.pay(e,25000)) return false;
        personal.put(e,new Law(sub,e.level().getGameTime()+100)); return true;
    }
    static boolean armCausal(LivingEntity e,int sub) {
        if(negations.containsKey(e) && negations.get(e).until>e.level().getGameTime() || !Amatsu.pay(e,250000)) return false;
        negations.put(e,new Law(sub,e.level().getGameTime()+100)); return true;
    }
    private static final Map<LivingEntity,Long> repulsion=new WeakHashMap<>();
    private static final Set<net.minecraft.world.damagesource.DamageSource> redirects=Collections.newSetFromMap(new IdentityHashMap<>());
    static boolean repel(LivingEntity e) {
        if(!Amatsu.pay(e,25000)) return false;
        repulsion.put(e,e.level().getGameTime()+100); return true;
    }
    static boolean field(LivingEntity e,int radius,int law,int targeting,boolean mastered) {
        int bit=1<<law;
        Field active=fields.get(e);
        if(active!=null) {
            if(controller(e,active)!=e || (active.mask & bit)!=0 || Integer.bitCount(active.mask)>=(mastered?3:1)) return false;
            active.mask |= bit;
            return true;
        }
        LivingEntity selected=targeting==1?io.github.manasmods.tensura.util.ObjectSelectionHelper.getTargetingEntity(LivingEntity.class,e,radius,.75,false,true,false):null;
        if(targeting==1 && !Sakanade.eligible(e,selected)) return false;
        if(fields.size()>=32 || !Amatsu.pay(e,100000)) return false;
        fields.put(e,new Field(radius,bit,targeting,selected==null?null:selected.getUUID())); return true;
    }
    static boolean releaseFieldLaw(LivingEntity owner,int law) {
        Field f=fields.get(owner);
        if(f==null || controller(owner,f)!=owner) return false;
        int remaining=f.mask & ~(1<<law);
        if (remaining == f.mask) return false;
        if (remaining == 0) fields.remove(owner);
        else f.mask = remaining;
        return true;
    }
    static int fieldRadius(LivingEntity owner) { return fields.get(owner).radius; }
    static void describeField(LivingEntity owner) {
        var f=fields.get(owner);
        if (!(owner instanceof Player player)) return;
        if (f == null) {
            Amatsu.tell(owner, "field_closed");
            return;
        }
        var list=net.minecraft.network.chat.Component.empty();
        for(int i=0;i<Amatsu.OPTIONS[1].length;i++) {
            if(!hasLaw(f.mask,i)) continue;
            if(!list.getSiblings().isEmpty()) list.append(", ");
            list.append(net.minecraft.network.chat.Component.translatable("tensura_another.option."+Amatsu.OPTIONS[1][i]));
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("tensura_another.field_status",f.radius,list),true);
    }
    private static LivingEntity controller(LivingEntity anchor,Field field) {
        if (!field.claims.isEmpty() && !InversionRegion.permitsAmatsu(anchor, 2)) field.claims.clear();
        field.claims.removeIf(c->!c.user.isAlive() || c.user.isRemoved() || c.user.level()!=anchor.level() || !owns(c.user) || !InversionRegion.permitsAmatsu(c.user,2) || c.until<=anchor.level().getGameTime());
        return field.claims.isEmpty()?anchor:field.claims.getLast().user;
    }
    static boolean claimField(LivingEntity challenger) {
        var anchor = fields.entrySet().stream().filter(entry -> {
            var candidate = entry.getKey();
            var f = entry.getValue();
            if (candidate == challenger || candidate.level() != challenger.level()
                || candidate.distanceToSqr(challenger) > f.radius * f.radius
                || !activeAnchor(candidate) || !InversionRegion.permitsAmatsu(candidate, 2)) return false;
            var incumbent = controller(candidate, f);
            return f.claims.size() < 8 && f.claims.stream().noneMatch(c -> c.user == challenger)
                && Sakanade.eligible(challenger, incumbent) && Authorities.challenge(challenger, incumbent);
        }).map(Map.Entry::getKey)
            .min(Comparator.<LivingEntity>comparingDouble(challenger::distanceToSqr).thenComparing(Entity::getUUID))
            .orElse(null);
        if(anchor==null || !Amatsu.pay(challenger,150000)) return false;
        fields.get(anchor).claims.add(new FieldClaim(challenger,anchor.level().getGameTime()+200)); return true;
    }
    static void track(LivingEntity e,LivingEntity target,MobEffectInstance effect) {
        var entries=tracked.computeIfAbsent(e,k->new ArrayList<>());
        entries.removeIf(x->!x.stillOwned() || !x.target.isAlive());
        if(entries.size()<128) entries.add(new Applied(target,effect));
    }
    static boolean release(LivingEntity e,int sub) {
        if(sub==0 || sub==3) fields.remove(e);
        if(sub==2 || sub==3) fields.values().forEach(f->f.claims.removeIf(c->c.user==e));
        if(sub==4 || sub==5) {
            var target=io.github.manasmods.tensura.util.ObjectSelectionHelper.getTargetingEntity(LivingEntity.class,e,64,.75,false,true,false);
            return target != null && releaseEffects(e, target, sub == 4);
        }
        if(sub==1 || sub==3) { personal.remove(e); negations.remove(e); repulsion.remove(e); }
        if(sub==2 || sub==3) Authorities.release(e);
        if (sub == 3) releaseEffects(e, null, false);
        return true;
    }

    private static boolean releaseEffects(LivingEntity owner, LivingEntity target, boolean onlyOne) {
        var entries = tracked.get(owner);
        if (entries == null) return false;
        boolean changed = false;
        for (var entry : List.copyOf(entries).reversed()) {
            if (target != null && entry.target != target) continue;
            if (!entry.stillOwned()) {
                entries.remove(entry);
                continue;
            }
            boolean removed = StateHistory.releaseEffect(entry.target, entry.instance);
            if (removed || !entry.stillOwned()) entries.remove(entry);
            if (onlyOne) return removed;
            changed |= removed;
        }
        return changed;
    }

    static void forget(LivingEntity owner) {
        release(owner, 3);
        tracked.remove(owner);
    }

    static boolean hostile(LivingEntity owner,LivingEntity t) {
        return Sakanade.eligible(owner,t) && (t instanceof Mob m && m.getTarget()==owner || t.getLastHurtMob()==owner || owner.getLastHurtByMob()==t);
    }
    private static int personalLaws(LivingEntity e) {
        var self = personal.get(e);
        return self != null && self.until > e.level().getGameTime() && owns(e) && InversionRegion.permitsAmatsu(e,1) ? 1 << self.kind : 0;
    }

    private static boolean activeAnchor(LivingEntity anchor) {
        return anchor.isAlive() && owns(anchor) && InversionRegion.permitsAmatsu(anchor, 5);
    }

    private static Member effectiveField(LivingEntity e) {
        var overlaps = members.get(e);
        if (overlaps != null) for (var member : overlaps) {
            var anchor = member.anchor;
            var field = member.field;
            if (fields.get(anchor) != field || anchor.level() != e.level()
                || e.distanceToSqr(anchor) > field.radius * field.radius || !activeAnchor(anchor)) continue;
            if (includes(field, controller(anchor,field), e)) return member;
        }
        return null;
    }

    private static int activeLaws(LivingEntity e) {
        int self = personalLaws(e);
        if (self != 0) return self;
        var field = effectiveField(e);
        return field == null ? 0 : field.field.mask;
    }

    private static final Set<net.minecraft.world.damagesource.DamageSource> invertedHeals =
        Collections.newSetFromMap(new IdentityHashMap<>());

    public static boolean reverseRainHeal(io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity rain,
                                          LivingEntity target, float proposed) {
        if (!Float.isFinite(proposed) || !target.isAlive() || personalLaws(target) != 0
            || Provenance.protects(rain,target) || rain.getOwner() == target && owns(target)) return false;
        var member = effectiveField(target);
        if (member == null || !hasLaw(member.field.mask,1)) return false;
        var authority = controller(member.anchor, member.field);
        if (!Sakanade.eligible(authority, target)) return false;
        float amount = Math.min(target.getMaxHealth(), proposed) - target.getHealth();
        if (!(amount > 0)) return false;
        var consequence = new net.minecraft.world.damagesource.DamageSource(
            target.damageSources().magic().typeHolder(), null, authority);
        invertedHeals.add(consequence);
        try {
            target.hurt(consequence, amount);
        } finally {
            invertedHeals.remove(consequence);
        }
        return true;
    }
    private static boolean hasLaw(int mask,int law) { return (mask & (1<<law))!=0; }
    private static boolean includes(Field f,LivingEntity owner,LivingEntity target) {
        if(target==owner || !InversionRegion.permitsAmatsu(target,5) || !target.isAlive() || target.isSpectator() || Rules.EXEMPT.get().contains(target.getStringUUID())) return false;
        if(f.targeting==3) return !(target instanceof Player) && Rules.ally(owner,target);
        if(!Sakanade.eligible(owner,target)) return false;
        return f.targeting==2 || (f.targeting==1 ? target.getUUID().equals(f.selected) : hostile(owner,target));
    }
    @SubscribeEvent public static void update(ServerTickEvent.Post tick) {
        if(tick.getServer().getTickCount()%10!=0) return;
        var next=new IdentityHashMap<LivingEntity,List<Member>>();
        var ordered=new ArrayList<>(fields.keySet());
        ordered.sort(Comparator.comparing(Entity::getUUID));
        for(var owner:ordered) {
            var f=fields.get(owner);
            if(!activeAnchor(owner) || tick.getServer().getTickCount()%20==0 && !Amatsu.pay(owner,1000)) {
                fields.remove(owner); continue;
            }
            var user=controller(owner,f);
            var local=new ArrayList<LivingEntity>();
            owner.level().getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(LivingEntity.class),owner.getBoundingBox().inflate(f.radius),
                t->owner.distanceToSqr(t)<=f.radius*f.radius && includes(f,user,t),local,256);
            var membership = new Member(owner, f);
            for (var target : local) next.computeIfAbsent(target, ignored -> new ArrayList<>(1)).add(membership);
        }
        members.keySet().retainAll(next.keySet());
        next.forEach((target,member)-> { if(!member.equals(members.get(target))) members.put(target,member); });
        tracked.values().forEach(entries->entries.removeIf(x->!x.stillOwned() || !x.target.isAlive()));
    }
    private static boolean canLift(LivingEntity e) {
        return e.isAlive() && !e.isRemoved() && hasLaw(activeLaws(e),0)
            && !e.isPassenger() && !e.isVehicle() && !e.isInFluidType()
            && !e.isFallFlying() && !e.isNoGravity()
            && !(e instanceof Player p && (p.isSpectator() || p.getAbilities().flying));
    }

    private static boolean liftRoom(LivingEntity e) {
        return e.getY()+e.getBbHeight()+1 < e.level().getMaxBuildHeight()
            && e.level().noCollision(e,e.getBoundingBox().move(0,.3,0));
    }

    @SubscribeEvent public static void gravity(EntityTickEvent.Post tick) {
        if (!(tick.getEntity() instanceof LivingEntity e) || e.level().isClientSide) return;
        if (e instanceof Player player) {
            if (Rules.PLAYER_LIFT.get()) {
                if (canLift(player) && liftRoom(player)) GravityLift.sustain(player);
                else GravityLift.release(player);
                return;
            }
            // Never stack a pending native pulse with a velocity push on config reload.
            if (GravityLift.release(player)) return;
        }
        if (!canLift(e)) return;
        e.fallDistance=0;
        if (!liftRoom(e)) return;
        var v=e.getDeltaMovement(); e.setDeltaMovement(v.x,Math.min(.3,v.y+.16),v.z); e.hurtMarked=true;
    }
    @SubscribeEvent public static void damage(LivingIncomingDamageEvent event) {
        var e=event.getEntity();
        if(e.level().isClientSide) return;
        var source=event.getSource();
        if(Provenance.protects(Provenance.carrier(source),e)) { event.setCanceled(true); return; }
        if(source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !Float.isFinite(event.getAmount()) || event.getAmount()<=0) return;
        if(negations.containsKey(e) && negations.get(e).until>e.level().getGameTime() && owns(e) && InversionRegion.permitsAmatsu(e,4) && !redirects.contains(source)) {
            int kind=negations.get(e).kind;
            if(kind==0) { negations.remove(e); event.setCanceled(true); return; }
            if(source.getDirectEntity() instanceof LivingEntity origin && Sakanade.eligible(e,origin)
                && (source.is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK) || source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK))) {
                negations.remove(e); event.setCanceled(true);
                var transfer=new net.minecraft.world.damagesource.DamageSource(source.typeHolder(),e);
                redirects.add(transfer);
                try { origin.hurt(transfer,event.getAmount()); } finally { redirects.remove(transfer); }
                return;
            }
        }
        if(redirects.contains(source) && source.getEntity()==e) { event.setCanceled(true); return; }
        int mask=activeLaws(e);
        if(!invertedHeals.contains(source) && (hasLaw(mask,1) || hasLaw(mask,4) && source.is(DamageTypeTags.IS_FIRE))) {
            event.setCanceled(true); e.heal(Math.min(e.getMaxHealth()-e.getHealth(),event.getAmount())); return;
        }
        if(hasLaw(mask,6) && e.hasEffect(MobEffects.DAMAGE_RESISTANCE)) event.addReductionModifier(
            net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.MOB_EFFECTS,(container,reduction)->-Math.max(0,reduction));
        if(source.getEntity() instanceof LivingEntity attacker && hasLaw(activeLaws(attacker),3) && attacker.hasEffect(MobEffects.DAMAGE_BOOST))
            event.setAmount(Math.max(0,event.getAmount()-6*(attacker.getEffect(MobEffects.DAMAGE_BOOST).getAmplifier()+1)));
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOW)
    public static void independentDefense(LivingIncomingDamageEvent ev) {
        var victim=ev.getEntity();
        if(victim.level().isClientSide || ev.isCanceled() || ev.getAmount()<=0 || !Float.isFinite(ev.getAmount()) || ev.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !(ev.getSource().getEntity() instanceof LivingEntity origin) || redirects.contains(ev.getSource()) || !Sakanade.eligible(victim,origin)) return;
        if (!InversionRegion.permitsAmatsu(victim,3)) return;
        var skill=SkillAPI.getSkillsFrom(victim).getSkill(TensuraAnother.AMATSU.get()).orElse(null);
        if(skill==null) return;
        var pref=Defense.preference(skill);
        if(pref==Defense.Preference.MANUAL || pref==Defense.Preference.EFFICIENT && ev.getAmount()<victim.getHealth()) return;
        Projectile carrier=ev.getSource().getDirectEntity() instanceof Projectile p ? p : null;
        String replyKey=null;
        if(pref==Defense.Preference.RETALIATION && carrier!=null) {
            replyKey=Provenance.retaliationKey(victim,ev.getSource());
            if(Provenance.alreadyReplied(carrier,replyKey)) { ev.setCanceled(true); return; }
            if(!Provenance.hasReplyRoom(carrier,replyKey)) return;
        }
        if(!Authorities.challenge(victim,origin) || !Amatsu.pay(victim,5000)) return;
        ev.setCanceled(true);
        if(pref==Defense.Preference.RETALIATION && ev.getSource().getDirectEntity() instanceof Projectile projectile) {
            Provenance.rememberReply(projectile,replyKey);
            // This callback still has the actual incoming carrier. No owner/tick correlation is needed.
            var echo=new io.github.manasmods.tensura.entity.projectile.magic.ReflectorEchoProjectile(victim.level(),victim);
            Provenance.child(projectile,echo);
            if(!Provenance.transform(echo,victim.getUUID())) return;
            echo.setSkill(victim,skill,TensuraAnother.AMATSU.get(),3);
            echo.setDamage(ev.getAmount()); echo.setLife(60); echo.setNoGravity(true);
            echo.setPos(victim.getEyePosition()); echo.setSpeed(1.5f);
            echo.shootFromRot(origin.getEyePosition().subtract(victim.getEyePosition()).normalize());
            victim.level().addFreshEntity(echo);
            return;
        }
        if(pref==Defense.Preference.RETALIATION && ev.getSource().isDirect() && (ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK) || ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK))) {
            var replacement=new net.minecraft.world.damagesource.DamageSource(ev.getSource().typeHolder(),victim);
            redirects.add(replacement);
            try { origin.hurt(replacement,ev.getAmount()); } finally { redirects.remove(replacement); }
        }
    }
    @SubscribeEvent public static void impulse(LivingKnockBackEvent e) {
        if(!e.getEntity().level().isClientSide && (hasLaw(activeLaws(e.getEntity()),2) || repulsion.getOrDefault(e.getEntity(),0L)>e.getEntity().level().getGameTime() && owns(e.getEntity()) && InversionRegion.permitsAmatsu(e.getEntity(),2))) { e.setRatioX(-e.getRatioX()); e.setRatioZ(-e.getRatioZ()); }
    }
    @SubscribeEvent public static void intercept(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity victim
                && interceptContact(event.getProjectile(), victim)) event.setCanceled(true);
    }

    public static boolean interceptContact(Projectile projectile, LivingEntity victim) {
        if (projectile.level().isClientSide) return false;
        if (Provenance.protects(projectile, victim)) return true;
        if (!Amatsu.supported(projectile) || !InversionRegion.permitsAmatsu(victim, 3)
                || !InversionRegion.permitsAmatsu(projectile, 3)
                || !(projectile.getOwner() instanceof LivingEntity owner) || !Sakanade.eligible(victim, owner)) return false;
        var skill = SkillAPI.getSkillsFrom(victim).getSkill(TensuraAnother.AMATSU.get()).orElse(null);
        // Efficient waits for the damage event, which supplies an actual amount to evaluate.
        if (skill == null || Defense.preference(skill) != Defense.Preference.ABSOLUTE_DEFENSE
                || !Authorities.challenge(victim, owner) || !Amatsu.pay(victim, 5000)) return false;
        return Amatsu.redirect(victim, projectile, projectile.getDeltaMovement().reverse(), Amatsu.VectorMode.REFLECTION);
    }

    /** The same Energy law policy applies to direct and event-based hostile drains. */
    public static boolean protectsEnergy(LivingEntity victim, LivingEntity source) {
        return victim.level() instanceof ServerLevel && hasLaw(activeLaws(victim), 5)
                && Sakanade.eligible(victim, source);
    }

    static void registerEnergy() {
        TensuraEntityEvents.ENERGY_DRAIN_EVENT.register((victim,source,drain,gain,amount,percentage)->{
            if(victim.level() instanceof ServerLevel && amount.get()>0 && Provenance.protects(source,victim)) return EventResult.interruptFalse();
            if (!(source instanceof LivingEntity payer) || !protectsEnergy(victim, payer)) return EventResult.pass();

            var resource = drain.get();
            if (resource == EnergyHelper.DrainType.MAX_AURA || resource == EnergyHelper.DrainType.MAX_MAGICULE
                    || resource == EnergyHelper.DrainType.MAX_EP) return EventResult.interruptFalse();
            boolean aura = resource == EnergyHelper.DrainType.AURA || resource == EnergyHelper.DrainType.EP;
            boolean magicule = resource == EnergyHelper.DrainType.MAGICULE || resource == EnergyHelper.DrainType.EP;
            if (!aura && !magicule) return EventResult.pass();
            var gainType = gain.get();
            if (gainType == EnergyHelper.GainType.NONE) return EventResult.interruptFalse();
            if (gainType != EnergyHelper.GainType.NORMAL && gainType != EnergyHelper.GainType.NORMAL_EXCEED_MAX)
                return EventResult.pass();

            var from = TensuraStorages.getExistenceFrom(payer);
            var to = TensuraStorages.getExistenceFrom(victim);
            // Native EP drain applies its amount independently to each current energy pool.
            if (aura) reversePool(from, to, true, EnergyHelper.getMaxAura(victim), amount.get(), percentage.get());
            if (magicule) reversePool(from, to, false, EnergyHelper.getMaxMagicule(victim), amount.get(), percentage.get());
            return EventResult.interruptFalse();
        });
    }

    private static double currentEnergy(IExistence storage, boolean aura) {
        return aura ? storage.getAura() : storage.getMagicule();
    }

    private static void setEnergy(IExistence storage, boolean aura, double amount) {
        if (aura) storage.setAura(amount);
        else storage.setMagicule(amount);
    }

    private static void reversePool(IExistence from, IExistence to, boolean aura, double capacity,
                                    double amount, boolean percentage) {
        double debit = currentEnergy(from, aura);
        double credit = currentEnergy(to, aura);
        double requested = percentage ? credit * amount : amount;
        double move = Math.min(requested, Math.min(Math.min(Integer.MAX_VALUE, capacity) - credit, debit));
        if (!(move > 0) || !Double.isFinite(move) || !Double.isFinite(debit) || !Double.isFinite(credit)) return;
        double newCredit = credit + move;
        double committed = newCredit - credit;
        if (!(committed > 0) || committed > debit || debit - (debit - committed) != committed) return;

        setEnergy(from, aura, debit - committed);
        setEnergy(to, aura, newCredit);
        if (currentEnergy(to, aura) - credit != debit - currentEnergy(from, aura)) {
            setEnergy(from, aura, debit);
            setEnergy(to, aura, credit);
        }
        from.markDirty();
        to.markDirty();
    }

    @SubscribeEvent public static void leave(EntityLeaveLevelEvent e) {
        if(e.getLevel().isClientSide) return;
        if (e.getEntity() instanceof Player player) GravityLift.release(player);
        Authorities.unload(e.getEntity());
        if(e.getEntity() instanceof LivingEntity owner) { Amatsu.endHold(owner); forget(owner); members.remove(owner); HealthHistory.clear(owner); StateHistory.clear(owner); }
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event) { GravityLift.clear(); fields.clear(); personal.clear(); members.clear(); negations.clear(); tracked.clear(); repulsion.clear(); redirects.clear(); }
}
