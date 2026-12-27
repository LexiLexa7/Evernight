package evernight.modules.api;

import arc.struct.ObjectMap;
import mindustry.Vars;
import mindustry.ctype.UnlockableContent;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.MultiBulletType;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.*;
import java.util.*;

public final class ProjectileListSetting extends ContentListSetting<BulletType>{
    private record Source(String key, String title, UnlockableContent icon){}

    private ProjectileListSetting(Builder builder){
        super(builder);
    }

    @Override
    protected int registrySize(){
        return Vars.content.bullets().size;
    }

    @Override
    protected void collect(){
        Map<BulletType, Source> sources = new IdentityHashMap<>();
        for(Block block : Vars.content.blocks()){
            if(block instanceof ItemTurret t) ammo(sources, block, t.ammoTypes);
            else if(block instanceof LiquidTurret t) ammo(sources, block, t.ammoTypes);
            else if(block instanceof ContinuousLiquidTurret t) ammo(sources, block, t.ammoTypes);
            else if(block instanceof PayloadAmmoTurret t) ammo(sources, block, t.ammoTypes);
            else if(block instanceof PowerTurret t) sources.putIfAbsent(t.shootType, turret(block));
            else if(block instanceof ContinuousTurret t) sources.putIfAbsent(t.shootType, turret(block));
        }
        for(UnitType unit : Vars.content.units()){
            for(int i = 0; i < unit.weapons.size; i++){
                BulletType bullet = unit.weapons.get(i).bullet;
                String title = label(unit) + (unit.weapons.size > 1 ? " / " + (i + 1) : "");
                sources.putIfAbsent(bullet, new Source("unit/" + unit.name + "/" + i, title, unit));
            }
        }
        for(BulletType bullet : Vars.content.bullets()){
            if(sources.containsKey(bullet)) children(sources, bullet);
        }
        for(BulletType bullet : Vars.content.bullets()){
            Class<?> type = bullet.getClass();
            while(type.isAnonymousClass()) type = type.getSuperclass();
            String kind = type.getSimpleName();
            Source source = sources.get(bullet);
            String detail = kind + (bullet.spawnUnit == null ? "" : " / " + label(bullet.spawnUnit));
            if(source != null){
                add(bullet, source.key(), source.title(), detail, source.icon());
            }else{
                String mod = bullet.minfo.mod == null ? "base" : bullet.minfo.mod.name;
                String id = mod + "/" + bullet.id + "/" + type.getName() + "/" + bullet.damage + "/" + bullet.speed + "/" + bullet.lifetime;
                String title = bullet.spawnUnit == null ? kind : label(bullet.spawnUnit);
                add(bullet, id, title + " #" + bullet.id, mod + " / " + detail, bullet.spawnUnit);
            }
        }
    }

    private static Source turret(Block block){
        return new Source("block/" + block.name, label(block), block);
    }

    private static <T extends UnlockableContent> void ammo(Map<BulletType, Source> sources, Block block, ObjectMap<T, BulletType> ammo){
        for(var entry : ammo){
            String key = "block/" + block.name + "/" + entry.key.name;
            sources.putIfAbsent(entry.value, new Source(key, label(block) + " / " + label(entry.key), block));
        }
    }

    private static void children(Map<BulletType, Source> sources, BulletType bullet){
        Source source = sources.get(bullet);
        child(sources, source, bullet.fragBullet, "frag");
        child(sources, source, bullet.intervalBullet, "interval");
        for(int i = 0; i < bullet.spawnBullets.size; i++) child(sources, source, bullet.spawnBullets.get(i), "spawn " + (i + 1));
        if(bullet instanceof MultiBulletType multi){
            for(int i = 0; i < multi.bullets.length; i++) child(sources, source, multi.bullets[i], "shot " + (i + 1));
        }
    }

    private static void child(Map<BulletType, Source> sources, Source parent, BulletType bullet, String part){
        if(bullet == null || sources.containsKey(bullet)) return;
        sources.put(bullet, new Source(parent.key() + "/" + part, parent.title() + " / " + part, parent.icon()));
        children(sources, bullet);
    }

    public static Builder builder(String key){
        return new Builder(key);
    }

    public static final class Builder extends ContentListSetting.Builder<BulletType, Builder>{
        private Builder(String key){
            super(key);
        }

        public ProjectileListSetting build(){
            return new ProjectileListSetting(this);
        }
    }
}
