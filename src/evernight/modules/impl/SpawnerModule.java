package evernight.modules.impl;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.input.KeyCode;
import arc.math.geom.Vec2;
import arc.util.Log;
import arc.util.Time;
import evernight.modules.api.*;
import evernight.modules.api.Module;
import mindustry.Vars;
import mindustry.ctype.Content;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import java.util.List;

abstract class SpawnerModule<T extends Content> extends Module{
    public enum Mode{Sequence, All}
    public enum InputMode{Click, Hold}

    private static final int defaultDelayMs = 100;
    private static final int minDelayMs = 20;
    private static final int maxDelayMs = 2000;

    private final ContentListSetting<T> types;
    private final EnumSetting<Mode> mode;
    private final KeybindSetting triggerKey;
    private final EnumSetting<InputMode> inputMode;
    private final DoubleSetting delay;
    private final BooleanSetting marker;
    private final ColorSetting color;
    private int index;
    private long nextRepeatAt;

    protected SpawnerModule(String name, String description, ContentListSetting.Builder<T, ?> builder){
        super(name, description, Category.EXPLOIT);
        SettingGroup spawn = group("Spawn");
        types = spawn.add(builder.onChanged(list -> index = 0).onModuleActivated(s -> index = 0).build());
        String prefix = types.key() + "-";
        mode = spawn.add(EnumSetting.<Mode>builder(prefix + "mode")
            .name("Mode")
            .description("Sequence cycles through your selection. All uses every selected type per trigger.")
            .defaultValue(Mode.Sequence)
            .onChanged(value -> index = 0)
            .build());
        triggerKey = spawn.add(KeybindSetting.builder(prefix + "trigger")
            .name("Trigger")
            .description("Press this key or mouse button over the map to spawn in single player or as host.")
            .defaultValue(KeyCode.mouseLeft)
            .onChanged(key -> nextRepeatAt = 0)
            .action(this::trigger)
            .build());
        inputMode = spawn.add(EnumSetting.<InputMode>builder(prefix + "input")
            .name("Input")
            .description("Click spawns once per press. Hold repeats while the trigger is held down.")
            .defaultValue(InputMode.Click)
            .onChanged(value -> nextRepeatAt = 0)
            .build());
        delay = spawn.add(DoubleSetting.builder(prefix + "delay")
            .name("Delay (ms)")
            .description("Time in milliseconds between spawns while holding the trigger.")
            .defaultValue(defaultDelayMs)
            .range(minDelayMs, maxDelayMs)
            .step(1)
            .visible(() -> inputMode.get() == InputMode.Hold)
            .build());
        SettingGroup visual = group("Visual");
        marker = visual.add(BooleanSetting.builder(prefix + "marker")
            .name("Marker")
            .description("Draw a circle at the cursor while the spawner is active.")
            .defaultValue(false)
            .build());
        color = visual.add(ColorSetting.builder(prefix + "color")
            .name("Color")
            .description("Choose the marker color and opacity.")
            .defaultValue(Color.valueOf("5DDDFF"))
            .visible(marker::get)
            .build());
    }

    private boolean ready(){
        return isEnabled() && Vars.state != null && Vars.state.isGame() && !Vars.state.isPaused()
            && Vars.net != null && !Vars.net.client() && Vars.player != null && !Vars.player.dead()
            && Core.scene != null && !Core.scene.hasMouse() && !Core.scene.hasDialog() && !Core.scene.hasField();
    }

    private void trigger(){
        nextRepeatAt = 0;
        if(!ready()) return;
        Vec2 target = Core.input.mouseWorld();
        float x = target.x, y = target.y;
        if(Vars.world.tileWorld(x, y) == null) return;
        Unit owner = Vars.player.unit();
        List<T> selected = types.selected();
        if(selected.isEmpty()){
            if(Vars.ui != null) Vars.ui.showInfoFade("Select a type in " + name + ".");
            return;
        }
        if(inputMode.get() == InputMode.Hold) nextRepeatAt = Time.millis() + delay.intValue();
        if(mode.get() == Mode.All){
            spawnAll(selected, owner, x, y);
        }else{
            T type = selected.get(index % selected.size());
            index = (index + 1) % selected.size();
            trySpawn(type, () -> spawn(type, owner, x, y));
        }
    }

    protected abstract void spawn(T type, Unit owner, float x, float y);

    protected void spawnAll(List<T> selected, Unit owner, float x, float y){
        for(T type : selected){
            trySpawn(type, () -> spawn(type, owner, x, y));
        }
    }

    protected final void trySpawn(T type, Runnable action){
        try{
            action.run();
        }catch(RuntimeException error){
            Log.err(error);
            if(Vars.ui != null) Vars.ui.showInfoFade(name + ": cannot spawn #" + type.id);
        }
    }

    @Override
    public void onUpdate(){
        if(nextRepeatAt == 0) return;
        KeyCode key = triggerKey.get();
        if(!Core.input.keyDown(key) || Core.input.keyTap(key) || !ready()){
            nextRepeatAt = 0;
        }else if(Time.millis() >= nextRepeatAt){
            trigger();
        }
    }

    @Override
    public void onDisable(){
        nextRepeatAt = 0;
    }

    @Override
    protected void onReset(){
        nextRepeatAt = 0;
        index = 0;
        types.refresh();
    }

    @Override
    public void onDraw(){
        if(!marker.get() || !ready()) return;
        Draw.draw(Layer.overlayUI, () -> {
            Vec2 pos = Core.input.mouseWorld();
            Draw.color(color.get());
            Lines.circle(pos.x, pos.y, Vars.tilesize);
            Draw.reset();
        });
    }
}
