package kr.guryong.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 마을 사람. 자리를 지키거나 근처를 거닌다. */
public class Npc extends PathfinderMob {
    static final EntityDataAccessor<String> WHO = SynchedEntityData.defineId(Npc.class, EntityDataSerializers.STRING), ANIM = SynchedEntityData.defineId(Npc.class, EntityDataSerializers.STRING);
    public BlockPos home = BlockPos.ZERO; public float face; public boolean walks; int stroll = 100;
    public Npc(EntityType<? extends Npc> t, Level l) { super(t, l); setPersistenceRequired(); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(WHO, "town0"); b.define(ANIM, "idle"); }
    public String who() { return entityData.get(WHO); } public String pose() { return entityData.get(ANIM); } public Npc set(String who, String anim) { entityData.set(WHO, who); entityData.set(ANIM, anim); return this; }
    @Override protected void customServerAiStep(ServerLevel l) {
        Player p = l.getNearestPlayer(this, 5);
        if (p != null && !pose().equals("work")) { getNavigation().stop(); getLookControl().setLookAt(p, 20, 20); if (!pose().equals("sit")) { float y = (float) Math.toDegrees(Math.atan2(p.getZ() - getZ(), p.getX() - getX())) - 90; yBodyRot = net.minecraft.util.Mth.rotLerp(.2f, yBodyRot, y); setYRot(yBodyRot); } }
        else if (walks) { if (--stroll < 0) { stroll = 120 + random.nextInt(260); getNavigation().moveTo(home.getX() + .5 + random.nextInt(17) - 8, home.getY(), home.getZ() + .5 + random.nextInt(17) - 8, .8); } }
        else { if (distanceToSqr(home.getX() + .5, getY(), home.getZ() + .5) > 2) snapTo(home.getX() + .5, home.getY(), home.getZ() + .5, face, 0); yBodyRot = net.minecraft.util.Mth.rotLerp(.1f, yBodyRot, face); setYRot(yBodyRot); yHeadRot = yBodyRot; }
    }
    @Override public boolean hurtServer(ServerLevel l, DamageSource s, float d) { return false; } @Override public boolean isPushable() { return false; } @Override protected void pushEntities() {} @Override public void push(Entity e) {} @Override public boolean removeWhenFarAway(double d) { return false; }
}
