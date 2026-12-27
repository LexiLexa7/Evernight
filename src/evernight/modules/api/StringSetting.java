package evernight.modules.api;

import arc.Core;

public final class StringSetting extends Setting<String>{
    private final int maxLength;
    private final String placeholder;

    private StringSetting(Builder builder){
        super(builder);
        this.maxLength = builder.maxLength;
        this.placeholder = builder.placeholder;
        this.value = normalize(builder.defaultValue);
    }

    public int maxLength(){
        return maxLength;
    }

    public String placeholder(){
        return placeholder;
    }

    @Override
    public void load(){
        if(Core.settings == null) return;

        Object stored = Core.settings.get(key, null);
        value = normalize(stored == null ? defaultValue : stored.toString());
    }

    @Override
    public String displayValue(){
        return value == null ? "" : value;
    }

    @Override
    protected String normalize(String next){
        String text = next == null ? defaultValue : next;

        if(text == null) text = "";

        if(maxLength > 0 && text.length() > maxLength){
            text = text.substring(0, maxLength);
        }

        return text;
    }

    @Override
    protected void save(){
        if(Core.settings == null) return;

        Core.settings.put(key, value == null ? "" : value);
    }

    public static Builder builder(String key){
        return new Builder(key);
    }

    public static final class Builder extends Setting.Builder<String, Builder>{
        private String placeholder = "";
        private int maxLength;

        private Builder(String key){
            super(key);
        }

        public Builder placeholder(String placeholder){
            this.placeholder = placeholder == null ? "" : placeholder;
            return this;
        }

        public Builder defaultValue(String defaultValue){
            this.defaultValue = defaultValue == null ? "" : defaultValue;
            return this;
        }

        public Builder maxLength(int maxLength){
            this.maxLength = Math.max(0, maxLength);
            return this;
        }

        public StringSetting build(){
            return new StringSetting(this);
        }
    }
}
