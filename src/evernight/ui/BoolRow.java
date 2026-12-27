package evernight.ui;

import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Table;
import evernight.modules.api.BooleanSetting;

public class BoolRow extends Table{
    private final BooleanSetting setting;
    private final Label label;
    private final UiAnimation hover = new UiAnimation(0f, UiTheme.settingHoverSpeed, 0.05f);
    private boolean hovered;

    public BoolRow(BooleanSetting setting){
        this.setting = setting;
        touchable = Touchable.enabled;

        label = new Label(setting.name(), UiTheme.labelStyle(UiTheme.disabledText));
        label.setFontScale(UiTheme.settingFontScale);
        label.touchable = Touchable.disabled;

        add(label).left().expandX().padLeft(UiTheme.rowPadding);

        addListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, arc.input.KeyCode button){
                if(button == arc.input.KeyCode.mouseLeft){
                    setting.set(!setting.get());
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
        label.setColor(setting.get() ? UiTheme.disabledText : UiTheme.settingDisabled);
    }

    @Override
    public void act(float delta){
        super.act(delta);
        updateStyle();
        label.color.lerp(UiTheme.accent, hover.update(hovered ? 1f : 0f, delta) * UiTheme.toggleHoverTint);
    }
}
