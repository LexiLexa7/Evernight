package evernight.modules.impl;

import evernight.modules.api.UnitListSetting;
import mindustry.Vars;
import mindustry.entities.Units;
import mindustry.gen.BlockUnitc;
import mindustry.gen.Unit;
import mindustry.type.UnitType;

public final class UnitSpawnerModule extends SpawnerModule<UnitType>{
    public UnitSpawnerModule(){
        super("Unit Spawner", "Spawn selected units at the cursor in single player or as host.",
            UnitListSetting.builder("evernight-unit-spawner")
                .name("Units")
                .description("Choose units in spawn order. Search by name or ID.")
                .defaultValue("dagger"));
    }

    @Override
    protected void spawn(UnitType type, Unit owner, float x, float y){
        if(type.sample instanceof BlockUnitc || type.isBanned() || !Units.canCreate(owner.team, type)){
            if(Vars.ui != null) Vars.ui.showInfoFade("Cannot spawn " + type.localizedName + " here.");
            return;
        }
        type.spawn(owner.team, x, y, owner.angleTo(x, y), Units::notifyUnitSpawn);
    }
}
