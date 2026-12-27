package evernight.ui;

import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Table;
import arc.util.Align;

public class BindRow extends Table{
    private final Label nameLabel;
    private final Label valueLabel;
    private final UiAnimation hover = new UiAnimation(0f, UiTheme.settingHoverSpeed, 0.05f);
    private boolean hovered;

    public BindRow(Runnable listen){
        touchable = Touchable.enabled;

        nameLabel = new Label("Bind", UiTheme.labelStyle(UiTheme.disabledText));
        nameLabel.setFontScale(UiTheme.settingFontScale);
        nameLabel.touchable = Touchable.disabled;

        valueLabel = new Label("", UiTheme.labelStyle(UiTheme.disabledText));
        valueLabel.setFontScale(UiTheme.settingFontScale);
        valueLabel.setAlignment(Align.right);
        valueLabel.setEllipsis(true);
        valueLabel.touchable = Touchable.disabled;

        add(nameLabel).left().expandX().padLeft(UiTheme.textInset);
        add(valueLabel).right().minWidth(0f).padLeft(UiTheme.bindGap).padRight(UiTheme.rowPadding);

        addListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, arc.input.KeyCode button){
                if(button == arc.input.KeyCode.mouseLeft){
                    listen.run();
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
    }

    public void setValue(String text){
        valueLabel.setText(text);
    }

    @Override
    public void act(float delta){
        super.act(delta);
        nameLabel.color.set(UiTheme.disabledText).lerp(UiTheme.accent, hover.update(hovered ? 1f : 0f, delta));
    }
}
