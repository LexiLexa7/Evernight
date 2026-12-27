package evernight.modules.api;

import arc.Core;
import arc.input.KeyCode;

public final class KeybindSetting extends Setting<KeyCode>{
    private final Runnable action;

    private KeybindSetting(Builder builder){
        super(builder);
        action = builder.action;
    }

    void handleInput(){
        if(action != null && value != KeyCode.unset && isVisible() && Core.input.keyTap(value)) action.run();
    }

    @Override
    public void load(){
        if(Core.settings == null) return;
        Object stored = Core.settings.get(key, null);
        try{
            value = stored instanceof String code ? KeyCode.valueOf(code) : defaultValue;
        }catch(IllegalArgumentException ignored){
            value = defaultValue;
        }
    }

    @Override
    public String displayValue(){
        return value == KeyCode.unset ? "None" : value.getName();
    }

    @Override
    protected KeyCode normalize(KeyCode next){
        return next == null ? KeyCode.unset : next;
    }

    @Override
    protected void save(){
        if(Core.settings != null) Core.settings.put(key, value.name());
    }

    public static Builder builder(String key){
        return new Builder(key);
    }

    public static final class Builder extends Setting.Builder<KeyCode, Builder>{
        private Runnable action;

        private Builder(String key){
            super(key);
        }

        public Builder action(Runnable action){
            this.action = action;
            return this;
        }

        public KeybindSetting build(){
            return new KeybindSetting(this);
        }
    }
}
