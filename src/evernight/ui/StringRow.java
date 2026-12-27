package evernight.ui;

import arc.Core;
import arc.scene.ui.TextField;
import arc.util.Align;
import evernight.modules.api.StringSetting;

public class StringRow extends SettingRow{
    private static final float preferredWidth = 220f;
    private static final float minWidth = 80f;
    private final StringSetting setting;
    private final TextField field;

    public StringRow(StringSetting setting){
        super(setting.name(), preferredWidth, minWidth);
        this.setting = setting;

        int maxLength = setting.maxLength() > 0 ? setting.maxLength() : Integer.MAX_VALUE;
        field = new TextField(setting.get(), UiTheme.fieldStyle());
        field.setMessageText(setting.placeholder());
        field.setMaxLength(maxLength);
        field.setAlignment(Align.left);
        field.changed(() -> setting.set(field.getText()));
        add(field).growX().minWidth(0f).height(UiTheme.controlHeight);
    }

    @Override
    public void act(float delta){
        super.act(delta);

        if(Core.scene != null && Core.scene.getKeyboardFocus() != field && !setting.get().equals(field.getText())){
            field.setText(setting.get());
        }
    }
}
