package evernight.ui;

import arc.Core;
import arc.graphics.g2d.FontCache;
import arc.graphics.g2d.SpriteBatch;
import arc.input.KeyCode;
import arc.scene.Action;
import arc.scene.Element;
import arc.scene.actions.Actions;
import arc.scene.event.InputEvent;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.Tooltip;
import arc.scene.ui.layout.Scl;
import arc.util.Align;

final class UiTooltip extends Tooltip{
    private static final float delay = 2f;
    private static final float maxWidth = 280f;
    private static final float padding = 5f;
    private final Label text;
    private Action pending;
    private float mouseX, mouseY;

    static void attach(Element target, String description){
        if(description.trim().isEmpty()) return;
        target.touchable = Touchable.enabled;
        target.addListener(new UiTooltip(description));
    }

    private UiTooltip(String description){
        super(t -> t.background(UiTheme.solid(UiTheme.tooltipBackground)));
        text = new Label(description, UiTheme.labelStyle(UiTheme.grayWhite));
        text.setFontScale(UiTheme.descriptionFontScale);
        text.setAlignment(Align.left);
        text.setWrap(true);
        container.add(text);
    }

    @Override
    public void show(Element actor, float x, float y){
        if(pending != null || container.hasParent()) return;
        targetActor = actor;
        mouseX = x;
        mouseY = y;
        pending = Actions.delay(delay, Actions.run(() -> {
            pending = null;
            fitText();
            super.show(actor, mouseX, mouseY);
        }));
        actor.addAction(pending);
    }

    @Override
    public boolean mouseMoved(InputEvent event, float x, float y){
        mouseX = x;
        mouseY = y;
        return false;
    }

    @Override
    public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
        return false;
    }

    @Override
    public void exit(InputEvent event, float x, float y, int pointer, Element toActor){
        if(pointer == -1) super.exit(event, x, y, pointer, toActor);
    }

    @Override
    public void hide(){
        if(pending != null){
            targetActor.removeAction(pending);
            pending = null;
        }
        if(container.hasParent()){
            super.hide();
            container.remove();
        }
    }

    private void fitText(){
        float scale = Scl.scl();
        float available = Core.scene.getWidth() - 2f * (manager.edgeDistance + padding);
        text.setWidth(Math.max(1f, Math.min(maxWidth * scale, available)));
        text.setWidth((float)Math.ceil(text.getPrefWidth()));
        text.setHeight((float)Math.ceil(text.getPrefHeight()));
        text.layout();
        container.getCell(text).size(text.getWidth() / scale, text.getHeight() / scale);

        FontCache cache = text.getFontCache();
        float right = 0f, top = 0f, bottom = text.getHeight();
        for(int page = 0; page < cache.getFont().getRegions().size; page++){
            float[] vertices = cache.getVertices(page);
            for(int i = 0; i < cache.getVertexCount(page); i += SpriteBatch.VERTEX_SIZE){
                right = Math.max(right, vertices[i]);
                top = Math.max(top, vertices[i + 1]);
                bottom = Math.min(bottom, vertices[i + 1]);
            }
        }
        container.margin((top + padding - text.getHeight()) / scale, padding / scale,
            (padding - bottom) / scale, (right + padding - text.getWidth()) / scale);
        container.invalidateHierarchy();
    }
}
