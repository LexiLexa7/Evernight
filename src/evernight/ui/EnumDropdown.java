package evernight.ui;

import arc.Core;
import arc.math.geom.Vec2;
import arc.input.KeyCode;
import arc.scene.Element;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import evernight.modules.api.EnumSetting;

final class EnumDropdown extends Table{
    private static final int visibleRows = 7;
    final Element anchor;

    <T extends Enum<T>> EnumDropdown(ModuleSettingsWindow window, Element anchor, EnumSetting<T> setting){
        super(UiTheme.controlBox(UiTheme.checkboxOutline));
        this.anchor = anchor;
        touchable = Touchable.enabled;
        margin(UiTheme.checkboxBorder);
        Table options = new Table();
        T[] values = setting.values();
        for(T option : values){
            Label label = new Label(UiTheme.literalText(option.toString()), UiTheme.labelStyle(UiTheme.disabledText));
            label.setFontScale(UiTheme.settingFontScale);
            label.setAlignment(Align.center);
            label.setEllipsis(true);
            label.touchable = Touchable.enabled;
            label.hovered(() -> label.setColor(UiTheme.accent));
            label.exited(() -> label.setColor(UiTheme.disabledText));
            label.clicked(KeyCode.mouseLeft, () -> {
                setting.set(option);
                window.closeOptions();
            });
            options.add(label).growX().minWidth(0).height(UiTheme.controlHeight).row();
        }
        ScrollPane pane = new ScrollPane(options, UiTheme.scrollPaneStyle());
        pane.setScrollingDisabled(true, false);
        pane.setOverscroll(false, false);
        pane.setScrollbarsOnTop(true);
        add(pane).grow().minSize(0f);
        float height = UiTheme.scl(Math.min(visibleRows, values.length) * UiTheme.controlHeight + 2 * UiTheme.checkboxBorder);
        Vec2 pos = anchor.localToAscendantCoordinates(window, new Vec2());
        float below = pos.y, above = window.getHeight() - pos.y - anchor.getHeight();
        boolean down = below >= height || below >= above;
        height = Math.min(height, down ? below : above);
        setBounds(pos.x, down ? pos.y - height : pos.y + anchor.getHeight(), anchor.getWidth(), height);
        window.addChild(this);
        Core.scene.setScrollFocus(pane);
    }
}
