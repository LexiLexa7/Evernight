package evernight.modules.impl;

import arc.math.Mathf;
import evernight.modules.api.ProjectileListSetting;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Unit;

public final class ProjectileSpawnerModule extends SpawnerModule<BulletType>{
    public ProjectileSpawnerModule(){
        super("Projectile Spawner", "Fire selected projectiles toward the cursor in single player.",
            ProjectileListSetting.builder("evernight-projectile-spawner")
                .name("Projectiles")
                .description("Choose shots in firing order. Search by weapon, ammo, type or ID.")
                .defaultValue("block/duo/copper"));
    }

    @Override
    protected void spawn(BulletType type, Unit owner, float x, float y){
        float life = type.scaleLife && type.range > 0f ? Mathf.clamp(owner.dst(x, y) / type.range) : 1f;
        type.create(type.killShooter ? null : owner, owner, owner.team, owner.x, owner.y, owner.angleTo(x, y),
            -1f, 1f, life, null, null, x, y);
    }
}
