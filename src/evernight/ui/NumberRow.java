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
        super(setting.name(), fieldWidth + UiTheme.columnGap + sliderWidth, minFieldWidth + UiTheme.columnGap + minSliderWidth);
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

        slider = new Slider(0f, steps(setting.maxValue()), 1f, false, UiTheme.sliderStyle());
        slider.moved(step -> {
            if(editing) Core.scene.setKeyboardFocus(Core.scene.getDialog());
            setStep(step);
        });
        add(valueField).width(fieldWidth).height(UiTheme.controlHeight);
        add(slider).growX().minWidth(0f).height(UiTheme.controlHeight).padLeft(UiTheme.columnGap);
        refresh();
    }

    @Override
    void fitColumns(float width, float controlWidth){
        super.fitColumns(width, controlWidth);
        float available = controlWidth - UiTheme.columnGap - minSliderWidth;
        getCell(valueField).width(Math.max(minFieldWidth, Math.min(available, fieldWidth)));
    }

    private long steps(double value){
        return Math.round((value - setting.minValue()) / setting.stepValue());
    }

    private void setStep(double step){
        setting.set(setting.minValue() + step * setting.stepValue());
    }

    public void finishEdit(boolean commit){
        if(!editing) return;
        if(commit){
            try{
                double value = Double.parseDouble(valueField.getText().trim());
                if(Double.isFinite(value)) setStep(steps(value));
            }catch(NumberFormatException ignored){
            }
        }
        editing = false;
        refresh();
    }

    private void refresh(){
        if(!slider.isDragging()) slider.setValue(steps(setting.get()), false);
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
