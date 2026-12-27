package evernight.ui;

import arc.Core;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import evernight.modules.api.StringSetting;

public class StringRow extends Table{
    private final StringSetting setting;
    private final Label label;
    private final TextField field;
    private final UiAnimation hover = new UiAnimation(0f, UiTheme.settingHoverSpeed, 0.05f);
    private boolean hovered;

    public StringRow(StringSetting setting){
        this.setting = setting;

        label = new Label(setting.name(), UiTheme.labelStyle(UiTheme.disabledText));
        label.setFontScale(UiTheme.settingFontScale);
        label.touchable = Touchable.disabled;

        int maxLength = setting.maxLength() > 0 ? setting.maxLength() : Integer.MAX_VALUE;
        field = new TextField(setting.get(), UiTheme.fieldStyle());
        field.setMaxLength(maxLength);
        field.setAlignment(Align.right);
        field.changed(() -> setting.set(field.getText()));

        add(label).left().padLeft(UiTheme.rowPadding);
        add(field).growX().minWidth(0f).height(UiTheme.rowHeight - UiTheme.contentInset * 2f)
            .padLeft(UiTheme.bindGap).padRight(UiTheme.rowPadding);

        addListener(new InputListener(){
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Element fromActor){
                hovered = true;
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Element toActor){
                hovered = false;
            }
        });
    }

    @Override
    public void act(float delta){
        super.act(delta);

        if(Core.scene != null && Core.scene.getKeyboardFocus() != field && !setting.get().equals(field.getText())){
            field.setText(setting.get());
        }

        label.color.set(UiTheme.disabledText).lerp(UiTheme.accent, hover.update(hovered ? 1f : 0f, delta));
    }
}
