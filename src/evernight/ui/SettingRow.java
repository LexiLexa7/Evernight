package evernight.ui;

import arc.graphics.Color;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import evernight.modules.api.Setting;

abstract class SettingRow extends Table{
    Setting<?> setting;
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
        labelWidth = (float)Math.ceil(label.getPrefWidth()) / Scl.scl();
        labelCell = add(label).left().width(labelWidth).padTop(UiTheme.contentInset)
            .padBottom(UiTheme.contentInset).padRight(UiTheme.columnGap);
        hovered(() -> hovered = true);
        exited(() -> hovered = false);
    }

    void setDescription(String description){
        UiTooltip.attach(label, description);
    }

    void fitColumns(float width, float controlWidth){
        float textWidth = Math.min(width, labelWidth);
        label.setFontScale(fittedScale(width, labelWidth));
        labelCell.width(textWidth).padRight(width - textWidth + UiTheme.columnGap);
        invalidateHierarchy();
    }

    protected static float fittedScale(float available, float preferred){
        return UiTheme.settingFontScale * Math.min(1f, Math.max(1f, available) / Math.max(1f, preferred));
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
