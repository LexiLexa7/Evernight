package evernight.modules.api;

import arc.func.Boolp;
import arc.func.Cons;

public abstract class Setting<T>{
    protected final String key;
    protected final String name;
    protected final String description;
    protected final T defaultValue;
    protected T value;

    private final Boolp visible;
    private final Cons<T> listener;
    private final Cons<Setting<T>> activated;

    protected Setting(Builder<T, ?> builder){
        if(builder.defaultValue == null) throw new IllegalStateException("Missing defaultValue for " + builder.key);
        key = builder.key;
        name = builder.name == null ? key : builder.name;
        description = builder.description == null ? "" : builder.description;
        visible = builder.visible;
        listener = builder.listener;
        activated = builder.activated;
        defaultValue = builder.defaultValue;
        this.value = defaultValue;
    }

    public boolean isVisible(){
        return visible == null || visible.get();
    }

    void activate(){
        if(activated != null) activated.get(this);
    }

    public String key(){
        return key;
    }

    public String name(){
        return name;
    }

    public String description(){
        return description;
    }

    public T get(){
        return value;
    }

    public void set(T next){
        T normalized = normalize(next);

        if(java.util.Objects.equals(value, normalized)) return;

        value = normalized;
        save();
        if(listener != null) listener.get(get());
    }

    public void reset(){
        set(defaultValue);
    }

    public abstract void load();

    public abstract String displayValue();

    protected abstract T normalize(T next);

    protected abstract void save();

    @SuppressWarnings("unchecked")
    public abstract static class Builder<T, B extends Builder<T, B>>{
        private final String key;
        private String name, description;
        protected T defaultValue;
        private Boolp visible;
        private Cons<T> listener;
        private Cons<Setting<T>> activated;

        protected Builder(String key){
            this.key = key;
        }

        public B name(String name){
            this.name = name;
            return (B)this;
        }

        public B description(String description){
            this.description = description;
            return (B)this;
        }

        public B defaultValue(T value){
            defaultValue = value;
            return (B)this;
        }

        public B visible(Boolp condition){
            visible = condition;
            return (B)this;
        }

        public B onChange(Cons<T> listener){
            this.listener = listener;
            return (B)this;
        }

        public B onChanged(Cons<T> listener){
            return onChange(listener);
        }

        public B onModuleActivated(Cons<Setting<T>> action){
            activated = action;
            return (B)this;
        }

        public abstract Setting<T> build();
    }
}
