package evernight.ui;

import arc.func.Cons;
import arc.input.KeyCode;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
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
        bindLabel.touchable = Touchable.disabled;

        addChild(nameLabel);
        addChild(bindLabel);
        UiTooltip.attach(this, module.description());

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

    float preferredWidth(){
        return (float)Math.ceil(nameLabel.getPrefWidth()) + UiTheme.scl(UiTheme.rowPadding * 2f);
    }

    public void refreshStyle(){
        styledEnabled = module.isEnabled();
        styledBind = module.bind();
        nameLabel.setText(module.name());
        nameLabel.setColor(styledEnabled ? UiTheme.enabledText : UiTheme.disabledText);

        KeyCode bind = styledBind;
        boolean hasBind = bind != null && bind != KeyCode.unset;
        bindLabel.setText(hasBind ? UiTheme.literalText("[" + bind.getName() + "]") : "");
        bindLabel.visible = hasBind;
        bindLabel.setColor(UiTheme.bind);
        invalidate();
    }

    @Override
    public void layout(){
        float padding = UiTheme.scl(UiTheme.rowPadding);
        nameLabel.setFontScale(UiTheme.moduleFontScale);
        float available = Math.max(1f, getWidth() - padding * 2);
        if(nameLabel.getPrefWidth() > available){
            nameLabel.setFontScale(UiTheme.moduleFontScale * available / nameLabel.getPrefWidth());
        }
        float nameWidth = nameLabel.getPrefWidth();
        float keyWidth = bindLabel.getPrefWidth();
        float keyX = getWidth() - padding - keyWidth;
        boolean stacked = bindLabel.visible && padding + nameWidth + UiTheme.scl(UiTheme.bindGap) > keyX;
        float split = stacked ? getHeight() * UiTheme.bindFontScale / (UiTheme.moduleFontScale + UiTheme.bindFontScale) : 0f;
        nameLabel.setBounds(padding, split, nameWidth, getHeight() - split);
        bindLabel.setBounds(keyX, 0f, keyWidth, stacked ? split : getHeight());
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
