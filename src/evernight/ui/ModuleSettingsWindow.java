package evernight.ui;

import arc.*;
import arc.input.*;
import arc.scene.Element;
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
    private static final float windowWidth = 380f;
    private static final float screenMargin = 60f;
    private static final float valueMinWidth = 52f;
    private static final float bindHeight = 46f;
    private final Module module;
    private final BindRow bindRow;
    private boolean listening;
    private final Seq<Cell<?>> widthCells = new Seq<>();
    private ScrollPane contentPane;
    private Cell<?> contentCell;

    public ModuleSettingsWindow(Module module){
        super(module.name(), UiTheme.dialogStyle());
        this.module = module;

        UiTheme.styleDialogHeader(this, () -> hide(null));

        buildContent();
        bindRow = new BindRow(this::startListening);
        buttons.setBackground(UiTheme.solid(UiTheme.hintContrast));
        buttons.add(bindRow).growX().height(bindHeight);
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
        return Math.max(0f, Math.min(windowWidth, screenWidth - screenMargin));
    }

    private void buildContent(){
        float width = contentWidth();

        Table groups = new Table();
        groups.top().left();
        boolean any = false;
        for(SettingGroup group : module.groups()){
            if(group.settings().size == 0) continue;

            any = true;
            Table settings = new Table();
            settings.left().top();
            settings.defaults().growX();

            for(Setting<?> setting : group.settings()){
                addSetting(settings, setting);
            }

            Table block = new Table(UiTheme.settingsGradient());
            block.image(UiTheme.solid(UiTheme.header)).width(UiTheme.panelBorder).growY().touchable(Touchable.disabled);
            block.add(settings).grow().padLeft(UiTheme.contentInset);

            Collapser collapser = new Collapser(block, false).setDuration(UiTheme.groupAnimationDuration);
            Table groupHeader = new Table(UiTheme.solid(UiTheme.hintContrast));
            groupHeader.touchable = Touchable.enabled;
            Label name = new Label(group.name(), UiTheme.labelStyle(UiTheme.disabledText));
            name.setFontScale(UiTheme.settingFontScale);
            name.touchable = Touchable.disabled;
            Label indicator = new Label("-", UiTheme.labelStyle(UiTheme.header));
            indicator.setFontScale(UiTheme.settingFontScale);
            indicator.touchable = Touchable.disabled;
            name.setAlignment(Align.left);
            name.setEllipsis(true);
            groupHeader.add(name).growX().minWidth(0f).left().padLeft(UiTheme.textInset);
            indicator.setAlignment(Align.right);
            groupHeader.add(indicator).right().padRight(UiTheme.rowPadding);
            groupHeader.addListener(new InputListener(){
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button){
                    if(button != KeyCode.mouseLeft) return false;

                    boolean collapsed = !collapser.isCollapsed();
                    collapser.setCollapsed(collapsed);
                    indicator.setText(collapsed ? "+" : "-");
                    event.cancel();
                    return true;
                }
            });

            Cell<Table> headerCell = groups.add(groupHeader).width(width).height(UiTheme.rowHeight);
            widthCells.add(headerCell);
            headerCell.row();

            Cell<Collapser> collapserCell = groups.add(collapser).width(width).padBottom(UiTheme.contentSpacing);
            widthCells.add(collapserCell);
            collapserCell.row();
        }

        if(!any){
            groups.add("This module has no settings", UiTheme.labelStyle(UiTheme.grayWhite), UiTheme.descriptionFontScale)
                .growX().height(UiTheme.rowHeight).labelAlign(Align.left).wrap().padLeft(UiTheme.textInset).row();
        }

        contentPane = new ScrollPane(groups, UiTheme.scrollPaneStyle());
        contentPane.setFadeScrollBars(false);
        contentPane.setScrollbarsOnTop(true);
        contentPane.setScrollingDisabled(true, false);
        contentPane.setOverscroll(false, false);
        contentCell = cont.add(contentPane).width(width).growY();
        widthCells.add(contentCell);
        contentCell.row();
        cont.add(new BoolRow(module.toggleOnLeaveSetting())).growX().height(UiTheme.rowHeight)
            .padLeft(UiTheme.panelBorder + UiTheme.contentInset).row();
    }

    private void fitContent(){
        float availableHeight = (Core.scene.getHeight() - Core.scene.marginTop - Core.scene.marginBottom) / Scl.scl()
            - UiTheme.panelHeaderHeight - UiTheme.rowHeight - bindHeight;
        float width = contentWidth();
        for(Cell<?> cell : widthCells){
            cell.width(width);
        }
        contentPane.getWidget().invalidateHierarchy();
        contentCell.height(Math.min(contentPane.getPrefHeight() / Scl.scl(), Math.max(0f, availableHeight)));
        cont.invalidateHierarchy();
        pack();
    }

    private void addSetting(Table settings, Setting<?> setting){
        Element row;
        if(setting instanceof BooleanSetting bool){
            row = new BoolRow(bool);
        }else if(setting instanceof DoubleSetting number){
            row = new NumberRow(number, valueMinWidth);
        }else if(setting instanceof StringSetting text){
            row = new StringRow(text);
        }else{
            return;
        }

        settings.add(row).height(UiTheme.rowHeight).row();
        if(!setting.description().isEmpty()){
            settings.add(setting.description(), UiTheme.labelStyle(UiTheme.grayWhite), UiTheme.descriptionFontScale)
                .wrap().left().labelAlign(Align.left).pad(0f, UiTheme.rowPadding, UiTheme.contentSpacing, UiTheme.rowPadding).row();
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
        bindRow.setValue(key == KeyCode.unset ? "None" : "[" + key.getName() + "]");
    }
}
