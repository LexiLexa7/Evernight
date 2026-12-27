package evernight.modules.api;

import arc.Core;

public final class BooleanSetting extends Setting<Boolean>{
    private BooleanSetting(Builder builder){
        super(builder);
    }

    @Override
    public void load(){
        if(Core.settings == null) return;

        Object stored = Core.settings.get(key, null);
        value = stored instanceof Boolean bool ? bool : Boolean.TRUE.equals(defaultValue);
    }

    @Override
    public String displayValue(){
        return Boolean.toString(Boolean.TRUE.equals(value));
    }

    @Override
    protected Boolean normalize(Boolean next){
        return next == null ? defaultValue : next;
    }

    @Override
    protected void save(){
        if(Core.settings == null) return;

        Core.settings.put(key, Boolean.TRUE.equals(value));
    }

    public static Builder builder(String key){
        return new Builder(key);
    }

    public static final class Builder extends Setting.Builder<Boolean, Builder>{
        private Builder(String key){
            super(key);
        }

        public BooleanSetting build(){
            return new BooleanSetting(this);
        }
    }
}
