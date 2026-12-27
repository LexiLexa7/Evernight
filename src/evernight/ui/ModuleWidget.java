package evernight.ui;

import arc.func.Cons;
import arc.input.KeyCode;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.Tooltip;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import evernight.modules.api.Module;

public class ModuleWidget extends Table{
    private final Module module;
    private final Label nameLabel;
    private final Label bindLabel;
    private final UiAnimation hover = new UiAnimation(0f, UiTheme.moduleHoverSpeed, 0.05f);
    private boolean styledEnabled;
    private KeyCode styledBind;
    private boolean hovered;

    public ModuleWidget(Module module, Cons<Module> openSettings){
        this.module = module;

        touchable = Touchable.enabled;

        nameLabel = new Label("", UiTheme.labelStyle(UiTheme.disabledText));
        nameLabel.setFontScale(UiTheme.moduleFontScale);
        nameLabel.setAlignment(Align.left);
        nameLabel.touchable = Touchable.disabled;

        bindLabel = new Label("", UiTheme.labelStyle(UiTheme.bind));
        bindLabel.setFontScale(UiTheme.bindFontScale);
        bindLabel.setAlignment(Align.right);
        bindLabel.setEllipsis(true);
        bindLabel.touchable = Touchable.disabled;

        add(nameLabel).left().expandX().padLeft(UiTheme.rowPadding);
        add(bindLabel).minWidth(0f).right().padRight(UiTheme.rowPadding);
        if(!module.description().isEmpty()){
            addListener(new Tooltip(t -> t.background(UiTheme.solid(UiTheme.tooltipBackground)).margin(UiTheme.rowPadding)
                .add(module.description(), UiTheme.labelStyle(UiTheme.grayWhite), UiTheme.descriptionFontScale).wrap().labelAlign(Align.left).width(280f)));
        }

        addListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
                if(button == KeyCode.mouseLeft){
                    module.toggle();
                    refreshStyle();
                    event.cancel();
                    return true;
                }

                if(button == KeyCode.mouseRight){
                    openSettings.get(module);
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

        refreshStyle();
    }

    public Module module(){
        return module;
    }

    public void refreshStyle(){
        styledEnabled = module.isEnabled();
        styledBind = module.bind();
        nameLabel.setText(module.name());
        nameLabel.setColor(styledEnabled ? UiTheme.enabledText : UiTheme.disabledText);

        KeyCode bind = styledBind;
        boolean hasBind = bind != null && bind != KeyCode.unset;
        bindLabel.setText(hasBind ? "[" + bind.getName() + "]" : "");
        bindLabel.visible = hasBind;
        getCell(bindLabel).padLeft(hasBind ? UiTheme.bindGap : 0f);
        invalidateHierarchy();
        bindLabel.setColor(UiTheme.bind);
    }

    @Override
    public void act(float delta){
        super.act(delta);

        if(styledEnabled != module.isEnabled() || styledBind != module.bind()){
            refreshStyle();
        }

        float amount = hover.update(hovered ? 1f : 0f, delta);
        nameLabel.color.set(styledEnabled ? UiTheme.enabledText : UiTheme.disabledText).lerp(UiTheme.accent, amount);
    }

    @Override
    protected void drawBackground(float x, float y){
        if(hovered){
            UiTheme.fill(x, y, getWidth(), getHeight(), UiTheme.hintContrast);
        }

        if(module.isEnabled()){
            UiTheme.fill(x, y, UiTheme.scl(UiTheme.panelBorder), getHeight(), UiTheme.primary);
        }
    }
}
