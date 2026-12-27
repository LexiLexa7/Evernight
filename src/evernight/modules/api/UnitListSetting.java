package evernight.modules.api;

import mindustry.Vars;
import mindustry.type.UnitType;

public final class UnitListSetting extends ContentListSetting<UnitType>{
    private UnitListSetting(Builder builder){
        super(builder);
    }

    @Override
    protected int registrySize(){
        return Vars.content.units().size;
    }

    @Override
    protected void collect(){
        for(UnitType unit : Vars.content.units()){
            add(unit, unit.name, label(unit), unit.name, unit);
        }
    }

    public static Builder builder(String key){
        return new Builder(key);
    }

    public static final class Builder extends ContentListSetting.Builder<UnitType, Builder>{
        private Builder(String key){
            super(key);
        }

        public UnitListSetting build(){
            return new UnitListSetting(this);
        }
    }
}
