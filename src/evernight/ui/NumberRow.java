package evernight.ui;

import arc.input.KeyCode;
import arc.scene.Element;
import arc.scene.event.FocusListener;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import evernight.modules.api.DoubleSetting;

public class NumberRow extends Table{
    private final DoubleSetting setting;
    private final Label nameLabel;
    private final TextField valueField;
    private final float valueMinWidth;
    private final UiAnimation hover = new UiAnimation(0f, UiTheme.settingHoverSpeed, 0.05f);
    private boolean editing;
    private boolean dragging;
    private boolean hovered;

    public NumberRow(DoubleSetting setting, float valueMinWidth){
        this.setting = setting;
        this.valueMinWidth = valueMinWidth;
        touchable = Touchable.enabled;

        nameLabel = new Label(setting.name(), UiTheme.labelStyle(UiTheme.disabledText));
        nameLabel.setFontScale(UiTheme.settingFontScale);
        nameLabel.touchable = Touchable.disabled;

        valueField = new TextField(setting.displayValue(), UiTheme.fieldStyle());
        valueField.setAlignment(Align.right);
        valueField.setMaxLength(20);
        valueField.userObject = this;
        valueField.addListener(new FocusListener(){
            @Override
            public void keyboardFocusChanged(FocusEvent event, Element element, boolean focused){
                if(focused){
                    editing = true;
                }else if(editing){
                    finishEdit(true);
                }
            }
        });
        valueField.addListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
                if(button == KeyCode.mouseLeft && !editing){
                    editing = true;
                }
                return false;
            }
        });

        add(nameLabel).left().padLeft(UiTheme.rowPadding).expandX();
        add(valueField).minWidth(valueMinWidth).width(valueMinWidth).height(UiTheme.rowHeight - UiTheme.contentInset * 2f)
            .right().padRight(UiTheme.rowPadding);

        addListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
                if(button != KeyCode.mouseLeft || event.targetActor.isDescendantOf(valueField)) return false;

                if(editing){
                    finishEdit(true);
                    if(arc.Core.scene != null){
                        arc.Core.scene.setKeyboardFocus(null);
                    }
                }

                apply(x);
                dragging = true;
                event.cancel();
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer){
                if(dragging) apply(x);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, KeyCode button){
                dragging = false;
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

        refresh();
    }

    private void apply(float x){
        float left = Scl.scl(UiTheme.rowPadding);
        float width = getWidth() - left * 2f - Scl.scl(valueMinWidth);
        if(width <= 0f) return;

        double percent = Math.max(0.0, Math.min(1.0, (x - left) / width));
        double steps = Math.round(percent * (setting.maxValue() - setting.minValue()) / setting.stepValue());
        setting.set(setting.minValue() + steps * setting.stepValue());
        refresh();
    }

    public void finishEdit(boolean commit){
        if(!editing) return;
        try{
            String text = valueField.getText().trim();
            if(commit && !text.isEmpty()){
                double value = Double.parseDouble(text);
                if(Double.isFinite(value)){
                    double steps = Math.round((value - setting.minValue()) / setting.stepValue());
                    setting.set(setting.minValue() + steps * setting.stepValue());
                }
            }
        }catch(NumberFormatException ignored){
        }

        editing = false;
        refresh();
    }

    private void refresh(){
        if(!editing){
            String text = setting.displayValue();
            if(!text.equals(valueField.getText())){
                valueField.setText(text);
            }
        }
    }

    @Override
    public void act(float delta){
        super.act(delta);
        refresh();
        nameLabel.color.set(UiTheme.disabledText).lerp(UiTheme.accent, hover.update(hovered ? 1f : 0f, delta));
    }

    @Override
    protected void drawBackground(float x, float y){
        if(editing) return;

        float left = x + Scl.scl(UiTheme.rowPadding);
        float width = getWidth() - Scl.scl(UiTheme.rowPadding * 2f + valueMinWidth);
        if(width <= 0f) return;

        float trackY = y + getHeight() - Scl.scl(UiTheme.contentInset + UiTheme.settingSliderHeight);
        float trackHeight = Scl.scl(UiTheme.settingSliderHeight);
        UiTheme.fill(left, trackY, width, trackHeight, UiTheme.sliderTrack);

        double range = setting.maxValue() - setting.minValue();
        double percent = range <= 0.0 ? 0.0 : (setting.get() - setting.minValue()) / range;
        percent = Math.max(0.0, Math.min(1.0, percent));

        UiTheme.fill(left, trackY, width * (float)percent, trackHeight, UiTheme.primary);
    }
}
