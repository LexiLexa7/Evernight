package evernight.ui;

import arc.input.KeyCode;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Scl;
import arc.util.Align;
import evernight.modules.api.KeybindSetting;

public class BindRow extends SettingRow{
    private static final float preferredWidth = 150f;
    private static final float minWidth = 72f;
    private final Label valueLabel;
    final KeybindSetting binding;
    private float availableWidth = preferredWidth;

    public BindRow(Runnable listen){
        this(null, listen);
    }

    BindRow(KeybindSetting binding, Runnable listen){
        super(binding == null ? "Bind" : binding.name(), preferredWidth, minWidth);
        this.binding = binding;
        Label.LabelStyle style = UiTheme.labelStyle(UiTheme.disabledText);
        style.background = UiTheme.fieldBackground(UiTheme.checkboxOutline);
        valueLabel = new Label("", style);
        valueLabel.setAlignment(Align.center);
        valueLabel.touchable = Touchable.disabled;
        add(valueLabel).expandX().left().minHeight(UiTheme.controlHeight);
        clicked(KeyCode.mouseLeft, listen);
        if(binding != null) setValue(binding.displayValue());
    }

    public void setValue(String text){
        valueLabel.setText(UiTheme.literalText(text));
        fitValue();
    }

    @Override
    void fitColumns(float width, float controlWidth){
        super.fitColumns(width, controlWidth);
        availableWidth = controlWidth;
        fitValue();
    }

    private void fitValue(){
        valueLabel.setFontScale(UiTheme.settingFontScale);
        float textWidth = (float)Math.ceil(valueLabel.getPrefWidth()) / Scl.scl();
        float padding = 2f * UiTheme.fieldPadding;
        valueLabel.setFontScale(fittedScale(availableWidth - padding, textWidth - padding));
        getCell(valueLabel).width(Math.min(availableWidth, Math.max(UiTheme.controlHeight, textWidth)));
    }
}
