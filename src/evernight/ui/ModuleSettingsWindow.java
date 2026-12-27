package evernight.ui;

import arc.*;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.input.*;
import arc.scene.event.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.Seq;
import arc.util.Align;
import evernight.modules.api.BooleanSetting;
import evernight.modules.api.DoubleSetting;
import evernight.modules.api.Module;
import evernight.modules.api.Setting;
import evernight.modules.api.SettingGroup;
import evernight.modules.api.StringSetting;

public class ModuleSettingsWindow extends Dialog{
    private static final float screenMargin = 12f;
    private static final float activeHeight = 40f;
    private final Module module;
    private final BindRow bindRow;
    private final ImageButton.ImageButtonStyle resetStyle = UiTheme.resetStyle();
    private boolean listening;
    private final Seq<Cell<?>> widthCells = new Seq<>();
    private final Seq<SettingsTable> sections = new Seq<>();
    private ScrollPane contentPane;
    private Cell<?> contentCell;
    private float maxContentHeight;
    private float contentHeight;

    public ModuleSettingsWindow(Module module){
        super(module.name(), UiTheme.dialogStyle());
        this.module = module;

        UiTheme.styleDialogHeader(this, () -> hide(null));

        bindRow = new BindRow(this::startListening);
        buildContent();
        refreshBindText();

        resizedShown(this::fitContent);

        addCaptureListener(new InputListener(){
            @Override
            public boolean keyDown(InputEvent event, KeyCode key){
                if(Core.scene.getKeyboardFocus() instanceof TextField field && field.userObject instanceof NumberRow numberRow){
                    if(key == KeyCode.escape || key == KeyCode.enter){
                        numberRow.finishEdit(key != KeyCode.escape);
                        Core.scene.setKeyboardFocus(ModuleSettingsWindow.this);
                        event.cancel();
                        return true;
                    }
                    return false;
                }

                if(listening){
                    event.cancel();

                    if(key == KeyCode.escape || key == KeyCode.unset){
                        finishBind(KeyCode.unset);
                    }else{
                        finishBind(key);
                    }

                    return true;
                }

                if(key == KeyCode.escape || key == KeyCode.back){
                    event.cancel();
                    hide(null);
                    return true;
                }

                return false;
            }
        });
    }

    @Override
    public void draw(){
        UiTheme.drawBackdrop(parentAlpha * color.a);
        super.draw();
    }

    @Override
    protected void drawBackground(float x, float y){
        float alpha = parentAlpha * color.a;
        UiBlur.draw(x, y, getWidth(), getHeight(), alpha);
        UiTheme.fill(x, y, getWidth(), getHeight(), UiTheme.background, alpha);
    }

    private float contentWidth(){
        float screenWidth = (Core.scene.getWidth() - Core.scene.marginLeft - Core.scene.marginRight) / Scl.scl();
        float preferred = titleTable.getPrefWidth() / Scl.scl();
        for(SettingsTable section : sections){
            preferred = Math.max(preferred, section.preferredWidth());
        }
        return Math.max(0f, Math.min(preferred, screenWidth - screenMargin * 2));
    }

    private void buildContent(){
        Table groups = new Table();
        groups.top().left();
        for(SettingGroup group : module.groups()){
            if(group.settings().isEmpty()) continue;

            SettingsTable settings = new SettingsTable();
            for(Setting<?> setting : group.settings()){
                addSetting(settings, setting);
            }
            addGroup(groups, group.name(), settings);
        }

        SettingsTable common = new SettingsTable();
        common.addRow(bindRow, module::resetBind);
        common.addRow(new BoolRow(module.feedbackSetting()), module.feedbackSetting()::reset);
        common.addRow(new BoolRow(module.toggleOnLeaveSetting()), module.toggleOnLeaveSetting()::reset);
        addGroup(groups, "Controls", common);

        contentPane = new ScrollPane(groups, UiTheme.scrollPaneStyle());
        contentPane.setFadeScrollBars(false);
        contentPane.setScrollbarsOnTop(true);
        contentPane.setScrollingDisabled(true, false);
        contentPane.setOverscroll(false, false);
        contentCell = cont.add(contentPane).growY();
        widthCells.add(contentCell);
        contentCell.row();
        buttons.image(UiTheme.solid(UiTheme.divider)).height(UiTheme.dividerHeight).growX()
            .padLeft(UiTheme.rowPadding).padRight(UiTheme.rowPadding).row();
        SettingsTable footer = new SettingsTable();
        footer.addRow(new BoolRow("Active", module::isEnabled, module::toggle), () -> module.setEnabled(false));
        widthCells.add(buttons.add(footer).height(activeHeight));
    }

    private class SettingsTable extends Table{
        private static final float spacing = UiTheme.textInset + UiTheme.columnGap * 2 + UiTheme.resetSize + UiTheme.rowPadding;
        private final Seq<SettingRow> rows = new Seq<>();
        private float labelWidth, controlWidth, minControlWidth;

        SettingsTable(){
            sections.add(this);
            marginLeft(UiTheme.textInset).marginRight(UiTheme.rowPadding);
        }

        void addRow(SettingRow row, Runnable reset){
            rows.add(row);
            labelWidth = Math.max(labelWidth, row.labelWidth);
            controlWidth = Math.max(controlWidth, row.preferredControlWidth);
            minControlWidth = Math.max(minControlWidth, row.minControlWidth);
            add(row).growX().minWidth(0f).minHeight(UiTheme.rowHeight);
            ImageButton button = new ImageButton(resetStyle);
            button.clicked(KeyCode.mouseLeft, () -> {
                if(row instanceof NumberRow number) number.finishEdit(false);
                Core.scene.setKeyboardFocus(ModuleSettingsWindow.this);
                listening = false;
                reset.run();
                refreshBindText();
            });
            add(button).size(UiTheme.resetSize).padLeft(UiTheme.columnGap).row();
        }

        float preferredWidth(){
            return spacing + labelWidth + controlWidth;
        }

        void fitWidth(float width){
            float available = Math.max(0f, width - spacing);
            float column = Math.min(labelWidth, Math.max(available - minControlWidth, available / 3f));
            for(SettingRow row : rows) row.fitColumns(column, available - column);
        }
    }

    private void addGroup(Table groups, String title, Table body){
        Collapser collapser = new Collapser(body, false).setDuration(UiTheme.groupAnimationDuration);
        Table heading = new Table();
        heading.touchable = Touchable.enabled;
        heading.marginLeft(UiTheme.rowPadding).marginRight(UiTheme.rowPadding);
        heading.image(UiTheme.solid(UiTheme.divider)).height(UiTheme.dividerHeight).growX()
            .minWidth(UiTheme.triangleSize + UiTheme.contentInset).touchable(Touchable.disabled);
        heading.add(title, UiTheme.labelStyle(UiTheme.disabledText), UiTheme.settingFontScale)
            .padLeft(UiTheme.contentInset).padRight(UiTheme.contentInset).touchable(Touchable.disabled);
        heading.image(UiTheme.solid(UiTheme.divider)).height(UiTheme.dividerHeight).growX().touchable(Touchable.disabled);
        heading.rect((x, y, w, h) -> {
            float cx = x + w / 2f, cy = y + h / 2f;
            Draw.color(UiTheme.disabledText);
            if(collapser.isCollapsed()){
                Fill.tri(cx - w / 4f, y, cx + w / 4f, cy, cx - w / 4f, y + h);
            }else{
                Fill.tri(x, cy + h / 4f, cx, cy - h / 4f, x + w, cy + h / 4f);
            }
            Draw.color();
        }).size(UiTheme.triangleSize).padLeft(UiTheme.contentInset).touchable(Touchable.disabled);
        heading.clicked(KeyCode.mouseLeft, () -> {
            Core.scene.setKeyboardFocus(this);
            if(listening && bindRow.isDescendantOf(body)){
                listening = false;
                refreshBindText();
            }
            collapser.toggle();
        });

        widthCells.add(groups.add(heading).height(UiTheme.rowHeight));
        groups.row();
        widthCells.add(groups.add(collapser).padBottom(UiTheme.contentSpacing));
        groups.row();
    }

    private void fitContent(){
        float availableHeight = (Core.scene.getHeight() - Core.scene.marginTop - Core.scene.marginBottom) / Scl.scl()
            - UiTheme.panelHeaderHeight - activeHeight - UiTheme.dividerHeight;
        maxContentHeight = Math.max(0f, availableHeight);
        float width = contentWidth();
        for(SettingsTable section : sections) section.fitWidth(width);
        for(Cell<?> cell : widthCells){
            cell.width(width);
        }
        contentPane.getWidget().invalidateHierarchy();
        setContentHeight(preferredContentHeight());
    }

    private float preferredContentHeight(){
        float pixels = (float)Math.ceil(contentPane.getWidget().getPrefHeight());
        return Math.min(pixels / Scl.scl(), maxContentHeight);
    }

    private void setContentHeight(float height){
        contentHeight = height;
        contentCell.height(height);
        cont.invalidateHierarchy();
        pack();
    }

    @Override
    public void act(float delta){
        super.act(delta);
        float height = preferredContentHeight();
        if(height == contentHeight) return;

        float top = y + getHeight();
        setContentHeight(height);
        setPosition(x, Math.max(Core.scene.marginBottom, top - getHeight()));
    }

    private void addSetting(SettingsTable settings, Setting<?> setting){
        SettingRow row;
        if(setting instanceof BooleanSetting bool){
            row = new BoolRow(bool);
        }else if(setting instanceof DoubleSetting number){
            row = new NumberRow(number);
        }else if(setting instanceof StringSetting text){
            row = new StringRow(text);
        }else{
            return;
        }

        settings.addRow(row, setting::reset);
        if(!setting.description().isEmpty()){
            settings.add(setting.description(), UiTheme.labelStyle(UiTheme.grayWhite), UiTheme.descriptionFontScale)
                .colspan(2).growX().wrap().left().labelAlign(Align.left).padBottom(UiTheme.contentSpacing).row();
        }
    }

    private void startListening(){
        listening = true;
        refreshBindText();

        if(Core.scene != null){
            Core.scene.setKeyboardFocus(this);
        }
    }

    private void finishBind(KeyCode key){
        module.setBind(key);
        listening = false;
        refreshBindText();

        if(Core.scene != null){
            Core.scene.setKeyboardFocus(this);
        }
    }

    private void refreshBindText(){
        if(listening){
            bindRow.setValue("Press a key");
            return;
        }

        KeyCode key = module.bind();
        bindRow.setValue(key == KeyCode.unset ? "None" : UiTheme.bindText(key));
    }
}
