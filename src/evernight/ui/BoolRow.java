package evernight.ui;

import arc.func.Boolp;
import arc.input.KeyCode;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Table;
import evernight.modules.api.BooleanSetting;

public class BoolRow extends Table{
    private final Boolp checked;
    private final Label label;
    private final UiAnimation hover = new UiAnimation(0f, UiTheme.settingHoverSpeed, 0.05f);
    private boolean hovered;

    public BoolRow(BooleanSetting setting){
        this(setting.name(), setting::get, () -> setting.set(!setting.get()));
    }

    BoolRow(String name, Boolp checked, Runnable toggle){
        this.checked = checked;
        touchable = Touchable.enabled;

        label = new Label(name, UiTheme.labelStyle(UiTheme.disabledText));
        label.setFontScale(UiTheme.settingFontScale);
        label.touchable = Touchable.disabled;

        add(label).left().expandX().padLeft(UiTheme.rowPadding);
        rect((x, y, w, h) -> {
            float border = UiTheme.scl(UiTheme.checkboxBorder);
            float inset = UiTheme.scl(UiTheme.checkboxInset);
            UiTheme.fill(x, y, w, h, hovered ? UiTheme.accent : UiTheme.checkboxOutline);
            UiTheme.fill(x + border, y + border, w - border * 2, h - border * 2, UiTheme.checkboxBackground);
            if(checked.get()){
                UiTheme.fill(x + inset, y + inset, w - inset * 2, h - inset * 2, UiTheme.primary);
            }
        }).size(UiTheme.checkboxSize).right().padRight(UiTheme.rowPadding).touchable(Touchable.disabled);

        addListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
                if(button == KeyCode.mouseLeft){
                    toggle.run();
                    event.cancel();
                    return true;
                }

                return false;
            }

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Element fromActor){
                hovered = true;
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Element toActor){
                hovered = false;
            }
        });

        updateStyle();
    }

    public void updateStyle(){
        label.setColor(checked.get() ? UiTheme.disabledText : UiTheme.settingDisabled);
    }

    @Override
    public void act(float delta){
        super.act(delta);
        updateStyle();
        label.color.lerp(UiTheme.accent, hover.update(hovered ? 1f : 0f, delta) * UiTheme.toggleHoverTint);
    }
}
