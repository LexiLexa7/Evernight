package evernight.ui;

import arc.graphics.Color;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.Align;

abstract class SettingRow extends Table{
    final float labelWidth;
    final float preferredControlWidth;
    final float minControlWidth;
    private final Label label;
    private final Cell<Label> labelCell;
    private final UiAnimation hover = new UiAnimation(0f, UiTheme.settingHoverSpeed, 0.05f);
    protected boolean hovered;

    SettingRow(String name, float preferredControlWidth, float minControlWidth){
        this.preferredControlWidth = preferredControlWidth;
        this.minControlWidth = minControlWidth;
        touchable = Touchable.enabled;
        label = new Label(name, UiTheme.labelStyle(UiTheme.disabledText));
        label.setFontScale(UiTheme.settingFontScale);
        label.setAlignment(Align.left);
        label.touchable = Touchable.disabled;
        labelWidth = (float)Math.ceil(label.getPrefWidth()) / Scl.scl();
        labelCell = add(label).left().width(labelWidth).padTop(UiTheme.contentInset)
            .padBottom(UiTheme.contentInset).padRight(UiTheme.columnGap);
        hovered(() -> hovered = true);
        exited(() -> hovered = false);
    }

    void fitColumns(float width, float controlWidth){
        label.setWrap(width < labelWidth);
        labelCell.width(width);
        label.setWidth(UiTheme.scl(width));
        invalidateHierarchy();
    }

    protected void tintLabel(Color color, float tint){
        color.set(UiTheme.disabledText).lerp(UiTheme.accent, tint);
    }

    @Override
    public void act(float delta){
        super.act(delta);
        tintLabel(label.color, hover.update(hovered ? 1f : 0f, delta));
    }
}
