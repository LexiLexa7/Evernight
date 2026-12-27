package evernight.ui;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.input.KeyCode;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import evernight.modules.api.*;
import mindustry.Vars;

final class ChoiceRow extends SettingRow{
    private static final float listWidth = 210f, minWidth = 76f, colorWidth = 126f;
    private final Table field = new Table(UiTheme.controlBox(UiTheme.checkboxOutline));
    private final Label value;
    private String last;

    ChoiceRow(Setting<?> setting, ModuleSettingsWindow window){
        super(setting.name(), width(setting), minWidth);
        this.setting = setting;
        field.touchable = Touchable.enabled;
        field.marginLeft(UiTheme.fieldPadding).marginRight(UiTheme.fieldPadding);
        if(setting instanceof ColorSetting color){
            field.rect((x, y, w, h) -> UiTheme.fill(x, y, w, h, color.get()))
                .size(UiTheme.sliderKnobSize).padRight(UiTheme.fieldPadding).touchable(Touchable.disabled);
            field.clicked(KeyCode.mouseLeft, () -> Vars.ui.picker.show(color.get(), true, color::set));
        }
        value = field.add("", UiTheme.labelStyle(UiTheme.disabledText), UiTheme.settingFontScale)
            .growX().minWidth(0).left().touchable(Touchable.disabled).get();
        value.setAlignment(Align.left);
        value.setEllipsis(true);
        if(setting instanceof EnumSetting<?> options){
            field.rect((x, y, w, h) -> {
                Draw.color(UiTheme.disabledText);
                Fill.tri(x, y + h * 0.75f, x + w, y + h * 0.75f, x + w / 2f, y + h * 0.25f);
                Draw.color();
            }).size(UiTheme.triangleSize).padLeft(UiTheme.fieldPadding).touchable(Touchable.disabled);
            field.clicked(KeyCode.mouseLeft, () -> window.toggleOptions(field, options));
        }else if(setting instanceof ContentListSetting<?> list){
            list.refresh();
            field.clicked(KeyCode.mouseLeft, () -> new ContentPicker(list).show());
        }
        add(field).height(UiTheme.controlHeight).width(preferredControlWidth).expandX().left();
        refresh();
    }

    private static float width(Setting<?> setting){
        if(setting instanceof EnumSetting<?> options){
            Label measure = new Label("", UiTheme.labelStyle(UiTheme.disabledText));
            measure.setFontScale(UiTheme.settingFontScale);
            float width = 0f;
            for(Enum<?> option : options.values()){
                measure.setText(UiTheme.literalText(option.toString()));
                width = Math.max(width, measure.getPrefWidth());
            }
            return Math.max(minWidth, (float)Math.ceil(width / Scl.scl()) + UiTheme.triangleSize + 3 * UiTheme.fieldPadding);
        }
        return setting instanceof ColorSetting ? colorWidth : listWidth;
    }

    @Override
    void fitColumns(float width, float controlWidth){
        super.fitColumns(width, controlWidth);
        getCell(field).width(Math.min(preferredControlWidth, controlWidth));
    }

    private void refresh(){
        String text = setting.displayValue();
        if(text.equals(last)) return;
        last = text;
        value.setText(UiTheme.literalText(text));
    }

    @Override
    public void act(float delta){
        super.act(delta);
        refresh();
    }
}
