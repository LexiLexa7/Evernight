package evernight.ui;

import arc.func.Cons;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import evernight.modules.api.Category;
import evernight.modules.api.Module;
import evernight.modules.api.ModuleManager;
import evernight.utils.ProcessorWipe;

public class CategoryWindow extends Table{
    private static final float contentWidth = UiTheme.panelWidth - UiTheme.panelBorder * 2 - UiTheme.contentInset * 2;
    private final Vec2 dragOffset = new Vec2();
    private boolean moved;

    public CategoryWindow(Category category, ModuleManager modules, Cons<Module> openSettings){
        left();
        top();
        touchable = Touchable.enabled;

        Table header = new Table();
        header.touchable = Touchable.enabled;
        Label title = new Label(title(category), UiTheme.labelStyle(UiTheme.disabledText));
        title.setFontScale(UiTheme.titleFontScale);
        title.setAlignment(Align.left);
        title.touchable = Touchable.disabled;
        header.add(title).growX().left().padLeft(UiTheme.textInset);
        add(header).width(UiTheme.panelWidth).height(UiTheme.panelHeaderHeight).row();

        header.addListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
                if(button != KeyCode.mouseLeft || parent == null) return false;

                toFront();
                dragOffset.set(x, y);
                event.cancel();
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer){
                if(parent == null) return;
                moveTo(CategoryWindow.this.x + x - dragOffset.x, CategoryWindow.this.y + y - dragOffset.y);
                moved = true;
            }
        });

        Table content = new Table();
        content.left();
        content.top();
        content.margin(UiTheme.contentSpacing,
            UiTheme.panelBorder + UiTheme.contentInset,
            UiTheme.panelBottomMargin + UiTheme.contentSpacing,
            UiTheme.panelBorder + UiTheme.contentInset);

        for(Module module : modules.modulesByCategory(category)){
            content.add(new ModuleWidget(module, openSettings)).width(contentWidth).height(UiTheme.rowHeight)
                .padBottom(UiTheme.contentSpacing).row();
        }

        if(category == Category.WORLD){
            content.add(new ActionWidget("Clear logic", ProcessorWipe::clear)).width(contentWidth).height(UiTheme.rowHeight)
                .padBottom(UiTheme.contentSpacing).row();
        }

        add(content).width(UiTheme.panelWidth).row();
        pack();
    }

    void place(float left, float bottom, boolean reset){
        if(reset) moved = false;
        moveTo(moved ? x : left, moved ? y : bottom);
    }

    private void moveTo(float x, float y){
        float maxX = Math.max(0f, parent.getWidth() - getWidth());
        float maxY = Math.max(0f, parent.getHeight() - getHeight());
        setPosition(Mathf.clamp(x, 0f, maxX), Mathf.clamp(y, 0f, maxY));
    }

    private static String title(Category category){
        return switch(category){
            case WORLD -> "World";
            case RENDER -> "Render";
            case PLAYER -> "Player";
            case EXPLOIT -> "Exploit";
        };
    }

    @Override
    protected void drawBackground(float x, float y){
        float width = getWidth();
        float height = getHeight();
        float alpha = parentAlpha;
        UiBlur.draw(x, y, width, height, alpha);

        float border = UiTheme.scl(UiTheme.panelBorder);
        float headerHeight = UiTheme.scl(UiTheme.panelHeaderHeight);
        float bodyBottom = border;
        float bodyTop = height - headerHeight - border;

        UiTheme.fill(x + border, y + bodyBottom, width - border * 2f, bodyTop - bodyBottom, UiTheme.background, alpha);
        UiTheme.fill(x, y + bodyTop, width, border, UiTheme.header, alpha);
        UiTheme.fill(x, y, width, border, UiTheme.header, alpha);
        UiTheme.fill(x, y + bodyBottom, border, bodyTop - bodyBottom, UiTheme.header, alpha);
        UiTheme.fill(x + width - border, y + bodyBottom, border, bodyTop - bodyBottom, UiTheme.header, alpha);
        UiTheme.fill(x, y + height - headerHeight, width, headerHeight, UiTheme.header, alpha);
    }
}
