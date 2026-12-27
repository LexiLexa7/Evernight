package evernight.ui;

import arc.*;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.input.*;
import arc.scene.Element;
import arc.scene.event.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.Seq;
import evernight.modules.api.*;
import evernight.modules.api.Module;

public class ModuleSettingsWindow extends Dialog{
    private static final float screenMargin = 12f;
    private static final float activeHeight = 40f;
    private final Module module;
    private final BindRow bindRow;
    private final ImageButton.ImageButtonStyle resetStyle = UiTheme.resetStyle();
    private BindRow listening;
    private EnumDropdown dropdown;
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

        bindRow = new BindRow(() -> startListening(null));
        buildContent();
        updateRowsVisibility();
        refreshBindText();

        resizedShown(this::fitContent);

        addCaptureListener(new InputListener(){
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
                if(dropdown != null && !event.targetActor.isDescendantOf(dropdown) && !event.targetActor.isDescendantOf(dropdown.anchor)){
                    closeOptions();
                }
                if(listening != null && listening.binding != null){
                    if(button != KeyCode.mouseLeft || event.targetActor.isDescendantOf(listening)){
                        event.cancel();
                        finishBind(button);
                        return true;
                    }
                    stopListening();
                }
                return false;
            }

            @Override
            public boolean keyDown(InputEvent event, KeyCode key){
                if(dropdown != null && (key == KeyCode.escape || key == KeyCode.back)){
                    event.cancel();
                    closeOptions();
                    return true;
                }
                if(Core.scene.getKeyboardFocus() instanceof TextField field && field.userObject instanceof NumberRow numberRow){
                    if(key == KeyCode.escape || key == KeyCode.enter){
                        numberRow.finishEdit(key != KeyCode.escape);
                        Core.scene.setKeyboardFocus(ModuleSettingsWindow.this);
                        event.cancel();
                        return true;
                    }
                    return false;
                }

                if(listening != null){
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
        common.addRow(bindRow, "Click and press a key to assign it. Press Esc to clear the binding.", module::resetBind);
        addSetting(common, module.feedbackSetting());
        addSetting(common, module.toggleOnLeaveSetting());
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
        footer.addRow(new BoolRow("Active", module::isEnabled, module::toggle),
            "Turn this module on or off.", () -> module.setEnabled(false));
        widthCells.add(buttons.add(footer).height(activeHeight));
    }

    private class SettingsTable extends Table{
        private static final float spacing = UiTheme.textInset + UiTheme.columnGap * 2 + UiTheme.resetSize + UiTheme.rowPadding;
        private record Row(SettingRow widget, Cell<SettingRow> cell, ImageButton reset, Cell<ImageButton> resetCell){}
        private final Seq<Row> rows = new Seq<>();
        private Table heading;
        private Cell<Table> headingCell;
        private Cell<Collapser> bodyCell;
        private float labelWidth, controlWidth, minControlWidth;

        SettingsTable(){
            sections.add(this);
            marginLeft(UiTheme.textInset).marginRight(UiTheme.rowPadding);
        }

        void addRow(SettingRow row, String description, Runnable reset){
            row.setDescription(description);
            Cell<SettingRow> cell = add(row).growX().minWidth(0f).height(UiTheme.rowHeight);
            ImageButton button = new ImageButton(resetStyle);
            button.clicked(KeyCode.mouseLeft, () -> {
                if(row instanceof NumberRow number) number.finishEdit(false);
                Core.scene.setKeyboardFocus(ModuleSettingsWindow.this);
                stopListening();
                reset.run();
                if(row instanceof BindRow bind && bind.binding != null) bind.setValue(bind.binding.displayValue());
                refreshBindText();
            });
            rows.add(new Row(row, cell, button, add(button).size(UiTheme.resetSize).padLeft(UiTheme.columnGap)));
            row();
        }

        boolean updateRows(){
            boolean changed = false;
            labelWidth = controlWidth = minControlWidth = 0f;
            for(Row item : rows){
                SettingRow row = item.widget;
                boolean show = row.setting == null || row.setting.isVisible();
                if(row.visible != show){
                    changed = true;
                    if(listening == row) stopListening();
                    if(!show && Core.scene.getKeyboardFocus() != null && Core.scene.getKeyboardFocus().isDescendantOf(row)){
                        Core.scene.setKeyboardFocus(ModuleSettingsWindow.this);
                    }
                    row.visible = item.reset.visible = show;
                    item.cell.setElement(show ? row : null).height(show ? UiTheme.rowHeight : 0f);
                    item.resetCell.setElement(show ? item.reset : null).height(show ? UiTheme.resetSize : 0f);
                }
                if(!show) continue;
                labelWidth = Math.max(labelWidth, row.labelWidth);
                controlWidth = Math.max(controlWidth, row.preferredControlWidth);
                minControlWidth = Math.max(minControlWidth, row.minControlWidth);
            }
            if(changed){
                boolean show = controlWidth > 0f;
                if(headingCell != null){
                    bodyCell.get().visible = show;
                    headingCell.setElement(show ? heading : null).height(show ? UiTheme.rowHeight : 0f);
                    bodyCell.padBottom(show ? UiTheme.contentSpacing : 0f);
                }
                invalidateHierarchy();
            }
            return changed;
        }

        float preferredWidth(){
            return spacing + labelWidth + controlWidth;
        }

        void fitWidth(float width){
            float available = Math.max(0f, width - spacing);
            float column = Math.min(labelWidth, Math.max(available - minControlWidth, available / 3f));
            for(Row item : rows) if(item.widget.visible) item.widget.fitColumns(column, available - column);
        }
    }

    private void addGroup(Table groups, String title, SettingsTable body){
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
            if(listening != null && listening.isDescendantOf(body)) stopListening();
            collapser.toggle();
        });

        body.heading = heading;
        body.headingCell = groups.add(heading).height(UiTheme.rowHeight);
        widthCells.add(body.headingCell);
        groups.row();
        body.bodyCell = groups.add(collapser).padBottom(UiTheme.contentSpacing);
        widthCells.add(body.bodyCell);
        groups.row();
    }

    private void fitContent(){
        closeOptions();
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
        if(updateRowsVisibility()){
            float top = y + getHeight();
            fitContent();
            setPosition(Math.max(Core.scene.marginLeft, Math.min(x, Core.scene.getWidth() - getWidth() - Core.scene.marginRight)),
                Math.max(Core.scene.marginBottom, top - getHeight()));
        }
        float height = preferredContentHeight();
        if(height == contentHeight) return;

        float top = y + getHeight();
        setContentHeight(height);
        setPosition(x, Math.max(Core.scene.marginBottom, top - getHeight()));
    }

    private boolean updateRowsVisibility(){
        boolean changed = false;
        for(SettingsTable section : sections) changed |= section.updateRows();
        return changed;
    }

    private void addSetting(SettingsTable settings, Setting<?> setting){
        SettingRow row;
        if(setting instanceof BooleanSetting bool){
            row = new BoolRow(bool);
        }else if(setting instanceof DoubleSetting number){
            row = new NumberRow(number);
        }else if(setting instanceof StringSetting text){
            row = new StringRow(text);
        }else if(setting instanceof KeybindSetting binding){
            row = new BindRow(binding, () -> startListening(binding));
        }else if(setting instanceof ColorSetting || setting instanceof EnumSetting<?> || setting instanceof ContentListSetting<?>){
            row = new ChoiceRow(setting, this);
        }else{
            return;
        }

        row.setting = setting;
        settings.addRow(row, setting.description(), setting::reset);
    }

    void toggleOptions(Element anchor, EnumSetting<?> setting){
        boolean same = dropdown != null && dropdown.anchor == anchor;
        closeOptions();
        stopListening();
        Core.scene.setKeyboardFocus(this);
        if(!same) dropdown = new EnumDropdown(this, anchor, setting);
    }

    void closeOptions(){
        if(dropdown == null) return;
        dropdown.remove();
        dropdown = null;
        Core.scene.setScrollFocus(contentPane);
    }

    private void startListening(KeybindSetting binding){
        stopListening();
        listening = binding == null ? bindRow : find(e -> e instanceof BindRow row && row.binding == binding);
        listening.setValue("Press a key");
        Core.scene.setKeyboardFocus(this);
    }

    private void stopListening(){
        if(listening == null) return;
        if(listening.binding != null) listening.setValue(listening.binding.displayValue());
        listening = null;
        refreshBindText();
    }

    private void finishBind(KeyCode key){
        if(listening.binding == null) module.setBind(key);
        else listening.binding.set(key);
        stopListening();

        if(Core.scene != null){
            Core.scene.setKeyboardFocus(this);
        }
    }

    private void refreshBindText(){
        KeyCode key = module.bind();
        bindRow.setValue(key == KeyCode.unset ? "None" : key.getName());
    }
}
