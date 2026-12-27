package evernight.ui;

import arc.input.KeyCode;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.util.Align;

public class BindRow extends SettingRow{
    private static final float preferredWidth = 150f;
    private static final float minWidth = 96f;
    private final Label valueLabel;

    public BindRow(Runnable listen){
        super("Bind", preferredWidth, minWidth);
        valueLabel = new Label("", UiTheme.labelStyle(UiTheme.disabledText));
        valueLabel.setFontScale(UiTheme.settingFontScale);
        valueLabel.setAlignment(Align.left);
        valueLabel.setWrap(true);
        valueLabel.touchable = Touchable.disabled;
        add(valueLabel).growX().minWidth(0f).left();
        clicked(KeyCode.mouseLeft, listen);
    }

    public void setValue(String text){
        valueLabel.setText(text);
    }
}
