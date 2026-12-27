package evernight.ui;

import arc.Core;
import arc.scene.Element;
import arc.scene.event.FocusListener;
import arc.scene.ui.Slider;
import arc.scene.ui.TextField;
import arc.util.Align;
import evernight.modules.api.DoubleSetting;

public class NumberRow extends SettingRow{
    private static final float fieldWidth = 76f;
    private static final float minFieldWidth = 44f;
    private static final float sliderWidth = 190f;
    private static final float minSliderWidth = 44f;
    private static final int maxInputLength = 20;
    private final DoubleSetting setting;
    private final TextField valueField;
    private final Slider slider;
    private boolean editing;

    public NumberRow(DoubleSetting setting){
        super(setting.name(), fieldWidth + (setting.noSlider() ? 0 : UiTheme.columnGap + sliderWidth),
            minFieldWidth + (setting.noSlider() ? 0 : UiTheme.columnGap + minSliderWidth));
        this.setting = setting;
        valueField = new TextField(setting.displayValue(), UiTheme.fieldStyle());
        valueField.setAlignment(Align.left);
        valueField.setMaxLength(maxInputLength);
        valueField.userObject = this;
        valueField.addListener(new FocusListener(){
            @Override
            public void keyboardFocusChanged(FocusEvent event, Element element, boolean focused){
                if(focused){
                    editing = true;
                }else{
                    finishEdit(true);
                }
            }
        });

        add(valueField).width(fieldWidth).height(UiTheme.controlHeight).left();
        if(setting.noSlider()){
            slider = null;
            getCell(valueField).expandX();
            return;
        }
        slider = new Slider(0f, (float)Math.ceil((setting.sliderMax() - setting.sliderMin()) / setting.stepValue() - 1e-9), 1f, false, UiTheme.sliderStyle());
        slider.moved(step -> {
            if(editing) Core.scene.setKeyboardFocus(Core.scene.getDialog());
            double value = Math.min(setting.sliderMax(), setting.sliderMin() + step * setting.stepValue());
            if(setting.onSliderRelease() && slider.isDragging()){
                valueField.setText(setting.format(value));
            }else{
                setting.set(value);
            }
        });
        add(slider).growX().minWidth(0f).height(UiTheme.controlHeight).padLeft(UiTheme.columnGap);
        refresh();
    }

    @Override
    void fitColumns(float width, float controlWidth){
        super.fitColumns(width, controlWidth);
        float available = slider == null ? controlWidth : controlWidth - UiTheme.columnGap - minSliderWidth;
        getCell(valueField).width(Math.max(minFieldWidth, Math.min(available, fieldWidth)));
    }

    public void finishEdit(boolean commit){
        if(!editing) return;
        if(commit){
            try{
                double value = Double.parseDouble(valueField.getText().trim());
                if(Double.isFinite(value)){
                    long steps = Math.round((value - setting.minValue()) / setting.stepValue());
                    setting.set(value >= setting.maxValue() ? setting.maxValue() : setting.minValue() + steps * setting.stepValue());
                }
            }catch(NumberFormatException ignored){
            }
        }
        editing = false;
        refresh();
    }

    private void refresh(){
        if(slider != null){
            if(slider.isDragging() && setting.onSliderRelease()) return;
            if(!slider.isDragging()){
                slider.setValue(setting.get() >= setting.sliderMax() ? slider.getMaxValue() :
                    Math.round((setting.get() - setting.sliderMin()) / setting.stepValue()), false);
            }
        }
        if(editing) return;
        String text = setting.displayValue();
        if(!text.equals(valueField.getText())) valueField.setText(text);
    }

    @Override
    public void act(float delta){
        super.act(delta);
        refresh();
    }
}
