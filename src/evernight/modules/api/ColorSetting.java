package evernight.modules.api;

import arc.Core;
import arc.graphics.Color;

public final class ColorSetting extends Setting<Color>{
    private ColorSetting(Builder builder){
        super(builder);
    }

    @Override
    public Color get(){
        return value.cpy();
    }

    @Override
    public void load(){
        if(Core.settings == null) return;
        Object stored = Core.settings.get(key, null);
        value = stored instanceof Integer rgba ? new Color(rgba) : defaultValue;
    }

    @Override
    public String displayValue(){
        return "#" + value;
    }

    @Override
    protected Color normalize(Color next){
        return next == null ? defaultValue : next.cpy();
    }

    @Override
    protected void save(){
        if(Core.settings != null) Core.settings.put(key, value.rgba8888());
    }

    public static Builder builder(String key){
        return new Builder(key);
    }

    public static final class Builder extends Setting.Builder<Color, Builder>{
        private Builder(String key){
            super(key);
        }

        @Override
        public Builder defaultValue(Color color){
            return super.defaultValue(color.cpy());
        }

        public ColorSetting build(){
            return new ColorSetting(this);
        }
    }
}
