package evernight.modules.api;

import arc.Core;
import arc.func.Boolf;
import mindustry.Vars;
import mindustry.core.ContentLoader;
import mindustry.ctype.Content;
import mindustry.ctype.UnlockableContent;
import java.util.*;

public abstract class ContentListSetting<T extends Content> extends Setting<List<String>>{
    public record Entry<T extends Content>(T content, String key, String title, String detail, UnlockableContent icon){}

    private final Boolf<T> filter;
    private final Map<String, Entry<T>> entries = new LinkedHashMap<>();
    private ContentLoader loader;
    private int size = -1;
    private List<String> displayed;
    private String summary;

    protected ContentListSetting(Builder<T, ?> builder){
        super(builder);
        filter = builder.filter;
        value = normalize(defaultValue);
    }

    protected abstract int registrySize();
    protected abstract void collect();

    protected void add(T type, String key, String title, String detail, UnlockableContent icon){
        if(!type.removed && (filter == null || filter.get(type))) entries.put(key, new Entry<>(type, key, title, detail, icon));
    }

    protected static String label(UnlockableContent content){
        String name = content.localizedName;
        return name == null || name.isBlank() ? content.name : name;
    }

    public void refresh(){
        displayed = null;
        entries.clear();
        loader = Vars.content;
        size = loader == null ? -1 : registrySize();
        if(loader != null) collect();
    }

    private void ensureLoaded(){
        if(loader != Vars.content || (loader != null && size != registrySize())) refresh();
    }

    public Collection<Entry<T>> entries(){
        ensureLoaded();
        return Collections.unmodifiableCollection(entries.values());
    }

    public List<T> selected(){
        ensureLoaded();
        List<T> result = new ArrayList<>();
        for(String key : value){
            Entry<T> entry = entries.get(key);
            if(entry != null) result.add(entry.content());
        }
        return result;
    }

    @Override
    public String displayValue(){
        ensureLoaded();
        if(displayed == value) return summary;
        Entry<T> first = null;
        int count = 0;
        for(String key : value){
            Entry<T> entry = entries.get(key);
            if(entry == null) continue;
            if(first == null) first = entry;
            count++;
        }
        displayed = value;
        summary = first == null ? "Select..." : count == 1 ? first.title() : count + " selected";
        return summary;
    }

    @Override
    protected List<String> normalize(List<String> next){
        Set<String> keys = new LinkedHashSet<>();
        for(String id : next == null ? defaultValue : next){
            if(id != null && !id.isBlank() && id.indexOf('\n') < 0) keys.add(id);
        }
        return Collections.unmodifiableList(new ArrayList<>(keys));
    }

    @Override
    public void load(){
        if(Core.settings == null) return;
        Object stored = Core.settings.get(key, null);
        value = normalize(stored instanceof String text ? Arrays.asList(text.split("\n")) : defaultValue);
    }

    @Override
    protected void save(){
        if(Core.settings != null) Core.settings.put(key, String.join("\n", value));
    }

    public abstract static class Builder<T extends Content, B extends Builder<T, B>> extends Setting.Builder<List<String>, B>{
        private Boolf<T> filter;

        protected Builder(String key){
            super(key);
        }

        @Override
        public abstract ContentListSetting<T> build();

        @Override
        public B defaultValue(List<String> defaults){
            return super.defaultValue(new ArrayList<>(defaults));
        }

        public B defaultValue(String... keys){
            return defaultValue(Arrays.asList(keys));
        }

        @SuppressWarnings("unchecked")
        public B filter(Boolf<T> filter){
            this.filter = filter;
            return (B)this;
        }
    }
}
