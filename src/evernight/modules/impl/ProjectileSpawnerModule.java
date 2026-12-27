package evernight.modules.impl;

import arc.math.Mathf;
import arc.math.geom.Vec2;
import evernight.modules.api.ProjectileListSetting;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.PointLaserBulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Call;
import mindustry.gen.CreateBulletCallPacket;
import mindustry.gen.Unit;

public final class ProjectileSpawnerModule extends SpawnerModule<BulletType>{
    public ProjectileSpawnerModule(){
        super("Projectile Spawner", "Fire selected projectiles toward the cursor in single player or as host.",
            ProjectileListSetting.builder("evernight-projectile-spawner")
                .name("Projectiles")
                .description("Choose shots in firing order. Search by weapon, ammo, type or ID.")
                .defaultValue("block/duo/copper"));
    }

    @Override
    protected void spawn(BulletType type, Unit owner, float x, float y){
        float life = type.scaleLife && type.range > 0f ? Mathf.clamp(owner.dst(x, y) / type.range) : 1f;
        float angle = owner.angleTo(x, y);
        Bullet bullet = type.create(type.killShooter ? null : owner, owner, owner.team, owner.x, owner.y, angle,
            -1f, 1f, life, null, null, x, y);
        if(!Vars.net.server() || bullet == null) return;

        if(type instanceof PointLaserBulletType laser){
            Call.effect(Fx.pointBeam, owner.x, owner.y, angle, laser.color, new Vec2(x, y));
            return;
        }

        CreateBulletCallPacket shot = new CreateBulletCallPacket();
        shot.type = type;
        shot.team = owner.team;
        shot.x = owner.x;
        shot.y = owner.y;
        shot.angle = angle;
        shot.damage = -1f;
        shot.velocityScl = 1f;
        shot.lifetimeScl = life;
        Vars.net.send(shot, false);
    }
}
