package evernight.ui;

import arc.input.KeyCode;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Table;

public class ActionWidget extends Table{
    private final Label label;
    private final UiAnimation hover = new UiAnimation(0f, UiTheme.moduleHoverSpeed, 0.05f);
    private boolean hovered;

    public ActionWidget(String text, Runnable action){
        touchable = Touchable.enabled;

        label = new Label(text, UiTheme.labelStyle(UiTheme.disabledText));
        label.setFontScale(UiTheme.moduleFontScale);
        label.touchable = Touchable.disabled;

        add(label).left().expandX().padLeft(UiTheme.rowPadding);

        addListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
                if(button == KeyCode.mouseLeft){
                    action.run();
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

    @Override
    public void act(float delta){
        super.act(delta);
        float amount = hover.update(hovered ? 1f : 0f, delta);
        label.color.set(UiTheme.disabledText).lerp(UiTheme.accent, amount);
    }
}
