package evernight.modules.api;

import arc.Core;

public final class EnumSetting<T extends Enum<T>> extends Setting<T>{
    private EnumSetting(Builder<T> builder){
        super(builder);
    }

    public T[] values(){
        return defaultValue.getDeclaringClass().getEnumConstants();
    }

    @Override
    public void load(){
        if(Core.settings == null) return;
        Object stored = Core.settings.get(key, null);
        value = defaultValue;
        for(T option : values()){
            if(option.name().equals(stored)) value = option;
        }
    }

    @Override
    public String displayValue(){
        return value.toString();
    }

    @Override
    protected T normalize(T next){
        return next == null ? defaultValue : next;
    }

    @Override
    protected void save(){
        if(Core.settings != null) Core.settings.put(key, value.name());
    }

    public static <T extends Enum<T>> Builder<T> builder(String key){
        return new Builder<>(key);
    }

    public static final class Builder<T extends Enum<T>> extends Setting.Builder<T, Builder<T>>{
        private Builder(String key){
            super(key);
        }

        public EnumSetting<T> build(){
            return new EnumSetting<>(this);
        }
    }
}
