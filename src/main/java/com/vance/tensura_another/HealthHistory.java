package com.vance.tensura_another;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import java.util.*;

public final class HealthHistory {
    private record Loss(long expires,float outstanding) {}
    private static final Map<LivingEntity,ArrayDeque<Loss>> losses=new WeakHashMap<>();
    public static void record(LivingEntity e,float amount) {
        if(!(e.level() instanceof ServerLevel) || !(amount>0) || !Float.isFinite(amount) || !e.isAlive()
            || SkillAPI.getSkillsFrom(e).getSkill(TensuraAnother.AMATSU.get()).isEmpty()) return;
        var q=losses.computeIfAbsent(e,k->new ArrayDeque<>());
        if(q.size()==16) q.removeFirst();
        q.addLast(new Loss(e.level().getGameTime()+100,amount));
    }
    public static void healed(LivingEntity e,float amount) {
        var q=losses.get(e); if(q==null) return;
        q.removeIf(x->x.expires<=e.level().getGameTime());
        while(amount>0 && !q.isEmpty()) {
            var loss=q.removeFirst();
            if(amount<loss.outstanding) { q.addFirst(new Loss(loss.expires,loss.outstanding-amount)); break; }
            amount-=loss.outstanding;
        }
    }
    static boolean restore(LivingEntity e) {
        var q=losses.get(e); if(q==null || !e.isAlive()) return false;
        q.removeIf(x->x.expires<=e.level().getGameTime());
        if(q.isEmpty() || e.getHealth()>=e.getMaxHealth() || !Amatsu.pay(e,250000)) return false;
        float amount=q.removeLast().outstanding;
        e.setHealth(Math.min(e.getMaxHealth(),e.getHealth()+amount)); return true;
    }
    static void clear(LivingEntity e) { losses.remove(e); }
}
