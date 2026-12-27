package evernight.ui;

import arc.*;
import arc.input.*;
import arc.scene.Element;
import arc.scene.actions.Actions;
import arc.scene.event.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Table;
import arc.scene.ui.layout.WidgetGroup;
import arc.struct.Seq;
import evernight.modules.api.Category;
import evernight.modules.api.Module;
import evernight.modules.api.ModuleManager;
import mindustry.Vars;
import mindustry.game.EventType.DisposeEvent;
import mindustry.game.EventType.Trigger;

public class HudController{
    private static final String menuBindName = "evernight_menu";
    private static final String menuBindCategory = "evernight";
    private static final float feedbackDuration = 2f;
    private final ModuleManager modules;
    private final KeyBind menuBind;
    private boolean installed;
    private Dialog gui;
    private ModuleSettingsWindow settingsWindow;
    private Element feedbackToast;

    public HudController(ModuleManager modules){
        this.modules = modules;
        this.menuBind = registerMenuBind();
    }

    private static KeyBind registerMenuBind(){
        for(KeyBind existing : KeyBind.all){
            if(existing.name.equals(menuBindName)) return existing;
        }

        return KeyBind.add(menuBindName, KeyCode.shiftRight, menuBindCategory);
    }

    public void install(){
        if(installed || Vars.ui == null || Vars.ui.hudGroup == null) return;

        installed = true;
        gui = buildGui();
        installWatermark();
        Events.on(Module.StateChanged.class, this::showFeedback);
        Events.run(Trigger.update, this::update);
        Events.on(DisposeEvent.class, event -> UiBlur.dispose());
    }

    private Dialog buildGui(){
        Dialog dialog = new Dialog("", UiTheme.dialogStyle()){
            @Override
            public void pack(){
                setSize(Core.scene.root.getWidth(), Core.scene.root.getHeight());
                validate();
            }

            @Override
            public void draw(){
                UiTheme.drawBackdrop(parentAlpha * color.a);
                super.draw();
            }
        };
        UiTheme.styleMenuDialog(dialog);

        MenuLayer layer = new MenuLayer();
        for(Category category : Category.values()){
            layer.addPanel(new CategoryWindow(category, modules, this::openSettings));
        }
        ScrollPane pane = new ScrollPane(layer, UiTheme.scrollPaneStyle());
        pane.setScrollbarsOnTop(true);
        pane.setOverscroll(false, false);
        pane.setFlickScroll(false);
        dialog.cont.add(pane).grow();

        dialog.addCaptureListener(new InputListener(){
            @Override
            public boolean keyDown(InputEvent event, KeyCode key){
                if(key != KeyCode.escape && key != KeyCode.back) return false;

                event.cancel();
                dialog.addAction(Actions.run(HudController.this::closeGui));
                return true;
            }
        });
        return dialog;
    }

    private void installWatermark(){
        Element marker = Vars.ui.hudGroup.find("overlaymarker");
        if(!(marker instanceof Table overlay)) return;
        Element waves = overlay.find("waves/editor");
        if(waves == null) return;
        Cell<?> wavesCell = overlay.getCell(waves);
        if(wavesCell == null) return;

        var mod = Vars.mods.getMod("evernight");
        Table watermark = new Table();
        watermark.name = "evernight-watermark";

        Label name = new Label("Evernight", UiTheme.labelStyle(UiTheme.primary));
        name.setFontScale(UiTheme.watermarkFontScale);
        watermark.add(name).left().expandX();
        if(mod != null && mod.meta.version != null){
            Label version = new Label("v" + mod.meta.version, UiTheme.labelStyle(UiTheme.grayWhite));
            version.setFontScale(UiTheme.watermarkFontScale);
            watermark.add(version).right().padLeft(UiTheme.bindGap);
        }

        Table topLeft = new Table().top().left();
        topLeft.collapser(watermark, Vars.ui.hudfrag::shown)
            .growX().padLeft(UiTheme.rowPadding).padRight(UiTheme.rowPadding).row();
        watermark.touchable = Touchable.disabled;
        wavesCell.setElement(topLeft);
        topLeft.add(waves).left();
    }

    private void showFeedback(Module.StateChanged event){
        Module module = event.module();
        if(!module.feedbackSetting().get() || Vars.ui == null || Vars.state == null || Core.scene == null) return;
        if(Core.scene.find("coreinfo") == null) return;

        String name = module.name().equals("Auto Spam") ? "Autospam" : module.name();
        String text = event.message() != null ? event.message()
            : name + " is now " + (module.isEnabled() ? "[green]ON[]" : "[red]OFF[]");
        if(feedbackToast != null) feedbackToast.remove();
        var children = Core.scene.root.getChildren();
        int previousSize = children.size;
        if(Vars.state.isMenu()){
            Vars.ui.showInfoFade(text, feedbackDuration);
        }else{
            Vars.ui.showInfoToast(text, feedbackDuration);
        }
        feedbackToast = children.size == previousSize + 1 ? children.peek() : null;
    }

    public void openSettings(Module module){
        if(module == null || settingsWindow != null || !gui.isShown()) return;

        ModuleSettingsWindow window = new ModuleSettingsWindow(module);
        settingsWindow = window;
        gui.visible = false;
        window.hidden(() -> {
            settingsWindow = null;
            gui.visible = true;
        });
        window.show();
    }

    private void update(){
        if(!installed || gui == null || Core.scene == null || Core.input == null) return;
        if(!Core.input.keyTap(menuBind) || Core.scene.hasField()) return;

        Dialog active = Core.scene.getDialog();
        if(settingsWindow != null && active != null && (active instanceof ContentPicker || active == Vars.ui.picker)){
            active.hide(null);
            closeGui();
            return;
        }
        boolean ours = active == gui || (settingsWindow != null && active == settingsWindow);

        if(ours){
            closeGui();
        }else if(!Core.scene.hasDialog() && !gui.isShown()){
            gui.show();
        }
    }

    private void closeGui(){
        if(settingsWindow != null) settingsWindow.hide(null);
        if(gui.isShown()) gui.hide(null);
        UiBlur.release();
    }

    private static class MenuLayer extends WidgetGroup{
        private final Seq<CategoryWindow> panels = new Seq<>();
        private int lastColumns;

        MenuLayer(){
            touchable = Touchable.childrenOnly;
        }

        void addPanel(CategoryWindow panel){
            panels.add(panel);
            addChild(panel);
        }

        @Override
        public float getPrefWidth(){
            float width = UiTheme.scl(UiTheme.panelWidth);
            for(int i = 0; i < panels.size; i++) width = Math.max(width, panels.get(i).getWidth());
            return width;
        }

        private int columns(){
            float width = (parent == null ? Core.scene.getWidth() : parent.getWidth()) - UiTheme.scl(UiTheme.panelBorder);
            float gap = UiTheme.scl(UiTheme.menuSpacing);
            for(int count = panels.size; count > 1; count--){
                boolean fits = true;
                for(int start = 0; start < panels.size; start += count){
                    if(rowWidth(start, count, gap) > width){
                        fits = false;
                        break;
                    }
                }
                if(fits) return count;
            }
            return 1;
        }

        private float rowWidth(int start, int columns, float gap){
            int count = Math.min(columns, panels.size - start);
            float width = (count - 1) * gap;
            for(int i = 0; i < count; i++) width += panels.get(start + i).getWidth();
            return width;
        }

        private float rowHeight(int start, int columns){
            float height = 0f;
            for(int i = start; i < Math.min(start + columns, panels.size); i++){
                height = Math.max(height, panels.get(i).getHeight());
            }
            return height;
        }

        @Override
        public float getPrefHeight(){
            int cols = columns();
            float height = UiTheme.scl(UiTheme.menuMargin * 2f);
            for(int i = 0; i < panels.size; i += cols){
                if(i > 0) height += UiTheme.scl(UiTheme.menuSpacing);
                height += rowHeight(i, cols);
            }
            return height;
        }

        @Override
        public void layout(){
            int cols = columns();
            float gap = UiTheme.scl(UiTheme.menuSpacing);
            float top = getHeight() - UiTheme.scl(UiTheme.menuMargin);
            for(int start = 0; start < panels.size; start += cols){
                int count = Math.min(cols, panels.size - start);
                float left = (getWidth() - rowWidth(start, count, gap)) / 2f;
                for(int i = 0; i < count; i++){
                    CategoryWindow panel = panels.get(start + i);
                    panel.place(left, top - panel.getHeight(), cols != lastColumns);
                    left += panel.getWidth() + gap;
                }
                top -= rowHeight(start, cols) + gap;
            }
            lastColumns = cols;
        }
    }
}
