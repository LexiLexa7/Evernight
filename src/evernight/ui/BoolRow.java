package evernight.ui;

import arc.func.Boolp;
import arc.graphics.Color;
import arc.input.KeyCode;
import arc.scene.event.Touchable;
import evernight.modules.api.BooleanSetting;

public class BoolRow extends SettingRow{
    private final Boolp checked;

    public BoolRow(BooleanSetting setting){
        this(setting.name(), setting::get, () -> setting.set(!setting.get()));
    }

    BoolRow(String name, Boolp checked, Runnable toggle){
        super(name, UiTheme.checkboxSize, UiTheme.checkboxSize);
        this.checked = checked;
        rect((x, y, w, h) -> {
            float border = UiTheme.scl(UiTheme.checkboxBorder);
            float inset = UiTheme.scl(UiTheme.checkboxInset);
            UiTheme.fill(x, y, w, h, hovered ? UiTheme.accent : UiTheme.checkboxOutline);
            UiTheme.fill(x + border, y + border, w - border * 2, h - border * 2, UiTheme.checkboxBackground);
            if(checked.get()){
                UiTheme.fill(x + inset, y + inset, w - inset * 2, h - inset * 2, UiTheme.primary);
            }
        }).size(UiTheme.checkboxSize).left().expandX().touchable(Touchable.disabled);
        clicked(KeyCode.mouseLeft, toggle);
    }

    @Override
    protected void tintLabel(Color color, float tint){
        color.set(checked.get() ? UiTheme.disabledText : UiTheme.settingDisabled)
            .lerp(UiTheme.accent, tint * UiTheme.toggleHoverTint);
    }
}
